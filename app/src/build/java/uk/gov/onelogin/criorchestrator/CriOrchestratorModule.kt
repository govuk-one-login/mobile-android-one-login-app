package uk.gov.onelogin.criorchestrator

import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.collections.immutable.persistentListOf
import uk.gov.android.network.service.v2.NetworkService
import uk.gov.logging.api.analytics.logging.v3.AnalyticsLogger
import uk.gov.logging.api.v3.Logger
import uk.gov.onelogin.criorchestrator.features.config.publicapi.Config
import uk.gov.onelogin.criorchestrator.features.config.publicapi.SdkConfigKey
import uk.gov.onelogin.criorchestrator.sdk.publicapi.CriOrchestratorSdkExt.create
import uk.gov.onelogin.criorchestrator.sdk.sharedapi.CriOrchestratorSdk
import uk.gov.onelogin.features.criorchestrator.CheckIdCheckSessionState
import uk.gov.onelogin.features.criorchestrator.CheckIdCheckSessionStateImpl

@Module
@InstallIn(SingletonComponent::class)
object CriOrchestratorModule {
    @Provides
    @Singleton
    fun provideSdkConfig(@ApplicationContext context: Context) = Config(
        entries =
            persistentListOf(
                Config.Entry(
                    key = SdkConfigKey.IdCheckAsyncBackendBaseUrl,
                    Config.Value.StringValue(
                        value =
                            context.getString(
                                uk.gov.android.onelogin.core.R.string.backendAsyncUrl,
                            ),
                    ),
                ),
                Config.Entry(
                    key = SdkConfigKey.BypassIdCheckAsyncBackend,
                    Config.Value.BooleanValue(
                        value = true,
                    ),
                ),
            ),
    )

    @Provides
    @Singleton
    fun provideCriOrchestratorSdk(
        @ApplicationContext context: Context,
        networkService: NetworkService,
        analyticsLogger: AnalyticsLogger,
        sdkConfig: Config,
        logger: Logger,
    ): CriOrchestratorSdk = CriOrchestratorSdk.create(
        networkService,
        analyticsLogger,
        sdkConfig,
        logger,
        context,
    )

    @Provides
    @Singleton
    fun provideCheckIdCheckIsActive(
        criOrchestratorSdk: CriOrchestratorSdk,
    ): CheckIdCheckSessionState = CheckIdCheckSessionStateImpl(criOrchestratorSdk)
}
