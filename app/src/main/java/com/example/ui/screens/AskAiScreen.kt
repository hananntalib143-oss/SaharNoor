/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.model.AppLang
import com.example.data.model.ChatMessage
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.viewmodel.SmartDuaUiState
import com.example.viewmodel.StudyPlanUiState
import com.example.viewmodel.WeeklyReflectionUiState
import java.util.Locale

private data class AiActionProposal(
    val type: String, // OPEN_SCREEN, START_TASBIH, OPEN_SURAH
    val target: String,
    val labelEn: String,
    val labelUr: String
)

private val ACTION_TAG_REGEX = Regex("""\[\[ACTION:(OPEN_SCREEN|START_TASBIH|OPEN_SURAH):([^\]]+)]]""")
private val CITATION_REGEX = Regex("""\b(\d{1,3}):(\d{1,3})\b""")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AskAiScreen(
    prefs: UserPreferences,
    messages: List<ChatMessage>,
    isStreaming: Boolean,
    onAsk: (String) -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit,
    // v2.0 Optional Params
    onAskWithLevel: ((String, String) -> Unit)? = null,
    onEnableAi: () -> Unit = {},
    onFeedback: (String, Int) -> Unit = { _, _ -> },
    onOpenSurah: (Int) -> Unit = {},
    onNavigate: (String) -> Unit = {},
    onStartTasbih: (String) -> Unit = {},
    smartDuaState: SmartDuaUiState = SmartDuaUiState.Idle,
    weeklyReflectionState: WeeklyReflectionUiState = WeeklyReflectionUiState.Idle,
    studyPlanState: StudyPlanUiState = StudyPlanUiState.Idle,
    onFindSmartDuas: (String) -> Unit = {},
    onGenerateWeeklyReflection: () -> Unit = {},
    onGenerateStudyPlan: (String, Int) -> Unit = { _, _ -> },
    onSaveGoalsToJournal: (List<String>) -> Unit = {},
    onApplyKhatamTarget: (Int) -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var activeTab by remember { mutableIntStateOf(0) } // 0=Chat, 1=Dua Finder, 2=Planner & Review
    var explainLevel by remember { mutableStateOf("simple") }
    var input by remember { mutableStateOf("") }
    var dismissedActionIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var listeningVoice by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    // TTS for reading replies aloud
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = when (lang) {
                    AppLang.UR -> Locale("ur")
                    AppLang.AR -> Locale("ar")
                    else -> Locale.US
                }
                ttsReady = true
            }
        }
        engine
    }

    val speechRecognizer = remember {
        if (SpeechRecognizer.isRecognitionAvailable(context)) {
            SpeechRecognizer.createSpeechRecognizer(context)
        } else null
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { tts.stop(); tts.shutdown() }
            runCatching { speechRecognizer?.destroy() }
        }
    }

    fun startVoiceInput() {
        val rec = speechRecognizer
        if (rec == null) {
            voiceStatus = S.t("Speech input unavailable on this device.", "اس ڈیوائس پر صوتی ان پٹ دستیاب نہیں ہے۔", lang)
            return
        }
        rec.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { listeningVoice = true; voiceStatus = null }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { listeningVoice = false }
            override fun onError(error: Int) {
                listeningVoice = false
                voiceStatus = S.t("Could not hear clearly. Try typing or speaking again.", "آواز واضح نہ ہو سکی، دوبارہ کوشش کریں۔", lang)
            }
            override fun onResults(results: Bundle?) {
                listeningVoice = false
                val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                if (!spoken.isNullOrBlank()) input = spoken
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (lang == AppLang.UR) "ur-PK" else if (lang == AppLang.AR) "ar-SA" else "en-US")
        }
        rec.startListening(intent)
    }

    val micPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startVoiceInput()
        else voiceStatus = S.t("Microphone permission required for voice input.", "صوتی سوال کے لیے مائیکروفون کی اجازت درکار ہے۔", lang)
    }

    val suggestions = remember(lang) {
        if (lang == AppLang.UR || lang == AppLang.AR) {
            listOf(
                "بے چینی اور پریشانی کے لیے مسنون دعا بتائیں",
                "سورۃ الکہف جمعہ کے دن پڑھنے کی فضیلت کیا ہے؟",
                "نمازِ استخارہ کا مسنون طریقہ کیا ہے؟",
                "سحری و افطار کی دعا اور فضیلت بیان کریں"
            )
        } else {
            listOf(
                "What is an authentic Dua for anxiety and peace of heart?",
                "What are the virtues of reciting Surah Al-Kahf on Friday?",
                "How do I perform Salat al-Istikhara step by step?",
                "Summarize the etiquettes of making Dua in Tahajjud"
            )
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (activeTab == 0 && messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Ask SaharNoor AI", "سحر نور اے آئی", lang),
                subtitle = S.t("Grounded in Qur'an & Authentic Sunnah", "قرآن و سنت کی روشنی میں رہنمائی", lang),
                onBack = onBack,
                trailing = {
                    if (prefs.aiEnabled && activeTab == 0 && messages.isNotEmpty()) {
                        IconButton(onClick = onClearChat, modifier = Modifier.testTag("ask_ai_clear")) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = sahar.subtleText)
                        }
                    }
                }
            )

            // Consent Gate when AI is disabled
            if (!prefs.aiEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = Gold, modifier = Modifier.size(44.dp))
                            Text(
                                S.t("Enable SaharNoor AI Companion?", "سحر نور اے آئی فعال کریں؟", lang),
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 26.sp
                            )
                            Text(
                                S.t(
                                    "Only the prompt you type (and optional aggregate activity counts for Weekly Review) is sent to Google Gemini. Your location, bookmarks, Sadaqah, and private Journal entries remain strictly on your device.",
                                    "صرف آپ کا لکھا ہوا سوال (اور ہفتہ وار جائزے کے لیے محض مجموعی گنتی) گوگل جیمینی کو بھیجا جاتا ہے۔ آپ کا مقام، بک مارکس، صدقہ اور نجی ڈائری ہمیشہ آپ کے فون پر محفوظ رہتے ہیں۔",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                            Button(
                                onClick = onEnableAi,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ask_ai_enable_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                            ) {
                                Text(S.t("Enable SaharNoor AI", "AI فعال کریں", lang))
                            }
                            OutlinedButton(
                                onClick = onBack,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(S.t("Keep AI Off", "بند رکھیں", lang))
                            }
                        }
                    }
                }
                return@Column
            }

            // Mode Tabs: Chat / Smart Dua Finder / Weekly Review & Planner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    0 to S.t("Chat", "گفتگو", lang),
                    1 to S.t("Dua Finder", "دعا تلاش", lang),
                    2 to S.t("Planner", "منصوبہ", lang)
                ).forEach { (idx, lbl) ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(lbl) },
                        modifier = Modifier.testTag("ai_tab_$idx")
                    )
                }
            }

            // Scholar Disclaimer Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(14.dp),
                color = Gold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = sahar.goldAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = S.t(
                            "Educational companion citing Qur'an & Hadith. Not a fatwa—consult a qualified scholar for personal rulings.",
                            "یہ تعلیمی رہنمائی کے لیے ہے اور فتویٰ جاری نہیں کرتا؛ فقہی مسائل کے لیے مستند عالم سے رجوع کریں۔",
                            lang
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = sahar.subtleText
                    )
                }
            }

            when (activeTab) {
                0 -> {
                    // Explain Level Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(S.t("Depth:", "انداز:", lang), style = MaterialTheme.typography.labelLarge, color = sahar.subtleText)
                        listOf("simple" to "Simple", "detailed" to "Detailed", "kids" to "Kids").forEach { (lvl, lbl) ->
                            FilterChip(
                                selected = explainLevel == lvl,
                                onClick = { explainLevel = lvl },
                                label = { Text(lbl, fontSize = 12.sp) }
                            )
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (messages.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Gold)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                S.t("Suggested Questions", "تجویز کردہ سوالات", lang),
                                                style = MaterialTheme.typography.titleMedium,
                                                color = sahar.goldAccent
                                            )
                                        }
                                        suggestions.forEach { s ->
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        onAskWithLevel?.invoke(s, explainLevel) ?: onAsk(s)
                                                    },
                                                shape = RoundedCornerShape(14.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                border = BorderStroke(1.dp, sahar.glassBorder)
                                            ) {
                                                Text(
                                                    text = s,
                                                    modifier = Modifier.padding(12.dp),
                                                    style = MaterialTheme.typography.bodyMedium
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            items(messages, key = { it.id }) { msg ->
                                val parsedAction = remember(msg.text, msg.isError) {
                                    if (!msg.isUser && !msg.isStreaming && !msg.isError) parseActionProposal(msg.text) else null
                                }
                                val displayText = remember(msg.text) {
                                    msg.text.replace(ACTION_TAG_REGEX, "").trim()
                                }
                                val citations = remember(displayText, msg.isUser, msg.isStreaming, msg.isError) {
                                    if (!msg.isUser && !msg.isStreaming && !msg.isError) {
                                        CITATION_REGEX.findAll(displayText)
                                            .mapNotNull { m ->
                                                val surah = m.groupValues[1].toIntOrNull()
                                                val ayah = m.groupValues[2].toIntOrNull()
                                                if (surah != null && ayah != null && surah in 1..114 && ayah in 1..286) {
                                                    surah to ayah
                                                } else null
                                            }
                                            .distinct()
                                            .take(3)
                                            .toList()
                                    } else emptyList()
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                                ) {
                                    Surface(
                                        modifier = Modifier.widthIn(max = 390.dp),
                                        shape = RoundedCornerShape(
                                            topStart = 20.dp,
                                            topEnd = 20.dp,
                                            bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                            bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                        ),
                                        color = when {
                                            msg.isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                            msg.isUser -> DeepEmerald
                                            else -> sahar.glassSurface
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (msg.isUser) EmeraldGlow.copy(alpha = 0.45f) else sahar.glassBorder
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            if (displayText.isBlank() && msg.isStreaming) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Gold)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        S.t("Reflecting on sources...", "حوالہ جات تلاش کیے جا رہے ہیں...", lang),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = sahar.subtleText
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = displayText,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = if (msg.isUser) Ivory else MaterialTheme.colorScheme.onSurface,
                                                    lineHeight = 22.sp
                                                )

                                                // Clickable Surah:Ayah Citations
                                                if (citations.isNotEmpty()) {
                                                    FlowRow(
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        citations.forEach { (surahNum, ayahNum) ->
                                                            Surface(
                                                                shape = RoundedCornerShape(50),
                                                                color = DeepEmerald.copy(alpha = 0.25f),
                                                                border = BorderStroke(1.dp, sahar.emeraldGlow.copy(alpha = 0.45f)),
                                                                modifier = Modifier
                                                                    .clip(RoundedCornerShape(50))
                                                                    .clickable { onOpenSurah(surahNum) }
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Icon(Icons.Default.MenuBook, contentDescription = null, tint = sahar.emeraldGlow, modifier = Modifier.size(13.dp))
                                                                    Spacer(Modifier.width(4.dp))
                                                                    Text(
                                                                        S.t("Open $surahNum:$ayahNum", "$surahNum:$ayahNum کھولیں", lang),
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = sahar.emeraldGlow
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                // Safe Explicit Action Proposal ([Allow] [Dismiss])
                                                if (parsedAction != null && !dismissedActionIds.contains(msg.id)) {
                                                    Surface(
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = Gold.copy(alpha = 0.14f),
                                                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.45f))
                                                    ) {
                                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                            Text(
                                                                S.t(parsedAction.labelEn, parsedAction.labelUr, lang),
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = sahar.goldAccent
                                                            )
                                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                                Button(
                                                                    onClick = {
                                                                        dismissedActionIds = dismissedActionIds + msg.id
                                                                        when (parsedAction.type) {
                                                                            "OPEN_SCREEN" -> onNavigate(parsedAction.target)
                                                                            "START_TASBIH" -> onStartTasbih(parsedAction.target)
                                                                            "OPEN_SURAH" -> parsedAction.target.toIntOrNull()?.let(onOpenSurah)
                                                                        }
                                                                    },
                                                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp)
                                                                ) {
                                                                    Text(S.t("Allow", "اجازت دیں", lang), fontSize = 12.sp)
                                                                }
                                                                OutlinedButton(
                                                                    onClick = { dismissedActionIds = dismissedActionIds + msg.id },
                                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                                                ) {
                                                                    Text(S.cancel(lang), fontSize = 12.sp)
                                                                }
                                                            }
                                                        }
                                                    }
                                                }

                                                // Assistant Footer Actions: Speak, Copy, Thumbs Up/Down
                                                if (!msg.isUser && !msg.isStreaming && !msg.isError && displayText.isNotBlank()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.End,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        IconButton(
                                                            onClick = {
                                                                if (ttsReady) {
                                                                    tts.speak(displayText, TextToSpeech.QUEUE_FLUSH, null, msg.id)
                                                                }
                                                            },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(Icons.Default.VolumeUp, contentDescription = "Read aloud", tint = sahar.subtleText, modifier = Modifier.size(16.dp))
                                                        }
                                                        IconButton(
                                                            onClick = { onFeedback(msg.id, 1) },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.ThumbUp,
                                                                contentDescription = "Helpful",
                                                                tint = if (msg.feedback == 1) sahar.emeraldGlow else sahar.subtleText,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = { onFeedback(msg.id, -1) },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.ThumbDown,
                                                                contentDescription = "Needs improvement",
                                                                tint = if (msg.feedback == -1) DawnRose else sahar.subtleText,
                                                                modifier = Modifier.size(15.dp)
                                                            )
                                                        }
                                                        IconButton(
                                                            onClick = {
                                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                                cm.setPrimaryClip(ClipData.newPlainText("SaharNoor AI", displayText))
                                                                Toast.makeText(context, S.t("Copied", "کاپی ہو گیا", lang), Toast.LENGTH_SHORT).show()
                                                            },
                                                            modifier = Modifier.size(32.dp)
                                                        ) {
                                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy response", tint = sahar.subtleText, modifier = Modifier.size(16.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    voiceStatus?.let { note ->
                        Text(
                            note,
                            style = MaterialTheme.typography.labelSmall,
                            color = sahar.goldAccent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                    }

                    // Input bar with Mic + TextField + Send
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                                    PackageManager.PERMISSION_GRANTED
                                if (granted) startVoiceInput()
                                else micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("ask_ai_mic")
                        ) {
                            Icon(
                                Icons.Default.Mic,
                                contentDescription = "Voice Input",
                                tint = if (listeningVoice) DawnRose else sahar.goldAccent
                            )
                        }
                        OutlinedTextField(
                            value = input,
                            onValueChange = { input = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ask_ai_input"),
                            placeholder = { Text(S.t("Ask about Qur'an, Hadith, or Duas...", "قرآن، حدیث یا دعاؤں کے بارے میں پوچھیں...", lang)) },
                            maxLines = 3,
                            shape = RoundedCornerShape(22.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .clickable(enabled = !isStreaming && input.isNotBlank()) {
                                    val q = input
                                    input = ""
                                    onAskWithLevel?.invoke(q, explainLevel) ?: onAsk(q)
                                }
                                .testTag("ask_ai_send"),
                            shape = CircleShape,
                            color = if (!isStreaming && input.isNotBlank()) Gold else Gold.copy(alpha = 0.35f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (isStreaming) {
                                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Midnight)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Midnight)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // SMART DUA FINDER
                    var situation by remember { mutableStateOf("") }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    S.t("Smart Dua Finder", "ذہین دعا تلاش کار", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    S.t(
                                        "Describe what you are going through—AI selects strictly from SaharNoor's verified Hisnul Muslim & Qur'anic Dua library.",
                                        "اپنی کیفیت یا ضرورت بیان کریں—AI صرف ایپ کی مستند دعاؤں میں سے موزوں دعا منتخب کرے گا۔",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                                OutlinedTextField(
                                    value = situation,
                                    onValueChange = { situation = it },
                                    placeholder = { Text(S.t("e.g. feeling anxious before an exam or travel...", "مثلاً امتحان سے پہلے گھبراہٹ یا سفر کی دعا...", lang)) },
                                    modifier = Modifier.fillMaxWidth().testTag("smart_dua_input")
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(
                                        "Anxious & overwhelmed",
                                        "Gratitude & relief",
                                        "Starting a journey",
                                        "Seeking forgiveness"
                                    ).forEach { chip ->
                                        FilterChip(
                                            selected = situation == chip,
                                            onClick = { situation = chip; onFindSmartDuas(chip) },
                                            label = { Text(chip, fontSize = 12.sp) }
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onFindSmartDuas(situation) },
                                    enabled = situation.isNotBlank() && smartDuaState !is SmartDuaUiState.Loading,
                                    modifier = Modifier.fillMaxWidth().testTag("smart_dua_search_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                                ) {
                                    Text(S.t("Find Verified Duas", "مستند دعائیں تلاش کریں", lang))
                                }
                            }
                        }

                        when (smartDuaState) {
                            is SmartDuaUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Gold)
                                Spacer(Modifier.width(10.dp))
                                Text(S.t("Matching verified Duas...", "موزوں دعائیں تلاش کی جا رہی ہیں...", lang))
                            }
                            is SmartDuaUiState.Error -> Text(smartDuaState.message, color = MaterialTheme.colorScheme.error)
                            is SmartDuaUiState.Success -> smartDuaState.matches.forEach { (dua, reason) ->
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            S.t(dua.titleEn, dua.titleUr, lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = sahar.goldAccent
                                        )
                                        Text(reason, style = MaterialTheme.typography.bodyMedium, color = sahar.emeraldGlow)
                                        ArabicText(text = dua.arabic, fontSize = 23.sp)
                                        if (lang == AppLang.UR) UrduText(text = dua.urdu)
                                        else Text(dua.english, style = MaterialTheme.typography.bodyMedium)
                                        Text(dua.reference, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                                    }
                                }
                            }
                            SmartDuaUiState.Idle -> Unit
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                2 -> {
                    // WEEKLY SPIRITUAL REFLECTION & AI STUDY PLANNER
                    var studyGoal by remember { mutableStateOf("") }
                    var minutesPerDay by remember { mutableIntStateOf(20) }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Weekly Reflection
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    S.t("AI Weekly Spiritual Reflection", "ہفتہ وار روحانی جائزہ", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    S.t(
                                        "Shares only anonymous 7-day activity totals (prayers, tasbih, pages, charity)—never location or journal text.",
                                        "صرف ۷ دن کی مجموعی عبادات کی گنتی شیئر کی جاتی ہے—مقام یا نجی ڈائری ہرگز نہیں۔",
                                        lang
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sahar.subtleText
                                )
                                Button(
                                    onClick = onGenerateWeeklyReflection,
                                    enabled = weeklyReflectionState !is WeeklyReflectionUiState.Loading,
                                    modifier = Modifier.fillMaxWidth().testTag("ai_weekly_reflect_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                                ) {
                                    Text(S.t("Generate Weekly Reflection", "ہفتہ وار جائزہ حاصل کریں", lang))
                                }

                                when (weeklyReflectionState) {
                                    is WeeklyReflectionUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Gold)
                                    is WeeklyReflectionUiState.Error -> Text(weeklyReflectionState.message, color = MaterialTheme.colorScheme.error)
                                    is WeeklyReflectionUiState.Success -> {
                                        Text(weeklyReflectionState.result.summary, style = MaterialTheme.typography.bodyLarge)
                                        weeklyReflectionState.result.goals.forEachIndexed { idx, goal ->
                                            Text("• $goal", style = MaterialTheme.typography.bodyMedium, color = SoftGold)
                                        }
                                        OutlinedButton(
                                            onClick = { onSaveGoalsToJournal(weeklyReflectionState.result.goals) },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(S.t("Save Goals to Shukr Journal", "اہداف جرنل میں محفوظ کریں", lang))
                                        }
                                    }
                                    WeeklyReflectionUiState.Idle -> Unit
                                }
                            }
                        }

                        // Study & Khatam Planner
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    S.t("Personal Study & Khatam Planner", "ذاتی مطالعہ و ختمِ قرآن منصوبہ", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                OutlinedTextField(
                                    value = studyGoal,
                                    onValueChange = { studyGoal = it },
                                    placeholder = { Text(S.t("e.g. Finish Juz Amma or complete 1 Khatam before Ramadan", "مثلاً عمّ پارہ مکمل کرنا یا رمضان سے پہلے ختمِ قرآن", lang)) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(10, 20, 30, 45).forEach { m ->
                                        FilterChip(
                                            selected = minutesPerDay == m,
                                            onClick = { minutesPerDay = m },
                                            label = { Text("${m}m/day") }
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onGenerateStudyPlan(studyGoal, minutesPerDay) },
                                    enabled = studyPlanState !is StudyPlanUiState.Loading,
                                    modifier = Modifier.fillMaxWidth().testTag("ai_study_plan_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight)
                                ) {
                                    Text(S.t("Build Study Plan", "منصوبہ بنائیں", lang))
                                }

                                when (studyPlanState) {
                                    is StudyPlanUiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp, color = Gold)
                                    is StudyPlanUiState.Error -> Text(studyPlanState.message, color = MaterialTheme.colorScheme.error)
                                    is StudyPlanUiState.Success -> {
                                        val plan = studyPlanState.result
                                        Text(plan.summary, style = MaterialTheme.typography.bodyLarge)
                                        plan.dailySteps.forEach { step ->
                                            Text("✓ $step", style = MaterialTheme.typography.bodyMedium, color = sahar.emeraldGlow)
                                        }
                                        Button(
                                            onClick = { onApplyKhatamTarget(plan.recommendedKhatamDays) },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                                        ) {
                                            Text(
                                                S.t(
                                                    "Apply ${plan.recommendedKhatamDays}-Day Khatam Target",
                                                    "${plan.recommendedKhatamDays} دن کا ہدف مقرر کریں",
                                                    lang
                                                )
                                            )
                                        }
                                    }
                                    StudyPlanUiState.Idle -> Unit
                                }
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

private fun parseActionProposal(text: String): AiActionProposal? {
    val m = ACTION_TAG_REGEX.find(text) ?: return null
    val type = m.groupValues[1]
    val target = m.groupValues[2].trim()
    return when (type) {
        "OPEN_SCREEN" -> AiActionProposal(
            type = type,
            target = target,
            labelEn = "Shortcut: Open ${target.replaceFirstChar { it.uppercase() }} screen?",
            labelUr = "شارٹ کٹ: $target اسکرین کھولیں؟"
        )
        "START_TASBIH" -> AiActionProposal(
            type = type,
            target = target,
            labelEn = "Shortcut: Start Tasbih ($target)?",
            labelUr = "شارٹ کٹ: تسبیح ($target) شروع کریں؟"
        )
        "OPEN_SURAH" -> AiActionProposal(
            type = type,
            target = target,
            labelEn = "Shortcut: Open Surah #$target?",
            labelUr = "شارٹ کٹ: سورت نمبر $target کھولیں؟"
        )
        else -> null
    }
}
