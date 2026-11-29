package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notifications.AlQuranFirebaseMessagingService
import com.example.remote.FirebaseRemoteControlManager
import com.example.ui.components.MiniAudioPlayerBar
import com.example.ui.navigation.NavRoutes
import com.example.ui.screens.AdhkarScreen
import com.example.ui.screens.AudioPlayerScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HadithsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MushafReaderScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranIndexScreen
import com.example.ui.screens.SearchAndFavoritesScreen
import com.example.ui.screens.SettingsAndAboutScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.theme.AlQuranTheme
import com.example.ui.theme.ArabicStrings
import com.example.ui.theme.EnglishStrings
import com.example.ui.theme.LocalAppStrings
import com.example.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)
        val container = AppContainer(applicationContext)

        setContent {
            val viewModel: MainViewModel = viewModel(factory = MainViewModel.Factory(container))
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val surahs by viewModel.surahs.collectAsStateWithLifecycle()
            val isQuranLoaded by viewModel.isQuranLoaded.collectAsStateWithLifecycle()
            val dailyInspiration by viewModel.dailyInspiration.collectAsStateWithLifecycle()
            val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
            val favorites by viewModel.favorites.collectAsStateWithLifecycle()
            val tasbihCounts by viewModel.tasbihCounts.collectAsStateWithLifecycle()
            val downloadedKeys by viewModel.downloadedSurahKeys.collectAsStateWithLifecycle()
            val audioState by viewModel.audioState.collectAsStateWithLifecycle()
            val activeCity by viewModel.activeCity.collectAsStateWithLifecycle()
            val prayerSchedule by viewModel.prayerSchedule.collectAsStateWithLifecycle()
            val qiblaBearing by viewModel.qiblaBearing.collectAsStateWithLifecycle()
            val distanceKm by viewModel.distanceToMeccaKm.collectAsStateWithLifecycle()
            val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
            val isSalawatVoicePlaying by viewModel.isSalawatVoicePlaying.collectAsStateWithLifecycle()
            val forceUpdateState by viewModel.forceUpdateState.collectAsStateWithLifecycle()
            val latestPushNotification by viewModel.latestPushNotification.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                viewModel.rescheduleAllNotifications()
                viewModel.initializeFirebaseRemoteControl()
            }

            val darkTheme = when (settings.darkThemeMode) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            val isArabic = settings.languageCode == "ar"
            val strings = if (isArabic) ArabicStrings else EnglishStrings
            val layoutDir = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(
                LocalAppStrings provides strings,
                LocalLayoutDirection provides layoutDir
            ) {
                AlQuranTheme(
                    darkTheme = darkTheme,
                    mushafNightMode = settings.mushafNightMode || darkTheme
                ) {
                    val navController = rememberNavController()
                    val backStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = backStackEntry?.destination?.route

                    Box(modifier = Modifier.fillMaxSize()) {
                        NavHost(
                            navController = navController,
                            startDestination = NavRoutes.SPLASH
                        ) {
                            composable(NavRoutes.SPLASH) {
                                SplashScreen(
                                    isReady = isQuranLoaded,
                                    onFinished = {
                                        navController.navigate(NavRoutes.HOME) {
                                            popUpTo(NavRoutes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable(NavRoutes.HOME) {
                                HomeScreen(
                                    settings = settings,
                                    surahs = surahs,
                                    dailyInspiration = dailyInspiration,
                                    prayerSchedule = prayerSchedule,
                                    forceUpdateState = forceUpdateState,
                                    latestPushNotification = latestPushNotification,
                                    onDismissPushNotification = { viewModel.dismissPushNotification() },
                                    onReadQuran = { navController.navigate(NavRoutes.QURAN_INDEX) },
                                    onResumeLastRead = { page, surah, ayah ->
                                        navController.navigate(NavRoutes.mushafReader(page, surah, ayah))
                                    },
                                    onListenQuran = { navController.navigate(NavRoutes.AUDIO_PLAYER) },
                                    onOpenAdhkar = { navController.navigate(NavRoutes.ADHKAR) },
                                    onOpenDuas = { navController.navigate(NavRoutes.DUAS) },
                                    onOpenHadiths = { navController.navigate(NavRoutes.HADITHS) },
                                    onOpenTasbih = { navController.navigate(NavRoutes.TASBIH) },
                                    onOpenPrayerTimes = { navController.navigate(NavRoutes.PRAYER_TIMES) },
                                    onOpenQibla = { navController.navigate(NavRoutes.QIBLA) },
                                    onOpenSearchAndFavorites = { navController.navigate(NavRoutes.SEARCH_FAVORITES) },
                                    onOpenSettings = { navController.navigate(NavRoutes.SETTINGS_ABOUT) }
                                )
                            }

                            composable(NavRoutes.QURAN_INDEX) {
                                QuranIndexScreen(
                                    surahs = surahs,
                                    bookmarks = bookmarks,
                                    onBack = { navController.popBackStack() },
                                    onOpenPage = { page, surah, ayah ->
                                        navController.navigate(NavRoutes.mushafReader(page, surah, ayah))
                                    },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    getJuzStartPage = { viewModel.getJuzStartPage(it) }
                                )
                            }

                            composable(
                                route = NavRoutes.MUSHAF_READER,
                                arguments = listOf(
                                    navArgument("page") { type = NavType.IntType },
                                    navArgument("highlightSurah") { type = NavType.IntType },
                                    navArgument("highlightAyah") { type = NavType.IntType }
                                )
                            ) { entry ->
                                val page = entry.arguments?.getInt("page") ?: 1
                                val hSurah = entry.arguments?.getInt("highlightSurah") ?: 0
                                val hAyah = entry.arguments?.getInt("highlightAyah") ?: 0
                                MushafReaderScreen(
                                    initialPage = page,
                                    highlightSurah = hSurah,
                                    highlightAyah = hAyah,
                                    surahs = surahs,
                                    settings = settings,
                                    bookmarks = bookmarks,
                                    favorites = favorites,
                                    audioState = audioState,
                                    getPage = { viewModel.getMushafPage(it) },
                                    onUpdateLastRead = { s, a, p -> viewModel.updateLastRead(s, a, p) },
                                    onToggleNightMode = { viewModel.setMushafNightMode(it) },
                                    onTogglePageMode = { viewModel.setMushafPageMode(it) },
                                    onSetFontSize = { viewModel.setFontSize(it) },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onToggleFavoriteAyah = { viewModel.toggleFavoriteAyah(it) },
                                    onPlaySingleAyah = { ayah ->
                                        viewModel.audioManager.setRepeatCount(1)
                                        viewModel.playSurahByNumber(ayah.surahNumber, ayah.numberInSurah, fullSurah = false)
                                    },
                                    onPlayFromAyah = { ayah ->
                                        viewModel.audioManager.setRepeatCount(1)
                                        viewModel.playSurahByNumber(ayah.surahNumber, ayah.numberInSurah, fullSurah = true)
                                    },
                                    onPlayFullSurah = { surah ->
                                        viewModel.audioManager.setRepeatCount(1)
                                        viewModel.audioManager.playFullSurahContinuous(surah)
                                    },
                                    onRepeatAyah = { ayah ->
                                        viewModel.audioManager.setRepeatCount(3)
                                        viewModel.playSurahByNumber(ayah.surahNumber, ayah.numberInSurah, fullSurah = false)
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.AUDIO_PLAYER) {
                                AudioPlayerScreen(
                                    surahs = surahs,
                                    audioState = audioState,
                                    downloadedKeys = downloadedKeys,
                                    onSelectReciter = { viewModel.setSelectedReciter(it) },
                                    onPlaySurah = { surah, ayah, full ->
                                        if (full && ayah <= 1 && audioState.repeatCountPerAyah == 1) {
                                            viewModel.audioManager.playFullSurahContinuous(surah)
                                        } else {
                                            viewModel.audioManager.playAyah(surah, ayah, full)
                                        }
                                    },
                                    onTogglePlayPause = { viewModel.audioManager.togglePlayPause() },
                                    onNextAyah = { viewModel.audioManager.nextAyah() },
                                    onPrevAyah = { viewModel.audioManager.previousAyah() },
                                    onSeekTo = { viewModel.audioManager.seekTo(it) },
                                    onSkipBy = { viewModel.audioManager.skipBy(it) },
                                    onSetRepeatCount = { viewModel.audioManager.setRepeatCount(it) },
                                    onSetSpeed = { viewModel.audioManager.setPlaybackSpeed(it) },
                                    onSetVolume = { viewModel.audioManager.setVolume(it) },
                                    onDownloadSurah = { viewModel.downloadSurah(it) },
                                    onDeleteDownload = { recId, sNum ->
                                        viewModel.audioManager.deleteDownloadedSurah(recId, sNum)
                                    },
                                    onClearError = { viewModel.audioManager.clearError() },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.ADHKAR) {
                                AdhkarScreen(
                                    categories = viewModel.dhikrCategories,
                                    favorites = favorites,
                                    fontSizeSp = settings.fontSizeSp,
                                    onSetFontSize = { viewModel.setFontSize(it) },
                                    onOpenTasbih = { navController.navigate(NavRoutes.TASBIH) },
                                    onToggleFavorite = { item, catTitle ->
                                        viewModel.toggleFavorite(
                                            id = "DHIKR:${item.id}",
                                            type = "DHIKR",
                                            title = catTitle,
                                            content = item.textAr,
                                            subtitle = item.virtueAr
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.DUAS) {
                                DuasScreen(
                                    categories = viewModel.duaCategories,
                                    favorites = favorites,
                                    fontSizeSp = settings.fontSizeSp,
                                    onSetFontSize = { viewModel.setFontSize(it) },
                                    onOpenTasbih = { navController.navigate(NavRoutes.TASBIH) },
                                    onToggleFavorite = { dua ->
                                        viewModel.toggleFavorite(
                                            id = "DUA:${dua.id}",
                                            type = "DUA",
                                            title = dua.titleAr,
                                            content = dua.textAr,
                                            subtitle = dua.referenceAr
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.HADITHS) {
                                HadithsScreen(
                                    getHadiths = { viewModel.getHadiths(it) },
                                    favorites = favorites,
                                    fontSizeSp = settings.fontSizeSp,
                                    darkTheme = darkTheme,
                                    onSetFontSize = { viewModel.setFontSize(it) },
                                    onToggleFavorite = { hadith ->
                                        viewModel.toggleFavorite(
                                            id = "HADITH:${hadith.id}",
                                            type = "HADITH",
                                            title = hadith.titleAr,
                                            content = hadith.textAr,
                                            subtitle = hadith.sourceAndGradeAr
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.TASBIH) {
                                TasbihScreen(
                                    tasbihCounts = tasbihCounts,
                                    onIncrement = { viewModel.incrementTasbih(it) },
                                    onReset = { viewModel.resetTasbih(it) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.PRAYER_TIMES) {
                                PrayerTimesScreen(
                                    schedule = prayerSchedule,
                                    notificationsEnabled = settings.prayerNotificationsEnabled,
                                    onSelectCity = { viewModel.setSelectedCity(it) },
                                    onDetectGps = { viewModel.detectLocationFromDevice() },
                                    onToggleNotifications = { viewModel.setPrayerNotifications(it) },
                                    onOpenQibla = { navController.navigate(NavRoutes.QIBLA) },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.QIBLA) {
                                QiblaScreen(
                                    city = activeCity,
                                    qiblaBearing = qiblaBearing,
                                    distanceKm = distanceKm,
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.SEARCH_FAVORITES) {
                                SearchAndFavoritesScreen(
                                    searchResults = searchResults,
                                    bookmarks = bookmarks,
                                    favorites = favorites,
                                    onSearchQueryChange = { viewModel.performUnifiedSearch(it) },
                                    onOpenMushafLocation = { page, surah, ayah ->
                                        navController.navigate(NavRoutes.mushafReader(page, surah, ayah))
                                    },
                                    onDeleteBookmark = { viewModel.deleteBookmark(it) },
                                    onRemoveFavorite = { fav ->
                                        viewModel.toggleFavorite(
                                            id = fav.id,
                                            type = fav.type,
                                            title = fav.title,
                                            content = fav.content,
                                            subtitle = fav.subtitle
                                        )
                                    },
                                    onBack = { navController.popBackStack() }
                                )
                            }

                            composable(NavRoutes.SETTINGS_ABOUT) {
                                SettingsAndAboutScreen(
                                    settings = settings,
                                    downloadedSurahsCount = downloadedKeys.size,
                                    isSalawatVoicePlaying = isSalawatVoicePlaying,
                                    onSetDarkThemeMode = { viewModel.setDarkThemeMode(it) },
                                    onSetMushafNightMode = { viewModel.setMushafNightMode(it) },
                                    onSetFontSize = { viewModel.setFontSize(it) },
                                    onSetMushafZoom = { viewModel.setMushafZoom(it) },
                                    onSetReciter = { viewModel.setSelectedReciter(it) },
                                    onSetLanguage = { viewModel.setLanguage(it) },
                                    onSetPrayerNotifications = { viewModel.setPrayerNotifications(it) },
                                    onSetDailyQuranReminder = { viewModel.setDailyQuranReminder(it) },
                                    onSetSalawatReminder = { viewModel.setSalawatReminder(it) },
                                    onSetSalawatSchedule = { mode, intervalMins, hour, min ->
                                        viewModel.setSalawatSchedule(mode, intervalMins, hour, min)
                                    },
                                    onReplaySalawatVoice = { viewModel.replaySalawatVoice() },
                                    onStopSalawatVoice = { viewModel.stopSalawatVoice() },
                                    onTestSalawatNotification = { viewModel.triggerTestSalawatNotification() },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }

                        if (currentRoute != NavRoutes.SPLASH && currentRoute != NavRoutes.AUDIO_PLAYER) {
                            MiniAudioPlayerBar(
                                audioState = audioState,
                                onTogglePlay = { viewModel.audioManager.togglePlayPause() },
                                onNext = { viewModel.audioManager.nextAyah() },
                                onStop = { viewModel.audioManager.stop() },
                                onOpenPlayer = { navController.navigate(NavRoutes.AUDIO_PLAYER) },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val extras = intent?.extras ?: return
        val title = extras.getString(AlQuranFirebaseMessagingService.EXTRA_FCM_TITLE)
            ?: extras.getString("title")
        val body = extras.getString(AlQuranFirebaseMessagingService.EXTRA_FCM_BODY)
            ?: extras.getString("body")
            ?: extras.getString("message")
        val surah = extras.getInt(AlQuranFirebaseMessagingService.EXTRA_FCM_SURAH, -1)
            .takeIf { it in 1..114 }
            ?: extras.getString("surah_number")?.toIntOrNull()?.takeIf { it in 1..114 }

        if (!title.isNullOrBlank() || !body.isNullOrBlank()) {
            FirebaseRemoteControlManager.publishIncomingPush(
                title = title ?: "القرآن الكريم",
                body = body ?: "",
                surahNumber = surah
            )
        }
    }
}
