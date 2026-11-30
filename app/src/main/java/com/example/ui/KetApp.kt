package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.SongEntity
import com.example.data.model.ThemeMode
import com.example.data.storage.AppShareHelper
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.ShareAppDialog
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.PlaylistsScreen
import com.example.ui.screens.SongReaderScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudioAdminScreen
import com.example.ui.theme.GoldBright
import com.example.ui.theme.KetKuDietJotTheme
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.RoyalBlueDark
import kotlinx.serialization.Serializable

@Serializable
object HomeRoute

@Serializable
object LibraryRoute

@Serializable
object PlaylistsRoute

@Serializable
object StudioRoute

private data class TopLevelNavItem(
    val label: String,
    val icon: ImageVector,
    val route: Any,
    val testTag: String
)

private val TOP_NAV_ITEMS = listOf(
    TopLevelNavItem("Home", Icons.Rounded.Home, HomeRoute, "nav_home"),
    TopLevelNavItem("Library", Icons.Rounded.LibraryMusic, LibraryRoute, "nav_library"),
    TopLevelNavItem("Playlists", Icons.AutoMirrored.Rounded.QueueMusic, PlaylistsRoute, "nav_playlists"),
    TopLevelNavItem("Studio", Icons.Rounded.AdminPanelSettings, StudioRoute, "nav_studio")
)

