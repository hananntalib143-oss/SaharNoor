package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.local.IbadahDayEntity
import com.example.data.model.AppLang
import com.example.data.model.PrayerPeriod
import com.example.data.model.UserPreferences
import com.example.data.staticdata.DuasData
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold
import com.example.utils.ShareCardGenerator

@Composable
fun DuasScreen(
    prefs: UserPreferences,
    period: PrayerPeriod,
    favorites: List<FavoriteEntity>,
    todayIbadah: IbadahDayEntity?,
    onToggleFavorite: (String) -> Unit,
    onMarkAdhkarDone: (isMorning: Boolean, done: Boolean) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    val isMorningTime = period == PrayerPeriod.FAJR || period == PrayerPeriod.SUNRISE || period == PrayerPeriod.DHUHR
    var selectedCat by remember { mutableStateOf("all") }
    var searchQuery by remember { mutableStateOf("") }
    var fontScale by remember { mutableFloatStateOf(prefs.arabicFontScale) }
    val repeatMap = remember { mutableStateMapOf<String, Int>() }

    val favSet = remember(favorites) {
        favorites.filter { it.category == "DUA" }.map { it.itemId }.toSet()
    }

    val filteredDuas = remember(selectedCat, searchQuery, favSet) {
        DuasData.all.filter { dua ->
            val matchesCat = when (selectedCat) {
                "all" -> true
                "fav" -> favSet.contains(dua.id)
                "recommended" -> if (isMorningTime) dua.isMorning else dua.isEvening
                else -> dua.categoryId == selectedCat
            }
            val q = searchQuery.trim()
            val matchesQ = q.isEmpty() ||
                dua.titleEn.contains(q, true) ||
                dua.titleUr.contains(q, true) ||
                dua.english.contains(q, true) ||
                dua.urdu.contains(q, true)
            matchesCat && matchesQ
        }
    }

    // Checklist progress for Morning/Evening Adhkar
    val relevantChecklist = remember(isMorningTime) {
        DuasData.all.filter { if (isMorningTime) it.isMorning else it.isEvening }
    }
    val completedInSession = relevantChecklist.count { (repeatMap[it.id] ?: 0) >= it.repeatCount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = S.t("Duas & Adhkar", "دعائیں اور اذکار", lang),
            subtitle = "${DuasData.all.size} authentic supplications",
            onBack = onBack,
            trailing = {
                Row {
                    IconButton(onClick = { fontScale = (fontScale - 0.1f).coerceAtLeast(0.75f) }) {
                        Icon(Icons.Default.TextDecrease, contentDescription = "Smaller text", tint = sahar.goldAccent)
                    }
                    IconButton(onClick = { fontScale = (fontScale + 0.1f).coerceAtMost(1.6f) }) {
                        Icon(Icons.Default.TextIncrease, contentDescription = "Larger text", tint = sahar.goldAccent)
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Smart Time-of-Day Adhkar Checklist Card
            item {
                val alreadySaved = if (isMorningTime) todayIbadah?.morningAdhkarDone == true else todayIbadah?.eveningAdhkarDone == true
                GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isMorningTime) {
                                    S.t("Suggested: Morning Adhkar", "تجویز کردہ: صبح کے اذکار", lang)
                                } else {
                                    S.t("Suggested: Evening Adhkar", "تجویز کردہ: شام کے اذکار", lang)
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (alreadySaved) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.clickable { onMarkAdhkarDone(isMorningTime, !alreadySaved) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (alreadySaved) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = if (alreadySaved) S.completed(lang) else S.t("Mark Done", "مکمل کریں", lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (alreadySaved) SoftGold else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = {
                                if (relevantChecklist.isEmpty()) 0f
                                else (completedInSession.toFloat() / relevantChecklist.size).coerceIn(0f, 1f)
                            },
                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                            color = sahar.emeraldGlow
                        )
                        Text(
                            "$completedInSession / ${relevantChecklist.size} completed in this session",
                            style = MaterialTheme.typography.bodyMedium,
                            color = sahar.subtleText
                        )
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth().testTag("duas_search_input"),
                    placeholder = { Text(S.t("Search duas by topic or text...", "دعا تلاش کریں...", lang)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
            }

            // Category chips
            item {
                LazyRow(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCat == "all",
                            onClick = { selectedCat = "all" },
                            label = { Text(S.t("All", "سب", lang)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCat == "recommended",
                            onClick = { selectedCat = "recommended" },
                            label = { Text(if (isMorningTime) S.t("Morning", "صبح", lang) else S.t("Evening", "شام", lang)) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = selectedCat == "fav",
                            onClick = { selectedCat = "fav" },
                            label = { Text(S.t("Favorites", "پسندیدہ", lang)) }
                        )
                    }
                    items(DuasData.categories) { cat ->
                        FilterChip(
                            selected = selectedCat == cat.id,
                            onClick = { selectedCat = cat.id },
                            label = { Text(if (lang == AppLang.UR) cat.ur else cat.en) }
                        )
                    }
                }
            }

            items(filteredDuas, key = { it.id }) { dua ->
                val count = repeatMap[dua.id] ?: 0
                val isFav = favSet.contains(dua.id)
                val done = count >= dua.repeatCount

                GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (lang == AppLang.UR) dua.titleUr else dua.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent,
                                modifier = Modifier.weight(1f)
                            )
                            Row {
                                IconButton(onClick = { onToggleFavorite(dua.id) }, modifier = Modifier.size(38.dp)) {
                                    Icon(
                                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (isFav) sahar.goldAccent else sahar.subtleText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { copyToClipboard(context, "${dua.arabic}\n${dua.transliteration}\n${dua.english} (${dua.reference})") },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = sahar.subtleText, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    onClick = {
                                        ShareCardGenerator.shareIslamicCard(
                                            context = context,
                                            badge = dua.titleEn,
                                            arabic = dua.arabic,
                                            translation = if (lang == AppLang.UR) dua.urdu else dua.english,
                                            reference = dua.reference
                                        )
                                    },
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = "Share", tint = sahar.goldAccent, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        ArabicText(text = dua.arabic, fontSize = (23 * fontScale).sp)

                        Text(
                            text = dua.transliteration,
                            style = MaterialTheme.typography.bodyMedium,
                            color = sahar.goldAccent.copy(alpha = 0.9f)
                        )

                        UrduText(text = dua.urdu, fontSize = (15 * prefs.urduFontScale).sp)

                        Text(
                            text = dua.english,
                            fontSize = (14 * prefs.englishFontScale).sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = dua.reference,
                                style = MaterialTheme.typography.labelSmall,
                                color = sahar.subtleText,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (done) DeepEmerald else sahar.goldAccent.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, if (done) EmeraldGlow else sahar.goldAccent),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        val next = if (count >= dua.repeatCount) 0 else count + 1
                                        repeatMap[dua.id] = next
                                    }
                            ) {
                                Text(
                                    text = "${S.t("Count", "گنتی", lang)}: $count/${dua.repeatCount}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (done) Ivory else sahar.goldAccent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
