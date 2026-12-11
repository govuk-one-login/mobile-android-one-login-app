package uk.gov.onelogin.features.login.domain.appintegrity

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import uk.gov.android.authentication.integrity.appcheck.model.AttestationResponse
import uk.gov.android.authentication.integrity.appcheck.usecase.AttestationCaller
import uk.gov.android.authentication.json.jwk.JWK
import uk.gov.android.featureflags.FeatureFlags
import uk.gov.android.network.api.v2.ApiRequest
import uk.gov.android.network.api.v3.ApiResponse
import uk.gov.android.network.client.ContentType
import uk.gov.android.network.service.v2.NetworkService
import uk.gov.android.network.service.v2.NetworkServiceTypedSuccessExt.makeRequest
import uk.gov.android.onelogin.core.R
import uk.gov.onelogin.features.featureflags.data.KeyAttestationFeatureFlag
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.KeyAttestationChallenge
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.KeyAttestationProvider

class AttestationApiCall
@Inject
constructor(
    @param:ApplicationContext
    private val context: Context,
    private val networkService: NetworkService,
    private val featureFlags: FeatureFlags,
    private val keyAttestationProvider: KeyAttestationProvider,
) : AttestationCaller {
    override suspend fun call(token: String, jwk: JWK.JsonWebKey): AttestationResponse {
        val headers = buildHeaders(token, jwk)
            ?: return noAttestationEvidenceFailure()
        val endpoint = context.getString(R.string.clientAttestationEndpoint)
        val request =
            ApiRequest.Post(
                url = context.getString(R.string.webBaseUrl, endpoint) + "?device=android",
                body = jwk,
                headers = headers,
                contentType = ContentType.APPLICATION_JSON,
            )
        return when (
            val apiResponse = networkService.makeRequest<AttestationResponse.Success>(
                request,
            )
        ) {
            is ApiResponse.Success -> apiResponse.body

            is ApiResponse.Failure -> {
                // Error mappings - see Errors returned by Mobile Platform BackEnd:
                // https://govukverify.atlassian.net/wiki/spaces/DCMAW/pages/3787195450/GOV.UK+One+Login+app+-+Error+handling#App-integrity-check-failures
                val expType =
                    when (apiResponse.status) {
                        INVALID_PUBLIC_KEY_JWK,
                        -> AppIntegrityException.AppIntegrityErrorType.APP_CHECK_FAILED

                        SERVER_ERROR, INVALID_APP_CHECK_TOKEN, INTERMITTENT_SERVER_ERROR,
                        -> AppIntegrityException.AppIntegrityErrorType.INTERMITTENT

                        // This should never be reached as per guidance
                        else -> AppIntegrityException.AppIntegrityErrorType.GENERIC
                    }

                val exp = AppIntegrityException.ClientAttestationException(
                    apiResponse.error,
                    expType,
                )
                AttestationResponse.Failure(
                    exp.e.message ?: NETWORK_ERROR,
                    exp,
                )
            }
        }
    }

    /**
     * Builds the attestation evidence headers. Hardware key attestation (see
     * https://grapheneos.org/articles/attestation-compatibility-guide) is sent alongside the
     * Firebase App Check token when enabled, so the back end can accept either. Returns null
     * when there is no evidence at all to send.
     */
    private fun buildHeaders(token: String, jwk: JWK.JsonWebKey): List<Pair<String, String>>? {
        val headers = mutableListOf<Pair<String, String>>()
        if (token.isNotBlank()) {
            headers += AttestationCaller.FIREBASE_HEADER to token
        }
        if (featureFlags[KeyAttestationFeatureFlag.ENABLED]) {
            keyAttestationProvider
                .getAttestationCertificateChain(KeyAttestationChallenge.forJwk(jwk.jwk))
                ?.let { chain -> headers += KEY_ATTESTATION_HEADER to chain.joinToString(",") }
        }
        return headers.takeIf { it.isNotEmpty() }
    }

    private fun noAttestationEvidenceFailure(): AttestationResponse.Failure {
        val exp = AppIntegrityException.ClientAttestationException(
            IllegalStateException(NO_ATTESTATION_EVIDENCE),
            AppIntegrityException.AppIntegrityErrorType.APP_CHECK_FAILED,
        )
        return AttestationResponse.Failure(NO_ATTESTATION_EVIDENCE, exp)
    }

    companion object {
        const val NETWORK_ERROR = "Network error"
        const val NO_ATTESTATION_EVIDENCE =
            "Neither an App Check token nor hardware key attestation is available"

        /**
         * Comma separated, Base64 (standard, padded) DER certificates of the hardware key
         * attestation chain, leaf first.
         */
        const val KEY_ATTESTATION_HEADER = "X-Android-Key-Attestation"

        internal const val INVALID_PUBLIC_KEY_JWK = 400
        internal const val SERVER_ERROR = 401
        internal const val INVALID_APP_CHECK_TOKEN = SERVER_ERROR
        internal const val INTERMITTENT_SERVER_ERROR = 500
    }
}
