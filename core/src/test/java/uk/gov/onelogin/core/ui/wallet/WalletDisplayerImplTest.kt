package uk.gov.onelogin.core.ui.wallet

import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import uk.gov.android.wallet.sdk.WalletSdk
import uk.gov.onelogin.core.FragmentActivityTestCase
import uk.gov.onelogin.core.navigation.ui.BottomNavViewModel

@RunWith(AndroidJUnit4::class)
class WalletDisplayerImplTest : FragmentActivityTestCase() {
    private val walletSdk: WalletSdk = mock()
    private val displayAsFullScreen = MutableStateFlow(false)
    private val displayer = WalletDisplayerImpl(walletSdk)

    @Before
    fun setUp() {
        whenever(walletSdk.displayAsFullScreen).thenReturn(displayAsFullScreen)
    }

    @Test
    fun `Wallet delegates to walletSdk WalletApp`() {
        val bottomNavViewModel: BottomNavViewModel = mock()
        composeTestRule.setContent {
            displayer.Wallet(bottomNavViewModel)
            verify(walletSdk).WalletApp()
        }
    }
}
