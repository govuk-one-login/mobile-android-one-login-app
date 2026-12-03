package uk.gov.onelogin.features.login.domain.appintegrity.keyattestation

import java.security.MessageDigest
import uk.gov.android.authentication.json.jwk.JWK

/**
 * Derives the hardware key attestation challenge for a client attestation request.
 *
 * The challenge is the RFC 7638 JWK SHA-256 thumbprint of the proof-of-possession public key
 * that is sent in the same request. The back end recomputes it from the request body and
 * compares it with the `attestationChallenge` field of the attestation extension, which binds
 * the hardware attestation to the key being registered so the evidence cannot be replayed
 * with a different key.
 */
object KeyAttestationChallenge {
    fun forJwk(jwk: JWK.JsonWebKeyFormat): ByteArray {
        // RFC 7638 §3.2: required members only, lexicographic order, no whitespace
        val canonical = """{"crv":"${jwk.crv}","kty":"${jwk.kty}","x":"${jwk.x}","y":"${jwk.y}"}"""
        return MessageDigest.getInstance("SHA-256").digest(canonical.toByteArray(Charsets.UTF_8))
    }
}
