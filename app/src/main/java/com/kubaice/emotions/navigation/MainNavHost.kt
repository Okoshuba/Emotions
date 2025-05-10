package com.kubaice.emotions.navigation

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.kubaice.emotions.R
import com.kubaice.emotions.navigation.NavigationDestinations.CALENDAR_SCREEN
import com.kubaice.emotions.navigation.NavigationDestinations.HOME_SCREEN
import com.kubaice.emotions.navigation.NavigationDestinations.ONBOARDING_SCREEN
import com.kubaice.emotions.navigation.NavigationDestinations.STATS_SCREEN
import com.kubaice.emotions.navigation.NavigationDestinations.TIPS_SCREEN
import com.kubaice.emotions.navigation.NavigationDestinations.WELCOME_SCREEN
import com.kubaice.emotions.ui.screens.calendar.CalendarScreen
import com.kubaice.emotions.ui.screens.home.HomeScreen
import com.kubaice.emotions.ui.screens.onboarding.OnboardingScreen
import com.kubaice.emotions.ui.screens.stats.StatsScreen
import com.kubaice.emotions.ui.screens.tips.TipsScreen
import com.kubaice.emotions.ui.screens.welcome.WelcomeScreen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@Composable
fun MainNavHost(
    navController: NavHostController = rememberNavController(),
    startDestination: String = WELCOME_SCREEN,
    navigator: Navigator = hiltViewModel<NavViewModel>().navigator
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    LaunchedEffect(Unit) {
        navigator.navigationActions.collect { action ->
            when (action) {
                is NavigationAction.Navigate -> {
                    navController.navigate(action.route) {
                        action.popUpTo?.let {
                            popUpTo(it) { inclusive = action.inclusive }
                        }
                    }
                }
                is NavigationAction.PopBackStack -> {
                    navController.popBackStack()
                }
            }
        }
    }

    val navItems = listOf(
        NavigationItem(R.string.menu_home, HOME_SCREEN, Icons.Default.Home),
        NavigationItem(R.string.menu_calendar, CALENDAR_SCREEN, Icons.Default.DateRange),
        NavigationItem(R.string.menu_stats, STATS_SCREEN, Icons.Default.Info),
        NavigationItem(R.string.menu_tips, TIPS_SCREEN, Icons.Default.Info)
    )

    val currentRoute = currentDestination?.route
    val isOnboardingOrWelcome = currentRoute == WELCOME_SCREEN || currentRoute == ONBOARDING_SCREEN

    Scaffold(
        bottomBar = {
            if (!isOnboardingOrWelcome) {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = null) },
                            label = { Text(stringResource(item.titleRes)) },
                            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(WELCOME_SCREEN) {
                WelcomeScreen()
            }
            composable(ONBOARDING_SCREEN) {
                OnboardingScreen()
            }
            composable(HOME_SCREEN) {
                HomeScreen()
            }
            composable(CALENDAR_SCREEN) {
                CalendarScreen()
            }
            composable(STATS_SCREEN) {
                StatsScreen()
            }
            composable(TIPS_SCREEN) {
                TipsScreen()
            }
        }
    }
}

data class NavigationItem(@StringRes val titleRes: Int, val route: String, val icon: ImageVector)

@HiltViewModel
class NavViewModel @Inject constructor(
    val navigator: Navigator
) : ViewModel()
