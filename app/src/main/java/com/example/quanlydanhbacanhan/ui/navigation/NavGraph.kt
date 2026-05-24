package com.example.quanlydanhbacanhan.ui.navigation

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.Crossfade
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PeopleAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.ui.screens.add_edit_contact.AddEditContactScreen
import com.example.quanlydanhbacanhan.ui.screens.contact_detail.ContactDetailScreen
import com.example.quanlydanhbacanhan.ui.screens.contact_list.ContactListScreen
import com.example.quanlydanhbacanhan.ui.screens.dialer.DialerScreen
import com.example.quanlydanhbacanhan.ui.screens.recents.RecentsScreen
import com.example.quanlydanhbacanhan.ui.screens.settings.AppLanguage
import com.example.quanlydanhbacanhan.ui.screens.settings.SettingsScreen

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppNavGraph(
        darkModeEnabled: Boolean,
        selectedLanguage: AppLanguage,
        versionName: String,
        onDarkModeChange: (Boolean) -> Unit,
        onLanguageChange: (AppLanguage) -> Unit
) {
    val rootNavController = rememberNavController()

    SharedTransitionLayout {
        NavHost(navController = rootNavController, startDestination = Screen.Home.route) {
            composable(Screen.Home.route) {
                HomeContainer(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                        rootNavController = rootNavController,
                        darkModeEnabled = darkModeEnabled,
                        selectedLanguage = selectedLanguage,
                        versionName = versionName,
                        onDarkModeChange = onDarkModeChange,
                        onLanguageChange = onLanguageChange
                )
            }

            composable(
                    route = Screen.ContactDetail.route,
                    arguments = listOf(navArgument("contactId") { type = NavType.IntType })
            ) {
                ContactDetailScreen(
                        sharedTransitionScope = this@SharedTransitionLayout,
                        animatedVisibilityScope = this@composable,
                        onBack = { rootNavController.popBackStack() },
                        onEdit = { contactId ->
                            rootNavController.navigate(Screen.AddEditContact.createRoute(contactId))
                        }
                )
            }

            composable(
                    route = Screen.AddEditContact.route,
                    arguments =
                            listOf(
                                    navArgument("contactId") {
                                        type = NavType.IntType
                                        defaultValue = -1
                                    },
                                    navArgument("phoneNumber") {
                                        type = NavType.StringType
                                        defaultValue = ""
                                    }
                            )
            ) { AddEditContactScreen(onSaveComplete = { rootNavController.popBackStack() }) }
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HomeContainer(
        sharedTransitionScope: SharedTransitionScope,
        animatedVisibilityScope: AnimatedVisibilityScope,
        rootNavController: NavHostController,
        darkModeEnabled: Boolean,
        selectedLanguage: AppLanguage,
        versionName: String,
        onDarkModeChange: (Boolean) -> Unit,
        onLanguageChange: (AppLanguage) -> Unit
) {
    val homeNavController = rememberNavController()
    val currentBackStackEntry by homeNavController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination

    val items =
            listOf(
                    BottomNavItem(
                            stringResource(R.string.nav_dialer),
                            Icons.Rounded.Dialpad,
                            Screen.Dialer.route
                    ),
                    BottomNavItem(
                            stringResource(R.string.nav_recents),
                            Icons.Rounded.History,
                            Screen.Recents.route
                    ),
                    BottomNavItem(
                            stringResource(R.string.nav_contacts),
                            Icons.Rounded.PeopleAlt,
                            Screen.Contacts.route
                    ),
                    BottomNavItem(
                            stringResource(R.string.nav_settings),
                            Icons.Rounded.Settings,
                            Screen.Settings.route
                    )
            )

    val currentRoute = currentDestination?.route ?: Screen.Contacts.route

    Scaffold(
            bottomBar = {
                NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        modifier = Modifier
                ) {
                    items.forEach { item ->
                        val selected =
                                currentDestination?.hierarchy?.any { it.route == item.route } ==
                                        true
                        NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    homeNavController.navigate(item.route) {
                                        popUpTo(homeNavController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(imageVector = item.icon, contentDescription = item.label)
                                },
                                label = { Text(item.label) },
                                colors =
                                        NavigationBarItemDefaults.colors(
                                                indicatorColor =
                                                        MaterialTheme.colorScheme.primaryContainer
                                        )
                        )
                    }
                }
            },
            floatingActionButton = {
                Crossfade(targetState = currentRoute, label = "homeFab") { route ->
                    if (route == Screen.Contacts.route) {
                        FloatingActionButton(
                                onClick = {
                                    rootNavController.navigate(Screen.AddEditContact.createRoute())
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                        ) {
                            Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = stringResource(R.string.cd_add_contact)
                            )
                        }
                    }
                }
            }
    ) { innerPadding ->
        HomeNavHost(
                sharedTransitionScope = sharedTransitionScope,
                animatedVisibilityScope = animatedVisibilityScope,
                homeNavController = homeNavController,
                rootNavController = rootNavController,
                contentPadding = innerPadding,
                darkModeEnabled = darkModeEnabled,
                selectedLanguage = selectedLanguage,
                versionName = versionName,
                onDarkModeChange = onDarkModeChange,
                onLanguageChange = onLanguageChange
        )
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun HomeNavHost(
        sharedTransitionScope: SharedTransitionScope,
        animatedVisibilityScope: AnimatedVisibilityScope,
        homeNavController: NavHostController,
        rootNavController: NavHostController,
        contentPadding: PaddingValues,
        darkModeEnabled: Boolean,
        selectedLanguage: AppLanguage,
        versionName: String,
        onDarkModeChange: (Boolean) -> Unit,
        onLanguageChange: (AppLanguage) -> Unit
) {
    NavHost(
            navController = homeNavController,
            startDestination = Screen.Contacts.route,
            modifier = Modifier.padding(
                    top = contentPadding.calculateTopPadding()
            )
    ) {
        composable(Screen.Dialer.route) {
            DialerScreen(
                    bottomPadding = contentPadding.calculateBottomPadding(),
                    onAddContact = { phoneNumber ->
                        rootNavController.navigate(
                                Screen.AddEditContact.createRoute(phoneNumber = phoneNumber)
                        )
                    }
            )
        }
        composable(Screen.Recents.route) {
            RecentsScreen(
                    onNavigateToAddContact = { phoneNumber ->
                        rootNavController.navigate(
                                Screen.AddEditContact.createRoute(phoneNumber = phoneNumber)
                        )
                    },
                    onNavigateToContactDetail = {
                        rootNavController.navigate(Screen.ContactDetail.createRoute(it))
                    }
            )
        }
        composable(Screen.Contacts.route) {
            ContactListScreen(
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    onNavigateToAddContact = {
                        rootNavController.navigate(Screen.AddEditContact.createRoute())
                    },
                    onNavigateToContactDetail = {
                        rootNavController.navigate(Screen.ContactDetail.createRoute(it))
                    }
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                    darkModeEnabled = darkModeEnabled,
                    selectedLanguage = selectedLanguage,
                    versionName = versionName,
                    onDarkModeChange = onDarkModeChange,
                    onLanguageChange = onLanguageChange
            )
        }
    }
}

private data class BottomNavItem(val label: String, val icon: ImageVector, val route: String)
