package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FastingLogEntity
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import androidx.compose.ui.platform.LocalContext
import com.example.data.staticdata.CalendarEventsData
import com.example.domain.HijriCalendarUtil
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold
import com.example.utils.IcsExporter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun estimateNextGregorianCalendar(
    targetHijriMonth: Int,
    targetHijriDay: Int,
    adjustmentDays: Int
): Calendar {
    val probe = Calendar.getInstance()
    for (offset in 0..365) {
        val h = HijriCalendarUtil.gregorianToHijri(
            probe.get(Calendar.YEAR),
            probe.get(Calendar.MONTH) + 1,
            probe.get(Calendar.DAY_OF_MONTH),
            adjustmentDays
        )
        if (h.month == targetHijriMonth && h.day == targetHijriDay) {
            return probe
        }
        probe.add(Calendar.DAY_OF_YEAR, 1)
    }
    return Calendar.getInstance()
}

@Composable
fun CalendarScreen(
    prefs: UserPreferences,
    todayKey: String,
    fastingLogs: List<FastingLogEntity>,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onToggleFasting: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var hijriPrimary by remember { mutableStateOf(true) }
    var monthOffset by remember { mutableIntStateOf(0) }
    var selectedFastType by remember { mutableStateOf("VOLUNTARY") }

    val baseCal = remember(monthOffset) {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, monthOffset)
        }
    }
    val gYear = baseCal.get(Calendar.YEAR)
    val gMonth = baseCal.get(Calendar.MONTH) + 1
    val daysInMonth = baseCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = baseCal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..6=Sat
    val monthHeader = SimpleDateFormat("MMMM yyyy", Locale.US).format(baseCal.time)
    val midHijri = HijriCalendarUtil.gregorianToHijri(gYear, gMonth, 15, prefs.hijriAdjustment)

    val fastMap = remember(fastingLogs) { fastingLogs.associateBy { it.dateKey } }
    val todayCal = Calendar.getInstance()
    val todayHijri = HijriCalendarUtil.gregorianToHijri(
        todayCal.get(Calendar.YEAR), todayCal.get(Calendar.MONTH) + 1, todayCal.get(Calendar.DAY_OF_MONTH),
        prefs.hijriAdjustment
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            SubScreenHeader(
                title = S.t("Islamic Calendar", "اسلامی کیلنڈر", lang),
                subtitle = "${todayHijri.day} ${if (lang == AppLang.UR) todayHijri.monthNameUr else todayHijri.monthNameEn} ${todayHijri.year} AH",
                onBack = onBack
            )
        }

        // Toggle Hijri/Gregorian + Moon-Sighting Adjustment (-2..+2)
        item {
            GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = hijriPrimary,
                                onClick = { hijriPrimary = true },
                                label = { Text(S.t("Hijri Grid", "ہجری", lang)) }
                            )
                            FilterChip(
                                selected = !hijriPrimary,
                                onClick = { hijriPrimary = false },
                                label = { Text(S.t("Gregorian", "عیسوی", lang)) }
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    onUpdatePrefs { it.copy(hijriAdjustment = (it.hijriAdjustment - 1).coerceIn(-2, 2)) }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "-1 Hijri day")
                            }
                            Text(
                                text = "${if (prefs.hijriAdjustment > 0) "+" else ""}${prefs.hijriAdjustment}d",
                                style = MaterialTheme.typography.labelLarge,
                                color = sahar.goldAccent
                            )
                            IconButton(
                                onClick = {
                                    onUpdatePrefs { it.copy(hijriAdjustment = (it.hijriAdjustment + 1).coerceIn(-2, 2)) }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "+1 Hijri day")
                            }
                        }
                    }

                    // Month Nav
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "‹ Prev",
                            color = sahar.goldAccent,
                            modifier = Modifier.clickable { monthOffset-- }.padding(8.dp)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (hijriPrimary) "${if (lang == AppLang.UR) midHijri.monthNameUr else midHijri.monthNameEn} ${midHijri.year} AH" else monthHeader,
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Text(
                                text = if (hijriPrimary) monthHeader else "${midHijri.monthNameEn} ${midHijri.year} AH",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                        Text(
                            "Next ›",
                            color = sahar.goldAccent,
                            modifier = Modifier.clickable { monthOffset++ }.padding(8.dp)
                        )
                    }

                    // Weekday Headers
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Text(d, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                        }
                    }

                    // Calendar Cells
                    val cells = List(firstDayOfWeek) { null } + (1..daysInMonth).toList()
                    cells.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (i in 0 until 7) {
                                val dayNum = week.getOrNull(i)
                                if (dayNum == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(44.dp))
                                } else {
                                    val hInfo = HijriCalendarUtil.gregorianToHijri(gYear, gMonth, dayNum, prefs.hijriAdjustment)
                                    val dKey = String.format(Locale.US, "%04d-%02d-%02d", gYear, gMonth, dayNum)
                                    val isToday = dKey == todayKey
                                    val isWhiteDay = hInfo.day in 13..15
                                    val isMonThu = (i == 1 || i == 4)
                                    val hasEvent = CalendarEventsData.events.any { it.hijriMonth == hInfo.month && it.hijriDay == hInfo.day }
                                    val fasted = fastMap.containsKey(dKey)

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(46.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onToggleFasting(dKey, selectedFastType) },
                                        color = when {
                                            isToday -> DeepEmerald
                                            fasted -> sahar.emeraldGlow.copy(alpha = 0.25f)
                                            hasEvent -> sahar.goldAccent.copy(alpha = 0.22f)
                                            else -> Color.Transparent
                                        },
                                        border = if (isWhiteDay) BorderStroke(1.dp, sahar.goldAccent.copy(alpha = 0.5f)) else null
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize(),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = if (hijriPrimary) "${hInfo.day}" else "$dayNum",
                                                fontSize = 13.sp,
                                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isToday) SoftGold else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = if (hijriPrimary) "$dayNum" else "${hInfo.day}",
                                                fontSize = 9.sp,
                                                color = if (isMonThu) sahar.emeraldGlow else sahar.subtleText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        S.t("Gold border = Ayyam al-Beed (13-15) • Green dot/sub = Mon & Thu Sunnah fast • Tap any day to log fast", "سنہری حاشیہ = ایامِ بیض • کسی بھی دن پر ٹیپ کر کے روزہ درج کریں", lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = sahar.subtleText
                    )
                }
            }
        }

        // Fasting Tracker Card
        item {
            val ramadanCount = fastingLogs.count { it.type == "RAMADAN" }
            val qazaCount = fastingLogs.count { it.type == "QAZA" }
            val volCount = fastingLogs.count { it.type == "VOLUNTARY" }
            GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NightsStay, contentDescription = null, tint = sahar.goldAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(S.t("Fasting Tracker", "روزوں کا ریکارڈ", lang), style = MaterialTheme.typography.titleMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "RAMADAN" to S.t("Ramadan ($ramadanCount)", "رمضان ($ramadanCount)", lang),
                            "QAZA" to S.t("Qaza ($qazaCount)", "قضا ($qazaCount)", lang),
                            "VOLUNTARY" to S.t("Sunnah ($volCount)", "نفلی ($volCount)", lang)
                        ).forEach { (type, label) ->
                            FilterChip(
                                selected = selectedFastType == type,
                                onClick = { selectedFastType = type },
                                label = { Text(label, fontSize = 12.sp) }
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepEmerald,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onToggleFasting(todayKey, selectedFastType) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (fastMap.containsKey(todayKey)) {
                                    S.t("Today logged (${fastMap[todayKey]?.type}) — Tap to remove", "آج کا روزہ درج ہے — ہٹانے کے لیے دبائیں", lang)
                                } else {
                                    S.t("Log Today's Fast ($selectedFastType)", "آج کا روزہ درج کریں", lang)
                                },
                                color = Ivory,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // Upcoming Islamic Dates
        item {
            Row(
                modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    S.t("Key Islamic Dates", "اہم اسلامی ایام", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = sahar.goldAccent
                )
                OutlinedButton(
                    onClick = {
                        val batch = CalendarEventsData.events.map { ev ->
                            ev to estimateNextGregorianCalendar(ev.hijriMonth, ev.hijriDay, prefs.hijriAdjustment)
                        }
                        IcsExporter.exportEventsBatchToIcs(context, batch)
                    }
                ) {
                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(S.t("Export All (.ics)", "تمام برآمد کریں", lang), fontSize = 12.sp)
                }
            }
        }
        items(CalendarEventsData.events) { ev ->
            GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(), cornerRadius = 18.dp) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = sahar.goldAccent.copy(alpha = 0.16f),
                        modifier = Modifier.width(64.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("${ev.hijriDay}", fontWeight = FontWeight.Bold, color = sahar.goldAccent, fontSize = 18.sp)
                            Text(
                                S.hijriMonthName(ev.hijriMonth, lang).take(7),
                                style = MaterialTheme.typography.labelSmall,
                                color = sahar.subtleText
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (lang == AppLang.UR || lang == AppLang.AR) ev.titleUr else ev.titleEn, style = MaterialTheme.typography.titleMedium)
                        Text(if (lang == AppLang.UR || lang == AppLang.AR) ev.noteUr else ev.noteEn, style = MaterialTheme.typography.bodyMedium, color = sahar.subtleText)
                    }
                    IconButton(
                        onClick = {
                            val approx = estimateNextGregorianCalendar(ev.hijriMonth, ev.hijriDay, prefs.hijriAdjustment)
                            IcsExporter.exportIslamicEventToIcs(context, ev, approx)
                        }
                    ) {
                        Icon(Icons.Default.EventAvailable, contentDescription = "Export ${ev.titleEn} to calendar", tint = sahar.goldAccent)
                    }
                }
            }
        }
    }
}
