package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import com.example.domain.PrayerCalculator
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.CityPickerBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.LivingSkyHeroBackground
import com.example.ui.components.Routes
import com.example.ui.components.SaharNoorLogoMark
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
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
    onNavigate: (String) -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var showCitySheet by remember { mutableStateOf(false) }

    val tz = TimeZone.getTimeZone(prefs.timeZoneId)
    val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
    val isFriday = cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY
    val gregFormatted = SimpleDateFormat("EEE, d MMM yyyy", Locale.US).apply { timeZone = tz }.format(Date(nowMillis))

    val quickActions = listOf(
        QuickAction("Tasbih", "تسبیح", Icons.Default.TouchApp, Routes.TASBIH, "qa_tasbih"),
        QuickAction("Quran", "قرآن", Icons.Default.MenuBook, Routes.QURAN, "qa_quran"),
        QuickAction("Duas", "دعائیں", Icons.Default.Favorite, Routes.DUAS, "qa_duas"),
        QuickAction("Qibla", "قبلہ", Icons.Default.Explore, Routes.QIBLA, "qa_qibla"),
        QuickAction("Calendar", "کیلنڈر", Icons.Default.CalendarMonth, Routes.CALENDAR, "qa_calendar"),
        QuickAction("99 Names", "اسماء الحسنیٰ", Icons.Default.AutoAwesome, Routes.NAMES99, "qa_names99"),
        QuickAction("Zakat", "زکوٰۃ", Icons.Default.Payments, Routes.ZAKAT, "qa_zakat"),
        QuickAction("Hadith", "حدیث", Icons.Default.Bookmark, Routes.HADITH, "qa_hadith")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Greeting + Date + City Pill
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
                                fontSize = 23.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${hijri.day} ${if (lang == AppLang.UR) hijri.monthNameUr else hijri.monthNameEn} ${hijri.year} AH • $gregFormatted",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = sahar.glassSurface,
                        modifier = Modifier
                            .clickable { showCitySheet = true }
                            .testTag("home_city_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = "City", tint = sahar.goldAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = prefs.cityName.substringBefore(","),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Next-Prayer Living Sky Hero Card
        if (todayPrayers != null && tomorrowPrayers != null) {
            item {
                val (nextName, nextTimeMs, prevMs) = PrayerCalculator.nextPrayerInfo(nowMillis, todayPrayers, tomorrowPrayers)
                val diffMs = (nextTimeMs - nowMillis).coerceAtLeast(0L)
                val totalSpan = (nextTimeMs - prevMs).coerceAtLeast(1L)
                val progress by animateFloatAsState(
                    targetValue = (1f - (diffMs.toFloat() / totalSpan.toFloat())).coerceIn(0.04f, 1f),
                    animationSpec = tween(600),
                    label = "prayerRing"
                )
                val nextLabel = S.prayerLabel(nextName, lang, isFriday)
                val nextFormatted = PrayerCalculator.formatTime(nextTimeMs, prefs.timeZoneId, prefs.use24Hour)
                val countdown = PrayerCalculator.formatCountdown(diffMs)

                LivingSkyHeroBackground(
                    period = period,
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .clickable { onNavigate(Routes.PRAYER) }
                        .testTag("home_hero_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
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
                            Spacer(Modifier.height(10.dp))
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
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "${S.t("In", "باقی وقت", lang)} $countdown",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Ivory.copy(alpha = 0.92f)
                            )
                        }

                        Box(
                            modifier = Modifier.size(92.dp),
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
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // Today's Prayer Timeline (Tap Fard prayers to mark as prayed)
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
                GlassCard(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    onClick = if (hijri.isRamadan) onToggleRamadanFast else { { onNavigate(Routes.CALENDAR) } }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(DeepEmerald),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.NightsStay, contentDescription = null, tint = SoftGold)
                        }
                        Spacer(Modifier.width(12.dp))
                        if (hijri.isRamadan) {
                            val sehriStr = PrayerCalculator.formatTime(todayPrayers.imsak, prefs.timeZoneId, prefs.use24Hour)
                            val iftarStr = PrayerCalculator.formatTime(todayPrayers.maghrib, prefs.timeZoneId, prefs.use24Hour)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    S.t("Ramadan Mubarak • Day ${hijri.day}", "رمضان مبارک • دن ${hijri.day}", lang),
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

        // Ibadah Progress + Streak Card
        item {
            val prayedCount = listOfNotNull(
                todayLog?.fajr, todayLog?.dhuhr, todayLog?.asr, todayLog?.maghrib, todayLog?.isha
            ).count { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
            val adhkarDone = (if (todayIbadah?.morningAdhkarDone == true) 1 else 0) +
                (if (todayIbadah?.eveningAdhkarDone == true) 1 else 0)
            val quranPages = todayIbadah?.quranPages ?: 0
            val score = (prayedCount + adhkarDone + (if (quranPages > 0) 1 else 0) + (if (todayFast != null || todayIbadah?.fastingDone == true) 1 else 0)) / 9f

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
                            Text(
                                S.t("Today's Ibadah", "آج کی عبادت", lang),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = sahar.goldAccent.copy(alpha = 0.18f)
                        ) {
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
                        progress = { score.coerceIn(0f, 1f) },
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

        // Daily Inspirations: Ayah, Hadith, Dua with Share-as-Image
        item {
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
                        reference = inspirations.ayahRef
                    )
                }
            )
        }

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
                        reference = "${inspirations.hadith.collection} • ${inspirations.hadith.bookNumber}"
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
                        reference = inspirations.dua.reference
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
