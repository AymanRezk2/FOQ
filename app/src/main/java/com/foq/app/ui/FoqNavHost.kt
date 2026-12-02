package com.foq.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.foq.app.MainViewModel
import com.foq.app.data.FoqStore
import com.foq.app.ui.components.FoqBottomBar
import com.foq.app.ui.components.FoqTabs
import com.foq.app.ui.screens.*
import com.foq.app.ui.theme.FoqColors

@Composable
fun FoqNavHost(vm: MainViewModel) {
    val nav = rememberNavController()
    val stats by vm.stats.collectAsState()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = FoqTabs.any { it.route == route }
    val start = androidx.compose.runtime.remember { if (FoqStore.current.onboardingDone) "home" else "onboarding" }

    fun go(r: String) = nav.navigate(r) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    androidx.compose.foundation.layout.Column(Modifier.fillMaxSize().background(FoqColors.Cream).systemBarsPadding()) {
        Box(Modifier.weight(1f)) {
            NavHost(nav, startDestination = start) {
                composable("onboarding") {
                    OnboardingScreen(onDone = { nav.navigate("apps") })
                }
                composable("apps") {
                    AppSelectionScreen(onFinished = { first ->
                        if (first) nav.navigate("home") { popUpTo("onboarding") { inclusive = true } }
                        else nav.popBackStack()
                    }, onBack = { nav.popBackStack() })
                }
                composable("home") { HomeScreen(stats, onEditApps = { nav.navigate("apps") }, onOpenStats = { go("stats") }) }
                composable("stats") { StatsScreen(stats) }
                composable("messages") { MessagesScreen() }
                composable("settings") { SettingsScreen(onEditApps = { nav.navigate("apps") }, onMessages = { go("messages") }) }
            }
        }
        if (showBar) FoqBottomBar(route) { go(it) }
    }
}
