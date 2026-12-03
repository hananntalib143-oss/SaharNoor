/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.AyahHighlightEntity
import com.example.data.local.AyahNoteEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.model.AppLang
import com.example.data.model.AyahItem
import com.example.data.model.UserPreferences
import com.example.data.remote.QuranApi
import com.example.data.staticdata.SurahListData
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DawnViolet
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.utils.AudioPlaybackState
import com.example.utils.QuranAudioPlayer
import com.example.utils.ShareCardGenerator
import com.example.viewmodel.AiExplainState
import com.example.viewmodel.SurahLoadState
import com.example.viewmodel.TafsirLoadState
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    prefs: UserPreferences,
    surahState: SurahLoadState,
    audioState: AudioPlaybackState,
    ayahNotes: List<AyahNoteEntity>,
    hifzProgress: HifzProgressEntity?,
    aiExplainState: AiExplainState,
    onLoadSurah: () -> Unit,
    onPlayAyah: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onSaveNote: (Int, String) -> Unit,
    onToggleHifzAyah: (Int) -> Unit,
    onExplainAyah: (AyahItem) -> Unit,
    onDismissExplain: () -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onBack: () -> Unit,
    // v2.0 Optional Params
    tafsirState: TafsirLoadState = TafsirLoadState.Idle,
    tajweedMap: Map<Int, String> = emptyMap(),
    ayahHighlights: List<AyahHighlightEntity> = emptyList(),
    onExplainAyahWithLevel: ((AyahItem, String) -> Unit)? = null,
    onRequestAiConsent: () -> Unit = {},
    onLoadTajweed: () -> Unit = {},
    onLoadTafsir: (Int) -> Unit = {},
    onDismissTafsir: () -> Unit = {},
    onSetHighlight: (Int, Int, Int, String) -> Unit = { _, _, _, _ -> },
    onRemoveHighlight: (Int, Int) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val meta = remember(surahNumber) {
        SurahListData.all114.find { it.number == surahNumber } ?: SurahListData.all114.first()
    }
    var showReaderSettings by remember { mutableStateOf(false) }
    var hifzRecallMode by remember { mutableStateOf(false) }
    var mushafPageMode by remember { mutableStateOf(false) }
    var tajweedMode by remember { mutableStateOf(false) }
    var explainLevel by remember { mutableStateOf("simple") }
    var lastExplainedAyah by remember { mutableStateOf<AyahItem?>(null) }
    var revealedAyahs by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var noteDialogAyah by remember { mutableStateOf<Int?>(null) }
    var wordModalAyah by remember { mutableStateOf<AyahItem?>(null) }
    var highlightDialogAyah by remember { mutableStateOf<Int?>(null) }
    var reciteDialogAyah by remember { mutableStateOf<AyahItem?>(null) }

    val listState = rememberLazyListState()

    // Arabic TextToSpeech for Word-by-Word pronunciation
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("ar")
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { tts.stop(); tts.shutdown() }
        }
    }

    LaunchedEffect(surahNumber, prefs.quranUrduEdition) {
        onLoadSurah()
    }

    LaunchedEffect(tajweedMode, surahNumber) {
        if (tajweedMode && tajweedMap.isEmpty()) {
            onLoadTajweed()
        }
    }

    // Auto-scroll to currently playing ayah
    LaunchedEffect(audioState.ayahInSurah, audioState.surahNumber) {
        if (!mushafPageMode && audioState.surahNumber == surahNumber && audioState.ayahInSurah > 0) {
            val targetIdx = audioState.ayahInSurah.coerceAtLeast(0)
            runCatching { listState.animateScrollToItem(targetIdx) }
        }
    }

    val bgOverride = when (prefs.quranReaderTheme) {
        1 -> Color(0xFFFAF7F0)
        2 -> Midnight
        3 -> Color(0xFFF3E7D3)
        else -> MaterialTheme.colorScheme.background
    }
    val fgOverride = when (prefs.quranReaderTheme) {
        1, 3 -> Color(0xFF1E201E)
        2 -> Ivory
        else -> MaterialTheme.colorScheme.onBackground
    }

    val memorizedSet = remember(hifzProgress) {
        hifzProgress?.memorizedAyahsCsv
            ?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
    }

    val highlightMap = remember(ayahHighlights, surahNumber) {
        ayahHighlights.filter { it.surahNumber == surahNumber }.associateBy { it.ayahNumber }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgOverride)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = "${meta.number}. ${meta.englishName}",
            subtitle = "${meta.arabicName} • ${meta.ayahCount} Ayahs • Juz ${meta.juzStart}",
            onBack = onBack,
            trailing = {
                Row {
                    IconButton(
                        onClick = { mushafPageMode = !mushafPageMode },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("reader_mushaf_toggle")
                    ) {
                        Icon(
                            Icons.Default.AutoStories,
                            contentDescription = "Mushaf Page Mode",
                            tint = if (mushafPageMode) sahar.emeraldGlow else sahar.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { tajweedMode = !tajweedMode },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("reader_tajweed_toggle")
                    ) {
                        Icon(
                            Icons.Default.ColorLens,
                            contentDescription = "Tajweed Colors",
                            tint = if (tajweedMode) sahar.emeraldGlow else sahar.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { hifzRecallMode = !hifzRecallMode },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("reader_hifz_toggle")
                    ) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = "Hifz Recall Mode",
                            tint = if (hifzRecallMode) sahar.emeraldGlow else sahar.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { onPlayAyah(1) },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("reader_play_surah")
                    ) {
                        Icon(
                            if (audioState.surahNumber == surahNumber && audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play Surah",
                            tint = sahar.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { showReaderSettings = true },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("reader_settings_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Reader Settings", tint = sahar.goldAccent)
                    }
                }
            }
        )

        if (tajweedMode) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = sahar.glassSurface,
                border = BorderStroke(1.dp, sahar.glassBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(S.t("Tajweed:", "تجوید:", lang), style = MaterialTheme.typography.labelLarge, color = sahar.goldAccent)
                    TajweedLegendDot("Ghunnah", EmeraldGlow)
                    TajweedLegendDot("Madd", Gold)
                    TajweedLegendDot("Qalqalah", DawnRose)
                    TajweedLegendDot("Idgham", Color(0xFF60A5FA))
                }
            }
        }

        when (surahState) {
            is SurahLoadState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = sahar.goldAccent)
                        Spacer(Modifier.height(10.dp))
                        Text(S.t("Loading Surah...", "سورت لوڈ ہو رہی ہے...", lang), color = fgOverride)
                    }
                }
            }

            is SurahLoadState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(surahState.message, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = onLoadSurah) {
                            Text(S.retry(lang))
                        }
                    }
                }
            }

            is SurahLoadState.Success -> {
                if (mushafPageMode) {
                    // Mushaf Page Mode using HorizontalPager (groups ayahs cleanly into ~8-ayah pages)
                    val pages = remember(surahState.ayahs) { surahState.ayahs.chunked(8) }
                    val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
                    Column(modifier = Modifier.fillMaxSize()) {
                        Surface(
                            color = DeepEmerald.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    S.t("Mushaf View • Swipe pages", "مصحف منظر • صفحہ پلٹیں", lang),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    "${pagerState.currentPage + 1} / ${pages.size.coerceAtLeast(1)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sahar.emeraldGlow
                                )
                            }
                        }
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { pageIdx ->
                            val pageAyahs = pages[pageIdx]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                GlassCard(
                                    modifier = Modifier
                                        .widthIn(max = 580.dp)
                                        .fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        if (pageIdx == 0 && surahNumber != 1 && surahNumber != 9) {
                                            ArabicText(
                                                text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                fontSize = (24 * prefs.arabicFontScale).sp,
                                                color = sahar.goldAccent,
                                                textAlign = TextAlign.Center,
                                                quranFont = true
                                            )
                                        }
                                        val combinedArabic = pageAyahs.joinToString("  ") {
                                            val raw = if (tajweedMode) stripTajweedTags(tajweedMap[it.numberInSurah] ?: it.arabicText) else it.arabicText
                                            "$raw ﴿${it.numberInSurah}﴾"
                                        }
                                        ArabicText(
                                            text = combinedArabic,
                                            fontSize = (26 * prefs.arabicFontScale).sp,
                                            color = fgOverride,
                                            textAlign = TextAlign.Justify,
                                            quranFont = true
                                        )
                                        if (prefs.quranShowEnglish || prefs.quranShowUrdu) {
                                            pageAyahs.forEach { ay ->
                                                val txt = if (lang == AppLang.UR && ay.urduText.isNotBlank()) ay.urduText else ay.englishText
                                                Text(
                                                    "${ay.numberInSurah}. $txt",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = fgOverride.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(60.dp))
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 100.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Bismillah Header (except Surah 1 where it's Ayah 1, and Surah 9 At-Tawbah)
                        if (surahNumber != 1 && surahNumber != 9) {
                            item {
                                GlassCard(
                                    modifier = Modifier
                                        .widthIn(max = 580.dp)
                                        .fillMaxWidth()
                                ) {
                                    ArabicText(
                                        text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                        fontSize = (26 * prefs.arabicFontScale).sp,
                                        color = sahar.goldAccent,
                                        textAlign = TextAlign.Center,
                                        quranFont = true,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        }

                        if (hifzRecallMode) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = DeepEmerald.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .widthIn(max = 580.dp)
                                        .fillMaxWidth()
                                ) {
                                    Text(
                                        text = S.t(
                                            "Hifz Recall Mode Active (${memorizedSet.size}/${meta.ayahCount} memorized) — Tap eye to reveal",
                                            "حفظ موڈ فعال (${memorizedSet.size}/${meta.ayahCount} یاد) — دیکھنے کے لیے آنکھ پر کلک کریں",
                                            lang
                                        ),
                                        color = SoftGold,
                                        style = MaterialTheme.typography.labelLarge,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }

                        items(surahState.ayahs, key = { it.numberInSurah }) { ayah ->
                            val isPlayingThis = audioState.surahNumber == surahNumber && audioState.ayahInSurah == ayah.numberInSurah
                            val noteEntity = ayahNotes.find { it.surahNumber == surahNumber && it.ayahNumber == ayah.numberInSurah }
                            val isBookmarked = noteEntity?.isBookmarked == true
                            val isMemorized = memorizedSet.contains(ayah.numberInSurah)
                            val isHidden = hifzRecallMode && !revealedAyahs.contains(ayah.numberInSurah)
                            val highlight = highlightMap[ayah.numberInSurah]
                            val hlAccent = highlight?.let {
                                when (it.colorIndex) {
                                    1 -> EmeraldGlow
                                    2 -> DawnRose
                                    3 -> DawnViolet
                                    else -> Gold
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .widthIn(max = 580.dp)
                                    .fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = when {
                                    isPlayingThis -> DeepEmerald.copy(alpha = 0.28f)
                                    hlAccent != null -> hlAccent.copy(alpha = 0.14f)
                                    prefs.quranReaderTheme == 1 -> Color.White
                                    prefs.quranReaderTheme == 3 -> Color(0xFFFAF0DF)
                                    else -> sahar.glassSurface
                                },
                                border = BorderStroke(
                                    if (isPlayingThis || hlAccent != null) 1.5.dp else 1.dp,
                                    when {
                                        isPlayingThis -> sahar.emeraldGlow
                                        hlAccent != null -> hlAccent.copy(alpha = 0.75f)
                                        else -> sahar.glassBorder
                                    }
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Top bar: Ornamental Ayah badge + Highlight folder + Actions
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(sahar.goldAccent.copy(alpha = 0.2f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    "${ayah.numberInSurah}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = sahar.goldAccent
                                                )
                                            }
                                            if (ayah.hasSajdah) {
                                                Surface(shape = RoundedCornerShape(8.dp), color = sahar.goldAccent.copy(alpha = 0.22f)) {
                                                    Text(
                                                        "۩ Sajdah",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = sahar.goldAccent,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                            if (highlight != null) {
                                                Surface(shape = RoundedCornerShape(8.dp), color = (hlAccent ?: Gold).copy(alpha = 0.22f)) {
                                                    Text(
                                                        highlight.folderName,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = hlAccent ?: Gold,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (hifzRecallMode) {
                                                IconButton(
                                                    onClick = {
                                                        revealedAyahs = if (isHidden) revealedAyahs + ayah.numberInSurah else revealedAyahs - ayah.numberInSurah
                                                    },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        if (isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                                        contentDescription = "Reveal",
                                                        tint = sahar.goldAccent,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { onToggleHifzAyah(ayah.numberInSurah) },
                                                    modifier = Modifier.size(36.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.CheckCircle,
                                                        contentDescription = "Memorized",
                                                        tint = if (isMemorized) sahar.emeraldGlow else sahar.subtleText,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { onPlayAyah(ayah.numberInSurah) }, modifier = Modifier.size(34.dp)) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = "Play Ayah", tint = sahar.goldAccent, modifier = Modifier.size(19.dp))
                                            }
                                            IconButton(onClick = { onToggleBookmark(ayah.numberInSurah) }, modifier = Modifier.size(34.dp)) {
                                                Icon(
                                                    if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                    contentDescription = "Bookmark",
                                                    tint = if (isBookmarked) sahar.goldAccent else sahar.subtleText,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                            IconButton(onClick = { highlightDialogAyah = ayah.numberInSurah }, modifier = Modifier.size(34.dp)) {
                                                Icon(Icons.Default.Palette, contentDescription = "Highlight", tint = hlAccent ?: sahar.subtleText, modifier = Modifier.size(17.dp))
                                            }
                                            IconButton(onClick = { noteDialogAyah = ayah.numberInSurah }, modifier = Modifier.size(34.dp)) {
                                                Icon(Icons.Default.EditNote, contentDescription = "Add Note", tint = sahar.subtleText, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(
                                                onClick = { copyToClipboard(context, "${ayah.arabicText}\n${ayah.englishText} (${meta.englishName} ${surahNumber}:${ayah.numberInSurah})") },
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Ayah", tint = sahar.subtleText, modifier = Modifier.size(16.dp))
                                            }
                                            IconButton(
                                                onClick = {
                                                    ShareCardGenerator.shareIslamicCard(
                                                        context = context,
                                                        badge = "Surah ${meta.englishName} ${surahNumber}:${ayah.numberInSurah}",
                                                        arabic = ayah.arabicText,
                                                        translation = if (lang == AppLang.UR || lang == AppLang.AR) ayah.urduText else ayah.englishText,
                                                        reference = "Qur'an $surahNumber:${ayah.numberInSurah}",
                                                        showWatermark = prefs.cardWatermarkEnabled
                                                    )
                                                },
                                                modifier = Modifier.size(34.dp)
                                            ) {
                                                Icon(Icons.Default.Share, contentDescription = "Share Card", tint = sahar.goldAccent, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    // Arabic Uthmani / Tajweed Text
                                    if (isHidden) {
                                        Text(
                                            text = S.t("•••••• (Tap eye to recall Arabic)", "•••••• (آیت دیکھنے کے لیے آنکھ دبائیں)", lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = sahar.subtleText,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 8.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    } else if (tajweedMode && tajweedMap[ayah.numberInSurah] != null) {
                                        val annotated = remember(tajweedMap[ayah.numberInSurah], fgOverride) {
                                            parseTajweedAnnotated("${tajweedMap[ayah.numberInSurah]} ﴿${ayah.numberInSurah}﴾", fgOverride)
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Text(
                                                text = annotated,
                                                modifier = Modifier.fillMaxWidth(),
                                                fontFamily = AmiriQuranFontFamily,
                                                fontSize = (26 * prefs.arabicFontScale).sp,
                                                lineHeight = (26 * prefs.arabicFontScale * 1.75f).sp,
                                                textAlign = TextAlign.Right
                                            )
                                        }
                                    } else {
                                        ArabicText(
                                            text = "${ayah.arabicText} ﴿${ayah.numberInSurah}﴾",
                                            fontSize = (26 * prefs.arabicFontScale).sp,
                                            color = fgOverride,
                                            quranFont = true
                                        )
                                    }

                                    if (prefs.quranShowTranslit && ayah.transliteration.isNotBlank()) {
                                        Text(
                                            text = ayah.transliteration,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = sahar.goldAccent
                                        )
                                    }

                                    if (prefs.quranShowUrdu && ayah.urduText.isNotBlank()) {
                                        UrduText(
                                            text = ayah.urduText,
                                            fontSize = (16 * prefs.urduFontScale).sp,
                                            color = fgOverride.copy(alpha = 0.88f)
                                        )
                                    }

                                    if (prefs.quranShowEnglish && ayah.englishText.isNotBlank()) {
                                        Text(
                                            text = ayah.englishText,
                                            fontSize = (15 * prefs.englishFontScale).sp,
                                            lineHeight = (22 * prefs.englishFontScale).sp,
                                            color = fgOverride.copy(alpha = 0.86f)
                                        )
                                    }

                                    if (!noteEntity?.noteText.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = sahar.goldAccent.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = "Note: ${noteEntity?.noteText}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = sahar.goldAccent,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }

                                    // v2.0 Ayah Study Actions Row: Tafsir | Words | Recite Check | Explain (AI)
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AyahToolPill(
                                            icon = Icons.Default.MenuBook,
                                            label = S.t("Tafsir", "تفسیر", lang),
                                            tint = sahar.goldAccent,
                                            bg = sahar.goldAccent.copy(alpha = 0.14f),
                                            onClick = { onLoadTafsir(ayah.numberInSurah) }
                                        )
                                        AyahToolPill(
                                            icon = Icons.Default.Translate,
                                            label = S.t("Words", "الفاظ", lang),
                                            tint = Ivory,
                                            bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                            onClick = { wordModalAyah = ayah }
                                        )
                                        AyahToolPill(
                                            icon = Icons.Default.Mic,
                                            label = S.t("Recite", "تلاوت چیک", lang),
                                            tint = DawnRose,
                                            bg = DawnRose.copy(alpha = 0.14f),
                                            onClick = { reciteDialogAyah = ayah }
                                        )
                                        AyahToolPill(
                                            icon = Icons.Default.AutoAwesome,
                                            label = S.t("Explain (AI)", "وضاحت (AI)", lang),
                                            tint = sahar.emeraldGlow,
                                            bg = DeepEmerald.copy(alpha = 0.25f),
                                            onClick = {
                                                if (!prefs.aiEnabled) {
                                                    onRequestAiConsent()
                                                } else {
                                                    lastExplainedAyah = ayah
                                                    onExplainAyahWithLevel?.invoke(ayah, explainLevel) ?: onExplainAyah(ayah)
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

            is SurahLoadState.Idle -> Unit
        }
    }

    // Tafsir Dialog (Classical Verified API Tafsir — Never AI)
    if (tafsirState !is TafsirLoadState.Idle) {
        AlertDialog(
            onDismissRequest = onDismissTafsir,
            title = {
                Text(
                    when (tafsirState) {
                        is TafsirLoadState.Success -> tafsirState.editionTitle
                        else -> S.t("Classical Tafsir", "تفسیرِ قرآن", lang)
                    },
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    when (tafsirState) {
                        is TafsirLoadState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(S.t("Loading authentic tafsir...", "تفسیر لوڈ ہو رہی ہے...", lang))
                        }
                        is TafsirLoadState.Success -> Text(tafsirState.text, style = MaterialTheme.typography.bodyLarge)
                        is TafsirLoadState.Error -> Text(tafsirState.message, color = MaterialTheme.colorScheme.error)
                        TafsirLoadState.Idle -> Unit
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissTafsir) { Text(S.close(lang)) }
            }
        )
    }

    // Word-by-Word Breakdown Modal with Tap-to-Pronounce (Arabic TTS)
    wordModalAyah?.let { ay ->
        val words = remember(ay.arabicText) {
            ay.arabicText.split(Regex("\\s+")).filter { it.isNotBlank() }
        }
        ModalBottomSheet(onDismissRequest = { wordModalAyah = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    S.t("Word-by-Word Pronunciation (${surahNumber}:${ay.numberInSurah})", "لفظ بہ لفظ تلفظ (${surahNumber}:${ay.numberInSurah})", lang),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
                Text(
                    S.t("Tap any Arabic word to hear pronunciation.", "تلفظ سننے کے لیے کسی بھی عربی لفظ پر ٹیپ کریں۔", lang),
                    style = MaterialTheme.typography.bodyMedium,
                    color = sahar.subtleText
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        words.forEach { word ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DeepEmerald.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, sahar.glassBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        if (ttsReady) {
                                            tts.speak(word, TextToSpeech.QUEUE_FLUSH, null, "word_${word.hashCode()}")
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        word,
                                        fontFamily = AmiriQuranFontFamily,
                                        fontSize = 24.sp,
                                        color = sahar.goldAccent
                                    )
                                    Text(
                                        QuranApi.stripArabicHarakat(word),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sahar.subtleText
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        if (ttsReady) {
                            tts.speak(ay.arabicText, TextToSpeech.QUEUE_FLUSH, null, "ayah_${ay.numberInSurah}")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(S.t("Speak Entire Verse", "پوری آیت سنیں", lang))
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }

    // 4-Color Highlight & Folder Picker Dialog
    highlightDialogAyah?.let { ayNum ->
        val existing = highlightMap[ayNum]
        var selectedColorIdx by remember(ayNum) { mutableIntStateOf(existing?.colorIndex ?: 0) }
        var folderName by remember(ayNum) { mutableStateOf(existing?.folderName ?: "My Ayat") }
        val swatchColors = listOf(
            0 to ("Gold" to Gold),
            1 to ("Emerald" to EmeraldGlow),
            2 to ("Rose" to DawnRose),
            3 to ("Violet" to DawnViolet)
        )
        AlertDialog(
            onDismissRequest = { highlightDialogAyah = null },
            title = { Text(S.t("Highlight Ayah $surahNumber:$ayNum", "آیت ہائی لائٹ کریں $surahNumber:$ayNum", lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        swatchColors.forEach { (idx, pair) ->
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(pair.second)
                                    .border(
                                        if (selectedColorIdx == idx) 3.dp else 0.dp,
                                        Ivory,
                                        CircleShape
                                    )
                                    .clickable { selectedColorIdx = idx }
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("My Ayat", "Dua Verses", "Hifz Focus", "Comfort").forEach { f ->
                            FilterChip(
                                selected = folderName == f,
                                onClick = { folderName = f },
                                label = { Text(f, fontSize = 12.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = folderName,
                        onValueChange = { folderName = it },
                        label = { Text(S.t("Folder Name", "فولڈر کا نام", lang)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetHighlight(surahNumber, ayNum, selectedColorIdx, folderName)
                    highlightDialogAyah = null
                }) {
                    Text(S.save(lang))
                }
            },
            dismissButton = {
                Row {
                    if (existing != null) {
                        TextButton(onClick = {
                            onRemoveHighlight(surahNumber, ayNum)
                            highlightDialogAyah = null
                        }) {
                            Text(S.t("Remove", "ہٹائیں", lang))
                        }
                    }
                    TextButton(onClick = { highlightDialogAyah = null }) { Text(S.cancel(lang)) }
                }
            }
        )
    }

    // Recitation Check (Beta) Dialog
    reciteDialogAyah?.let { ay ->
        RecitationCheckDialog(
            ayah = ay,
            lang = lang,
            onDismiss = { reciteDialogAyah = null }
        )
    }

    // AI Explanation Dialog (with Simple / Detailed / Kids level selector)
    if (aiExplainState !is AiExplainState.Idle) {
        AlertDialog(
            onDismissRequest = onDismissExplain,
            title = {
                Text(
                    S.t("Verse Reflection (AI)", "آیت کی وضاحت", lang),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("simple" to "Simple", "detailed" to "Detailed", "kids" to "Kids").forEach { (lvl, lbl) ->
                            FilterChip(
                                selected = explainLevel == lvl,
                                onClick = {
                                    explainLevel = lvl
                                    lastExplainedAyah?.let { ay ->
                                        onExplainAyahWithLevel?.invoke(ay, lvl) ?: onExplainAyah(ay)
                                    }
                                },
                                label = { Text(lbl, fontSize = 11.sp) }
                            )
                        }
                    }
                    when (aiExplainState) {
                        is AiExplainState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.width(12.dp))
                            Text(S.t("Preparing gentle explanation...", "وضاحت تیار ہو رہی ہے...", lang))
                        }
                        is AiExplainState.Success -> {
                            Text(aiExplainState.text, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                S.t(
                                    "Note: AI reflection for general understanding. Consult classical tafsir & scholars for detailed rulings.",
                                    "نوٹ: یہ AI خلاصہ عمومی فہم کے لیے ہے، تفصیلی تفسیر و احکام کے لیے مستند علماء سے رجوع کریں۔",
                                    lang
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = sahar.subtleText
                            )
                        }
                        is AiExplainState.Error -> Text(aiExplainState.message, color = MaterialTheme.colorScheme.error)
                        AiExplainState.Idle -> Unit
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissExplain) { Text(S.close(lang)) }
            }
        )
    }

    // Ayah Note Dialog
    noteDialogAyah?.let { ayNum ->
        var noteText by remember(ayNum) {
            mutableStateOf(ayahNotes.find { it.surahNumber == surahNumber && it.ayahNumber == ayNum }?.noteText ?: "")
        }
        AlertDialog(
            onDismissRequest = { noteDialogAyah = null },
            title = { Text("Note for $surahNumber:$ayNum") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    placeholder = { Text(S.t("Write personal reflection...", "ذاتی نوٹ لکھیں...", lang)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = { onSaveNote(ayNum, noteText); noteDialogAyah = null }) {
                    Text(S.save(lang))
                }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogAyah = null }) { Text(S.cancel(lang)) }
            }
        )
    }

    if (showReaderSettings) {
        ReaderSettingsSheet(
            prefs = prefs,
            audioState = audioState,
            mushafPageMode = mushafPageMode,
            tajweedMode = tajweedMode,
            onToggleMushaf = { mushafPageMode = it },
            onToggleTajweed = { tajweedMode = it },
            onUpdatePrefs = onUpdatePrefs,
            onDismiss = { showReaderSettings = false }
        )
    }
}

@Composable
private fun AyahToolPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = tint, fontSize = 12.sp)
        }
    }
}

@Composable
private fun TajweedLegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecitationCheckDialog(
    ayah: AyahItem,
    lang: AppLang,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    var listening by remember { mutableStateOf(false) }
    var spokenText by remember { mutableStateOf("") }
    var statusNote by remember { mutableStateOf<String?>(null) }

    val recognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    fun beginRecognition() {
        val rec = recognizer
        if (rec == null) {
            statusNote = S.t(
                "On-device Arabic speech recognition is unavailable on this device/emulator.",
                "اس ڈیوائس پر عربی آواز کی شناخت دستیاب نہیں ہے۔",
                lang
            )
            return
        }
        rec.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                listening = true
                statusNote = S.t("Listening... Recite the verse clearly.", "سن رہے ہیں... آیت صاف پڑھیں۔", lang)
            }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listening = false }
            override fun onError(error: Int) {
                listening = false
                statusNote = S.t("Could not capture speech cleanly. Please try again.", "آواز واضح موصول نہ ہو سکی، دوبارہ کوشش کریں۔", lang)
            }
            override fun onResults(results: Bundle?) {
                listening = false
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                spokenText = matches?.firstOrNull().orEmpty()
                statusNote = null
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!partial.isNullOrBlank()) spokenText = partial
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        rec.startListening(intent)
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) beginRecognition()
        else statusNote = S.t("Microphone permission needed for Recitation Check.", "تلاوت چیک کرنے کے لیے مائیکروفون کی اجازت درکار ہے۔", lang)
    }

    val expectedWords = remember(ayah.arabicText) {
        ayah.arabicText.split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    val spokenSet = remember(spokenText) {
        QuranApi.stripArabicHarakat(spokenText)
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .toSet()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = sahar.goldAccent)
                Spacer(Modifier.width(8.dp))
                Text(S.t("Recitation Check (Beta)", "تلاوت کی جانچ (بیٹا)", lang))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    S.t(
                        "Assistive practice only; a qualified teacher is best.",
                        "یہ صرف مشق کے لیے معاون ٹول ہے؛ مستند قاری و معلم سے سیکھنا بہتر ہے۔",
                        lang
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = sahar.goldAccent
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        expectedWords.forEach { w ->
                            val clean = QuranApi.stripArabicHarakat(w)
                            val matched = spokenText.isNotBlank() && spokenSet.any { it.contains(clean) || clean.contains(it) }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    spokenText.isBlank() -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    matched -> DeepEmerald.copy(alpha = 0.65f)
                                    else -> DawnRose.copy(alpha = 0.25f)
                                }
                            ) {
                                Text(
                                    w,
                                    fontFamily = AmiriQuranFontFamily,
                                    fontSize = 20.sp,
                                    color = if (matched) Ivory else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
                statusNote?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = sahar.subtleText)
                }
                if (spokenText.isNotBlank()) {
                    val matchedCount = expectedWords.count { w ->
                        val clean = QuranApi.stripArabicHarakat(w)
                        spokenSet.any { it.contains(clean) || clean.contains(it) }
                    }
                    Text(
                        S.t("Matched $matchedCount / ${expectedWords.size} words", "$matchedCount / ${expectedWords.size} الفاظ درست ملے", lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = sahar.emeraldGlow
                    )
                }
                Button(
                    onClick = {
                        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                            PackageManager.PERMISSION_GRANTED
                        if (hasPerm) beginRecognition() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (listening) DawnRose else DeepEmerald,
                        contentColor = Ivory
                    )
                ) {
                    Icon(Icons.Default.Mic, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (listening) S.t("Listening...", "سن رہے ہیں...", lang) else S.t("Tap & Recite", "مائیک آن کر کے پڑھیں", lang))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(S.close(lang)) }
        }
    )
}

/**
 * Parses `alquran.cloud` `quran-tajweed` bracketed rules such as `[h:12[نّ]]` or `[q[د]]`
 * into a clean color-coded AnnotatedString with raw bracket codes stripped.
 */
private fun parseTajweedAnnotated(raw: String, defaultColor: Color): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < raw.length) {
            if (raw[i] == '[') {
                val innerOpen = raw.indexOf('[', i + 1)
                val close = if (innerOpen != -1) raw.indexOf(']', innerOpen + 1) else -1
                if (innerOpen != -1 && close != -1 && innerOpen - i <= 8) {
                    val tag = raw.substring(i + 1, innerOpen).lowercase()
                    val innerText = raw.substring(innerOpen + 1, close)
                    val spanColor = when {
                        tag.startsWith("g") || tag.startsWith("h") || tag.startsWith("f") || tag.startsWith("c") -> EmeraldGlow
                        tag.startsWith("m") || tag.startsWith("n") || tag.startsWith("p") -> Gold
                        tag.startsWith("q") -> DawnRose
                        tag.startsWith("i") || tag.startsWith("a") || tag.startsWith("u") -> Color(0xFF60A5FA)
                        tag.startsWith("s") || tag.startsWith("l") -> defaultColor.copy(alpha = 0.55f)
                        else -> defaultColor
                    }
                    withStyle(SpanStyle(color = spanColor)) {
                        append(innerText)
                    }
                    i = close + 1
                    continue
                }
            }
            withStyle(SpanStyle(color = defaultColor)) {
                append(raw[i])
            }
            i++
        }
    }
}

private fun stripTajweedTags(raw: String): String =
    raw.replace(Regex("\\[[a-zA-Z0-9:]+\\[([^\\]]*)\\]\\]"), "$1")
        .replace(Regex("\\[[a-zA-Z0-9:]+\\]"), "")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderSettingsSheet(
    prefs: UserPreferences,
    audioState: AudioPlaybackState,
    mushafPageMode: Boolean,
    tajweedMode: Boolean,
    onToggleMushaf: (Boolean) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = prefs.language
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                S.t("Reader & Audio Controls", "قراءت اور آڈیو کی ترتیبات", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(S.t("Mushaf Page View", "مصحف صفحہ منظر", lang))
                Switch(checked = mushafPageMode, onCheckedChange = onToggleMushaf)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(S.t("Tajweed Color Coding", "تجوید کے رنگ", lang))
                Switch(checked = tajweedMode, onCheckedChange = onToggleTajweed)
            }

            Text(S.t("Reading Mode", "مطالعہ کا رنگ", lang), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Theme", 1 to "Day", 2 to "Night", 3 to "Sepia").forEach { (id, lbl) ->
                    FilterChip(
                        selected = prefs.quranReaderTheme == id,
                        onClick = { onUpdatePrefs { it.copy(quranReaderTheme = id) } },
                        label = { Text(lbl) }
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(S.t("Urdu Translation", "اردو ترجمہ", lang))
                Switch(checked = prefs.quranShowUrdu, onCheckedChange = { v -> onUpdatePrefs { it.copy(quranShowUrdu = v) } })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = prefs.quranUrduEdition == "ur.jalandhry",
                    onClick = { onUpdatePrefs { it.copy(quranUrduEdition = "ur.jalandhry") } },
                    label = { Text("Fateh M. Jalandhry") }
                )
                FilterChip(
                    selected = prefs.quranUrduEdition == "ur.maududi",
                    onClick = { onUpdatePrefs { it.copy(quranUrduEdition = "ur.maududi") } },
                    label = { Text("Abul A'la Maududi") }
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(S.t("English (Sahih International)", "انگریزی ترجمہ", lang))
                Switch(checked = prefs.quranShowEnglish, onCheckedChange = { v -> onUpdatePrefs { it.copy(quranShowEnglish = v) } })
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(S.t("Transliteration", "رومن تلفظ", lang))
                Switch(checked = prefs.quranShowTranslit, onCheckedChange = { v -> onUpdatePrefs { it.copy(quranShowTranslit = v) } })
            }

            Text(S.t("Arabic Size", "عربی فونٹ سائز", lang))
            Slider(
                value = prefs.arabicFontScale,
                onValueChange = { s -> onUpdatePrefs { it.copy(arabicFontScale = s) } },
                valueRange = 0.75f..1.6f
            )

            Text(S.t("Reciter", "قاری منتخب کریں", lang), style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                QuranAudioPlayer.reciters.take(2).forEach { (id, name) ->
                    FilterChip(
                        selected = audioState.reciterId == id,
                        onClick = {
                            QuranAudioPlayer.setReciter(id)
                            onUpdatePrefs { it.copy(quranReciterId = id) }
                        },
                        label = { Text(name.substringBefore(" "), fontSize = 12.sp) }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(0.75f, 1.0f, 1.25f, 1.5f).forEach { spd ->
                    FilterChip(
                        selected = audioState.speed == spd,
                        onClick = { QuranAudioPlayer.setSpeed(spd) },
                        label = { Text("${spd}x") }
                    )
                }
                listOf(1, 3, 5).forEach { rep ->
                    FilterChip(
                        selected = audioState.repeatPerAyah == rep,
                        onClick = { QuranAudioPlayer.setRepeatPerAyah(rep) },
                        label = { Text("${rep}x Rpt") }
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(S.t("Sleep Timer:", "نیند ٹائمر:", lang), modifier = Modifier.align(Alignment.CenterVertically))
                listOf(null to "Off", 15 to "15m", 30 to "30m").forEach { (mins, lbl) ->
                    FilterChip(
                        selected = (mins == null && audioState.sleepTimerEndMs == null),
                        onClick = { QuranAudioPlayer.setSleepTimerMinutes(mins) },
                        label = { Text(lbl) }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
