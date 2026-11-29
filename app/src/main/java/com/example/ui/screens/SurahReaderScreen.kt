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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AyahNoteEntity
import com.example.data.local.HifzProgressEntity
import com.example.data.model.AppLang
import com.example.data.model.AyahItem
import com.example.data.model.UserPreferences
import com.example.data.staticdata.SurahListData
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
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
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val meta = remember(surahNumber) {
        SurahListData.all114.find { it.number == surahNumber } ?: SurahListData.all114.first()
    }
    var showReaderSettings by remember { mutableStateOf(false) }
    var hifzRecallMode by remember { mutableStateOf(false) }
    var revealedAyahs by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var noteDialogAyah by remember { mutableStateOf<Int?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(surahNumber, prefs.quranUrduEdition) {
        onLoadSurah()
    }

    // Auto-scroll to currently playing ayah
    LaunchedEffect(audioState.ayahInSurah, audioState.surahNumber) {
        if (audioState.surahNumber == surahNumber && audioState.ayahInSurah > 0) {
            val targetIdx = (audioState.ayahInSurah).coerceAtLeast(0)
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgOverride)
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = "${meta.number}. ${meta.englishName}",
            subtitle = "${meta.arabicName} • ${meta.ayahCount} Ayahs",
            onBack = onBack,
            trailing = {
                Row {
                    IconButton(
                        onClick = { hifzRecallMode = !hifzRecallMode },
                        modifier = Modifier.size(44.dp).testTag("reader_hifz_toggle")
                    ) {
                        Icon(
                            Icons.Default.Psychology,
                            contentDescription = "Hifz Recall Mode",
                            tint = if (hifzRecallMode) sahar.emeraldGlow else sahar.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { onPlayAyah(1) },
                        modifier = Modifier.size(44.dp).testTag("reader_play_surah")
                    ) {
                        Icon(
                            if (audioState.surahNumber == surahNumber && audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = "Play Surah",
                            tint = sahar.goldAccent
                        )
                    }
                    IconButton(
                        onClick = { showReaderSettings = true },
                        modifier = Modifier.size(44.dp).testTag("reader_settings_button")
                    ) {
                        Icon(Icons.Default.Tune, contentDescription = "Reader Settings", tint = sahar.goldAccent)
                    }
                }
            }
        )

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
                Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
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
                            GlassCard(modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()) {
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
                                modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth()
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

                        Surface(
                            modifier = Modifier.widthIn(max = 580.dp).fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = when {
                                isPlayingThis -> DeepEmerald.copy(alpha = 0.28f)
                                prefs.quranReaderTheme == 1 -> Color.White
                                prefs.quranReaderTheme == 3 -> Color(0xFFFAF0DF)
                                else -> sahar.glassSurface
                            },
                            border = BorderStroke(
                                if (isPlayingThis) 1.5.dp else 1.dp,
                                if (isPlayingThis) sahar.emeraldGlow else sahar.glassBorder
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Top bar: Ornamental Ayah badge + Sajdah badge + Actions
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                        IconButton(onClick = { onPlayAyah(ayah.numberInSurah) }, modifier = Modifier.size(36.dp)) {
                                            Icon(Icons.Default.PlayArrow, contentDescription = "Play Ayah", tint = sahar.goldAccent, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(onClick = { onToggleBookmark(ayah.numberInSurah) }, modifier = Modifier.size(36.dp)) {
                                            Icon(
                                                if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                                contentDescription = "Bookmark",
                                                tint = if (isBookmarked) sahar.goldAccent else sahar.subtleText,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { noteDialogAyah = ayah.numberInSurah }, modifier = Modifier.size(36.dp)) {
                                            Icon(Icons.Default.EditNote, contentDescription = "Add Note", tint = sahar.subtleText, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(
                                            onClick = { copyToClipboard(context, "${ayah.arabicText}\n${ayah.englishText} (${meta.englishName} ${surahNumber}:${ayah.numberInSurah})") },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Ayah", tint = sahar.subtleText, modifier = Modifier.size(17.dp))
                                        }
                                        IconButton(
                                            onClick = {
                                                ShareCardGenerator.shareIslamicCard(
                                                    context = context,
                                                    badge = "Surah ${meta.englishName} ${surahNumber}:${ayah.numberInSurah}",
                                                    arabic = ayah.arabicText,
                                                    translation = if (lang == AppLang.UR) ayah.urduText else ayah.englishText,
                                                    reference = "Qur'an $surahNumber:${ayah.numberInSurah}"
                                                )
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = "Share Card", tint = sahar.goldAccent, modifier = Modifier.size(17.dp))
                                        }
                                    }
                                }

                                // Arabic Uthmani Text
                                if (isHidden) {
                                    Text(
                                        text = S.t("•••••• (Tap eye to recall Arabic)", "•••••• (آیت دیکھنے کے لیے آنکھ دبائیں)", lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = sahar.subtleText,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                        textAlign = TextAlign.Center
                                    )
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

                                // "Explain simply" (Gemini AI) button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = DeepEmerald.copy(alpha = 0.25f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable { onExplainAyah(ayah) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = sahar.emeraldGlow, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                S.t("Explain simply (AI)", "سادہ وضاحت (AI)", lang),
                                                style = MaterialTheme.typography.labelLarge,
                                                color = sahar.emeraldGlow
                                            )
                                        }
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

    // AI Explanation Dialog
    if (aiExplainState !is AiExplainState.Idle) {
        AlertDialog(
            onDismissRequest = onDismissExplain,
            title = {
                Text(
                    S.t("Simple Verse Reflection (AI)", "آیت کی سادہ وضاحت", lang),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                when (aiExplainState) {
                    is AiExplainState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(S.t("Preparing gentle explanation...", "وضاحت تیار ہو رہی ہے...", lang))
                    }
                    is AiExplainState.Success -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            onUpdatePrefs = onUpdatePrefs,
            onDismiss = { showReaderSettings = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderSettingsSheet(
    prefs: UserPreferences,
    audioState: AudioPlaybackState,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = prefs.language
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                S.t("Reader & Audio Controls", "قراءت اور آڈیو کی ترتیبات", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )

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
