package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AyahNoteEntity
import com.example.data.model.AppLang
import com.example.data.model.AyahItem
import com.example.data.model.UserPreferences
import com.example.data.staticdata.SurahListData
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold

@Composable
fun QuranScreen(
    prefs: UserPreferences,
    ayahNotes: List<AyahNoteEntity>,
    searchResults: List<AyahItem>,
    searchingTranslation: Boolean,
    onSearchTranslations: (String) -> Unit,
    onClearTranslationSearch: () -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onOpenSurah: (Int) -> Unit
) {
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Surahs, 1=Juz 30 Index, 2=Bookmarks
    var showKhatamSheet by remember { mutableStateOf(false) }

    val lastMeta = remember(prefs.lastReadSurah) {
        SurahListData.all114.find { it.number == prefs.lastReadSurah } ?: SurahListData.all114.first()
    }

    val filteredSurahs = remember(query) {
        val q = query.trim()
        if (q.isEmpty()) SurahListData.all114
        else SurahListData.all114.filter {
            it.englishName.contains(q, true) ||
                it.englishMeaning.contains(q, true) ||
                it.arabicName.contains(q) ||
                it.urduName.contains(q) ||
                it.number.toString() == q
        }
    }

    val bookmarked = remember(ayahNotes) {
        ayahNotes.filter { it.isBookmarked || it.noteText.isNotBlank() }
    }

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
                modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    S.t("The Noble Qur'an", "قرآنِ مجید", lang),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
                IconButton(
                    onClick = { showKhatamSheet = true },
                    modifier = Modifier.size(48.dp).testTag("quran_khatam_button")
                ) {
                    Icon(Icons.Default.TrackChanges, contentDescription = "Khatam Planner", tint = sahar.goldAccent)
                }
            }
        }

        // Resume Last Read Card
        item {
            GlassCard(
                modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth().testTag("quran_resume_card"),
                onClick = { onOpenSurah(lastMeta.number) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(44.dp).clip(CircleShape).background(DeepEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = SoftGold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            S.t("Continue Reading", "تلاوت جاری رکھیں", lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = sahar.goldAccent
                        )
                        Text(
                            "${lastMeta.number}. ${lastMeta.englishName} • Ayah ${prefs.lastReadAyah}",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        lastMeta.arabicName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        color = sahar.goldAccent
                    )
                }
            }
        }

        // Search Surah or Translation Text
        item {
            Column(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        if (it.trim().length >= 4 && filteredSurahs.isEmpty()) {
                            onSearchTranslations(it)
                        } else if (it.isBlank()) {
                            onClearTranslationSearch()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("quran_search_input"),
                    placeholder = { Text(S.t("Search Surah name, # or translation...", "سورت کا نام، نمبر یا ترجمہ تلاش کریں...", lang)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchingTranslation) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp)
                )
                if (query.trim().length >= 3 && searchResults.isEmpty() && !searchingTranslation) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = S.t("Search inside Qur'an translation text →", "قرآن کے ترجمے میں تلاش کریں ←", lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = sahar.emeraldGlow,
                        modifier = Modifier.clickable { onSearchTranslations(query) }.padding(vertical = 4.dp)
                    )
                }
            }
        }

        // Tabs: Surahs / 30 Juz / Bookmarks
        item {
            Row(
                modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    S.t("114 Surahs", "۱۱۴ سورتیں", lang),
                    S.t("30 Juz", "۳۰ پارے", lang),
                    S.t("Bookmarks (${bookmarked.size})", "بک مارکس (${bookmarked.size})", lang)
                ).forEachIndexed { idx, lbl ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(lbl) }
                    )
                }
            }
        }

        // Translation Search Hits
        if (searchResults.isNotEmpty()) {
            item {
                Text(
                    S.t("Translation Matches", "ترجمے کے نتائج", lang),
                    style = MaterialTheme.typography.titleMedium,
                    color = sahar.goldAccent,
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()
                )
            }
            items(searchResults) { hit ->
                GlassCard(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    cornerRadius = 18.dp,
                    onClick = { onOpenSurah(hit.surahNumber) }
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            "${hit.urduText} (${hit.surahNumber}:${hit.numberInSurah})",
                            style = MaterialTheme.typography.labelLarge,
                            color = sahar.goldAccent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(hit.englishText, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        when (activeTab) {
            0 -> items(filteredSurahs, key = { it.number }) { surah ->
                GlassCard(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                        .testTag("surah_item_${surah.number}"),
                    cornerRadius = 20.dp,
                    onClick = { onOpenSurah(surah.number) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(sahar.goldAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${surah.number}", style = MaterialTheme.typography.labelLarge, color = sahar.goldAccent)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (lang == AppLang.UR) surah.urduName else surah.englishName,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${surah.englishMeaning} • ${if (surah.isMeccan) "Meccan" else "Medinan"} • ${surah.ayahCount} Ayahs",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                        Text(
                            text = surah.arabicName,
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            color = sahar.goldAccent
                        )
                    }
                }
            }

            1 -> items((1..30).toList()) { juz ->
                val surahsInJuz = SurahListData.all114.filter { it.juzStart == juz }
                val firstSurah = surahsInJuz.firstOrNull() ?: SurahListData.all114.last()
                GlassCard(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    cornerRadius = 18.dp,
                    onClick = { onOpenSurah(firstSurah.number) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(shape = CircleShape, color = DeepEmerald, modifier = Modifier.size(38.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$juz", color = SoftGold, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(S.t("Juz $juz", "پارہ $juz", lang), style = MaterialTheme.typography.titleMedium)
                            Text(
                                surahsInJuz.joinToString(", ") { it.englishName }.ifEmpty { "Continues from ${firstSurah.englishName}" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }
            }

            2 -> if (bookmarked.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(24.dp).fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = sahar.goldAccent, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                S.t("No bookmarks or notes yet. Tap bookmark on any Ayah while reading.", "ابھی کوئی بک مارک نہیں ہے۔ تلاوت کے دوران کسی بھی آیت کو محفوظ کریں۔", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }
            } else {
                items(bookmarked) { note ->
                    val meta = SurahListData.all114.find { it.number == note.surahNumber }
                    GlassCard(
                        modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                        cornerRadius = 18.dp,
                        onClick = { onOpenSurah(note.surahNumber) }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                "${meta?.englishName ?: "Surah ${note.surahNumber}"} • Ayah ${note.ayahNumber}",
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
                            if (note.noteText.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(note.noteText, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKhatamSheet) {
        KhatamPlannerSheet(
            prefs = prefs,
            onUpdatePrefs = onUpdatePrefs,
            onDismiss = { showKhatamSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KhatamPlannerSheet(
    prefs: UserPreferences,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = prefs.language
    val sahar = LocalSaharColors.current
    val totalPages = 604
    val pagesPerDay = (totalPages / prefs.khatamDaysTarget.coerceAtLeast(1)).coerceAtLeast(1)
    val progress = (prefs.khatamPagesRead.toFloat() / totalPages).coerceIn(0f, 1f)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                S.t("Qur'an Khatam Planner", "ختمِ قرآن پلانر", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Text(
                S.t(
                    "Finish in ${prefs.khatamDaysTarget} days → ~$pagesPerDay pages/day (~${(pagesPerDay / 5f).coerceAtLeast(1f).toInt()} pages per Salah)",
                    "${prefs.khatamDaysTarget} دن میں ختم → روزانہ $pagesPerDay صفحات",
                    lang
                ),
                style = MaterialTheme.typography.bodyLarge,
                color = sahar.goldAccent
            )
            Slider(
                value = prefs.khatamDaysTarget.toFloat(),
                onValueChange = { d -> onUpdatePrefs { it.copy(khatamDaysTarget = d.toInt()) } },
                valueRange = 7f..180f
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                color = sahar.emeraldGlow
            )
            Text("${prefs.khatamPagesRead} / $totalPages pages (${(progress * 100).toInt()}%)")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        onUpdatePrefs { it.copy(khatamPagesRead = (it.khatamPagesRead + pagesPerDay).coerceAtMost(totalPages)) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(S.t("+$pagesPerDay Pages Today", "+$pagesPerDay صفحات شامل کریں", lang))
                }
                Button(
                    onClick = { onUpdatePrefs { it.copy(khatamPagesRead = 0) } },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(S.reset(lang))
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
