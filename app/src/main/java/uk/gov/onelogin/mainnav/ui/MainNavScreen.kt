package uk.gov.onelogin.mainnav.ui

import android.annotation.SuppressLint
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import uk.gov.android.ui.theme.m3.NavigationElements
import uk.gov.android.ui.theme.m3.toMappedColors
import uk.gov.onelogin.core.navigation.ui.BottomNavViewModel
import uk.gov.onelogin.mainnav.graphs.BottomNavGraph.bottomGraph

@Suppress("LongMethod", "ForbiddenComment")
@Composable
fun MainNavScreen(
    navController: NavHostController = rememberNavController(),
    mainNavScreenViewModel: MainNavViewModel = hiltViewModel(),
    analyticsViewModel: MainNavAnalyticsViewModel = hiltViewModel(),
    bottomNavViewModel: BottomNavViewModel =
        hiltViewModel(LocalActivity.current as ComponentActivity),
) {
    val showBottomNav = bottomNavViewModel.showBottomNav

    navController.addOnDestinationChangedListener { _, _, _ ->
        bottomNavViewModel.setShowBottomNav(true)
    }

    val navItems =
        createBottomNavItems(
            { analyticsViewModel.trackHomeTabButton() },
            { analyticsViewModel.trackWalletTabButton() },
            { analyticsViewModel.trackSettingsTabButton() },
        )
    LifecycleEventEffect(event = Lifecycle.Event.ON_CREATE) {
        mainNavScreenViewModel.checkIsDeeplinkRoute()
    }

    LaunchedEffect(mainNavScreenViewModel.isDeeplinkRoute) {
        // StateFlow seems to be working better with navigation
        mainNavScreenViewModel.isDeeplinkRoute.collect { isDeeplinkRoute ->
            if (isDeeplinkRoute) {
                bottomNav(
                    navController,
                    navItems.first { it.first == BottomNavDestination.Wallet },
                )
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            if (showBottomNav.value) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.onBackground,
                    tonalElevation = NavigationBarDefaults.Elevation,
                    windowInsets = NavigationBarDefaults.windowInsets,
                ) {
                    navItems.map { navDest ->
                        NavBarItem(
                            navigationDestination = navDest,
                            navController = navController,
                            // Required change to allow for the highlight of the Wallet tab now that it has an argument passed in
                            // TODO: Can be changed once the savedState from navigation (see comment below) gets reverted
                            // The fallback to false should never be called as we only have 3 tabs
                            selected =
                                navBackStackEntry?.destination?.route?.contains(
                                    navDest.first.key,
                                ) ?: false,
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        val isDeeplinkRoute =
            mainNavScreenViewModel.isDeeplinkRoute
                .collectAsState()
                .value
        NavHost(
            navController = navController,
            startDestination =
                if (isDeeplinkRoute) {
                    // This state will always be true in this situation
                    // Argument required to force recomposition of the Wallet tab
                    BottomNavDestination.Wallet.key + "/$isDeeplinkRoute"
                } else {
                    BottomNavDestination.Home.key
                },
            modifier = Modifier.padding(paddingValues),
        ) {
            bottomGraph()
        }
    }
}

@SuppressLint("RememberInComposition")
@Suppress("LongMethod")
@Composable
private fun RowScope.NavBarItem(
    navigationDestination: Pair<BottomNavDestination, () -> Unit>,
    selected: Boolean,
    navController: NavHostController,
) {
    var focusStateEnabled by remember { mutableStateOf(false) }
    NavigationBarItem(
        modifier =
            Modifier
                .onFocusChanged { focusStateEnabled = it.isFocused }
                .clickable(
                    interactionSource = MutableInteractionSource(),
                    indication = null,
                    onClick = {
                        bottomNav(
                            navController,
                            navigationDestination,
                        )
                    },
                ).then(
                    if (focusStateEnabled) {
                        val lineColour = MaterialTheme.colorScheme.onBackground
                        Modifier.drawBehind {
                            drawRect(
                                topLeft =
                                    Offset(
                                        x = size.width * FOCUS_BORDER_OFFSET_WIDTH_MULTIPLIER,
                                        y = size.height * FOCUS_BORDER_OFFSET_HEIGHT_MULTIPLIER,
                                    ),
                                color = lineColour,
                                style = Stroke(FOCUS_BORDER_STROKE_WIDTH.dp.toPx()),
                                size =
                                    Size(
                                        width = size.width * FOCUS_BORDER_WIDTH_MULTIPLIER,
                                        height = size.height * FOCUS_BORDER_HEIGHT_MULTIPLIER,
                                    ),
                            )
                        }
                    } else {
                        Modifier
                    },
                ),
        selected = selected,
        onClick = {
            // This should never be true as this is navigation to the wallet via user interaction, not deeplink
            bottomNav(
                navController,
                navigationDestination,
            )
        },
        icon = {
            Icon(
                painter = painterResource(navigationDestination.first.icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onBackground,
            )
        },
        label = {
            Label(text = navigationDestination.first.label)
        },
        alwaysShowLabel = true,
        colors =
            NavigationBarItemDefaults.colors(
                indicatorColor =
                    NavigationElements.navigationBarSelectedState.toMappedColors(),
                selectedTextColor = NavigationElements.navigationBarIconAndLabel.toMappedColors(),
                unselectedTextColor = NavigationElements.navigationBarIconAndLabel.toMappedColors(),
            ),
    )
}

@Composable
private fun Label(text: Int) {
    Text(
        text = stringResource(id = text),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        fontSize =
            MaterialTheme
                .typography.bodyMedium.fontSize.nonScaledSp,
        fontWeight = FontWeight.Bold,
    )
}

/**
 * Based on the WalletFeatureFlag, it returns a [Pair] of [BottomNavDestination] and function to
 * allow for displaying the correct tabs, but also log analytics based on what tab has been clicked.
 *
 * @param walletEnabled - Wallet feature flag value which controls if the Wallet tab is displayed
 * @param trackHome - GA4 `trackEventIcon` for Home tab button
 * @param trackWallet - - GA4 `trackEventIcon` for Wallet tab button
 * @param trackProfile - GA4 `trackEventIcon` for Profile tab button
 */
private fun createBottomNavItems(
    trackHome: () -> Unit,
    trackWallet: () -> Unit,
    trackProfile: () -> Unit,
): List<Pair<BottomNavDestination, () -> Unit>> {
    val home = BottomNavDestination.Home to trackHome
    val wallet = BottomNavDestination.Wallet to trackWallet
    val profile = BottomNavDestination.Settings to trackProfile
    return listOf(home, wallet, profile)
}

@Suppress("ForbiddenComment")
private fun bottomNav(
    navController: NavHostController,
    navDest: Pair<BottomNavDestination, () -> Unit>,
) {
    navDest.second()
    val destination =
        if (navDest.first is BottomNavDestination.Wallet) {
            // This will always be true since it's coming via DeepLink, that would be the only situation where Wallet would be the first item in the list
            "${BottomNavDestination.Wallet}/${true}"
        } else {
            navDest.first.key
        }
    navController.navigate(destination) {
        // Had to remove the savedState to allow for navigation to force a recomposition of the WalletScreen
        // Not removing it won't allow to add a deep-lnk credential (2nd attempt) if the app was still in background and left on either Settings or Home Screen
        // TODO: Can be reverted once Wallet implements a way to force recomposition from their side
        popUpTo(navController.graph.findStartDestination().id)
        launchSingleTop = true
        restoreState = true
    }
}

val TextUnit.nonScaledSp
    @Composable
    get() = (this.value / LocalDensity.current.fontScale).sp

private const val FOCUS_BORDER_OFFSET_WIDTH_MULTIPLIER = 0.05f
private const val FOCUS_BORDER_OFFSET_HEIGHT_MULTIPLIER = 0.025f
private const val FOCUS_BORDER_STROKE_WIDTH = 1

private const val FOCUS_BORDER_WIDTH_MULTIPLIER = 0.9f
private const val FOCUS_BORDER_HEIGHT_MULTIPLIER = 0.95f
