/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ads.AdMobBannerAd
import com.example.ads.AdMobInitializer
import com.example.data.Brand
import com.example.data.local.PrayerLogEntity
import com.example.data.model.PrayerLogStatus
import com.example.data.model.PrayerName
import com.example.data.model.PrayerPeriod
import com.example.domain.PrayerCalculator
import com.example.i18n.S
import com.example.ui.components.AiConsentSheet
import com.example.ui.components.Routes
import com.example.ui.components.SaharFloatingBottomBar
import com.example.ui.components.UniversalSearchSheet
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AskAiScreen
import com.example.ui.screens.BabyNamesScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.CardStudioScreen
import com.example.ui.screens.CinematicOpeningScreen
import com.example.ui.screens.DailyQuizScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HajjUmrahScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IbadahScreen
import com.example.ui.screens.JournalScreen
import com.example.ui.screens.LearnIslamScreen
import com.example.ui.screens.MasjidsScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.Names99Screen
import com.example.ui.screens.NooraniQaidaScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PermissionsCenterScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SadaqahTrackerScreen
import com.example.ui.screens.SakinahScreen
import com.example.ui.screens.SeerahScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.ZakatScreen
import com.example.ui.theme.SaharNoorTheme
import com.example.ui.theme.SoftGold
import com.example.utils.QuranAudioPlayer
import com.example.utils.configureAppCheck
import com.example.viewmodel.AppContainer
import com.example.viewmodel.ExploreViewModel
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.QuranViewModel
import com.example.viewmodel.TasbihViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : ComponentActivity() {

    private val appContainer by lazy { AppContainer(applicationContext) }

    private val mainViewModel: MainViewModel by viewModels { MainViewModel.Factory(appContainer) }
    private val tasbihViewModel: TasbihViewModel by viewModels { TasbihViewModel.Factory(appContainer) }
    private val quranViewModel: QuranViewModel by viewModels { QuranViewModel.Factory(appContainer) }
    private val exploreViewModel: ExploreViewModel by viewModels { ExploreViewModel.Factory(appContainer) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Must be called BEFORE any Firebase/AI calls or ViewModel initialization
        configureAppCheck(this, intent)
        Brand.logStartupBanner()
        AdMobInitializer.initializeAsync(applicationContext)

        setContent {
            val context = LocalContext.current
            val prefs by mainViewModel.prefs.collectAsStateWithLifecycle()
            val nowMillis by mainViewModel.nowMillis.collectAsStateWithLifecycle()
            val todayPrayers by mainViewModel.todayPrayers.collectAsStateWithLifecycle()
            val tomorrowPrayers by mainViewModel.tomorrowPrayers.collectAsStateWithLifecycle()
            val weekPrayers by mainViewModel.weekPrayers.collectAsStateWithLifecycle()
            val monthPrayers by mainViewModel.monthPrayers.collectAsStateWithLifecycle()
            val cityResults by mainViewModel.cityResults.collectAsStateWithLifecycle()
            val locationBusy by mainViewModel.locationBusy.collectAsStateWithLifecycle()
            val locationMessage by mainViewModel.locationMessage.collectAsStateWithLifecycle()
            val prayerLogs by mainViewModel.prayerLogs.collectAsStateWithLifecycle()
            val jamaatTimes by mainViewModel.jamaatTimes.collectAsStateWithLifecycle()
            val ibadahDays by mainViewModel.ibadahDays.collectAsStateWithLifecycle()
            val fastingLogs by mainViewModel.fastingLogs.collectAsStateWithLifecycle()
            val sadaqahLogs by mainViewModel.sadaqahLogs.collectAsStateWithLifecycle()
            val journalEntries by mainViewModel.journalEntries.collectAsStateWithLifecycle()
            val favorites by mainViewModel.favorites.collectAsStateWithLifecycle()
            val tasbihDailyLogs by mainViewModel.tasbihDailyLogs.collectAsStateWithLifecycle()

            val tasbihState by tasbihViewModel.uiState.collectAsStateWithLifecycle()
            val tasbihStatesList by tasbihViewModel.allStatesList.collectAsStateWithLifecycle()
            val wirdRoutines by tasbihViewModel.wirdRoutines.collectAsStateWithLifecycle()

            val surahState by quranViewModel.surahState.collectAsStateWithLifecycle()
            val searchResults by quranViewModel.searchResults.collectAsStateWithLifecycle()
            val searchingTranslation by quranViewModel.searchingTranslation.collectAsStateWithLifecycle()
            val ayahNotes by quranViewModel.ayahNotes.collectAsStateWithLifecycle()
            val ayahHighlights by quranViewModel.ayahHighlights.collectAsStateWithLifecycle()
            val cachedSurahs by quranViewModel.cachedSurahs.collectAsStateWithLifecycle()
            val hifzProgress by quranViewModel.hifzProgress.collectAsStateWithLifecycle()
            val hifzCards by quranViewModel.hifzCards.collectAsStateWithLifecycle()
            val aiExplainState by quranViewModel.aiExplainState.collectAsStateWithLifecycle()
            val tafsirState by quranViewModel.tafsirState.collectAsStateWithLifecycle()
            val tajweedMap by quranViewModel.tajweedMap.collectAsStateWithLifecycle()

            val hadithList by exploreViewModel.hadithList.collectAsStateWithLifecycle()
            val hadithLoading by exploreViewModel.hadithLoading.collectAsStateWithLifecycle()
            val selectedCollection by exploreViewModel.selectedCollection.collectAsStateWithLifecycle()
            val masjidsState by exploreViewModel.masjidsState.collectAsStateWithLifecycle()
            val aiMessages by exploreViewModel.messages.collectAsStateWithLifecycle()
            val isAiStreaming by exploreViewModel.isAiStreaming.collectAsStateWithLifecycle()
            val smartDuaState by exploreViewModel.smartDuaState.collectAsStateWithLifecycle()
            val weeklyReflectionState by exploreViewModel.weeklyReflectionState.collectAsStateWithLifecycle()
            val studyPlanState by exploreViewModel.studyPlanState.collectAsStateWithLifecycle()

            val audioState by QuranAudioPlayer.state.collectAsStateWithLifecycle()

            // Offline Connectivity Monitor
            var isOffline by remember { mutableStateOf(false) }
            DisposableEffect(context) {
                val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                fun checkConnected(): Boolean {
                    val net = cm?.activeNetwork ?: return false
                    val caps = cm.getNetworkCapabilities(net) ?: return false
                    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                }
                isOffline = !checkConnected()
                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        isOffline = false
                    }

                    override fun onLost(network: Network) {
                        isOffline = !checkConnected()
                    }
                }
                runCatching {
                    cm?.registerNetworkCallback(NetworkRequest.Builder().build(), callback)
                }
                onDispose {
                    runCatching { cm?.unregisterNetworkCallback(callback) }
                }
            }

            var showOpening by remember { mutableStateOf(true) }
            var showSearchSheet by remember { mutableStateOf(false) }
            var showAiConsentSheet by remember { mutableStateOf(false) }

            LaunchedEffect(prefs.keepScreenAwake) {
                if (prefs.keepScreenAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            val layoutDirection = if (prefs.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            val period = remember(nowMillis, todayPrayers) {
                todayPrayers?.let { PrayerCalculator.currentPeriod(nowMillis, it) } ?: PrayerPeriod.FAJR
            }

            SaharNoorTheme(
                themeMode = prefs.themeMode,
                easyMode = prefs.easyMode,
                reduceMotion = prefs.reduceMotion
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (!prefs.onboardingDone && !showOpening) {
                            OnboardingScreen(
                                prefs = prefs,
                                cityResults = cityResults,
                                locationBusy = locationBusy,
                                locationMessage = locationMessage,
                                onUpdatePrefs = mainViewModel::updatePrefs,
                                onSearchCities = mainViewModel::searchCities,
                                onSelectCity = mainViewModel::selectCity,
                                onRequestGps = { mainViewModel.detectGpsLocation(this@MainActivity) },
                                onFinish = {}
                            )
                        } else if (prefs.onboardingDone) {
                            val navController = rememberNavController()
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentRoute = navBackStackEntry?.destination?.route

                            val topTabs = remember {
                                setOf(Routes.HOME, Routes.QURAN, Routes.TASBIH, Routes.PRAYER, Routes.MORE)
                            }
                            val showBottomBar = currentRoute in topTabs

                            val todayKey = remember(nowMillis / 60_000L, prefs.timeZoneId) {
                                mainViewModel.todayKey(prefs.timeZoneId)
                            }
                            val hijri = remember(nowMillis / 60_000L, prefs.timeZoneId, prefs.hijriAdjustment) {
                                mainViewModel.currentHijri(prefs)
                            }
                            val inspirations = remember(todayKey) { mainViewModel.dailyInspirations() }
                            val todayLog = remember(prayerLogs, todayKey) { prayerLogs.find { it.dateKey == todayKey } }
                            val todayIbadah = remember(ibadahDays, todayKey) { ibadahDays.find { it.dateKey == todayKey } }
                            val todayFast = remember(fastingLogs, todayKey) { fastingLogs.find { it.dateKey == todayKey } }
                            val streakDays = remember(prayerLogs, todayKey) { calculatePrayerStreak(prayerLogs, todayKey) }
                            val todayTasbihTotal = remember(tasbihDailyLogs, todayKey) {
                                tasbihDailyLogs.filter { it.dateKey == todayKey }.sumOf { it.count }
                            }

                            fun navigateTo(route: String) {
                                if (route in topTabs) {
                                    navController.navigate(route) {
                                        popUpTo(Routes.HOME) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                } else {
                                    navController.navigate(route) {
                                        launchSingleTop = true
                                    }
                                }
                            }

                            var bannerVisible by remember { mutableStateOf(false) }
                            var bannerHeightDp by remember { mutableStateOf(0.dp) }
                            val bottomBannerInset by animateDpAsState(
                                targetValue = if (showBottomBar && bannerVisible) bannerHeightDp else 0.dp,
                                label = "bottomBannerInset"
                            )

                            Scaffold(
                                bottomBar = {
                                    if (showBottomBar) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .navigationBarsPadding(),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            SaharFloatingBottomBar(
                                                currentRoute = currentRoute,
                                                lang = prefs.language,
                                                audioState = audioState,
                                                easyMode = prefs.easyMode,
                                                applyNavigationBarsPadding = false,
                                                onNavigate = ::navigateTo,
                                                onOpenPlayingSurah = { surahNum ->
                                                    navController.navigate(Routes.surahReader(surahNum)) {
                                                        launchSingleTop = true
                                                    }
                                                }
                                            )
                                            AdMobBannerAd(
                                                onBannerVisibilityChanged = { visible, height ->
                                                    bannerVisible = visible
                                                    bannerHeightDp = height
                                                }
                                            )
                                        }
                                    }
                                }
                            ) { _ ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(bottom = bottomBannerInset)
                                ) {
                                    NavHost(
                                        navController = navController,
                                        startDestination = Routes.HOME
                                    ) {
                                        composable(Routes.HOME) {
                                            HomeScreen(
                                                prefs = prefs,
                                                nowMillis = nowMillis,
                                                todayPrayers = todayPrayers,
                                                tomorrowPrayers = tomorrowPrayers,
                                                hijri = hijri,
                                                period = period,
                                                inspirations = inspirations,
                                                todayLog = todayLog,
                                                todayIbadah = todayIbadah,
                                                todayFast = todayFast,
                                                prayerStreakDays = streakDays,
                                                cityResults = cityResults,
                                                locationBusy = locationBusy,
                                                locationMessage = locationMessage,
                                                onSearchCities = mainViewModel::searchCities,
                                                onSelectCity = mainViewModel::selectCity,
                                                onRequestGps = { mainViewModel.detectGpsLocation(this@MainActivity) },
                                                onTogglePrayerPrayed = { prayerName ->
                                                    val curStatus = when (prayerName) {
                                                        PrayerName.FAJR -> todayLog?.fajr
                                                        PrayerName.DHUHR -> todayLog?.dhuhr
                                                        PrayerName.ASR -> todayLog?.asr
                                                        PrayerName.MAGHRIB -> todayLog?.maghrib
                                                        PrayerName.ISHA -> todayLog?.isha
                                                        PrayerName.SUNRISE -> null
                                                    }
                                                    val nextStatus = if (curStatus == PrayerLogStatus.ON_TIME.name) {
                                                        PrayerLogStatus.NONE
                                                    } else {
                                                        PrayerLogStatus.ON_TIME
                                                    }
                                                    mainViewModel.setPrayerStatus(todayKey, prayerName, nextStatus)
                                                },
                                                onToggleRamadanFast = {
                                                    mainViewModel.toggleFasting(todayKey, "RAMADAN")
                                                    mainViewModel.updateIbadahDay(todayKey) { it.copy(fastingDone = !it.fastingDone) }
                                                },
                                                onNavigate = ::navigateTo,
                                                todayTasbihTotal = todayTasbihTotal,
                                                todayDateKey = todayKey,
                                                onOpenSearch = { showSearchSheet = true },
                                                onToggleDailyAmal = { amalId -> mainViewModel.toggleDailyAmal(amalId, todayKey) },
                                                onToggleWidgetVisible = mainViewModel::toggleHomeWidgetVisible,
                                                onMoveWidget = mainViewModel::moveHomeWidget
                                            )
                                        }

                                        composable(Routes.QURAN) {
                                            QuranScreen(
                                                prefs = prefs,
                                                ayahNotes = ayahNotes,
                                                searchResults = searchResults,
                                                searchingTranslation = searchingTranslation,
                                                onSearchTranslations = quranViewModel::searchTranslations,
                                                onClearTranslationSearch = quranViewModel::clearTranslationSearch,
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onOpenSurah = { surahNum ->
                                                    navController.navigate(Routes.surahReader(surahNum)) {
                                                        launchSingleTop = true
                                                    }
                                                },
                                                ayahHighlights = ayahHighlights,
                                                cachedSurahs = cachedSurahs,
                                                hifzCards = hifzCards,
                                                onDownloadSurah = { surahNum ->
                                                    quranViewModel.downloadSurahForOffline(surahNum, prefs.quranUrduEdition)
                                                },
                                                onDeleteCachedSurah = quranViewModel::deleteCachedSurah,
                                                onReviewHifzCard = quranViewModel::reviewHifzCard
                                            )
                                        }

                                        composable(
                                            route = Routes.SURAH_READER,
                                            arguments = listOf(navArgument("surahNumber") { type = NavType.IntType })
                                        ) { backStackEntry ->
                                            val surahNum = backStackEntry.arguments?.getInt("surahNumber") ?: 1
                                            SurahReaderScreen(
                                                surahNumber = surahNum,
                                                prefs = prefs,
                                                surahState = surahState,
                                                audioState = audioState,
                                                ayahNotes = ayahNotes,
                                                hifzProgress = hifzProgress.find { it.surahNumber == surahNum },
                                                aiExplainState = aiExplainState,
                                                onLoadSurah = { quranViewModel.loadSurah(surahNum, prefs.quranUrduEdition) },
                                                onPlayAyah = { ayahNum ->
                                                    quranViewModel.playAyah(
                                                        surahNumber = surahNum,
                                                        ayahNumber = ayahNum,
                                                        reciterId = prefs.quranReciterId,
                                                        urduEdition = prefs.quranUrduEdition
                                                    )
                                                },
                                                onToggleBookmark = { ayahNum -> quranViewModel.toggleBookmark(surahNum, ayahNum) },
                                                onSaveNote = { ayahNum, note -> quranViewModel.saveAyahNote(surahNum, ayahNum, note) },
                                                onToggleHifzAyah = { ayahNum -> quranViewModel.toggleHifzAyah(surahNum, ayahNum) },
                                                onExplainAyah = { ayah -> quranViewModel.explainAyahSimply(ayah, prefs.language) },
                                                onDismissExplain = quranViewModel::dismissExplain,
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onBack = { navController.popBackStack() },
                                                tafsirState = tafsirState,
                                                tajweedMap = tajweedMap,
                                                ayahHighlights = ayahHighlights,
                                                onExplainAyahWithLevel = { ayah, lvl ->
                                                    quranViewModel.explainAyahSimply(ayah, prefs.language, lvl)
                                                },
                                                onRequestAiConsent = { showAiConsentSheet = true },
                                                onLoadTajweed = { quranViewModel.loadTajweed(surahNum) },
                                                onLoadTafsir = { ayahNum -> quranViewModel.loadAyahTafsir(surahNum, ayahNum, prefs.language) },
                                                onDismissTafsir = quranViewModel::dismissTafsir,
                                                onSetHighlight = quranViewModel::setAyahHighlight,
                                                onRemoveHighlight = quranViewModel::removeAyahHighlight
                                            )
                                        }

                                        composable(Routes.TASBIH) {
                                            TasbihScreen(
                                                prefs = prefs,
                                                uiState = tasbihState,
                                                dailyLogs = tasbihDailyLogs,
                                                allStates = tasbihStatesList,
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onTap = { onTargetReached ->
                                                    tasbihViewModel.tap(
                                                        soundEnabled = prefs.tasbihSound,
                                                        autoNextRound = prefs.tasbihAutoNextRound,
                                                        onTargetReached = onTargetReached
                                                    )
                                                },
                                                onUndo = tasbihViewModel::undo,
                                                onReset = tasbihViewModel::resetCurrentCount,
                                                onSelectZikr = tasbihViewModel::selectZikr,
                                                onSetTarget = tasbihViewModel::setTargetForActive,
                                                onToggleFatima = tasbihViewModel::toggleFatimaMode,
                                                onToggleFocus = tasbihViewModel::toggleFocusMode,
                                                onAddCustomZikr = tasbihViewModel::addCustomZikr,
                                                wirdRoutines = wirdRoutines,
                                                todayKey = todayKey,
                                                onSaveWird = tasbihViewModel::saveWirdRoutine,
                                                onDeleteWird = tasbihViewModel::deleteWirdRoutine,
                                                onStartWird = tasbihViewModel::startWirdRoutine,
                                                onStopWird = tasbihViewModel::stopWird,
                                                onToggleChallengeToday = tasbihViewModel::toggleChallengeToday
                                            )
                                        }

                                        composable(Routes.PRAYER) {
                                            PrayerScreen(
                                                prefs = prefs,
                                                nowMillis = nowMillis,
                                                todayPrayers = todayPrayers,
                                                weekPrayers = weekPrayers,
                                                monthPrayers = monthPrayers,
                                                prayerLogs = prayerLogs,
                                                todayKey = todayKey,
                                                cityResults = cityResults,
                                                locationBusy = locationBusy,
                                                locationMessage = locationMessage,
                                                onSearchCities = mainViewModel::searchCities,
                                                onSelectCity = mainViewModel::selectCity,
                                                onRequestGps = { mainViewModel.detectGpsLocation(this@MainActivity) },
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onSetPrayerStatus = mainViewModel::setPrayerStatus,
                                                onAdjustQaza = mainViewModel::adjustQazaCount,
                                                onNavigate = ::navigateTo,
                                                hijri = hijri,
                                                todayIbadah = todayIbadah,
                                                jamaatTimes = jamaatTimes,
                                                favorites = favorites,
                                                onUpsertJamaatTime = mainViewModel::upsertJamaatTime,
                                                onUpdateIbadah = { transform -> mainViewModel.updateIbadahDay(todayKey, transform) },
                                                onToggleLaylatulQadrNight = { night ->
                                                    mainViewModel.toggleFavorite("LQ_NIGHT", night.toString())
                                                }
                                            )
                                        }

                                        composable(Routes.MORE) {
                                            MoreHubScreen(
                                                prefs = prefs,
                                                onNavigate = ::navigateTo
                                            )
                                        }

                                        composable(Routes.DUAS) {
                                            DuasScreen(
                                                prefs = prefs,
                                                period = period,
                                                favorites = favorites,
                                                todayIbadah = todayIbadah,
                                                onToggleFavorite = { id -> mainViewModel.toggleFavorite("DUA", id) },
                                                onMarkAdhkarDone = { isMorning, done ->
                                                    mainViewModel.updateIbadahDay(todayKey) {
                                                        if (isMorning) it.copy(morningAdhkarDone = done)
                                                        else it.copy(eveningAdhkarDone = done)
                                                    }
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.QIBLA) {
                                            QiblaScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.CALENDAR) {
                                            CalendarScreen(
                                                prefs = prefs,
                                                todayKey = todayKey,
                                                fastingLogs = fastingLogs,
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onToggleFasting = mainViewModel::toggleFasting,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.NAMES99) {
                                            Names99Screen(
                                                prefs = prefs,
                                                favorites = favorites,
                                                onToggleFavorite = { id -> mainViewModel.toggleFavorite("NAME99", id) },
                                                onPracticeWithTasbih = { name ->
                                                    tasbihViewModel.startFromName99(
                                                        arabic = name.arabic,
                                                        title = name.transliteration,
                                                        meaningEn = name.meaningEn,
                                                        meaningUr = name.meaningUr
                                                    )
                                                    navigateTo(Routes.TASBIH)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.HADITH) {
                                            HadithScreen(
                                                prefs = prefs,
                                                hadithList = hadithList,
                                                selectedCollection = selectedCollection,
                                                isLoading = hadithLoading,
                                                favorites = favorites,
                                                onSelectCollection = exploreViewModel::selectHadithCollection,
                                                onToggleFavorite = { id -> mainViewModel.toggleFavorite("HADITH", id) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.LEARN) {
                                            LearnIslamScreen(
                                                prefs = prefs,
                                                hifzProgress = hifzProgress,
                                                onOpenSurah = { surahNum ->
                                                    navController.navigate(Routes.surahReader(surahNum)) {
                                                        launchSingleTop = true
                                                    }
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.ZAKAT) {
                                            ZakatScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.MASJIDS) {
                                            MasjidsScreen(
                                                prefs = prefs,
                                                masjidsState = masjidsState,
                                                onLoadMasjids = { includeHalal ->
                                                    exploreViewModel.loadNearbyMasjids(prefs.latitude, prefs.longitude, includeHalal)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.IBADAH) {
                                            IbadahScreen(
                                                prefs = prefs,
                                                todayKey = todayKey,
                                                todayLog = todayLog,
                                                prayerLogs = prayerLogs,
                                                ibadahDays = ibadahDays,
                                                fastingLogs = fastingLogs,
                                                tasbihDailyLogs = tasbihDailyLogs,
                                                streakDays = streakDays,
                                                onUpdateIbadah = { transform -> mainViewModel.updateIbadahDay(todayKey, transform) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.ASK_AI) {
                                            AskAiScreen(
                                                prefs = prefs,
                                                messages = aiMessages,
                                                isStreaming = isAiStreaming,
                                                onAsk = { q -> exploreViewModel.askSaharNoor(q, prefs.language) },
                                                onClearChat = exploreViewModel::clearChat,
                                                onBack = { navController.popBackStack() },
                                                onAskWithLevel = { q, lvl ->
                                                    exploreViewModel.askSaharNoor(q, prefs.language, lvl)
                                                },
                                                onEnableAi = {
                                                    mainViewModel.updatePrefs { it.copy(aiEnabled = true, aiConsentAsked = true) }
                                                },
                                                onFeedback = exploreViewModel::setMessageFeedback,
                                                onOpenSurah = { surahNum ->
                                                    navController.navigate(Routes.surahReader(surahNum)) {
                                                        launchSingleTop = true
                                                    }
                                                },
                                                onNavigate = ::navigateTo,
                                                onStartTasbih = { phrase ->
                                                    val presetMatch = tasbihState.presets.find {
                                                        it.titleEn.contains(phrase, ignoreCase = true) ||
                                                            it.transliteration.contains(phrase, ignoreCase = true)
                                                    }
                                                    if (presetMatch != null) {
                                                        tasbihViewModel.selectZikr(presetMatch.id)
                                                    } else {
                                                        tasbihViewModel.addCustomZikr(phrase, phrase, "From SaharNoor AI", 33, 0xFFD9B45A)
                                                    }
                                                    navigateTo(Routes.TASBIH)
                                                },
                                                smartDuaState = smartDuaState,
                                                weeklyReflectionState = weeklyReflectionState,
                                                studyPlanState = studyPlanState,
                                                onFindSmartDuas = { sit -> exploreViewModel.findMatchingDuas(sit, prefs.language) },
                                                onGenerateWeeklyReflection = {
                                                    val prayers7d = prayerLogs.takeLast(7).sumOf { l ->
                                                        listOf(l.fajr, l.dhuhr, l.asr, l.maghrib, l.isha)
                                                            .count { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
                                                    }
                                                    val tasbih7d = tasbihDailyLogs.takeLast(7).sumOf { it.count.toLong() }
                                                    val pages7d = ibadahDays.takeLast(7).sumOf { it.quranPages }
                                                    exploreViewModel.generateWeeklyReflection(
                                                        prayersLogged7d = prayers7d,
                                                        tasbihTotal7d = tasbih7d,
                                                        quranPagesTotal = pages7d,
                                                        sadaqahCount = sadaqahLogs.size,
                                                        language = prefs.language
                                                    )
                                                },
                                                onGenerateStudyPlan = { goal, mins ->
                                                    exploreViewModel.generateStudyPlan(goal, mins, prefs.language)
                                                },
                                                onSaveGoalsToJournal = { goals ->
                                                    mainViewModel.upsertJournalEntry(
                                                        id = null,
                                                        title = "Weekly Spiritual Goals",
                                                        body = goals.joinToString("\n• ", prefix = "• "),
                                                        tagsCsv = "goals,reflection",
                                                        mood = "Hopeful",
                                                        dateKey = todayKey
                                                    )
                                                },
                                                onApplyKhatamTarget = { days ->
                                                    mainViewModel.updatePrefs { it.copy(khatamDaysTarget = days) }
                                                }
                                            )
                                        }

                                        composable(Routes.BABY_NAMES) {
                                            BabyNamesScreen(
                                                prefs = prefs,
                                                favorites = favorites,
                                                onToggleFavorite = { id -> mainViewModel.toggleFavorite("BABY", id) },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.SETTINGS) {
                                            SettingsScreen(
                                                prefs = prefs,
                                                cityResults = cityResults,
                                                locationBusy = locationBusy,
                                                locationMessage = locationMessage,
                                                onSearchCities = mainViewModel::searchCities,
                                                onSelectCity = mainViewModel::selectCity,
                                                onRequestGps = { mainViewModel.detectGpsLocation(this@MainActivity) },
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onExportJson = mainViewModel::exportBackupJson,
                                                onImportJson = mainViewModel::importBackupJson,
                                                onClearAllData = mainViewModel::clearAllUserData,
                                                onBack = { navController.popBackStack() },
                                                onNavigate = ::navigateTo,
                                                onClearAiHistory = mainViewModel::clearAiHistory
                                            )
                                        }

                                        // === v2.0 ROUTES ===
                                        composable(Routes.ABOUT) {
                                            AboutScreen(
                                                prefs = prefs,
                                                onNavigate = ::navigateTo,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.PERMISSIONS) {
                                            PermissionsCenterScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.CARD_STUDIO) {
                                            CardStudioScreen(
                                                prefs = prefs,
                                                inspirations = inspirations,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.HAJJ_UMRAH) {
                                            HajjUmrahScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.SEERAH) {
                                            SeerahScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.QAIDA) {
                                            NooraniQaidaScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.SADAQAH) {
                                            SadaqahTrackerScreen(
                                                prefs = prefs,
                                                sadaqahLogs = sadaqahLogs,
                                                onAddSadaqah = { amt, curr, cat, note ->
                                                    mainViewModel.addSadaqah(amt, curr, cat, note, todayKey)
                                                },
                                                onDeleteSadaqah = mainViewModel::deleteSadaqah,
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onNavigate = ::navigateTo,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.JOURNAL) {
                                            JournalScreen(
                                                prefs = prefs,
                                                entries = journalEntries,
                                                onUpsertEntry = { id, title, body, tags, mood ->
                                                    mainViewModel.upsertJournalEntry(id, title, body, tags, mood, todayKey)
                                                },
                                                onDeleteEntry = mainViewModel::deleteJournalEntry,
                                                onUpdatePrefs = mainViewModel::updatePrefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.SAKINAH) {
                                            SakinahScreen(
                                                prefs = prefs,
                                                onBack = { navController.popBackStack() }
                                            )
                                        }

                                        composable(Routes.DAILY_QUIZ) {
                                            DailyQuizScreen(
                                                prefs = prefs,
                                                onRecordQuizCompletion = { correct ->
                                                    mainViewModel.recordQuizCompletion(correct, todayKey)
                                                },
                                                onBack = { navController.popBackStack() }
                                            )
                                        }
                                    }

                                    // Offline Banner
                                    AnimatedVisibility(
                                        visible = isOffline,
                                        enter = fadeIn(),
                                        exit = fadeOut(),
                                        modifier = Modifier
                                            .align(Alignment.TopCenter)
                                            .statusBarsPadding()
                                            .padding(top = 6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0xDD1A1F2E)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Default.CloudOff, contentDescription = null, tint = SoftGold, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    S.t("Offline mode • Local cache active", "آف لائن موڈ", prefs.language),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SoftGold
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            if (showSearchSheet) {
                                UniversalSearchSheet(
                                    lang = prefs.language,
                                    onNavigate = { route ->
                                        showSearchSheet = false
                                        navigateTo(route)
                                    },
                                    onDismiss = { showSearchSheet = false }
                                )
                            }

                            if (showAiConsentSheet) {
                                AiConsentSheet(
                                    lang = prefs.language,
                                    onEnableAi = {
                                        mainViewModel.updatePrefs { it.copy(aiEnabled = true, aiConsentAsked = true) }
                                        showAiConsentSheet = false
                                    },
                                    onDecline = {
                                        mainViewModel.updatePrefs { it.copy(aiConsentAsked = true) }
                                        showAiConsentSheet = false
                                    }
                                )
                            }
                        }

                        // Cinematic Opening Overlay
                        AnimatedVisibility(
                            visible = showOpening,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            CinematicOpeningScreen(
                                isReturningLaunch = prefs.hasSeenIntro,
                                period = period,
                                lang = prefs.language,
                                soundEnabled = prefs.tasbihSound,
                                reduceMotion = prefs.reduceMotion,
                                onFinished = {
                                    showOpening = false
                                    if (!prefs.hasSeenIntro) {
                                        mainViewModel.updatePrefs { it.copy(hasSeenIntro = true) }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun calculatePrayerStreak(logs: List<PrayerLogEntity>, todayKey: String): Int {
    val map = logs.associateBy { it.dateKey }
    fun hasAnyPrayer(e: PrayerLogEntity?): Boolean {
        if (e == null) return false
        return listOf(e.fajr, e.dhuhr, e.asr, e.maghrib, e.isha)
            .any { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
    }

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val startCal = Calendar.getInstance()
    runCatching {
        sdf.parse(todayKey)?.let { startCal.time = it }
    }

    var streak = 0
    if (!hasAnyPrayer(map[todayKey])) {
        startCal.add(Calendar.DAY_OF_YEAR, -1)
    }

    for (i in 0..365) {
        val key = sdf.format(startCal.time)
        if (hasAnyPrayer(map[key])) {
            streak++
            startCal.add(Calendar.DAY_OF_YEAR, -1)
        } else {
            break
        }
    }
    return streak
}