@Composable
fun KetApp(
    viewModel: MainViewModel = viewModel()
) {
    val userPrefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val darkTheme = when (userPrefs.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    KetKuDietJotTheme(darkTheme = darkTheme) {
        val isInitialized by viewModel.isInitialized.collectAsStateWithLifecycle()
        val publishedSongs by viewModel.publishedSongs.collectAsStateWithLifecycle()
        val allSongsAdmin by viewModel.allSongsAdmin.collectAsStateWithLifecycle()
        val featuredSongs by viewModel.featuredSongs.collectAsStateWithLifecycle()
        val recentlyAddedSongs by viewModel.recentlyAddedSongs.collectAsStateWithLifecycle()
        val popularSongs by viewModel.popularSongs.collectAsStateWithLifecycle()
        val favoriteSongs by viewModel.favoriteSongs.collectAsStateWithLifecycle()
        val recentlyPlayedSongs by viewModel.recentlyPlayedSongs.collectAsStateWithLifecycle()
        val playlists by viewModel.playlists.collectAsStateWithLifecycle()
        val filteredSongs by viewModel.filteredSongs.collectAsStateWithLifecycle()
        val filterState by viewModel.filterState.collectAsStateWithLifecycle()
        val choirProfiles by viewModel.choirProfiles.collectAsStateWithLifecycle()
        val adminState by viewModel.adminState.collectAsStateWithLifecycle()
        val readerState by viewModel.readerState.collectAsStateWithLifecycle()
        val playerState by viewModel.playerState.collectAsStateWithLifecycle()

        var showSplash by remember { mutableStateOf(true) }
        var showRadioOverlay by remember { mutableStateOf(false) }
        var showShareAppDialog by remember { mutableStateOf(false) }
        var playlistTargetSong by remember { mutableStateOf<SongEntity?>(null) }
        var requestedNotifPerm by remember { mutableStateOf(false) }

        val context = LocalContext.current
        val triggerOfflineApkShare: () -> Unit = {
            viewModel.shareInstalledApk(
                onReady = { uri -> AppShareHelper.shareApkUri(context, uri) },
                onError = {}
            )
        }
        val notifPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { _ -> }

        val playWithNotifCheck: (SongEntity, List<SongEntity>) -> Unit = { song, queue ->
            if (!requestedNotifPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                requestedNotifPerm = true
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) {
                    notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            viewModel.playSong(song, queue)
        }

        if (showSplash) {
            SplashScreen(
                isLibraryReady = isInitialized,
                onContinue = { showSplash = false }
            )
            return@KetKuDietJotTheme
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination

        val navigateTopLevel: (Any) -> Unit = { target ->
            navController.navigate(target) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Image(
                painter = painterResource(id = R.drawable.bg_ket_ku_diet_jot),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                NavyDeep.copy(alpha = 0.56f),
                                RoyalBlueDark.copy(alpha = 0.62f),
                                NavyDeep.copy(alpha = 0.80f)
                            )
                        )
                    )
            )

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        Column {
                            val activeAudioSong = playerState.currentSong?.takeIf { it.hasAudio }
                            if (activeAudioSong != null || playerState.isOnlineRadioActive) {
                                MiniPlayerBar(
                                    song = activeAudioSong,
                                    radioTitle = playerState.radioStationTitle,
                                    isOnlineRadio = playerState.isOnlineRadioActive,
                                    isPlaying = playerState.isPlaying,
                                    positionMs = playerState.positionMs,
                                    durationMs = playerState.durationMs,
                                    onPlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    onOpenNowPlaying = {
                                        if (activeAudioSong != null) {
                                            viewModel.openSongReader(activeAudioSong, playerState.queue)
                                        } else {
                                            showRadioOverlay = true
                                        }
                                    }
                                )
                            }
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                            ) {
                                TOP_NAV_ITEMS.forEach { item ->
                                    val selected = currentDestination?.hasRoute(item.route::class) == true
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(item.route) },
                                        icon = { Icon(item.icon, contentDescription = item.label) },
                                        label = { Text(item.label) },
                                        modifier = Modifier.testTag(item.testTag),
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = NavyDeep,
                                            selectedTextColor = RoyalBlue,
                                            indicatorColor = GoldBright
                                        )
                                    )
                                }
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
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                        ) {
                            TOP_NAV_ITEMS.forEach { item ->
                                val selected = currentDestination?.hasRoute(item.route::class) == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label) },
                                    modifier = Modifier.testTag(item.testTag),
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = NavyDeep,
                                        selectedTextColor = RoyalBlue,
                                        indicatorColor = GoldBright
                                    )
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f)) {
                            NavHost(
                                navController = navController,
                                startDestination = HomeRoute,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                composable<HomeRoute> {
                                    HomeScreen(
                                        allSongs = publishedSongs,
                                        featuredSongs = featuredSongs,
                                        recentlyAddedSongs = recentlyAddedSongs,
                                        popularSongs = popularSongs,
                                        favoriteSongs = favoriteSongs,
                                        recentlyPlayedSongs = recentlyPlayedSongs,
                                        currentPlayingSongId = readerState.currentSong?.id,
                                        onPlaySong = viewModel::openSongReader,
                                        onShuffleAll = { viewModel.openRandomSongInReader(publishedSongs) },
                                        onOpenSearch = {
                                            viewModel.clearAllFilters()
                                            navigateTopLevel(LibraryRoute)
                                        },
                                        onSelectCategory = { cat ->
                                            viewModel.selectCategory(cat)
                                            navigateTopLevel(LibraryRoute)
                                        },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onAddToPlaylist = { playlistTargetSong = it },
                                        onOpenLibrary = {
                                            viewModel.clearAllFilters()
                                            navigateTopLevel(LibraryRoute)
                                        },
                                        onShareApp = { showShareAppDialog = true }
                                    )
                                }

                                composable<LibraryRoute> {
                                    val availableCategories = remember(publishedSongs) {
                                        publishedSongs.map { it.category }.distinct()
                                    }
                                    LibraryScreen(
                                        songs = filteredSongs,
                                        availableCategories = availableCategories,
                                        filterState = filterState,
                                        currentPlayingSongId = readerState.currentSong?.id,
                                        onQueryChange = viewModel::updateSearchQuery,
                                        onSelectCategory = viewModel::selectCategory,
                                        onSelectSort = viewModel::selectSortOption,
                                        onToggleOfflineOnly = viewModel::toggleOfflineOnlyFilter,
                                        onSelectLetter = viewModel::selectAlphabetLetter,
                                        onClearFilters = viewModel::clearAllFilters,
                                        onPlaySong = viewModel::openSongReader,
                                        onShuffleFiltered = { viewModel.openRandomSongInReader(filteredSongs) },
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onAddToPlaylist = { playlistTargetSong = it },
                                        onDownloadOffline = viewModel::downloadSongForOffline
                                    )
                                }

                                composable<PlaylistsRoute> {
                                    PlaylistsScreen(
                                        playlists = playlists,
                                        favoriteSongs = favoriteSongs,
                                        recentlyPlayedSongs = recentlyPlayedSongs,
                                        currentPlayingSongId = readerState.currentSong?.id,
                                        observePlaylistSongs = viewModel::observePlaylistSongs,
                                        onCreatePlaylist = viewModel::createPlaylist,
                                        onRenamePlaylist = viewModel::renamePlaylist,
                                        onDeletePlaylist = viewModel::deletePlaylist,
                                        onRemoveSongFromPlaylist = viewModel::removeSongFromPlaylist,
                                        onClearRecentHistory = viewModel::clearRecentHistory,
                                        onPlaySong = viewModel::openSongReader,
                                        onToggleFavorite = viewModel::toggleFavorite,
                                        onAddToPlaylist = { playlistTargetSong = it }
                                    )
                                }

                                composable<StudioRoute> {
                                    StudioAdminScreen(
                                        allSongsAdmin = allSongsAdmin,
                                        choirProfiles = choirProfiles,
                                        adminState = adminState,
                                        currentThemeMode = userPrefs.themeMode,
                                        selectedLanguage = filterState.selectedLanguage,
                                        radioStreamUrl = userPrefs.radioStreamUrl,
                                        savedDownloadLink = userPrefs.appDownloadLink,
                                        onSetThemeMode = viewModel::setThemeMode,
                                        onSelectLanguage = { lang ->
                                            viewModel.selectLanguageFilter(lang)
                                        },
                                        onSaveDownloadLink = viewModel::saveAppDownloadLink,
                                        onShareDownloadLink = { link ->
                                            AppShareHelper.shareDownloadLink(
                                                context,
                                                AppShareHelper.normalizeDownloadLink(link)
                                            )
                                        },
                                        onCopyDownloadLink = { link ->
                                            AppShareHelper.copyDownloadLink(
                                                context,
                                                AppShareHelper.normalizeDownloadLink(link)
                                            )
                                        },
                                        onShareOfflineApk = triggerOfflineApkShare,
                                        onGetNextSongNumber = viewModel::getNextSongNumber,
                                        onSaveSong = viewModel::saveAdminSong,
                                        onToggleFeatured = viewModel::toggleFeatured,
                                        onTogglePublished = viewModel::togglePublished,
                                        onDeleteSong = viewModel::deleteSong,
                                        onDownloadOffline = viewModel::downloadSongForOffline,
                                        onSyncOnlineCatalog = viewModel::syncOnlineCatalog,
                                        onStartRadio = { url, title ->
                                            viewModel.startOnlineRadio(url, title)
                                            showRadioOverlay = true
                                        },
                                        onPlaySong = viewModel::openSongReader,
                                        onFilterByCategoryAndOpenLibrary = { cat ->
                                            viewModel.selectCategory(cat)
                                            navigateTopLevel(LibraryRoute)
                                        },
                                        onDismissStatus = viewModel::clearAdminStatus
                                    )
                                }
                            }
                        }

                        if (useRail) {
                            val activeAudioSong = playerState.currentSong?.takeIf { it.hasAudio }
                            if (activeAudioSong != null || playerState.isOnlineRadioActive) {
                                MiniPlayerBar(
                                    song = activeAudioSong,
                                    radioTitle = playerState.radioStationTitle,
                                    isOnlineRadio = playerState.isOnlineRadioActive,
                                    isPlaying = playerState.isPlaying,
                                    positionMs = playerState.positionMs,
                                    durationMs = playerState.durationMs,
                                    onPlayPause = viewModel::togglePlayPause,
                                    onSkipNext = viewModel::skipNext,
                                    onOpenNowPlaying = {
                                        if (activeAudioSong != null) {
                                            viewModel.openSongReader(activeAudioSong, playerState.queue)
                                        } else {
                                            showRadioOverlay = true
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            val showReader = readerState.currentSong != null || showRadioOverlay
            AnimatedVisibility(
                visible = showReader,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                SongReaderScreen(
                    readerState = readerState,
                    playerState = playerState,
                    onClose = {
                        viewModel.closeSongReader()
                        showRadioOverlay = false
                    },
                    onPreviousSong = viewModel::openPreviousSongInReader,
                    onNextSong = viewModel::openNextSongInReader,
                    onIncreaseFont = viewModel::increaseReaderFontSize,
                    onDecreaseFont = viewModel::decreaseReaderFontSize,
                    onToggleFavorite = viewModel::toggleFavorite,
                    onAddToPlaylist = { playlistTargetSong = it },
                    onPlayCustomAudio = { song -> playWithNotifCheck(song, listOf(song)) },
                    onPlayPauseAudio = viewModel::togglePlayPause,
                    onSeekAudio = viewModel::seekTo
                )
            }

            playlistTargetSong?.let { targetSong ->
                AddToPlaylistDialog(
                    song = targetSong,
                    playlists = playlists,
                    onSelectPlaylist = { pid ->
                        viewModel.addSongToPlaylist(pid, targetSong.id)
                        playlistTargetSong = null
                    },
                    onCreateAndAdd = { newName ->
                        viewModel.createPlaylistAndAddSong(newName, targetSong.id)
                        playlistTargetSong = null
                    },
                    onDismiss = { playlistTargetSong = null }
                )
            }

            if (showShareAppDialog) {
                ShareAppDialog(
                    savedDownloadLink = userPrefs.appDownloadLink,
                    onSaveDownloadLink = viewModel::saveAppDownloadLink,
                    onShareDownloadLink = { link ->
                        AppShareHelper.shareDownloadLink(
                            context,
                            AppShareHelper.normalizeDownloadLink(link)
                        )
                    },
                    onCopyDownloadLink = { link ->
                        AppShareHelper.copyDownloadLink(
                            context,
                            AppShareHelper.normalizeDownloadLink(link)
                        )
                    },
                    onShareOfflineApk = triggerOfflineApkShare,
                    onDismiss = { showShareAppDialog = false }
                )
            }
        }
    }
}
