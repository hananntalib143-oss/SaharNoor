/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.FavoriteEntity
import com.example.data.local.IbadahDayEntity
import com.example.data.local.JamaatTimeEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.model.AdhanTone
import com.example.data.model.AppLang
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.DayPrayerTimes
import com.example.data.model.HighLatRule
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerAlertMode
import com.example.data.model.PrayerLogStatus
import com.example.data.model.PrayerName
import com.example.data.model.UserPreferences
import com.example.data.remote.CitySearchResult
import com.example.data.staticdata.V2ContentData
import com.example.domain.PrayerCalculator
import com.example.i18n.S
import com.example.motion.OdometerText
import com.example.ui.components.CityPickerBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.Routes
import com.example.ui.components.SaharNoorLogoMark
import com.example.ui.theme.AmberWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.utils.SoundEffects
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun PrayerScreen(
    prefs: UserPreferences,
    nowMillis: Long,
    todayPrayers: DayPrayerTimes?,
    weekPrayers: List<DayPrayerTimes>,
    monthPrayers: List<DayPrayerTimes>,
    prayerLogs: List<PrayerLogEntity>,
    todayKey: String,
    cityResults: List<CitySearchResult>,
    locationBusy: Boolean,
    locationMessage: String?,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onRequestGps: () -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onSetPrayerStatus: (String, PrayerName, PrayerLogStatus) -> Unit,
    onAdjustQaza: (String, Int) -> Unit,
    onNavigate: (String) -> Unit,
    // v2.0 Optional Params (backward compatible until MainActivity updated in Phase 4)
    hijri: HijriDateInfo = HijriDateInfo(1, 1, 1447, "Muharram", "محرم", false, 180),
    todayIbadah: IbadahDayEntity? = null,
    jamaatTimes: List<JamaatTimeEntity> = emptyList(),
    favorites: List<FavoriteEntity> = emptyList(),
    onUpsertJamaatTime: (PrayerName, String, Int, Boolean) -> Unit = { _, _, _, _ -> },
    onUpdateIbadah: ((IbadahDayEntity) -> IbadahDayEntity) -> Unit = {},
    onToggleLaylatulQadrNight: (Int) -> Unit = {}
) {
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val ramadanActive = hijri.isRamadan || prefs.previewRamadan
    var viewTab by remember { mutableIntStateOf(0) } // 0=Day, 1=Week, 2=30 Days, 3=Tracker, 4=Ramadan
    var showCitySheet by remember { mutableStateOf(false) }
    var showConfigSheet by remember { mutableStateOf(false) }
    var showJamaatSheet by remember { mutableStateOf(false) }
    var showSunnahSheet by remember { mutableStateOf(false) }
    var adhanOverlayPrayer by remember { mutableStateOf<PrayerName?>(null) }

    val tz = TimeZone.getTimeZone(prefs.timeZoneId)
    val isFriday = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        .get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY

    val todayLog = prayerLogs.find { it.dateKey == todayKey }
    val totalQaza = prayerLogs.sumOf { it.qazaCounted }
    val jamaatMap = remember(jamaatTimes) { jamaatTimes.associateBy { it.prayerName } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        S.t("Prayer Times", "اوقاتِ نماز", lang),
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp
                    )
                    Text(
                        "${prefs.cityName} • ${if (lang == AppLang.UR || lang == AppLang.AR) prefs.calcMethod.ur else prefs.calcMethod.en}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = sahar.subtleText
                    )
                }
                Row {
                    IconButton(
                        onClick = { showCitySheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("prayer_city_button")
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = "City", tint = sahar.goldAccent)
                    }
                    IconButton(
                        onClick = { showJamaatSheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("prayer_jamaat_button")
                    ) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Jamaat Times", tint = sahar.goldAccent)
                    }
                    IconButton(
                        onClick = { adhanOverlayPrayer = PrayerName.FAJR },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("prayer_adhan_overlay_button")
                    ) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = "Preview Adhan Overlay", tint = sahar.goldAccent)
                    }
                    IconButton(
                        onClick = { showConfigSheet = true },
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("prayer_config_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Method & Adhan", tint = sahar.goldAccent)
                    }
                }
            }
        }

        // View Mode Chips: Day / Week / 30 Days / Tracker (+ Ramadan 2.0 when active)
        item {
            val tabs = buildList {
                add(0 to S.t("Day", "آج", lang))
                add(1 to S.t("Week", "ہفتہ", lang))
                add(2 to S.t("30 Days", "۳۰ دن", lang))
                add(3 to S.t("Tracker", "ٹریکنگ", lang))
                if (ramadanActive) add(4 to S.t("Ramadan", "رمضان", lang))
            }
            LazyRow(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tabs) { (idx, label) ->
                    FilterChip(
                        selected = viewTab == idx,
                        onClick = { viewTab = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("prayer_tab_$idx")
                    )
                }
            }
        }

        // Friday Jumu'ah Banner
        if (isFriday) {
            item {
                GlassCard(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth(),
                    onClick = { onNavigate(Routes.surahReader(18)) }
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = sahar.goldAccent)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                S.t("Jumu'ah Mubarak! Recite Surah Al-Kahf", "جمعہ مبارک! سورۃ الکہف کی تلاوت کریں", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Text(
                                S.t("Send abundant Durood upon Prophet Muhammad ﷺ today.", "آج کثرت سے درود شریف پڑھیں۔", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }
            }
        }

        when (viewTab) {
            0 -> if (todayPrayers != null) {
                val prayers = listOf(
                    PrayerName.FAJR to todayPrayers.fajr,
                    PrayerName.SUNRISE to todayPrayers.sunrise,
                    PrayerName.DHUHR to todayPrayers.dhuhr,
                    PrayerName.ASR to todayPrayers.asr,
                    PrayerName.MAGHRIB to todayPrayers.maghrib,
                    PrayerName.ISHA to todayPrayers.isha
                )
                items(prayers) { (pName, ms) ->
                    val alertMode = prefs.prayerAlerts[pName] ?: PrayerAlertMode.NOTIFICATION
                    val jamaat = jamaatMap[pName.name]?.takeIf { it.enabled && it.iqamahTime24.isNotBlank() }
                    val statusStr = when (pName) {
                        PrayerName.FAJR -> todayLog?.fajr
                        PrayerName.DHUHR -> todayLog?.dhuhr
                        PrayerName.ASR -> todayLog?.asr
                        PrayerName.MAGHRIB -> todayLog?.maghrib
                        PrayerName.ISHA -> todayLog?.isha
                        PrayerName.SUNRISE -> null
                    }
                    val status = runCatching { PrayerLogStatus.valueOf(statusStr ?: "NONE") }
                        .getOrDefault(PrayerLogStatus.NONE)

                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = S.prayerLabel(pName, lang, isFriday),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = PrayerCalculator.formatTime(ms, prefs.timeZoneId, prefs.use24Hour),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = sahar.goldAccent
                                )
                                if (jamaat != null && pName != PrayerName.SUNRISE) {
                                    Text(
                                        text = S.t(
                                            "Iqamah: ${jamaat.iqamahTime24} • -${jamaat.remindMinutesBefore}m",
                                            "جماعت: ${jamaat.iqamahTime24} • -${jamaat.remindMinutesBefore} منٹ",
                                            lang
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sahar.emeraldGlow
                                    )
                                }
                            }
                            if (pName != PrayerName.SUNRISE) {
                                // Tracker Status Pill (cycles NONE -> ON_TIME -> LATE -> MISSED)
                                val (lbl, bgCol) = when (status) {
                                    PrayerLogStatus.ON_TIME -> S.t("On Time", "وقت پر", lang) to DeepEmerald
                                    PrayerLogStatus.LATE -> S.t("Late", "قضا/دیر", lang) to AmberWarm.copy(alpha = 0.7f)
                                    PrayerLogStatus.MISSED -> S.t("Missed", "فوت", lang) to CrimsonSoft.copy(alpha = 0.7f)
                                    PrayerLogStatus.NONE -> S.t("Mark", "درج کریں", lang) to MaterialTheme.colorScheme.surfaceVariant
                                }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = bgCol,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable {
                                            val next = when (status) {
                                                PrayerLogStatus.NONE -> PrayerLogStatus.ON_TIME
                                                PrayerLogStatus.ON_TIME -> PrayerLogStatus.LATE
                                                PrayerLogStatus.LATE -> PrayerLogStatus.MISSED
                                                PrayerLogStatus.MISSED -> PrayerLogStatus.NONE
                                            }
                                            onSetPrayerStatus(todayKey, pName, next)
                                        }
                                        .testTag("prayer_mark_${pName.name.lowercase()}")
                                ) {
                                    Text(
                                        text = lbl,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (status == PrayerLogStatus.NONE) MaterialTheme.colorScheme.onSurface else Ivory,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }

                                Spacer(Modifier.width(6.dp))
                                // Alert Toggle: Adhan -> Notification -> Silent
                                IconButton(
                                    onClick = {
                                        val nextMode = when (alertMode) {
                                            PrayerAlertMode.ADHAN -> PrayerAlertMode.NOTIFICATION
                                            PrayerAlertMode.NOTIFICATION -> PrayerAlertMode.SILENT
                                            PrayerAlertMode.SILENT -> PrayerAlertMode.ADHAN
                                        }
                                        onUpdatePrefs {
                                            it.copy(prayerAlerts = it.prayerAlerts + (pName to nextMode))
                                        }
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = when (alertMode) {
                                            PrayerAlertMode.ADHAN -> Icons.Default.VolumeUp
                                            PrayerAlertMode.NOTIFICATION -> Icons.Default.Notifications
                                            PrayerAlertMode.SILENT -> Icons.Default.NotificationsOff
                                        },
                                        contentDescription = "Alert mode",
                                        tint = if (alertMode == PrayerAlertMode.SILENT) sahar.subtleText else sahar.goldAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Sunnah / Night Times (Imsak, Ishraq/Duha, Islamic Midnight, Tahajjud Last Third)
                item {
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                S.t("Additional & Night Times", "اضافی و تہجد کے اوقات", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            ExtraTimeRow(S.t("Imsak (Pre-Dawn)", "امساک / سحری ختم", lang), PrayerCalculator.formatTime(todayPrayers.imsak, prefs.timeZoneId, prefs.use24Hour))
                            ExtraTimeRow(S.t("Ishraq / Duha", "اشراق و چاشت", lang), PrayerCalculator.formatTime(todayPrayers.ishraq, prefs.timeZoneId, prefs.use24Hour))
                            ExtraTimeRow(S.t("Islamic Midnight", "نصف شب (شرعی)", lang), PrayerCalculator.formatTime(todayPrayers.midnight, prefs.timeZoneId, prefs.use24Hour))
                            ExtraTimeRow(S.t("Tahajjud (Last 3rd)", "تہجد (آخری تہائی)", lang), PrayerCalculator.formatTime(todayPrayers.tahajjud, prefs.timeZoneId, prefs.use24Hour))

                            if (prefs.showMakruh) {
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = AmberWarm, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        S.t("Makruh windows (approx.):", "مکروہ اوقات (تخمیناً):", lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AmberWarm
                                    )
                                }
                                todayPrayers.makruhWindows.forEach { (s, e) ->
                                    Text(
                                        "• ${PrayerCalculator.formatTime(s, prefs.timeZoneId, prefs.use24Hour)} – ${PrayerCalculator.formatTime(e, prefs.timeZoneId, prefs.use24Hour)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = sahar.subtleText
                                    )
                                }
                            }
                        }
                    }
                }

                // Jamaat Times + Sunnah/Nafl Guide + Full-Screen Adhan Overlay Quick Row
                item {
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                S.t("Jamaat, Sunnah & Adhan Tools", "جماعت، سنن اور اذان کے فیچرز", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { showJamaatSheet = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("prayer_open_jamaat_btn")
                                ) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Iqamah", "جماعت", lang), maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { showSunnahSheet = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("prayer_open_sunnah_btn")
                                ) {
                                    Icon(Icons.Default.NightsStay, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Sunnah Guide", "سنن و نوافل", lang), maxLines = 1)
                                }
                            }
                            Button(
                                onClick = { adhanOverlayPrayer = PrayerName.MAGHRIB },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("prayer_test_adhan_btn"),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(S.t("Preview Full-Screen Adhan Overlay", "اذان الرٹ اسکرین دیکھیں", lang))
                            }
                        }
                    }
                }
            }

            1 -> items(weekPrayers) { day ->
                TimetableRowCard(day, prefs)
            }

            2 -> items(monthPrayers) { day ->
                TimetableRowCard(day, prefs)
            }

            3 -> {
                // Qaza Counter
                item {
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                S.t("Qaza (Missed Prayers) Counter", "قضا نمازوں کا حساب", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OdometerText(
                                    valueText = "$totalQaza",
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 36.sp
                                    ),
                                    color = sahar.goldAccent
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { onAdjustQaza(todayKey, -1) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Remove, contentDescription = "Decrease Qaza")
                                        }
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = DeepEmerald,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { onAdjustQaza(todayKey, 1) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Add, contentDescription = "Add Qaza", tint = Ivory)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 28-Day Prayer Consistency Heatmap
                item {
                    val logMap = remember(prayerLogs) { prayerLogs.associateBy { it.dateKey } }
                    val last28Keys = remember(todayKey) {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        val cal = Calendar.getInstance()
                        runCatching { sdf.parse(todayKey)?.let { cal.time = it } }
                        (27 downTo 0).map { daysAgo ->
                            (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
                                .let { sdf.format(it.time) }
                        }
                    }
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                S.t("28-Day Prayer Consistency Heatmap", "۲۸ دن کی نماز پابندی کا نقشہ", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (row in 0 until 4) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        for (col in 0 until 7) {
                                            val k = last28Keys[row * 7 + col]
                                            val log = logMap[k]
                                            val count = if (log == null) 0 else {
                                                listOf(log.fajr, log.dhuhr, log.asr, log.maghrib, log.isha)
                                                    .count { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
                                            }
                                            val cellColor = when (count) {
                                                0 -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                1, 2 -> DeepEmerald.copy(alpha = 0.45f)
                                                3, 4 -> EmeraldGlow.copy(alpha = 0.68f)
                                                else -> Gold
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(26.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(cellColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (count > 0) {
                                                    Text(
                                                        "$count",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (count >= 5) Midnight else Ivory
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Text(
                                S.t("Gold = all 5 prayers • Green = partial • Grey = not logged", "سنہرا = پانچوں نمازیں • سبز = جزوی • سرمئی = غیر درج", lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = sahar.subtleText
                            )
                        }
                    }
                }

                // Weekly Bar Chart
                item {
                    val last7 = prayerLogs.take(7).reversed()
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                S.t("Recent Prayer Completion", "حالیہ نمازوں کی پابندی", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Spacer(Modifier.height(12.dp))
                            if (last7.isEmpty()) {
                                Text(
                                    S.t("Tap prayers in Day view to track your daily consistency.", "روزانہ کا ریکارڈ دیکھنے کے لیے نمازوں پر نشان لگائیں۔", lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                            } else {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(120.dp)
                                ) {
                                    val slot = size.width / last7.size.coerceAtLeast(1)
                                    val bw = (slot * 0.52f).coerceAtLeast(14f)
                                    last7.forEachIndexed { idx, log ->
                                        val count = listOf(log.fajr, log.dhuhr, log.asr, log.maghrib, log.isha)
                                            .count { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
                                        val frac = count / 5f
                                        val bh = (size.height * 0.85f * frac).coerceAtLeast(6f)
                                        drawRoundRect(
                                            brush = Brush.verticalGradient(listOf(SoftGold, EmeraldGlow)),
                                            topLeft = Offset(idx * slot + (slot - bw) / 2f, size.height - bh),
                                            size = Size(bw, bh),
                                            cornerRadius = CornerRadius(10f, 10f)
                                        )
                                    }
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                    last7.forEach { l ->
                                        Text(l.dateKey.takeLast(5), style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                // RAMADAN MODE 2.0
                if (todayPrayers != null) {
                    val isPreFajr = nowMillis < todayPrayers.imsak
                    val isFastingWindow = nowMillis in todayPrayers.imsak..todayPrayers.maghrib
                    val targetMs = when {
                        isPreFajr -> todayPrayers.imsak
                        isFastingWindow -> todayPrayers.maghrib
                        else -> todayPrayers.imsak + 86_400_000L
                    }
                    val targetTitle = when {
                        isPreFajr -> S.t("Sehri (Imsak) Ends In", "سحری ختم ہونے میں باقی وقت", lang)
                        isFastingWindow -> S.t("Iftar (Maghrib) Countdown", "افطار کا کاؤنٹ ڈاؤن", lang)
                        else -> S.t("Next Sehri Countdown", "اگلی سحری کا وقت", lang)
                    }
                    item {
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    S.t("Ramadan Mubarak • ${hijri.day} ${hijri.monthNameEn}", "رمضان مبارک • ${hijri.day} ${hijri.monthNameUr}", lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sahar.emeraldGlow
                                )
                                Text(targetTitle, style = MaterialTheme.typography.titleMedium)
                                OdometerText(
                                    valueText = PrayerCalculator.formatCountdown(targetMs - nowMillis),
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 40.sp
                                    ),
                                    color = sahar.goldAccent
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        "${S.t("Imsak", "سحری", lang)}: ${PrayerCalculator.formatTime(todayPrayers.imsak, prefs.timeZoneId, prefs.use24Hour)}",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        "${S.t("Iftar", "افطار", lang)}: ${PrayerCalculator.formatTime(todayPrayers.maghrib, prefs.timeZoneId, prefs.use24Hour)}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = sahar.goldAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Tarawih + Khatam Quick Link
                item {
                    var tarawihRakats by remember { mutableIntStateOf(20) }
                    val tarawihDone = todayIbadah?.tahajjudDone == true
                    val khatamFrac = (prefs.khatamPagesRead / 604f).coerceIn(0f, 1f)
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                S.t("Tarawih & Qur'an Khatam", "تراویح اور ختمِ قرآن", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(8, 20).forEach { r ->
                                        FilterChip(
                                            selected = tarawihRakats == r,
                                            onClick = { tarawihRakats = r },
                                            label = { Text("$r Rakats") }
                                        )
                                    }
                                }
                                FilterChip(
                                    selected = tarawihDone,
                                    onClick = { onUpdateIbadah { it.copy(tahajjudDone = !it.tahajjudDone) } },
                                    label = {
                                        Text(if (tarawihDone) S.t("Tarawih ✓", "تراویح مکمل ✓", lang) else S.t("Mark Tarawih", "تراویح درج کریں", lang))
                                    }
                                )
                            }
                            LinearProgressIndicator(
                                progress = { khatamFrac },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = sahar.emeraldGlow
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${prefs.khatamPagesRead}/604 pages", style = MaterialTheme.typography.bodyMedium, color = sahar.subtleText)
                                OutlinedButton(onClick = { onNavigate(Routes.QURAN) }) {
                                    Text(S.t("Open Qur'an", "قرآن کھولیں", lang))
                                }
                            }
                        }
                    }
                }

                // Laylatul Qadr Odd Nights Checklist & I'tikaf Guide
                item {
                    val oddNights = listOf(21, 23, 25, 27, 29)
                    val checkedSet = remember(favorites) {
                        favorites.filter { it.category == "LQ_NIGHT" }.map { it.itemId }.toSet()
                    }
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                S.t("Last 10 Nights: Laylatul Qadr & I'tikaf", "آخری عشرہ: شبِ قدر اور اعتکاف", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Text(
                                S.t("Dua: Allahumma innaka 'afuwwun tuhibbul-'afwa fa'fu 'anni", "دعا: اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.emeraldGlow
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                oddNights.forEach { n ->
                                    val checked = checkedSet.contains(n.toString())
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (checked) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onToggleLaylatulQadrNight(n) }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                                contentDescription = null,
                                                tint = if (checked) Gold else sahar.subtleText,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text("${n}th", style = MaterialTheme.typography.labelLarge, color = if (checked) Ivory else MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                }
                            }
                            Text(
                                S.t(
                                    "I'tikaf Guide: Enter the masjid before sunset on 20th Ramadan with sincere niyyah, remain in worship, avoid unnecessary speech, and leave only for essential needs.",
                                    "اعتکاف کا خلاصہ: ۲۰ رمضان کو غروبِ آفتاب سے قبل مسجد میں نیتِ اعتکاف کے ساتھ داخل ہوں، ذکر و تلاوت میں مشغول رہیں اور صرف شرعی و طبعی حاجت کے لیے باہر نکلیں۔",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }

                // 30-Day Sehri & Iftar Timetable
                item {
                    Text(
                        S.t("30-Day Sehri & Iftar Schedule", "۳۰ دن کا سحر و افطار کیلنڈر", lang),
                        style = MaterialTheme.typography.titleMedium,
                        color = sahar.goldAccent,
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    )
                }
                items(monthPrayers) { day ->
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth(),
                        cornerRadius = 16.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(day.dateKey, style = MaterialTheme.typography.labelLarge)
                            Text(
                                "${S.t("Sehri", "سحری", lang)}: ${PrayerCalculator.formatTime(day.imsak, prefs.timeZoneId, prefs.use24Hour)}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "${S.t("Iftar", "افطار", lang)}: ${PrayerCalculator.formatTime(day.maghrib, prefs.timeZoneId, prefs.use24Hour)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.goldAccent
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCitySheet) {
        CityPickerBottomSheet(
            lang = lang,
            results = cityResults,
            busy = locationBusy,
            message = locationMessage,
            onSearch = onSearchCities,
            onSelectCity = onSelectCity,
            onRequestGps = onRequestGps,
            onDismiss = { showCitySheet = false }
        )
    }

    if (showConfigSheet) {
        PrayerConfigSheet(
            prefs = prefs,
            onUpdatePrefs = onUpdatePrefs,
            onDismiss = { showConfigSheet = false }
        )
    }

    if (showJamaatSheet) {
        JamaatTimesSheet(
            lang = lang,
            jamaatTimes = jamaatTimes,
            onSave = onUpsertJamaatTime,
            onDismiss = { showJamaatSheet = false }
        )
    }

    if (showSunnahSheet) {
        SunnahNaflGuideSheet(
            lang = lang,
            onDismiss = { showSunnahSheet = false }
        )
    }

    adhanOverlayPrayer?.let { p ->
        FullScreenAdhanOverlayDialog(
            prayer = p,
            prefs = prefs,
            onDismiss = { adhanOverlayPrayer = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JamaatTimesSheet(
    lang: AppLang,
    jamaatTimes: List<JamaatTimeEntity>,
    onSave: (PrayerName, String, Int, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val sahar = LocalSaharColors.current
    val fardPrayers = listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA)
    val map = remember(jamaatTimes) { jamaatTimes.associateBy { it.prayerName } }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                S.t("Jamaat / Iqamah Times", "مسجد کی جماعت کے اوقات", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Text(
                S.t("Set your local Masjid Iqamah times and pre-Jamaat reminder.", "اپنی قریبی مسجد کی جماعت کا وقت اور یاددہانی سیٹ کریں۔", lang),
                style = MaterialTheme.typography.bodyMedium,
                color = sahar.subtleText
            )
            fardPrayers.forEach { p ->
                val cur = map[p.name]
                var timeText by remember(p, cur) { mutableStateOf(cur?.iqamahTime24 ?: "") }
                var remindMins by remember(p, cur) { mutableIntStateOf(cur?.remindMinutesBefore ?: 10) }
                var enabled by remember(p, cur) { mutableStateOf(cur?.enabled ?: false) }

                GlassCard(cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(S.prayerLabel(p, lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            Switch(
                                checked = enabled,
                                onCheckedChange = { v ->
                                    enabled = v
                                    onSave(p, timeText.ifBlank { "13:30" }, remindMins, v)
                                }
                            )
                        }
                        OutlinedTextField(
                            value = timeText,
                            onValueChange = { timeText = it },
                            label = { Text(S.t("Iqamah Time (e.g. 05:30 or 1:30 PM)", "وقتِ جماعت", lang)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(5, 10, 15).forEach { m ->
                                    FilterChip(
                                        selected = remindMins == m,
                                        onClick = { remindMins = m },
                                        label = { Text("-${m}m") }
                                    )
                                }
                            }
                            Button(
                                onClick = {
                                    enabled = true
                                    onSave(p, timeText.ifBlank { "13:30" }, remindMins, true)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                            ) {
                                Text(S.save(lang))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SunnahNaflGuideSheet(
    lang: AppLang,
    onDismiss: () -> Unit
) {
    val sahar = LocalSaharColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                S.t("Sunnah & Nafl Prayer Guide", "سنن اور نوافل کی رہنمائی", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            V2ContentData.sunnahNaflGuides.forEach { g ->
                GlassCard(cornerRadius = 18.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                S.t(g.titleEn, g.titleUr, lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Text(g.rakats, style = MaterialTheme.typography.labelLarge, color = sahar.emeraldGlow)
                        }
                        Text(S.t(g.timingEn, g.timingUr, lang), style = MaterialTheme.typography.bodyMedium)
                        Text(g.reference, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun FullScreenAdhanOverlayDialog(
    prayer: PrayerName,
    prefs: UserPreferences,
    onDismiss: () -> Unit
) {
    val lang = prefs.language
    LaunchedEffect(prayer) {
        SoundEffects.playAdhanChime(prefs.adhanTone, prefs.adhanVolume)
    }

    val pulse = rememberInfiniteTransition(label = "adhanPulse").animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Midnight, DeepEmerald.copy(alpha = 0.85f), Midnight)))
                .padding(28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(160.dp)) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Gold.copy(alpha = 0.25f),
                            radius = size.minDimension * 0.44f * pulse.value
                        )
                    }
                    SaharNoorLogoMark(modifier = Modifier.size(104.dp), raysProgress = 1f)
                }

                Text(
                    "اللَّهُ أَكْبَرُ • اللَّهُ أَكْبَرُ",
                    fontSize = 26.sp,
                    color = SoftGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    S.t(
                        "Time for ${S.prayerLabel(prayer, lang)}",
                        "${S.prayerLabel(prayer, lang)} کا وقت ہو گیا ہے",
                        lang
                    ),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = Ivory,
                    textAlign = TextAlign.Center
                )
                Text(
                    prefs.cityName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Ivory.copy(alpha = 0.78f)
                )

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(52.dp)
                        .testTag("adhan_overlay_dismiss_button"),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight)
                ) {
                    Text(
                        S.t("Stop Chime & Dismiss", "بند کریں", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtraTimeRow(label: String, value: String) {
    val sahar = LocalSaharColors.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = sahar.subtleText)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TimetableRowCard(day: DayPrayerTimes, prefs: UserPreferences) {
    val sahar = LocalSaharColors.current
    val tz = prefs.timeZoneId
    val h24 = prefs.use24Hour
    GlassCard(
        modifier = Modifier
            .widthIn(max = 540.dp)
            .fillMaxWidth(),
        cornerRadius = 18.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(day.dateKey, style = MaterialTheme.typography.labelLarge, color = sahar.goldAccent)
            Spacer(Modifier.height(6.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                MiniTime("Fajr", PrayerCalculator.formatTime(day.fajr, tz, h24))
                MiniTime("Dhuhr", PrayerCalculator.formatTime(day.dhuhr, tz, h24))
                MiniTime("Asr", PrayerCalculator.formatTime(day.asr, tz, h24))
                MiniTime("Maghrib", PrayerCalculator.formatTime(day.maghrib, tz, h24))
                MiniTime("Isha", PrayerCalculator.formatTime(day.isha, tz, h24))
            }
        }
    }
}

@Composable
private fun MiniTime(label: String, time: String) {
    val sahar = LocalSaharColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
        Text(time, style = MaterialTheme.typography.labelLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrayerConfigSheet(
    prefs: UserPreferences,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = prefs.language
    val sahar = LocalSaharColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                S.t("Calculation & Adhan Settings", "اوقات اور اذان کی ترتیبات", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )

            Text(S.t("Calculation Method", "حساب کا طریقہ", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
            CalcMethod.entries.forEach { method ->
                val selected = prefs.calcMethod == method
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) DeepEmerald.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { onUpdatePrefs { it.copy(calcMethod = method) } }
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(if (lang == AppLang.UR || lang == AppLang.AR) method.ur else method.en, style = MaterialTheme.typography.bodyMedium)
                    if (selected) Text("✓", color = sahar.emeraldGlow, fontWeight = FontWeight.Bold)
                }
            }

            Text(S.t("Asr Juristic School", "فقہِ عصر", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AsrSchool.entries.forEach { school ->
                    FilterChip(
                        selected = prefs.asrSchool == school,
                        onClick = { onUpdatePrefs { it.copy(asrSchool = school) } },
                        label = { Text(if (lang == AppLang.UR || lang == AppLang.AR) school.ur else school.en, fontSize = 12.sp) }
                    )
                }
            }

            Text(S.t("High Latitude Rule", "بلند عرض البلد کا اصول", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                HighLatRule.entries.forEach { rule ->
                    FilterChip(
                        selected = prefs.highLatRule == rule,
                        onClick = { onUpdatePrefs { it.copy(highLatRule = rule) } },
                        label = { Text(if (lang == AppLang.UR || lang == AppLang.AR) rule.ur else rule.en, fontSize = 11.sp) }
                    )
                }
            }

            Text(S.t("Adhan Tone & Volume", "اذان کی دھن اور آواز", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
            AdhanTone.entries.forEach { tone ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onUpdatePrefs { it.copy(adhanTone = tone) } }
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (lang == AppLang.UR || lang == AppLang.AR) tone.ur else tone.en,
                        modifier = Modifier.weight(1f),
                        color = if (prefs.adhanTone == tone) sahar.goldAccent else MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { SoundEffects.playAdhanChime(tone, prefs.adhanVolume) }) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Preview Adhan", tint = sahar.goldAccent)
                    }
                }
            }

            Slider(
                value = prefs.adhanVolume,
                onValueChange = { v -> onUpdatePrefs { it.copy(adhanVolume = v) } },
                valueRange = 0.1f..1f
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(S.t("Show Approx. Makruh Times", "مکروہ اوقات دکھائیں", lang))
                Switch(checked = prefs.showMakruh, onCheckedChange = { v -> onUpdatePrefs { it.copy(showMakruh = v) } })
            }

            // Per-prayer minute adjustments
            Text(S.t("Minute Offsets (+/-)", "منٹوں کی درستگی", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
            listOf(PrayerName.FAJR, PrayerName.DHUHR, PrayerName.ASR, PrayerName.MAGHRIB, PrayerName.ISHA).forEach { p ->
                val cur = prefs.prayerOffsets[p] ?: 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(S.prayerLabel(p, lang))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = {
                            onUpdatePrefs { it.copy(prayerOffsets = it.prayerOffsets + (p to (cur - 1))) }
                        }) {
                            Icon(Icons.Default.Remove, contentDescription = "Minus 1 minute")
                        }
                        Text("${if (cur > 0) "+" else ""}$cur m", modifier = Modifier.width(46.dp))
                        IconButton(onClick = {
                            onUpdatePrefs { it.copy(prayerOffsets = it.prayerOffsets + (p to (cur + 1))) }
                        }) {
                            Icon(Icons.Default.Add, contentDescription = "Plus 1 minute")
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
