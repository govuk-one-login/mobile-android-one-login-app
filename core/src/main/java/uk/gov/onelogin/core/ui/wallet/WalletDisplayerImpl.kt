package uk.gov.onelogin.core.ui.wallet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import javax.inject.Inject
import uk.gov.android.wallet.sdk.WalletSdk
import uk.gov.onelogin.core.navigation.ui.BottomNavViewModel

class WalletDisplayerImpl @Inject constructor(private val walletSdk: WalletSdk) : WalletDisplayer {

    @Composable
    override fun Wallet(bottomNavViewModel: BottomNavViewModel) {
        val fullScreen by walletSdk
            .displayAsFullScreen
            .collectAsStateWithLifecycle()

        LaunchedEffect(fullScreen) {
            bottomNavViewModel.setShowBottomNav(!fullScreen)
        }

        walletSdk.WalletApp()
    }
}
