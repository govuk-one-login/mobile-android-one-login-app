package uk.gov.onelogin.features.unit.login.domain.appintegrity.keyattestation

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import uk.gov.android.authentication.integrity.appcheck.model.AppCheckToken
import uk.gov.android.featureflags.InMemoryFeatureFlags
import uk.gov.logging.api.v3.Logger
import uk.gov.onelogin.features.featureflags.data.KeyAttestationFeatureFlag
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.KeyAttestationFallbackAppChecker

class KeyAttestationFallbackAppCheckerTest {
    private val logger: Logger = mock()
    private val featureFlags = InMemoryFeatureFlags()
    private val failure = IllegalStateException("Play Integrity unavailable")

    @Test
    fun `returns delegate token when App Check succeeds`() = runTest {
        featureFlags += setOf(KeyAttestationFeatureFlag.ENABLED)
        val checker = KeyAttestationFallbackAppChecker(
            { Result.success(AppCheckToken("token")) },
            featureFlags,
            logger,
        )

        assertEquals(AppCheckToken("token"), checker.getAppCheckToken().getOrThrow())
    }

    @Test
    fun `returns delegate failure when key attestation is disabled`() = runTest {
        val checker = KeyAttestationFallbackAppChecker(
            { Result.failure(failure) },
            featureFlags,
            logger,
        )

        val result = checker.getAppCheckToken()

        assertTrue(result.isFailure)
        assertEquals(failure, result.exceptionOrNull())
    }

    @Test
    fun `returns empty token when App Check fails and key attestation is enabled`() = runTest {
        featureFlags += setOf(KeyAttestationFeatureFlag.ENABLED)
        val checker = KeyAttestationFallbackAppChecker(
            { Result.failure(failure) },
            featureFlags,
            logger,
        )

        assertEquals(
            AppCheckToken(KeyAttestationFallbackAppChecker.NO_APP_CHECK_TOKEN),
            checker.getAppCheckToken().getOrThrow(),
        )
    }
}
