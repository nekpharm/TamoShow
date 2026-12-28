package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsScore
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SportsScore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.AudioTrack
import com.example.model.VideoQuality
import com.example.ui.SportsViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveTvScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.ScheduleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WatchScreen
import com.example.ui.theme.CleanSportTheme

object AppRoutes {
    const val ROUTE_LIVE_TV = "live_tv"
    const val ROUTE_HOME = "home"
    const val ROUTE_SCHEDULE = "schedule"
    const val ROUTE_SAVED = "saved"
    const val ROUTE_SETTINGS = "settings"
    const val ROUTE_WATCH = "watch"
}

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainTabs = listOf(
    NavTab(
        route = AppRoutes.ROUTE_LIVE_TV,
        label = "ТВ-эфир",
        selectedIcon = Icons.Filled.LiveTv,
        unselectedIcon = Icons.Outlined.LiveTv
    ),
    NavTab(
        route = AppRoutes.ROUTE_HOME,
        label = "Матчи",
        selectedIcon = Icons.Filled.SportsScore,
        unselectedIcon = Icons.Outlined.SportsScore
    ),
    NavTab(
        route = AppRoutes.ROUTE_SAVED,
        label = "Избранное",
        selectedIcon = Icons.Filled.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder
    ),
    NavTab(
        route = AppRoutes.ROUTE_SETTINGS,
        label = "Настройки",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CleanSportApp()
        }
    }
}

@Composable
fun CleanSportApp(viewModel: SportsViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.ROUTE_LIVE_TV
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val showChrome = currentRoute != AppRoutes.ROUTE_WATCH

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CleanSportTheme(darkTheme = uiState.preferences.darkTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route ||
                                    (tab.route == AppRoutes.ROUTE_HOME && currentRoute == AppRoutes.ROUTE_SCHEDULE)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_tab_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showChrome && useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            mainTabs.forEach { tab ->
                                val selected = currentRoute == tab.route ||
                                    (tab.route == AppRoutes.ROUTE_HOME && currentRoute == AppRoutes.ROUTE_SCHEDULE)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${tab.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = AppRoutes.ROUTE_LIVE_TV,
                        modifier = Modifier.weight(1f)
                    ) {
                        composable(AppRoutes.ROUTE_LIVE_TV) {
                            LiveTvScreen(
                                uiState = uiState,
                                onChannelClick = { channel ->
                                    viewModel.openLiveChannel(channel)
                                    navController.navigate(AppRoutes.ROUTE_WATCH)
                                },
                                onToggleFavoriteChannel = viewModel::toggleFavoriteChannel,
                                onSelectChannelCategory = viewModel::selectChannelCategory,
                                onSearchChange = viewModel::updateChannelSearch,
                                onRefresh = { viewModel.loadLiveChannels(showToast = true) },
                                onUpdatePlaylistUrl = viewModel::updatePlaylistUrl,
                                onResetPlaylist = viewModel::resetDefaultPlaylist
                            )
                        }

                        composable(AppRoutes.ROUTE_HOME) {
                            HomeScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectCategory,
                                onSearchToggle = viewModel::setSearchActive,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onToggleSpoilerFree = viewModel::toggleSpoilerFree,
                                onEventClick = { event ->
                                    viewModel.openEvent(event)
                                    navController.navigate(AppRoutes.ROUTE_WATCH)
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleReminder = viewModel::toggleReminder,
                                onRevealSpoiler = viewModel::revealSpoiler,
                                onOpenSchedule = { navController.navigate(AppRoutes.ROUTE_SCHEDULE) }
                            )
                        }

                        composable(AppRoutes.ROUTE_SCHEDULE) {
                            ScheduleScreen(
                                uiState = uiState,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectDateGroup = viewModel::selectDateGroup,
                                onEventClick = { event ->
                                    viewModel.openEvent(event)
                                    navController.navigate(AppRoutes.ROUTE_WATCH)
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleReminder = viewModel::toggleReminder,
                                onRevealSpoiler = viewModel::revealSpoiler
                            )
                        }

                        composable(AppRoutes.ROUTE_SAVED) {
                            SavedScreen(
                                uiState = uiState,
                                onEventClick = { event ->
                                    viewModel.openEvent(event)
                                    navController.navigate(AppRoutes.ROUTE_WATCH)
                                },
                                onChannelClick = { channel ->
                                    viewModel.openLiveChannel(channel)
                                    navController.navigate(AppRoutes.ROUTE_WATCH)
                                },
                                onToggleFavoriteChannel = viewModel::toggleFavoriteChannel,
                                onCustomStreamClick = { stream ->
                                    viewModel.openCustomStream(stream)
                                    navController.navigate(AppRoutes.ROUTE_WATCH)
                                },
                                onAddCustomStream = viewModel::addCustomStream,
                                onRemoveCustomStream = viewModel::removeCustomStream,
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleReminder = viewModel::toggleReminder,
                                onRevealSpoiler = viewModel::revealSpoiler
                            )
                        }

                        composable(AppRoutes.ROUTE_SETTINGS) {
                            SettingsScreen(
                                uiState = uiState,
                                onToggleSpoilerFree = viewModel::toggleSpoilerFree,
                                onToggleDarkTheme = viewModel::setDarkTheme,
                                onSelectQuality = viewModel::setVideoQuality,
                                onSelectAudio = viewModel::setAudioTrack
                            )
                        }

                        composable(AppRoutes.ROUTE_WATCH) {
                            WatchScreen(
                                uiState = uiState,
                                onBack = {
                                    viewModel.closePlayer()
                                    navController.popBackStack()
                                },
                                onTogglePlayPause = viewModel::togglePlayPause,
                                onSeek = viewModel::seekTo,
                                onSkipDelta = viewModel::skipDelta,
                                onSelectAngle = viewModel::setCameraAngle,
                                onCycleAudio = {
                                    val entries = AudioTrack.entries
                                    val next = entries[(entries.indexOf(uiState.preferences.audioTrack) + 1) % entries.size]
                                    viewModel.setAudioTrack(next)
                                },
                                onCycleQuality = {
                                    val entries = VideoQuality.entries
                                    val next = entries[(entries.indexOf(uiState.preferences.quality) + 1) % entries.size]
                                    viewModel.setVideoQuality(next)
                                },
                                onToggleFullscreen = {
                                    viewModel.setFullscreen(!uiState.player.isFullscreen)
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleReminder = viewModel::toggleReminder,
                                onToggleSpoilerFree = viewModel::toggleSpoilerFree,
                                onRevealSpoiler = viewModel::revealSpoiler,
                                onOpenLiveChannel = viewModel::openLiveChannel,
                                onToggleFavoriteChannel = viewModel::toggleFavoriteChannel,
                                onZapChannel = viewModel::playAdjacentChannel
                            )
                        }
                    }
                }
            }
        }
    }
}
