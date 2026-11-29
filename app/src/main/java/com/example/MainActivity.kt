package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.PrayerLogEntity
import com.example.data.model.AppLang
import com.example.data.model.PrayerLogStatus
import com.example.data.model.PrayerName
import com.example.domain.PrayerCalculator
import com.example.ui.components.Routes
import com.example.ui.components.SaharFloatingBottomBar
import com.example.ui.screens.AskAiScreen
import com.example.ui.screens.BabyNamesScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DuasScreen
import com.example.ui.screens.HadithScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IbadahScreen
import com.example.ui.screens.LearnIslamScreen
import com.example.ui.screens.MasjidsScreen
import com.example.ui.screens.MoreHubScreen
import com.example.ui.screens.Names99Screen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.PrayerScreen
import com.example.ui.screens.QiblaScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SurahReaderScreen
import com.example.ui.screens.TasbihScreen
import com.example.ui.screens.ZakatScreen
import com.example.ui.theme.SaharNoorTheme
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

        setContent {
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
            val ibadahDays by mainViewModel.ibadahDays.collectAsStateWithLifecycle()
            val fastingLogs by mainViewModel.fastingLogs.collectAsStateWithLifecycle()
            val favorites by mainViewModel.favorites.collectAsStateWithLifecycle()
            val tasbihDailyLogs by mainViewModel.tasbihDailyLogs.collectAsStateWithLifecycle()

            val tasbihState by tasbihViewModel.uiState.collectAsStateWithLifecycle()
            val tasbihStatesList by tasbihViewModel.allStatesList.collectAsStateWithLifecycle()

            val surahState by quranViewModel.surahState.collectAsStateWithLifecycle()
            val searchResults by quranViewModel.searchResults.collectAsStateWithLifecycle()
            val searchingTranslation by quranViewModel.searchingTranslation.collectAsStateWithLifecycle()
            val ayahNotes by quranViewModel.ayahNotes.collectAsStateWithLifecycle()
            val hifzProgress by quranViewModel.hifzProgress.collectAsStateWithLifecycle()
            val aiExplainState by quranViewModel.aiExplainState.collectAsStateWithLifecycle()

            val hadithList by exploreViewModel.hadithList.collectAsStateWithLifecycle()
            val hadithLoading by exploreViewModel.hadithLoading.collectAsStateWithLifecycle()
            val selectedCollection by exploreViewModel.selectedCollection.collectAsStateWithLifecycle()
            val masjidsState by exploreViewModel.masjidsState.collectAsStateWithLifecycle()
            val aiMessages by exploreViewModel.messages.collectAsStateWithLifecycle()
            val isAiStreaming by exploreViewModel.isAiStreaming.collectAsStateWithLifecycle()

            val audioState by QuranAudioPlayer.state.collectAsStateWithLifecycle()

            LaunchedEffect(prefs.keepScreenAwake) {
                if (prefs.keepScreenAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            val layoutDirection = if (prefs.language == AppLang.UR) LayoutDirection.Rtl else LayoutDirection.Ltr

            SaharNoorTheme(themeMode = prefs.themeMode) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                    if (!prefs.onboardingDone) {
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
                    } else {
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
                        val period = remember(nowMillis, todayPrayers) {
                            todayPrayers?.let { PrayerCalculator.currentPeriod(nowMillis, it) }
                                ?: com.example.data.model.PrayerPeriod.FAJR
                        }
                        val inspirations = remember(todayKey) { mainViewModel.dailyInspirations() }
                        val todayLog = remember(prayerLogs, todayKey) { prayerLogs.find { it.dateKey == todayKey } }
                        val todayIbadah = remember(ibadahDays, todayKey) { ibadahDays.find { it.dateKey == todayKey } }
                        val todayFast = remember(fastingLogs, todayKey) { fastingLogs.find { it.dateKey == todayKey } }
                        val streakDays = remember(prayerLogs, todayKey) { calculatePrayerStreak(prayerLogs, todayKey) }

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

                        Scaffold(
                            bottomBar = {
                                if (showBottomBar) {
                                    SaharFloatingBottomBar(
                                        currentRoute = currentRoute,
                                        lang = prefs.language,
                                        audioState = audioState,
                                        onNavigate = ::navigateTo,
                                        onOpenPlayingSurah = { surahNum ->
                                            navController.navigate(Routes.surahReader(surahNum)) {
                                                launchSingleTop = true
                                            }
                                        }
                                    )
                                }
                            }
                        ) { _ ->
                            Box(modifier = Modifier.fillMaxSize()) {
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
                                            onNavigate = ::navigateTo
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
                                            }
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
                                            onBack = { navController.popBackStack() }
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
                                            onAddCustomZikr = tasbihViewModel::addCustomZikr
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
                                            onNavigate = ::navigateTo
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
                                            onBack = { navController.popBackStack() }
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
                                            onBack = { navController.popBackStack() }
                                        )
                                    }
                                }
                            }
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
    // If today has no logged prayer yet, check starting from yesterday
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
