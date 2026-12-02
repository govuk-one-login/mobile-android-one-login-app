package uk.gov.onelogin.mainnav

import junit.framework.TestCase.assertEquals
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever
import uk.gov.onelogin.features.wallet.data.WalletRepository
import uk.gov.onelogin.mainnav.ui.MainNavViewModel

class MainNavViewModelTest {
    private val mockWalletRepository: WalletRepository = mock()
    private val sut = MainNavViewModel(mockWalletRepository)

    @Test
    fun verifyCheckIsDeeplinkRoute() {
        whenever(mockWalletRepository.isWalletDeepLinkPath()).thenReturn(true)
        sut.checkIsDeeplinkRoute()
        assertEquals(true, sut.isDeeplinkRoute.value)
    }
}
