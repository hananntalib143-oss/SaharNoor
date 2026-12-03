/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Psychology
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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AyahHighlightEntity
import com.example.data.local.AyahNoteEntity
import com.example.data.local.CachedSurahEntity
import com.example.data.local.HifzCardEntity
import com.example.data.model.AppLang
import com.example.data.model.AyahItem
import com.example.data.model.UserPreferences
import com.example.data.staticdata.SurahListData
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DawnViolet
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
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
    onOpenSurah: (Int) -> Unit,
    // v2.0 Optional Params
    ayahHighlights: List<AyahHighlightEntity> = emptyList(),
    cachedSurahs: List<CachedSurahEntity> = emptyList(),
    hifzCards: List<HifzCardEntity> = emptyList(),
    onDownloadSurah: (Int) -> Unit = {},
    onDeleteCachedSurah: (String) -> Unit = {},
    onReviewHifzCard: (HifzCardEntity, Int) -> Unit = { _, _ -> },
    onRemoveHighlight: (Int, Int) -> Unit = { _, _ -> }
) {
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var query by remember { mutableStateOf("") }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Surahs, 1=Juz, 2=Bookmarks, 3=Highlights, 4=Hifz SM-2
    var showKhatamSheet by remember { mutableStateOf(false) }
    var showOfflineSheet by remember { mutableStateOf(false) }
    var selectedFolder by remember { mutableStateOf("All") }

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
    val folders = remember(ayahHighlights) {
        listOf("All") + ayahHighlights.map { it.folderName }.distinct().sorted()
    }
    val filteredHighlights = remember(ayahHighlights, selectedFolder) {
        if (selectedFolder == "All") ayahHighlights else ayahHighlights.filter { it.folderName == selectedFolder }
    }
    val nowMs = remember { System.currentTimeMillis() }
    val dueHifzCards = remember(hifzCards, nowMs) {
        hifzCards.filter { it.nextReviewMs <= nowMs }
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
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    S.t("The Noble Qur'an", "قرآنِ مجید", lang),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
                Row {
                    IconButton(
                        onClick = { showOfflineSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_offline_manager_button")
                    ) {
                        Icon(Icons.Default.CloudDownload, contentDescription = "Offline Storage", tint = sahar.goldAccent)
                    }
                    IconButton(
                        onClick = { showKhatamSheet = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("quran_khatam_button")
                    ) {
                        Icon(Icons.Default.TrackChanges, contentDescription = "Khatam Planner", tint = sahar.goldAccent)
                    }
                }
            }
        }

        // Resume Last Read Card
        item {
            GlassCard(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .testTag("quran_resume_card"),
                onClick = { onOpenSurah(lastMeta.number) }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(DeepEmerald),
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
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
            ) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quran_search_input"),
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
                        modifier = Modifier
                            .clickable { onSearchTranslations(query) }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        // Tabs: Surahs / 30 Juz / Bookmarks / Highlights / Hifz Queue
        item {
            LazyRow(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    S.t("114 Surahs", "۱۱۴ سورتیں", lang),
                    S.t("30 Juz", "۳۰ پارے", lang),
                    S.t("Bookmarks (${bookmarked.size})", "بک مارکس (${bookmarked.size})", lang),
                    S.t("Highlights (${ayahHighlights.size})", "ہائی لائٹس (${ayahHighlights.size})", lang),
                    S.t("Hifz Review (${dueHifzCards.size})", "حفظ دہرائی (${dueHifzCards.size})", lang)
                )
                items(tabs.indices.toList()) { idx ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(tabs[idx]) },
                        modifier = Modifier.testTag("quran_tab_$idx")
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
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth()
                )
            }
            items(searchResults) { hit ->
                GlassCard(
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth(),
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
                val isCached = cachedSurahs.any { it.cacheKey.startsWith("${surah.number}_") }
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
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) surah.urduName else surah.englishName,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                if (isCached) {
                                    Text("• Offline", style = MaterialTheme.typography.labelSmall, color = sahar.emeraldGlow)
                                }
                            }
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
                    modifier = Modifier
                        .widthIn(max = 540.dp)
                        .fillMaxWidth(),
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
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(24.dp)
                                .fillMaxWidth(),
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
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth(),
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

            3 -> {
                // Bookmark Folders & Colored Highlights
                item {
                    LazyRow(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(folders) { folder ->
                            FilterChip(
                                selected = selectedFolder == folder,
                                onClick = { selectedFolder = folder },
                                label = { Text(folder) }
                            )
                        }
                    }
                }
                if (filteredHighlights.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                S.t("No highlighted verses yet. Color-code any Ayah into folders inside the Surah reader.", "ابھی کوئی ہائی لائٹ شدہ آیت نہیں ہے۔ تلاوت کے دوران آیات کو رنگ اور فولڈر دیں۔", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(filteredHighlights, key = { "${it.surahNumber}:${it.ayahNumber}" }) { hl ->
                        val meta = SurahListData.all114.find { it.number == hl.surahNumber }
                        val hlColor = when (hl.colorIndex) {
                            1 -> EmeraldGlow
                            2 -> DawnRose
                            3 -> DawnViolet
                            else -> Gold
                        }
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth(),
                            cornerRadius = 18.dp,
                            onClick = { onOpenSurah(hl.surahNumber) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(hlColor)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${meta?.englishName ?: "Surah ${hl.surahNumber}"} ${hl.surahNumber}:${hl.ayahNumber}",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(hl.folderName, style = MaterialTheme.typography.labelLarge, color = hlColor)
                                }
                                IconButton(onClick = { onRemoveHighlight(hl.surahNumber, hl.ayahNumber) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Remove Highlight", tint = sahar.subtleText)
                                }
                            }
                        }
                    }
                }
            }

            4 -> {
                // Hifz Spaced Repetition Queue (Sabaq / Sabqi / Manzil)
                item {
                    GlassCard(
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Psychology, contentDescription = null, tint = sahar.emeraldGlow)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    S.t("Hifz Spaced Repetition (SM-2)", "حفظ دہرائی نظام (سبق، سبقی، منزل)", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                            }
                            Text(
                                S.t(
                                    "Mark ayahs as memorized in Hifz Recall Mode inside any Surah to build your daily Sabaq, Sabqi, and Manzil review queue.",
                                    "سورت پڑھتے ہوئے حفظ موڈ میں آیات محفوظ کریں تاکہ روزانہ سبق، سبقی اور منزل کی دہرائی ہو سکے۔",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }

                if (hifzCards.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                S.t("No Hifz cards queued yet.", "ابھی حفظ کے کوئی کارڈز شامل نہیں ہیں۔", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                } else {
                    items(hifzCards, key = { it.id }) { card ->
                        val meta = SurahListData.all114.find { it.number == card.surahNumber }
                        val isDue = card.nextReviewMs <= nowMs
                        GlassCard(
                            modifier = Modifier
                                .widthIn(max = 540.dp)
                                .fillMaxWidth(),
                            cornerRadius = 18.dp
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${meta?.englishName ?: "Surah ${card.surahNumber}"} ${card.surahNumber}:${card.ayahNumber}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.goldAccent,
                                        modifier = Modifier.clickable { onOpenSurah(card.surahNumber) }
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isDue) DeepEmerald else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            "${card.stage} • ${card.intervalDays}d",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isDue) Ivory else sahar.subtleText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onReviewHifzCard(card, 1) },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(S.t("Hard", "مشکل", lang), fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onReviewHifzCard(card, 3) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                                    ) {
                                        Text(S.t("Good", "اچھا", lang), fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = { onReviewHifzCard(card, 5) },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Color(0xFF0A1224))
                                    ) {
                                        Text(S.t("Easy", "آسان", lang), fontSize = 12.sp)
                                    }
                                }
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

    if (showOfflineSheet) {
        OfflineQuranStorageSheet(
            lang = lang,
            cachedSurahs = cachedSurahs,
            onDownloadSurah = onDownloadSurah,
            onDeleteCachedSurah = onDeleteCachedSurah,
            onDismiss = { showOfflineSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OfflineQuranStorageSheet(
    lang: AppLang,
    cachedSurahs: List<CachedSurahEntity>,
    onDownloadSurah: (Int) -> Unit,
    onDeleteCachedSurah: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sahar = LocalSaharColors.current
    val surahCaches = remember(cachedSurahs) {
        cachedSurahs.filter { !it.cacheKey.startsWith("tafsir_") && !it.cacheKey.startsWith("tajweed_") }
    }
    val totalKb = remember(cachedSurahs) {
        cachedSurahs.sumOf { it.jsonPayload.length } / 1024
    }
    val quickPack = listOf(1, 18, 36, 55, 67, 112, 113, 114)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                S.t("Offline Qur'an & Storage", "آف لائن قرآن اور اسٹوریج", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Text(
                S.t(
                    "${surahCaches.size} Surah editions cached • Approx. $totalKb KB used",
                    "${surahCaches.size} سورتیں محفوظ • تقریباً $totalKb KB اسٹوریج",
                    lang
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = sahar.goldAccent
            )

            Text(S.t("Quick Offline Downloads", "فوری آف لائن ڈاؤن لوڈ", lang), style = MaterialTheme.typography.titleMedium)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                quickPack.take(4).forEach { sNum ->
                    val meta = SurahListData.all114.find { it.number == sNum }
                    FilterChip(
                        selected = surahCaches.any { it.cacheKey.startsWith("${sNum}_") },
                        onClick = { onDownloadSurah(sNum) },
                        label = { Text(meta?.englishName?.substringAfter("Al-") ?: "S$sNum", fontSize = 11.sp) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                quickPack.drop(4).forEach { sNum ->
                    val meta = SurahListData.all114.find { it.number == sNum }
                    FilterChip(
                        selected = surahCaches.any { it.cacheKey.startsWith("${sNum}_") },
                        onClick = { onDownloadSurah(sNum) },
                        label = { Text(meta?.englishName?.substringAfter("Al-") ?: "S$sNum", fontSize = 11.sp) }
                    )
                }
            }

            if (surahCaches.isNotEmpty()) {
                Text(S.t("Cached Items", "محفوظ شدہ سورتیں", lang), style = MaterialTheme.typography.titleMedium)
                surahCaches.forEach { item ->
                    val surahNum = item.cacheKey.substringBefore("_").toIntOrNull()
                    val name = surahNum?.let { n -> SurahListData.all114.find { it.number == n }?.englishName } ?: item.cacheKey
                    val kb = (item.jsonPayload.length / 1024).coerceAtLeast(1)
                    GlassCard(cornerRadius = 16.dp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(name, style = MaterialTheme.typography.titleMedium)
                                Text("$kb KB • ${item.cacheKey}", style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                            }
                            IconButton(onClick = { onDeleteCachedSurah(item.cacheKey) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete cached surah", tint = sahar.subtleText)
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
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
