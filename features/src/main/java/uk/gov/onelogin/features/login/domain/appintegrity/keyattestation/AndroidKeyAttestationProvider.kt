package uk.gov.onelogin.features.login.domain.appintegrity.keyattestation

import android.content.Context
import android.content.pm.PackageManager
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.security.keystore.StrongBoxUnavailableException
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.ProviderException
import java.security.spec.ECGenParameterSpec
import java.util.Base64
import javax.inject.Inject
import uk.gov.logging.api.v3.Logger

/**
 * [KeyAttestationProvider] backed by the Android Keystore.
 *
 * A short-lived EC P-256 key is generated in StrongBox when available, otherwise in the TEE,
 * with the supplied attestation challenge. Its certificate chain is returned and the key is
 * deleted straight away: only the attestation evidence is needed, the long-lived
 * proof-of-possession key is managed separately.
 */
class AndroidKeyAttestationProvider
@Inject
constructor(
    @param:ApplicationContext
    private val context: Context,
    private val logger: Logger,
) : KeyAttestationProvider {
    override fun getAttestationCertificateChain(challenge: ByteArray): List<String>? {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        return try {
            val useStrongBox = context.packageManager
                .hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)
            try {
                generateKey(challenge, useStrongBox)
            } catch (e: StrongBoxUnavailableException) {
                logger.info(TAG, "StrongBox unavailable, falling back to TEE: ${e.message}")
                generateKey(challenge, strongBox = false)
            }
            keyStore.getCertificateChain(ALIAS)
                ?.takeIf { it.size > 1 }
                ?.map { Base64.getEncoder().encodeToString(it.encoded) }
        } catch (e: GeneralSecurityException) {
            logError(e)
            null
        } catch (e: ProviderException) {
            // Thrown by some Keystore implementations when attestation is unsupported/broken
            logError(e)
            null
        } finally {
            runCatching { keyStore.deleteEntry(ALIAS) }
        }
    }

    private fun generateKey(challenge: ByteArray, strongBox: Boolean) {
        val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
            .setAlgorithmParameterSpec(ECGenParameterSpec(CURVE))
            .setDigests(KeyProperties.DIGEST_SHA256)
            .setAttestationChallenge(challenge)
            .setIsStrongBoxBacked(strongBox)
            .build()
        KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KEYSTORE).apply {
            initialize(spec)
            generateKeyPair()
        }
    }

    private fun logError(e: Throwable) {
        logger.error(TAG, "Hardware key attestation unavailable: ${e.message}", e)
    }

    companion object {
        private const val TAG = "KeyAttestation"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val ALIAS = "one_login_key_attestation"
        private const val CURVE = "secp256r1"
    }
}
