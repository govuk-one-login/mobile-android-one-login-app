package uk.gov.onelogin.features.login.domain.appintegrity.keyattestation

/**
 * Produces Android hardware key attestation evidence
 * (https://developer.android.com/privacy-and-security/security-key-attestation).
 *
 * Hardware key attestation is the platform API recommended by
 * https://grapheneos.org/articles/attestation-compatibility-guide as an alternative to
 * Play Integrity. It does not depend on Google Play services and lets the back end accept
 * any operating system whose verified boot key it trusts (for example GrapheneOS), while
 * still proving that the app is genuine and the device's boot chain is locked and verified.
 */
fun interface KeyAttestationProvider {
    /**
     * Generates a hardware-backed key whose attestation certificate embeds [challenge] and
     * returns its certificate chain.
     *
     * @param challenge value embedded in the attestation extension so the back end can bind
     * the evidence to the current request.
     * @return the certificate chain, leaf first, each certificate DER encoded and then
     * Base64 encoded (standard alphabet, padded); or null if the device cannot produce
     * hardware key attestation.
     */
    fun getAttestationCertificateChain(challenge: ByteArray): List<String>?
}
