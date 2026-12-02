package uk.gov.onelogin.core.navigation.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class BottomNavViewModel @Inject constructor() : ViewModel() {
    private val _showBottomNav = mutableStateOf(true)
    val showBottomNav: State<Boolean> = _showBottomNav

    fun setShowBottomNav(show: Boolean) {
        _showBottomNav.value = show
    }
}
