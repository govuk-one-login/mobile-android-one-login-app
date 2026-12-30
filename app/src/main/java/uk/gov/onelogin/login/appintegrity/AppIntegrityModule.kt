package uk.gov.onelogin.login.appintegrity

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import uk.gov.android.authentication.integrity.FirebaseAppIntegrityManager
import uk.gov.android.authentication.integrity.appcheck.usecase.AppChecker
import uk.gov.android.authentication.integrity.appcheck.usecase.AttestationCaller
import uk.gov.android.authentication.integrity.keymanager.KeyStoreManager
import uk.gov.android.authentication.integrity.model.AppIntegrityConfiguration
import uk.gov.android.featureflags.FeatureFlags
import uk.gov.logging.api.v3.Logger
import uk.gov.onelogin.features.developer.ui.appintegrity.AppIntegrityDevOptionsRepository
import uk.gov.onelogin.features.developer.ui.appintegrity.AppIntegrityDevOptionsRepositoryImpl
import uk.gov.onelogin.features.login.domain.appintegrity.AppIntegrity
import uk.gov.onelogin.features.login.domain.appintegrity.AppIntegrityImpl
import uk.gov.onelogin.features.login.domain.appintegrity.AttestationApiCall
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.AndroidKeyAttestationProvider
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.KeyAttestationFallbackAppChecker
import uk.gov.onelogin.features.login.domain.appintegrity.keyattestation.KeyAttestationProvider

@SuppressWarnings("kotlin:S6517")
@Module
@InstallIn(ViewModelComponent::class)
interface AppIntegrityModule {
    @Binds
    fun attestationCaller(attestationApiCall: AttestationApiCall): AttestationCaller

    @Binds
    fun provideAppIntegrityCheck(appIntegrityImpl: AppIntegrityImpl): AppIntegrity

    @Binds
    fun keyAttestationProvider(provider: AndroidKeyAttestationProvider): KeyAttestationProvider

    companion object {
        @Provides
        fun provideAppIntegrityConfig(
            attestationCaller: AttestationCaller,
            appChecker: AppChecker,
            keyStoreManager: KeyStoreManager,
            featureFlags: FeatureFlags,
            logger: Logger,
        ): AppIntegrityConfiguration = AppIntegrityConfiguration(
            attestationCaller = attestationCaller,
            appChecker = KeyAttestationFallbackAppChecker(appChecker, featureFlags, logger),
            keyStoreManager = keyStoreManager,
        )

        @Provides
        fun provideFirebaseAppIntegrityManager(
            logger: Logger,
            config: AppIntegrityConfiguration,
        ): FirebaseAppIntegrityManager = FirebaseAppIntegrityManager(logger, config)
    }
}

@Module
@InstallIn(SingletonComponent::class)
object AppIntegrityDevModeModule {
    @Provides
    @Singleton
    fun providesAppIntegrityDevOptionsRepository(): AppIntegrityDevOptionsRepository =
        AppIntegrityDevOptionsRepositoryImpl()
}
