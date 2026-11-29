package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FastingLogEntity
import com.example.data.local.IbadahDayEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.local.TasbihDailyEntity
import com.example.data.model.PrayerLogStatus
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.LocalSaharColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class IbadahBadge(
    val titleEn: String,
    val titleUr: String,
    val descEn: String,
    val descUr: String,
    val unlocked: Boolean
)

@Composable
fun IbadahScreen(
    prefs: UserPreferences,
    todayKey: String,
    todayLog: PrayerLogEntity?,
    prayerLogs: List<PrayerLogEntity>,
    ibadahDays: List<IbadahDayEntity>,
    fastingLogs: List<FastingLogEntity>,
    tasbihDailyLogs: List<TasbihDailyEntity>,
    streakDays: Int,
    onUpdateIbadah: ((IbadahDayEntity) -> IbadahDayEntity) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val todayIbadah = ibadahDays.find { it.dateKey == todayKey } ?: IbadahDayEntity(todayKey)

    fun prayerDoneCount(log: PrayerLogEntity?): Int {
        if (log == null) return 0
        return listOf(log.fajr, log.dhuhr, log.asr, log.maghrib, log.isha)
            .count { it == PrayerLogStatus.ON_TIME.name || it == PrayerLogStatus.LATE.name }
    }

    val fardCount = prayerDoneCount(todayLog)
    val checklistScore = fardCount +
        (if (todayIbadah.sunnahDone) 1 else 0) +
        (if (todayIbadah.duhaDone) 1 else 0) +
        (if (todayIbadah.tahajjudDone) 1 else 0) +
        (if (todayIbadah.morningAdhkarDone) 1 else 0) +
        (if (todayIbadah.eveningAdhkarDone) 1 else 0) +
        (if (todayIbadah.quranPages > 0) 1 else 0) +
        (if (todayIbadah.fastingDone) 1 else 0) +
        (if (todayIbadah.sadaqahDone) 1 else 0)
    val progress = (checklistScore / 13f).coerceIn(0f, 1f)

    val totalZikrAll = remember(tasbihDailyLogs) { tasbihDailyLogs.sumOf { it.count } }
    val totalPrayersAll = remember(prayerLogs) { prayerLogs.sumOf { prayerDoneCount(it) } }
    val totalQuranPages = remember(ibadahDays) { ibadahDays.sumOf { it.quranPages } + prefs.khatamPagesRead }

    val badges = remember(totalPrayersAll, streakDays, totalZikrAll, totalQuranPages, fastingLogs, ibadahDays) {
        listOf(
            IbadahBadge("First Salah Logged", "پہلی نماز درج", "Begin tracking daily prayers", "روزانہ نماز کا ریکارڈ شروع کریں", totalPrayersAll >= 1),
            IbadahBadge("7-Day Consistency", "۷ روزہ تسلسل", "Maintain a 7-day prayer streak", "۷ دن مسلسل نماز کی پابندی", streakDays >= 7),
            IbadahBadge("1,000 Zikr", "۱,۰۰۰ اذکار", "Complete 1,000 tasbih counts", "۱,۰۰۰ تسبیحات مکمل کریں", totalZikrAll >= 1000),
            IbadahBadge("10,000 Zikr", "۱۰,۰۰۰ اذکار", "Abundant remembrance of Allah", "کثرتِ ذکر کا اعزاز", totalZikrAll >= 10000),
            IbadahBadge("Qur'an Companion", "رفیقِ قرآن", "Read 20+ Qur'an pages", "۲۰ صفحات کی تلاوت", totalQuranPages >= 20),
            IbadahBadge("Fasting Devotion", "روزہ دار", "Log at least 1 fast", "کم از کم ۱ روزہ درج کریں", fastingLogs.isNotEmpty() || ibadahDays.any { it.fastingDone })
        )
    }

    val last7Scores = remember(prayerLogs, ibadahDays) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayLbl = SimpleDateFormat("EEE", Locale.US)
        (6 downTo 0).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
            val key = sdf.format(cal.time)
            val pCount = prayerDoneCount(prayerLogs.find { it.dateKey == key })
            val ib = ibadahDays.find { it.dateKey == key }
            val extra = if (ib != null) {
                (if (ib.morningAdhkarDone) 1 else 0) +
                    (if (ib.eveningAdhkarDone) 1 else 0) +
                    (if (ib.quranPages > 0) 1 else 0) +
                    (if (ib.sunnahDone) 1 else 0)
            } else 0
            Triple(dayLbl.format(cal.time).take(2), pCount + extra, 9)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Ibadah Tracker", "عبادات کا ریکارڈ", lang),
                subtitle = S.t("Daily checklist, streak & milestones", "روزانہ عبادات، تسلسل اور اعزازات", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hero Progress & Streak
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        S.t("Today's Ibadah Score", "آج کی عبادت کی کیفیت", lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.goldAccent
                                    )
                                    Text(
                                        "$checklistScore / 13",
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 32.sp,
                                        color = EmeraldGlow
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Gold.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("$streakDays ${S.days(lang)}", fontWeight = FontWeight.Bold, color = sahar.goldAccent)
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape),
                                color = EmeraldGlow
                            )
                        }
                    }
                }

                // Daily Checklist
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                S.t("Daily Worship Checklist", "روزانہ عبادات کی فہرست", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Text(
                                S.t("Obligatory Fard Prayers: $fardCount / 5 logged today", "فرض نمازیں: آج $fardCount / ۵ ادا کی گئیں", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )

                            IbadahCheckRow(
                                label = S.t("Sunnah Rawatib Prayers", "سنتِ مؤکدہ نمازیں", lang),
                                checked = todayIbadah.sunnahDone,
                                onToggle = { onUpdateIbadah { it.copy(sunnahDone = !it.sunnahDone) } }
                            )
                            IbadahCheckRow(
                                label = S.t("Salat al-Duha (Chasht)", "نمازِ چاشت", lang),
                                checked = todayIbadah.duhaDone,
                                onToggle = { onUpdateIbadah { it.copy(duhaDone = !it.duhaDone) } }
                            )
                            IbadahCheckRow(
                                label = S.t("Tahajjud (Night Vigil)", "تہجد کی نماز", lang),
                                checked = todayIbadah.tahajjudDone,
                                onToggle = { onUpdateIbadah { it.copy(tahajjudDone = !it.tahajjudDone) } }
                            )
                            IbadahCheckRow(
                                label = S.t("Morning Adhkar", "صبح کے اذکار", lang),
                                checked = todayIbadah.morningAdhkarDone,
                                onToggle = { onUpdateIbadah { it.copy(morningAdhkarDone = !it.morningAdhkarDone) } }
                            )
                            IbadahCheckRow(
                                label = S.t("Evening Adhkar", "شام کے اذکار", lang),
                                checked = todayIbadah.eveningAdhkarDone,
                                onToggle = { onUpdateIbadah { it.copy(eveningAdhkarDone = !it.eveningAdhkarDone) } }
                            )
                            IbadahCheckRow(
                                label = S.t("Fasting Today", "آج کا روزہ", lang),
                                checked = todayIbadah.fastingDone,
                                onToggle = { onUpdateIbadah { it.copy(fastingDone = !it.fastingDone) } }
                            )
                            IbadahCheckRow(
                                label = S.t("Sadaqah / Charity", "صدقہ و خیرات", lang),
                                checked = todayIbadah.sadaqahDone,
                                onToggle = { onUpdateIbadah { it.copy(sadaqahDone = !it.sadaqahDone) } }
                            )

                            // Quran pages stepper
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    S.t("Qur'an Pages Read Today", "آج تلاوت کردہ صفحات", lang),
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                IconButton(
                                    onClick = { onUpdateIbadah { it.copy(quranPages = (it.quranPages - 1).coerceAtLeast(0)) } },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = "Decrease pages")
                                }
                                Text(
                                    "${todayIbadah.quranPages}",
                                    fontWeight = FontWeight.Bold,
                                    color = sahar.goldAccent,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                                IconButton(
                                    onClick = { onUpdateIbadah { it.copy(quranPages = it.quranPages + 1) } },
                                    modifier = Modifier.size(40.dp).testTag("ibadah_add_quran_page")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Increase pages", tint = EmeraldGlow)
                                }
                            }
                        }
                    }
                }

                // 7-Day Trend Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                S.t("7-Day Consistency", "گذشتہ ۷ دن کی کارکردگی", lang),
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(110.dp)
                            ) {
                                val slotW = size.width / last7Scores.size
                                val barW = slotW * 0.48f
                                last7Scores.forEachIndexed { idx, (_, score, max) ->
                                    val ratio = (score.toFloat() / max.toFloat()).coerceIn(0.08f, 1f)
                                    val barH = size.height * 0.85f * ratio
                                    val left = idx * slotW + (slotW - barW) / 2f
                                    drawRoundRect(
                                        color = if (score > 0) EmeraldGlow else Color.Gray.copy(alpha = 0.25f),
                                        topLeft = Offset(left, size.height - barH),
                                        size = Size(barW, barH),
                                        cornerRadius = CornerRadius(10f, 10f)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                last7Scores.forEach { (lbl, score, _) ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("$score", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = sahar.goldAccent)
                                        Text(lbl, fontSize = 11.sp, color = sahar.subtleText)
                                    }
                                }
                            }
                        }
                    }
                }

                // Gentle Achievement Badges
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    S.t("Spiritual Milestones", "روحانی سنگِ میل", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                            }
                            badges.forEach { b ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (b.unlocked) DeepEmerald.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                    border = if (b.unlocked) BorderStroke(1.dp, Gold.copy(alpha = 0.55f)) else null
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (b.unlocked) Icons.Default.AutoAwesome else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (b.unlocked) Gold else sahar.subtleText
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                if (lang == com.example.data.model.AppLang.UR) b.titleUr else b.titleEn,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (b.unlocked) sahar.goldAccent else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                if (lang == com.example.data.model.AppLang.UR) b.descUr else b.descEn,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = sahar.subtleText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun IbadahCheckRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    val sahar = LocalSaharColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (checked) DeepEmerald.copy(alpha = 0.25f)
                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            )
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (checked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
            contentDescription = label,
            tint = if (checked) EmeraldGlow else sahar.subtleText
        )
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}
