package uk.gov.onelogin.core.ui.wallet

import androidx.compose.runtime.Composable
import uk.gov.onelogin.core.navigation.ui.BottomNavViewModel

/**
 * An interface for initialising the wallet sdk
 */
fun interface WalletDisplayer {

    @Composable
    fun Wallet(bottomNavViewModel: BottomNavViewModel)
}
