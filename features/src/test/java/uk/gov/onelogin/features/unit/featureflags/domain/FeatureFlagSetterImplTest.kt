package uk.gov.onelogin.features.unit.featureflags.domain

import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import uk.gov.android.featureflags.InMemoryFeatureFlags
import uk.gov.onelogin.features.TestUtils
import uk.gov.onelogin.features.appinfo.data.model.AppInfoData
import uk.gov.onelogin.features.featureflags.data.AppIntegrityFeatureFlag
import uk.gov.onelogin.features.featureflags.data.KeyAttestationFeatureFlag
import uk.gov.onelogin.features.featureflags.domain.FeatureFlagSetterImpl

class FeatureFlagSetterImplTest {
    private val featureFlags: InMemoryFeatureFlags = mock()

    private lateinit var setFeatureFlagsImpl: FeatureFlagSetterImpl

    @BeforeEach
    fun setUp() {
        setFeatureFlagsImpl = FeatureFlagSetterImpl(featureFlags)
    }

    @Test
    fun `fromAppInfo() - Success - AppCheckEnabled true - should add AppCheckFeatureFlag`() {
        // Given
        val data = TestUtils.appInfoData.apps.android

        // When
        setFeatureFlagsImpl.setFromAppInfo(data)

        // Then
        verify(featureFlags).plusAssign(setOf(AppIntegrityFeatureFlag.ENABLED))
        verify(featureFlags, times(0)).minusAssign(setOf(AppIntegrityFeatureFlag.ENABLED))
    }

    @Test
    fun `fromAppInfo() - Success - AppCheckEnabled false - should remove AppCheckFeatureFlag`() {
        // Given
        val data = TestUtils.appInfoDataDisabledFeatures.apps.android

        // When
        setFeatureFlagsImpl.setFromAppInfo(data)

        // Then
        verify(featureFlags, times(0)).plusAssign(setOf(AppIntegrityFeatureFlag.ENABLED))
        verify(featureFlags).minusAssign(setOf(AppIntegrityFeatureFlag.ENABLED))
    }

    @Test
    fun `fromAppInfo() - keyAttestationEnabled true - should add KeyAttestationFeatureFlag`() {
        // Given
        val data = TestUtils.appInfoData.apps.android.copy(
            featureFlags = AppInfoData.FeatureFlags(
                appCheckEnabled = true,
                keyAttestationEnabled = true,
            ),
        )

        // When
        setFeatureFlagsImpl.setFromAppInfo(data)

        // Then
        verify(featureFlags).plusAssign(setOf(KeyAttestationFeatureFlag.ENABLED))
        verify(featureFlags, times(0)).minusAssign(setOf(KeyAttestationFeatureFlag.ENABLED))
    }

    @Test
    fun `fromAppInfo() - keyAttestationEnabled absent - should remove KeyAttestationFeatureFlag`() {
        // Given
        val data = TestUtils.appInfoData.apps.android

        // When
        setFeatureFlagsImpl.setFromAppInfo(data)

        // Then
        verify(featureFlags, times(0)).plusAssign(setOf(KeyAttestationFeatureFlag.ENABLED))
        verify(featureFlags).minusAssign(setOf(KeyAttestationFeatureFlag.ENABLED))
    }
}
