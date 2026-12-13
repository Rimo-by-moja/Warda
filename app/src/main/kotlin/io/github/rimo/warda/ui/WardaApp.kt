package io.github.rimo.warda.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.rimo.warda.R
import io.github.rimo.warda.player.PlayerScreen

private const val HOME = "home"
private const val DATA = "data"
const val VIDEO_ID_ARGUMENT = "videoId"
private const val PLAYER = "player/{$VIDEO_ID_ARGUMENT}"

private data class Tab(val route: String, val label: Int, val icon: Int)

private val tabs = listOf(
    Tab(HOME, R.string.nav_home, R.drawable.ic_watch),
    Tab(DATA, R.string.nav_data, R.drawable.ic_data),
)

@Composable
fun WardaApp(openLinkViewModel: OpenLinkViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val openState by openLinkViewModel.state.collectAsStateWithLifecycle()

    fun show(videoId: String) {
        navController.navigate("player/$videoId") { popUpTo(HOME) }
    }

    // Progress and errors are shown on Home, so a link shared from outside must bring it forward.
    LaunchedEffect(openState.loading, openState.error) {
        if (openState.loading || openState.error != null) {
            navController.popBackStack(HOME, inclusive = false)
        }
    }

    LaunchedEffect(openState.videoToShow) {
        openState.videoToShow?.let {
            show(it)
            openLinkViewModel.onVideoShown()
        }
    }

    Scaffold(
        bottomBar = {
            if (tabs.any { it.route == route }) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = tab.route == route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(HOME)
                                    launchSingleTop = true
                                }
                            },
                            icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                            label = { Text(stringResource(tab.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = HOME,
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
        ) {
            composable(HOME) {
                HomeScreen(openState, onOpenLink = openLinkViewModel::open, onSelect = ::show)
            }
            composable(DATA) { DataScreen() }
            composable(PLAYER) { PlayerScreen(onBack = { navController.popBackStack() }) }
        }
    }
}
