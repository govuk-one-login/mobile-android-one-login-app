package uk.gov.onelogin.features.login.domain.appintegrity.keyattestation

import uk.gov.android.authentication.integrity.appcheck.model.AppCheckToken
import uk.gov.android.authentication.integrity.appcheck.usecase.AppChecker
import uk.gov.android.featureflags.FeatureFlags
import uk.gov.logging.api.v3.Logger
import uk.gov.onelogin.features.featureflags.data.KeyAttestationFeatureFlag

/**
 * Wraps the Firebase App Check (Play Integrity) [AppChecker] so that a failure to obtain a
 * Play Integrity based token does not end the attestation flow when hardware key attestation
 * is enabled.
 *
 * Devices running an operating system that is not Google certified, such as GrapheneOS, may
 * not have Google Play services or may not pass Play Integrity. On those devices an empty
 * App Check token is returned and the attestation request is sent with hardware key
 * attestation evidence only, as recommended by
 * https://grapheneos.org/articles/attestation-compatibility-guide.
 */
class KeyAttestationFallbackAppChecker(
    private val delegate: AppChecker,
    private val featureFlags: FeatureFlags,
    private val logger: Logger,
) : AppChecker {
    override suspend fun getAppCheckToken(): Result<AppCheckToken> {
        val result = delegate.getAppCheckToken()
        if (result.isSuccess || !featureFlags[KeyAttestationFeatureFlag.ENABLED]) return result

        val error = result.exceptionOrNull()
        logger.info(
            TAG,
            "App Check token unavailable, continuing with hardware key attestation only: " +
                "${error?.javaClass?.simpleName}",
        )
        return Result.success(AppCheckToken(NO_APP_CHECK_TOKEN))
    }

    companion object {
        private const val TAG = "KeyAttestation"
        const val NO_APP_CHECK_TOKEN = ""
    }
}
