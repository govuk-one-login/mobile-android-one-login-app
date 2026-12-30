package uk.gov.onelogin.features.unit.login.domain.appintegrity.keyattestation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import uk.gov.android.authentication.json.jwk.JWK
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.KeyAttestationChallenge

class KeyAttestationChallengeTest {
    @Test
    fun `forJwk() - returns the RFC 7638 SHA-256 thumbprint of the EC public key`() {
        val jwk = JWK.generateJwk(
            x = "f83OJ3D2xF1Bg8vub9tLe1gHMzV76e8Tus9uPHvRVEU",
            y = "x_FEzRu9m36HLN_tue659LNpXW6pCyStikYjKIWI5a0",
        )

        val challenge = KeyAttestationChallenge.forJwk(jwk.jwk)

        assertEquals(
            "a0a232c2f194a53553cb1310ddbc0821e414b9d7ebfc290b323084d7d1020fe5",
            challenge.joinToString("") { "%02x".format(it) },
        )
    }

    @Test
    fun `forJwk() - ignores the use member`() {
        val withUse = JWK.generateJwk("x", "y").jwk
        val withoutUse = withUse.copy(use = "enc")

        assertEquals(
            KeyAttestationChallenge.forJwk(withUse).toList(),
            KeyAttestationChallenge.forJwk(withoutUse).toList(),
        )
    }
}
