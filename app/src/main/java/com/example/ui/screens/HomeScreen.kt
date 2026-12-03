/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FastingLogEntity
import com.example.data.local.IbadahDayEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.model.AppLang
import com.example.data.model.DailyInspirations
import com.example.data.model.DayPrayerTimes
import com.example.data.model.HijriDateInfo
import com.example.data.model.PrayerLogStatus
import com.example.data.model.PrayerName
import com.example.data.model.PrayerPeriod
import com.example.data.model.UserPreferences
import com.example.data.remote.CitySearchResult
import com.example.data.staticdata.SurahListData
import com.example.data.staticdata.V2ContentData
import com.example.domain.MoonPhaseUtil
import com.example.domain.PrayerCalculator
import com.example.i18n.S
import com.example.motion.OdometerText
import com.example.motion.saharPressScale
import com.example.ui.components.ArabicText
import com.example.ui.components.CityPickerBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.LivingSkyHeroBackground
import com.example.ui.components.Routes
import com.example.ui.components.SaharNoorLogoMark
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold
import com.example.utils.ShareCardGenerator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class QuickAction(
    val titleEn: String,
    val titleUr: String,
    val icon: ImageVector,
    val route: String,
    val tag: String
)

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    nowMillis: Long,
    todayPrayers: DayPrayerTimes?,
    tomorrowPrayers: DayPrayerTimes?,
    hijri: HijriDateInfo,
    period: PrayerPeriod,
    inspirations: DailyInspirations,
    todayLog: PrayerLogEntity?,
    todayIbadah: IbadahDayEntity?,
    todayFast: FastingLogEntity?,
    prayerStreakDays: Int,
    cityResults: List<CitySearchResult>,
    locationBusy: Boolean,
    locationMessage: String?,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onRequestGps: () -> Unit,
    onTogglePrayerPrayed: (PrayerName) -> Unit,
    onToggleRamadanFast: () -> Unit,
    onNavigate: (String) -> Unit,
    todayTasbihTotal: Int = 0,
    todayDateKey: String = "",
    onOpenSearch: () -> Unit = {},
    onToggleDailyAmal: (String) -> Unit = {},
    onToggleWidgetVisible: (String) -> Unit = {},
    onMoveWidget: (String, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var showCitySheet by remember { mutableStateOf(false) }
    var showBentoSheet by remember { mutableStateOf(false) }

    val tz = TimeZone.getTimeZone(prefs.timeZoneId)
    val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
    val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val gregFormatted = SimpleDateFormat("EEE, d MMM yyyy", Locale.US).apply { timeZone = tz }.format(Date(nowMillis))
    val moonInfo = remember(nowMillis / 3_600_000L) { MoonPhaseUtil.compute(nowMillis) }

    val hiddenWidgets = remember(prefs.hiddenHomeWidgetsCsv) {
        prefs.hiddenHomeWidgetsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val widgetOrder = remember(prefs.homeWidgetOrderCsv) {
        prefs.homeWidgetOrderCsv.split(",").filter { it.isNotBlank() }.ifEmpty {
            listOf("next_prayer", "right_now", "noor_garden", "daily_amal", "moon_phase", "continue_reading", "mini_tasbih", "daily_ayah", "ibadah_streak")
        }
    }

    val completedAmalSet = remember(prefs.completedAmalIdsCsv, prefs.dailyAmalDateKey, todayDateKey) {
        if (todayDateKey.isBlank() || prefs.dailyAmalDateKey == todayDateKey) {
            prefs.completedAmalIdsCsv.split(",").filter { it.isNotBlank() }.toSet()
        } else {
            emptySet()
        }
    }

    val dailyAmalRotated = remember(cal.get(Calendar.DAY_OF_YEAR)) {
        val list = V2ContentData.dailyAmalList
        val start = cal.get(Calendar.DAY_OF_YEAR) % list.size
        List(3) { i -> list[(start + i) % list.size] }
    }

    val prayedCount = listOfNotNull(
        todayLog?.fajr, todayLog?.dhuhr, todayLog?.asr, todayLog?.maghrib, todayLog?.isha
    ).count { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
    val adhkarDone = (if (todayIbadah?.morningAdhkarDone == true) 1 else 0) +
        (if (todayIbadah?.eveningAdhkarDone == true) 1 else 0)
    val quranPages = todayIbadah?.quranPages ?: 0
    val ibadahRaw = prayedCount + adhkarDone + (if (quranPages > 0) 1 else 0) +
        (if (todayFast != null || todayIbadah?.fastingDone == true) 1 else 0) + completedAmalSet.size.coerceAtMost(2)
    val gardenStage = (ibadahRaw.coerceIn(0, 10) * 7 / 10).coerceIn(1, 7)

    val quickActions = listOf(
        QuickAction("Tasbih", "تسبیح", Icons.Default.TouchApp, Routes.TASBIH, "qa_tasbih"),
        QuickAction("Quran", "قرآن", Icons.Default.MenuBook, Routes.QURAN, "qa_quran"),
        QuickAction("Duas", "دعائیں", Icons.Default.Favorite, Routes.DUAS, "qa_duas"),
        QuickAction("Qibla", "قبلہ", Icons.Default.Explore, Routes.QIBLA, "qa_qibla"),
        QuickAction("Sakinah", "سکینہ", Icons.Default.Spa, Routes.SAKINAH, "qa_sakinah"),
        QuickAction("Cards", "کارڈز", Icons.Default.Palette, Routes.CARD_STUDIO, "qa_cards"),
        QuickAction("Calendar", "کیلنڈر", Icons.Default.CalendarMonth, Routes.CALENDAR, "qa_calendar"),
        QuickAction("Hadith", "حدیث", Icons.Default.Bookmark, Routes.HADITH, "qa_hadith")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Greeting + Date + Search + Bento + City Pill
        item {
            Column(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        SaharNoorLogoMark(modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = S.assalamuAlaikum(prefs.userName, lang),
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${hijri.day} ${S.hijriMonthName(hijri.month, lang)} ${hijri.year} AH • $gregFormatted",
                                style = MaterialTheme.typography.bodySmall,
                                color = sahar.subtleText
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier.size(44.dp).testTag("home_search_btn")
                        ) {
                            Icon(Icons.Default.Search, contentDescription = S.search(lang), tint = sahar.goldAccent)
                        }
                        IconButton(
                            onClick = { showBentoSheet = true },
                            modifier = Modifier.size(44.dp).testTag("home_customize_btn")
                        ) {
                            Icon(Icons.Default.DashboardCustomize, contentDescription = "Customize Home", tint = sahar.goldAccent)
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = sahar.glassSurface,
                    border = BorderStroke(1.dp, sahar.glassBorder),
                    modifier = Modifier
                        .clickable { showCitySheet = true }
                        .testTag("home_city_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.LocationOn, contentDescription = "City", tint = sahar.goldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = prefs.cityName,
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Ordered Customizable Bento Widgets
        widgetOrder.filter { it !in hiddenWidgets }.forEach { widgetId ->
            when (widgetId) {
                "next_prayer" -> if (todayPrayers != null && tomorrowPrayers != null) {
                    item(key = "w_next_prayer") {
                        val (nextName, nextTimeMs, prevMs) = PrayerCalculator.nextPrayerInfo(nowMillis, todayPrayers, tomorrowPrayers)
                        val diffMs = (nextTimeMs - nowMillis).coerceAtLeast(0L)
                        val totalSpan = (nextTimeMs - prevMs).coerceAtLeast(1L)
                        val progress by animateFloatAsState(
                            targetValue = (1f - (diffMs.toFloat() / totalSpan.toFloat())).coerceIn(0.04f, 1f),
                            animationSpec = tween(if (sahar.reduceMotion) 80 else 600),
                            label = "prayerRing"
                        )
                        val nextLabel = S.prayerLabel(nextName, lang, isFriday)
                        val nextFormatted = PrayerCalculator.formatTime(nextTimeMs, prefs.timeZoneId, prefs.use24Hour)
                        val countdown = PrayerCalculator.formatCountdown(diffMs)

                        // Daylight / Nighttime progress for Sun/Moon Arc
                        val dayProgress = if (nowMillis in todayPrayers.sunrise..todayPrayers.maghrib) {
                            ((nowMillis - todayPrayers.sunrise).toFloat() / (todayPrayers.maghrib - todayPrayers.sunrise).coerceAtLeast(1L)).coerceIn(0f, 1f)
                        } else {
                            ((nowMillis - todayPrayers.maghrib).toFloat() / 43_200_000f).coerceIn(0f, 1f)
                        }
                        val isDaytime = nowMillis in todayPrayers.sunrise..todayPrayers.maghrib

                        LivingSkyHeroBackground(
                            period = period,
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth()
                                .saharPressScale { onNavigate(Routes.PRAYER) }
                                .testTag("home_hero_card")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                                // Sun / Moon Horizon Arc Canvas
                                Canvas(modifier = Modifier.fillMaxWidth().height(42.dp)) {
                                    val w = size.width
                                    val h = size.height
                                    val path = Path().apply {
                                        moveTo(12f, h - 6f)
                                        quadraticTo(w / 2f, -h * 0.45f, w - 12f, h - 6f)
                                    }
                                    drawPath(
                                        path = path,
                                        color = SoftGold.copy(alpha = 0.28f),
                                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    val t = dayProgress
                                    val x = (1 - t) * (1 - t) * 12f + 2 * (1 - t) * t * (w / 2f) + t * t * (w - 12f)
                                    val y = (1 - t) * (1 - t) * (h - 6f) + 2 * (1 - t) * t * (-h * 0.45f) + t * t * (h - 6f)
                                    drawCircle(
                                        color = if (isDaytime) SoftGold else Ivory,
                                        radius = 6.dp.toPx(),
                                        center = Offset(x, y)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = S.t("NEXT PRAYER", "اگلی نماز", lang),
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = SoftGold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = nextLabel,
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 34.sp,
                                            color = Ivory
                                        )
                                        Text(
                                            text = nextFormatted,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = SoftGold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${S.t("In", "باقی وقت", lang)} ",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = Ivory.copy(alpha = 0.9f)
                                            )
                                            OdometerText(
                                                valueText = countdown,
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                                color = SoftGold
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier.size(88.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            drawArc(
                                                color = Ivory.copy(alpha = 0.2f),
                                                startAngle = -90f,
                                                sweepAngle = 360f,
                                                useCenter = false,
                                                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                            drawArc(
                                                color = SoftGold,
                                                startAngle = -90f,
                                                sweepAngle = 360f * progress,
                                                useCenter = false,
                                                style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = SoftGold,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "right_now" -> item(key = "w_right_now") {
                    val (title, subtitle, targetRoute) = remember(period, isFriday, hijri.isRamadan, prefs.previewRamadan, lang) {
                        when {
                            hijri.isRamadan || prefs.previewRamadan -> Triple(
                                S.t("Ramadan Moment", "رمضان کا روحانی لمحہ", lang),
                                S.t("Open Ramadan 2.0 Timetable & Tarawih tracker", "رمضان شیڈول، افطار کاؤنٹ ڈاؤن اور تراویح کھولیں", lang),
                                Routes.PRAYER
                            )
                            isFriday -> Triple(
                                S.t("Jumu'ah Mubarak Sunnah", "جمعہ مبارک کی سنتیں", lang),
                                S.t("Recite Surah Al-Kahf (18) & increase Salawat on Prophet Muhammad ﷺ", "سورۃ الکہف کی تلاوت اور کثرتِ درود کا خاص وقت", lang),
                                Routes.surahReader(18)
                            )
                            period == PrayerPeriod.FAJR -> Triple(
                                S.t("Dawn Adhkar Window", "صبح کے مسنون اذکار", lang),
                                S.t("Start your day with Morning Adhkar for serenity & protection", "صبح کے اذکار سے دن کا نورانی آغاز کریں", lang),
                                Routes.DUAS
                            )
                            period == PrayerPeriod.SUNRISE -> Triple(
                                S.t("Ishraq & Duha Time", "اشراق و چاشت کا وقت", lang),
                                S.t("After sunrise, a 2-rakat Duha prayer brings immense reward", "طلوعِ آفتاب کے بعد اشراق و چاشت کی نماز پڑھیں", lang),
                                Routes.PRAYER
                            )
                            period == PrayerPeriod.MAGHRIB || period == PrayerPeriod.ASR -> Triple(
                                S.t("Evening Adhkar & Dua Hour", "شام کے اذکار و قبولیتِ دعا", lang),
                                S.t("Read Evening Adhkar and pour out your heart in Dua", "شام کے اذکار اور دعائیں پڑھیں", lang),
                                Routes.DUAS
                            )
                            else -> Triple(
                                S.t("Pre-Sleep Reflection", "سونے سے پہلے کا ذکر", lang),
                                S.t("Recite Surah Al-Mulk (67) or open Shukr Journal before rest", "سونے سے قبل سورۃ الملک یا شکر گزاری جرنل دیکھیں", lang),
                                Routes.surahReader(67)
                            )
                        }
                    }

                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                        onClick = { onNavigate(targetRoute) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = DeepEmerald.copy(alpha = 0.35f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = SoftGold, modifier = Modifier.size(20.dp))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = sahar.goldAccent)
                                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = sahar.subtleText)
                            }
                        }
                    }
                }

                "noor_garden" -> item(key = "w_noor_garden") {
                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth().testTag("noor_garden_card"),
                        onClick = { onNavigate(Routes.IBADAH) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NoorGardenCanvas(stage = gardenStage, modifier = Modifier.size(72.dp))
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = S.t("Noor Garden • Stage $gardenStage/7", "باغِ نور • مرحلہ $gardenStage/7", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = S.t(
                                        "Blooms as you log prayers, Qur'an, Adhkar & daily deeds.",
                                        "نماز، قرآن، اذکار اور نیکیوں کے ساتھ آپ کا باغِ نور کھلتا ہے۔",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sahar.subtleText
                                )
                                Spacer(Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { gardenStage / 7f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                    color = EmeraldGlow,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            }
                        }
                    }
                }

                "daily_amal" -> item(key = "w_daily_amal") {
                    GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth().testTag("daily_amal_card")) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = S.t("Today's Small Sunnah Deeds", "آج کی مختصر سنتیں", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    text = "${completedAmalSet.size}/3",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sahar.emeraldGlow
                                )
                            }
                            dailyAmalRotated.forEach { item ->
                                val done = item.id in completedAmalSet
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onToggleDailyAmal(item.id) }
                                        .padding(vertical = 6.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (done) EmeraldGlow else sahar.subtleText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = S.t(item.titleEn, item.titleUr, lang),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = item.reference,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = sahar.subtleText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "moon_phase" -> item(key = "w_moon_phase") {
                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                        onClick = { onNavigate(Routes.CALENDAR) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MoonPhaseCanvas(illumination = moonInfo.illuminationPercent / 100f, modifier = Modifier.size(48.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${S.t(moonInfo.phaseNameEn, moonInfo.phaseNameUr, lang)} • ${moonInfo.illuminationPercent}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = S.t(
                                        "Lunar age ${String.format(Locale.US, "%.1f", moonInfo.ageDays)}d — ${MoonPhaseUtil.disclaimer(lang)}",
                                        "چاند کی عمر ${String.format(Locale.US, "%.1f", moonInfo.ageDays)} دن — ${MoonPhaseUtil.disclaimer(lang)}",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sahar.subtleText
                                )
                            }
                        }
                    }
                }

                "continue_reading" -> item(key = "w_continue_reading") {
                    val lastSurah = SurahListData.all114.find { it.number == prefs.lastReadSurah } ?: SurahListData.all114.first()
                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                        onClick = { onNavigate(Routes.surahReader(lastSurah.number)) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.MenuBook, contentDescription = null, tint = sahar.goldAccent)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(S.t("Continue Reading", "تلاوت جاری رکھیں", lang), style = MaterialTheme.typography.labelMedium, color = sahar.goldAccent)
                                Text("${lastSurah.number}. ${lastSurah.englishName} • Ayah ${prefs.lastReadAyah}", style = MaterialTheme.typography.titleSmall)
                            }
                            Text(lastSurah.arabicName, style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                        }
                    }
                }

                "mini_tasbih" -> item(key = "w_mini_tasbih") {
                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                        onClick = { onNavigate(Routes.TASBIH) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.TouchApp, contentDescription = null, tint = EmeraldGlow)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(S.t("Today's Tasbih", "آج کی تسبیح", lang), style = MaterialTheme.typography.labelMedium, color = sahar.goldAccent)
                                Text("$todayTasbihTotal / ${prefs.tasbihDailyGoal}", style = MaterialTheme.typography.titleMedium)
                            }
                            LinearProgressIndicator(
                                progress = { (todayTasbihTotal.toFloat() / prefs.tasbihDailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                modifier = Modifier.width(90.dp).height(6.dp).clip(CircleShape),
                                color = EmeraldGlow
                            )
                        }
                    }
                }

                "ibadah_streak" -> item(key = "w_ibadah_streak") {
                    val score = (ibadahRaw.toFloat() / 10f).coerceIn(0f, 1f)
                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                        onClick = { onNavigate(Routes.IBADAH) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.VolunteerActivism, contentDescription = null, tint = sahar.emeraldGlow)
                                    Spacer(Modifier.width(8.dp))
                                    Text(S.t("Today's Ibadah", "آج کی عبادت", lang), style = MaterialTheme.typography.titleMedium)
                                }
                                Surface(shape = RoundedCornerShape(50), color = sahar.goldAccent.copy(alpha = 0.18f)) {
                                    Text(
                                        text = "$prayerStreakDays ${S.days(lang)} ${S.streak(lang)}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = sahar.goldAccent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { score },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                                color = sahar.emeraldGlow,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = S.t(
                                    "$prayedCount/5 Prayers • $adhkarDone/2 Adhkar • $quranPages Quran pages",
                                    "$prayedCount/5 نمازیں • $adhkarDone/2 اذکار • $quranPages صفحات قرآن",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }

                "daily_ayah" -> item(key = "w_daily_ayah") {
                    DailyInspirationCard(
                        badge = S.t("AYAH OF THE DAY", "آج کی آیت", lang),
                        arabic = inspirations.ayahArabic,
                        translation = if (lang == AppLang.UR) inspirations.ayahUr else inspirations.ayahEn,
                        isUrdu = lang == AppLang.UR,
                        reference = inspirations.ayahRef,
                        lang = lang,
                        onCopy = { copyToClipboard(context, "${inspirations.ayahArabic}\n${inspirations.ayahEn} (${inspirations.ayahRef})") },
                        onShareImage = {
                            ShareCardGenerator.shareIslamicCard(
                                context = context,
                                badge = "Ayah of the Day",
                                arabic = inspirations.ayahArabic,
                                translation = if (lang == AppLang.UR) inspirations.ayahUr else inspirations.ayahEn,
                                reference = inspirations.ayahRef,
                                showWatermark = prefs.cardWatermarkEnabled
                            )
                        }
                    )
                }
            }
        }

        // Today's Prayer Timeline (Tap Fard prayers to mark as prayed)
        if (todayPrayers != null && tomorrowPrayers != null) {
            item {
                val timeline = listOf(
                    PrayerName.FAJR to todayPrayers.fajr,
                    PrayerName.SUNRISE to todayPrayers.sunrise,
                    PrayerName.DHUHR to todayPrayers.dhuhr,
                    PrayerName.ASR to todayPrayers.asr,
                    PrayerName.MAGHRIB to todayPrayers.maghrib,
                    PrayerName.ISHA to todayPrayers.isha
                )
                val (nextName, _, _) = PrayerCalculator.nextPrayerInfo(nowMillis, todayPrayers, tomorrowPrayers)

                GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = S.t("Today's Prayers (Tap to mark)", "آج کی نمازیں (نشان لگائیں)", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Text(
                                text = S.t("Full Schedule", "مکمل اوقات", lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = sahar.emeraldGlow,
                                modifier = Modifier.clickable { onNavigate(Routes.PRAYER) }
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(timeline) { (pName, pMs) ->
                                val isNext = pName == nextName
                                val statusStr = when (pName) {
                                    PrayerName.FAJR -> todayLog?.fajr
                                    PrayerName.DHUHR -> todayLog?.dhuhr
                                    PrayerName.ASR -> todayLog?.asr
                                    PrayerName.MAGHRIB -> todayLog?.maghrib
                                    PrayerName.ISHA -> todayLog?.isha
                                    PrayerName.SUNRISE -> null
                                }
                                val isPrayed = statusStr == PrayerLogStatus.ON_TIME.name || statusStr == PrayerLogStatus.LATE.name
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = when {
                                        isPrayed -> DeepEmerald.copy(alpha = 0.8f)
                                        isNext -> sahar.goldAccent.copy(alpha = 0.2f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                    },
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(18.dp))
                                        .then(
                                            if (pName != PrayerName.SUNRISE) {
                                                Modifier.clickable { onTogglePrayerPrayed(pName) }
                                            } else Modifier
                                        )
                                        .border(
                                            1.dp,
                                            if (isNext) sahar.goldAccent else Color.Transparent,
                                            RoundedCornerShape(18.dp)
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = S.prayerLabel(pName, lang, isFriday),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isPrayed) Ivory else MaterialTheme.colorScheme.onSurface
                                            )
                                            if (isPrayed) {
                                                Spacer(Modifier.width(4.dp))
                                                Icon(Icons.Default.CheckCircle, contentDescription = "Prayed", tint = EmeraldGlow, modifier = Modifier.size(14.dp))
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = PrayerCalculator.formatTime(pMs, prefs.timeZoneId, prefs.use24Hour),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = if (isPrayed) SoftGold else sahar.subtleText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Ramadan Mode OR Days Until Ramadan
            item {
                val showRamadanCard = hijri.isRamadan || prefs.previewRamadan
                GlassCard(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    onClick = if (showRamadanCard) onToggleRamadanFast else { { onNavigate(Routes.CALENDAR) } }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(DeepEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = SoftGold)
                        }
                        Spacer(Modifier.width(12.dp))
                        if (showRamadanCard) {
                            val sehriStr = PrayerCalculator.formatTime(todayPrayers.imsak, prefs.timeZoneId, prefs.use24Hour)
                            val iftarStr = PrayerCalculator.formatTime(todayPrayers.maghrib, prefs.timeZoneId, prefs.use24Hour)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    S.t("Ramadan Mubarak • Day ${if (hijri.isRamadan) hijri.day else 1}", "رمضان مبارک", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    S.t("Sehri ends $sehriStr • Iftar $iftarStr", "سحری $sehriStr • افطار $iftarStr", lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (todayFast != null) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = if (todayFast != null) S.t("Fasted", "روزہ مکمل", lang) else S.t("Log Fast", "روزہ درج کریں", lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (todayFast != null) SoftGold else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    S.t("${hijri.daysUntilRamadan} days until Ramadan", "رمضان المبارک میں ${hijri.daysUntilRamadan} دن باقی", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    S.t("Prepare spiritually with voluntary fasts & daily Qur'an", "نفلی روزوں اور تلاوتِ قرآن سے تیاری کریں", lang),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Quick-Action Grid (2 rows x 4)
        item {
            Column(
                modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = S.t("Quick Actions", "فوری رسائی", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = sahar.goldAccent
                )
                quickActions.chunked(4).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { action ->
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag(action.tag),
                                cornerRadius = 20.dp,
                                onClick = { onNavigate(action.route) }
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 14.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = action.icon,
                                        contentDescription = action.titleEn,
                                        tint = sahar.goldAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = if (lang == AppLang.UR) action.titleUr else action.titleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Hadith & Dua Cards
        item {
            DailyInspirationCard(
                badge = S.t("HADITH OF THE DAY", "آج کی حدیث", lang),
                arabic = inspirations.hadith.arabic,
                translation = if (lang == AppLang.UR) inspirations.hadith.urdu else inspirations.hadith.english,
                isUrdu = lang == AppLang.UR,
                reference = "${inspirations.hadith.collection} • ${inspirations.hadith.bookNumber}",
                lang = lang,
                onCopy = { copyToClipboard(context, "${inspirations.hadith.arabic}\n${inspirations.hadith.english}") },
                onShareImage = {
                    ShareCardGenerator.shareIslamicCard(
                        context = context,
                        badge = "Hadith of the Day",
                        arabic = inspirations.hadith.arabic,
                        translation = if (lang == AppLang.UR) inspirations.hadith.urdu else inspirations.hadith.english,
                        reference = "${inspirations.hadith.collection} • ${inspirations.hadith.bookNumber}",
                        showWatermark = prefs.cardWatermarkEnabled
                    )
                }
            )
        }

        item {
            DailyInspirationCard(
                badge = S.t("DUA OF THE DAY", "آج کی دعا", lang),
                arabic = inspirations.dua.arabic,
                translation = if (lang == AppLang.UR) inspirations.dua.urdu else inspirations.dua.english,
                isUrdu = lang == AppLang.UR,
                reference = inspirations.dua.reference,
                lang = lang,
                onCopy = { copyToClipboard(context, "${inspirations.dua.arabic}\n${inspirations.dua.english}") },
                onShareImage = {
                    ShareCardGenerator.shareIslamicCard(
                        context = context,
                        badge = "Dua of the Day",
                        arabic = inspirations.dua.arabic,
                        translation = if (lang == AppLang.UR) inspirations.dua.urdu else inspirations.dua.english,
                        reference = inspirations.dua.reference,
                        showWatermark = prefs.cardWatermarkEnabled
                    )
                }
            )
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

    if (showBentoSheet) {
        HomeBentoCustomizeSheet(
            lang = lang,
            widgetOrder = widgetOrder,
            hiddenWidgets = hiddenWidgets,
            onToggleVisible = onToggleWidgetVisible,
            onMove = onMoveWidget,
            onDismiss = { showBentoSheet = false }
        )
    }
}

@Composable
private fun NoorGardenCanvas(stage: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(size.width, size.height) * 0.44f

        // Soil / garden glow base
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(DeepEmerald.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(cx, cy),
                radius = r * 1.15f
            ),
            radius = r * 1.15f,
            center = Offset(cx, cy)
        )

        // Blooming geometric petals (stages 1..7)
        val petals = stage + 3
        for (i in 0 until petals) {
            val angle = (i * (360.0 / petals)) * PI / 180.0
            val px = cx + (r * 0.48f * cos(angle)).toFloat()
            val py = cy + (r * 0.48f * sin(angle)).toFloat()
            drawCircle(
                color = if (i % 2 == 0) EmeraldGlow.copy(alpha = 0.78f) else SoftGold.copy(alpha = 0.78f),
                radius = r * (0.16f + stage * 0.015f),
                center = Offset(px, py)
            )
        }

        // Central luminous lantern jewel
        drawCircle(
            brush = Brush.radialGradient(listOf(Ivory, SoftGold, Gold), center = Offset(cx, cy), radius = r * 0.36f),
            radius = r * 0.28f,
            center = Offset(cx, cy)
        )
    }
}

@Composable
private fun MoonPhaseCanvas(illumination: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = minOf(size.width, size.height) * 0.42f
        drawCircle(color = Color(0xFF1D2C4D), radius = r, center = Offset(cx, cy))
        val illum = illumination.coerceIn(0.05f, 1f)
        drawArc(
            color = SoftGold,
            startAngle = -90f,
            sweepAngle = 360f * illum,
            useCenter = true,
            topLeft = Offset(cx - r, cy - r),
            size = Size(r * 2, r * 2)
        )
        drawCircle(color = Gold.copy(alpha = 0.5f), radius = r, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeBentoCustomizeSheet(
    lang: AppLang,
    widgetOrder: List<String>,
    hiddenWidgets: Set<String>,
    onToggleVisible: (String) -> Unit,
    onMove: (String, Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                S.t("Customize Home Cards", "ہوم کارڈز ترتیب دیں", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            widgetOrder.forEachIndexed { idx, id ->
                val label = when (id) {
                    "next_prayer" -> S.t("Living Sky Hero & Countdown", "اگلی نماز کارڈ", lang)
                    "right_now" -> S.t("Smart Right-Now Contextual Tip", "موجودہ وقت کی نصیحت", lang)
                    "noor_garden" -> S.t("Noor Garden Progress", "باغِ نور", lang)
                    "daily_amal" -> S.t("Daily Sunnah Deeds", "روزانہ سنت اعمال", lang)
                    "moon_phase" -> S.t("Lunar Phase Estimate", "چاند کی منزل", lang)
                    "continue_reading" -> S.t("Continue Reading Qur'an", "تلاوت جاری رکھیں", lang)
                    "mini_tasbih" -> S.t("Mini Tasbih Meter", "مختصر تسبیح", lang)
                    "daily_ayah" -> S.t("Ayah of the Day", "آج کی آیت", lang)
                    "ibadah_streak" -> S.t("Today's Ibadah Streak", "عبادات کا تسلسل", lang)
                    else -> id
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { onMove(id, -1) }, enabled = idx > 0) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move up")
                    }
                    IconButton(onClick = { onMove(id, 1) }, enabled = idx < widgetOrder.lastIndex) {
                        Icon(Icons.Default.ArrowDownward, contentDescription = "Move down")
                    }
                    Text(label, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = id !in hiddenWidgets, onCheckedChange = { onToggleVisible(id) })
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun DailyInspirationCard(
    badge: String,
    arabic: String,
    translation: String,
    isUrdu: Boolean,
    reference: String,
    lang: AppLang,
    onCopy: () -> Unit,
    onShareImage: () -> Unit
) {
    val sahar = LocalSaharColors.current
    GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelLarge,
                    color = sahar.goldAccent
                )
                Row {
                    IconButton(onClick = onCopy, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.ContentCopy, contentDescription = S.copy(lang), tint = sahar.subtleText, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onShareImage, modifier = Modifier.size(40.dp)) {
                        Icon(Icons.Default.Share, contentDescription = S.share(lang), tint = sahar.goldAccent, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (arabic.isNotBlank()) {
                ArabicText(text = arabic, fontSize = 22.sp, quranFont = badge.contains("AYAH"))
            }
            if (isUrdu) {
                UrduText(text = translation, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f))
            } else {
                Text(
                    text = translation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                )
            }
            Text(
                text = "— $reference",
                style = MaterialTheme.typography.labelLarge,
                color = sahar.goldAccent
            )
        }
    }
}

fun copyToClipboard(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("SaharNoor", text))
    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
}
