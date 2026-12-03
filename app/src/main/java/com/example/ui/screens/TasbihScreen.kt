/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.TasbihDailyEntity
import com.example.data.local.TasbihStateEntity
import com.example.data.local.WirdRoutineEntity
import com.example.data.model.AppLang
import com.example.data.model.TasbihSkin
import com.example.data.model.UserPreferences
import com.example.data.model.WirdStep
import com.example.i18n.S
import com.example.motion.GoldenParticleBurst
import com.example.motion.OdometerText
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.IslamicStarPatternOverlay
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.utils.ShareCardGenerator
import com.example.viewmodel.TasbihUiState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TasbihScreen(
    prefs: UserPreferences,
    uiState: TasbihUiState,
    dailyLogs: List<TasbihDailyEntity>,
    allStates: List<TasbihStateEntity>,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onTap: (onTargetReached: () -> Unit) -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onSelectZikr: (String) -> Unit,
    onSetTarget: (Int) -> Unit,
    onToggleFatima: () -> Unit,
    onToggleFocus: () -> Unit,
    onAddCustomZikr: (String, String, String, Int, Long) -> Unit,
    wirdRoutines: List<WirdRoutineEntity> = emptyList(),
    todayKey: String = "",
    onSaveWird: (String, List<WirdStep>) -> Unit = { _, _ -> },
    onDeleteWird: (String) -> Unit = {},
    onStartWird: (WirdRoutineEntity) -> Unit = {},
    onStopWird: () -> Unit = {},
    onToggleChallengeToday: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var showZikrSheet by remember { mutableStateOf(false) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showStatsSheet by remember { mutableStateOf(false) }
    var showWirdSheet by remember { mutableStateOf(false) }
    var showChallengeSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var voiceActive by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }

    val pulseAnim = remember { Animatable(1f) }

    val performTap: () -> Unit = {
        if (prefs.tasbihHaptics) triggerTapHaptic(context, heavy = false)
        onTap {
            if (prefs.tasbihHaptics) triggerTapHaptic(context, heavy = true)
        }
    }

    // Optional Voice Tasbih (Beta) using Android SpeechRecognizer with manual fallback
    val micPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) voiceActive = true
        else voiceStatus = S.t("Microphone permission denied; tap manually.", "مائیکروفون کی اجازت نہیں؛ ہاتھ سے گنیں۔", lang)
    }

    DisposableEffect(voiceActive) {
        var recognizer: SpeechRecognizer? = null
        if (voiceActive) {
            if (!SpeechRecognizer.isRecognitionAvailable(context)) {
                voiceStatus = S.t("Voice recognition unavailable on this device; use tap counter.", "اس ڈیوائس پر آواز کی شناخت دستیاب نہیں۔", lang)
                voiceActive = false
            } else {
                recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                    setRecognitionListener(object : RecognitionListener {
                        override fun onReadyForSpeech(params: Bundle?) {
                            voiceStatus = S.t("Listening for Dhikr...", "ذکر سنا جا رہا ہے...", lang)
                        }
                        override fun onBeginningOfSpeech() {}
                        override fun onRmsChanged(rmsdB: Float) {}
                        override fun onBufferReceived(buffer: ByteArray?) {}
                        override fun onEndOfSpeech() {}
                        override fun onError(error: Int) {
                            voiceStatus = S.t("Tap Mic again or count manually", "دوبارہ مائیک دبائیں یا ہاتھ سے گنیں", lang)
                            voiceActive = false
                        }
                        override fun onResults(results: Bundle?) {
                            val spoken = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                            if (spoken.isNotBlank()) {
                                val words = spoken.trim().split(Regex("\\s+")).size
                                repeat(words.coerceIn(1, 3)) { performTap() }
                                voiceStatus = "\"$spoken\""
                            }
                            voiceActive = false
                        }
                        override fun onPartialResults(partialResults: Bundle?) {}
                        override fun onEvent(eventType: Int, params: Bundle?) {}
                    })
                }
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (lang == AppLang.UR) "ur-PK" else "ar-SA")
                }
                runCatching { recognizer.startListening(intent) }.onFailure { voiceActive = false }
            }
        }
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    val zikrColor = Color(uiState.activeZikr.colorHex)
    val progressTarget = if (uiState.target > 0) {
        (uiState.currentCount.toFloat() / uiState.target.toFloat()).coerceIn(0f, 1f)
    } else 1f
    val progress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "tasbihProgress"
    )

    // Rhythm Tempo Pulse when BPM > 0
    val rhythmScale = if (prefs.tasbihRhythmBpm > 0 && !sahar.reduceMotion) {
        val periodMs = (60_000 / prefs.tasbihRhythmBpm.coerceIn(20, 120))
        val inf = rememberInfiniteTransition(label = "rhythm")
        val s by inf.animateFloat(
            initialValue = 0.96f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(periodMs, easing = LinearEasing), RepeatMode.Reverse),
            label = "rhythmScale"
        )
        s
    } else 1f

    val activeSkin = if (prefs.tasbihBeadsSkin && prefs.tasbihSkin == TasbihSkin.RING) TasbihSkin.BEADS else prefs.tasbihSkin

    val rootModifier = Modifier
        .fillMaxSize()
        .statusBarsPadding()
        .then(
            if (prefs.tasbihTapAnywhere) {
                Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = performTap
                )
            } else Modifier
        )

    Box(modifier = rootModifier) {
        IslamicStarPatternOverlay(modifier = Modifier.fillMaxSize(), alpha = 0.04f, tint = zikrColor)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(bottom = if (uiState.focusMode) 24.dp else 112.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (uiState.focusMode) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        S.t("Night Focus Mode", "پرسکون فوکس موڈ", lang),
                        style = MaterialTheme.typography.labelLarge,
                        color = sahar.goldAccent
                    )
                    IconButton(onClick = onToggleFocus, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Focus Mode", tint = sahar.goldAccent)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = S.t("Tasbih", "تسبیح", lang),
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Row {
                        IconButton(
                            onClick = {
                                if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                                    voiceActive = !voiceActive
                                } else {
                                    micPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            modifier = Modifier.size(44.dp).testTag("tasbih_voice_btn")
                        ) {
                            Icon(
                                Icons.Default.Mic,
                                contentDescription = "Voice Tasbih (Beta)",
                                tint = if (voiceActive) EmeraldGlow else sahar.goldAccent
                            )
                        }
                        IconButton(onClick = { showWirdSheet = true }, modifier = Modifier.size(44.dp).testTag("tasbih_wird_btn")) {
                            Icon(Icons.Default.ListAlt, contentDescription = "Wird Builder", tint = sahar.goldAccent)
                        }
                        IconButton(onClick = { showChallengeSheet = true }, modifier = Modifier.size(44.dp).testTag("tasbih_challenge_btn")) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = "Challenges", tint = sahar.goldAccent)
                        }
                        IconButton(onClick = { showStatsSheet = true }, modifier = Modifier.size(44.dp).testTag("tasbih_stats_button")) {
                            Icon(Icons.Default.BarChart, contentDescription = "Stats", tint = sahar.goldAccent)
                        }
                        IconButton(onClick = { showSettingsSheet = true }, modifier = Modifier.size(44.dp).testTag("tasbih_settings_button")) {
                            Icon(Icons.Default.Tune, contentDescription = "Tasbih Settings", tint = sahar.goldAccent)
                        }
                        IconButton(onClick = onToggleFocus, modifier = Modifier.size(44.dp).testTag("tasbih_focus_button")) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "Focus Mode", tint = sahar.goldAccent)
                        }
                    }
                }

                // Today & All-Time Metrics + Tasbih-e-Fatima Pill
                Row(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = sahar.glassSurface,
                        border = BorderStroke(1.dp, sahar.glassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(S.today(lang), style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                            Text("${uiState.todayTotal} / ${prefs.tasbihDailyGoal}", style = MaterialTheme.typography.titleMedium, color = sahar.emeraldGlow)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = sahar.glassSurface,
                        border = BorderStroke(1.dp, sahar.glassBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(S.allTime(lang), style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                            Text("${uiState.allTimeTotal}", style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                        }
                    }
                    FilterChip(
                        selected = uiState.fatimaMode,
                        onClick = onToggleFatima,
                        label = { Text(S.t("Fatima", "فاطمہ", lang), fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        modifier = Modifier.testTag("tasbih_fatima_chip")
                    )
                }

                // 5-Skin Selector Pill Strip
                LazyRow(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(top = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(TasbihSkin.entries) { skin ->
                        FilterChip(
                            selected = activeSkin == skin,
                            onClick = {
                                onUpdatePrefs {
                                    it.copy(tasbihSkin = skin, tasbihBeadsSkin = skin == TasbihSkin.BEADS)
                                }
                            },
                            label = { Text(S.t(skin.en, skin.ur, lang), fontSize = 11.sp) }
                        )
                    }
                }
            }

            if (voiceStatus != null) {
                Text(
                    text = voiceStatus!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = sahar.emeraldGlow,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Active Wird or Isal-e-Sawab Dedication Banner
            if (uiState.activeWirdTitle != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepEmerald.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${uiState.activeWirdTitle} • Step ${uiState.wirdStepIndex + 1}/${uiState.activeWirdSteps.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGold
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Stop Wird",
                            tint = Ivory,
                            modifier = Modifier.size(18.dp).clickable { onStopWird() }
                        )
                    }
                }
            } else if (prefs.isalESawabName.isNotBlank()) {
                Text(
                    text = S.t("Dedicated (Isal-e-Sawab) for: ${prefs.isalESawabName}", "ایصالِ ثواب برائے: ${prefs.isalESawabName}", lang),
                    style = MaterialTheme.typography.labelMedium,
                    color = SoftGold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            Spacer(Modifier.height(6.dp))

            // Active Zikr Card
            GlassCard(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("tasbih_zikr_selector"),
                onClick = { showZikrSheet = true }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (uiState.fatimaMode) {
                        Text(
                            text = "Tasbih-e-Fatima • Step ${uiState.fatimaStepIndex + 1}/3",
                            style = MaterialTheme.typography.labelLarge,
                            color = sahar.emeraldGlow
                        )
                    }
                    ArabicText(
                        text = uiState.activeZikr.arabic,
                        fontSize = 25.sp,
                        textAlign = TextAlign.Center,
                        color = sahar.goldAccent
                    )
                    Text(uiState.activeZikr.transliteration, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    Text(
                        text = if (lang == AppLang.UR) uiState.activeZikr.meaningUr else uiState.activeZikr.meaningEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = sahar.subtleText,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            // Center Interactive Counter across 5 Skins + GoldenParticleBurst
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                GoldenParticleBurst(
                    triggerKey = uiState.celebrationNonce,
                    modifier = Modifier.size(280.dp)
                )

                when (activeSkin) {
                    TasbihSkin.BEADS -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = performTap
                                )
                                .testTag("tasbih_tap_button"),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            OdometerText(
                                valueText = "${uiState.currentCount}",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 66.sp
                                ),
                                color = sahar.goldAccent
                            )
                            Text(
                                text = if (uiState.target > 0) "/ ${uiState.target}  •  Rounds: ${uiState.roundsCompleted}" else "Rounds: ${uiState.roundsCompleted}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = sahar.subtleText
                            )
                            Spacer(Modifier.height(14.dp))
                            Canvas(modifier = Modifier.fillMaxWidth().height(104.dp)) {
                                val cy = size.height / 2f
                                val step = size.width / 7f
                                val shift = (uiState.currentCount % 7)
                                drawLine(Gold.copy(alpha = 0.5f), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 3.dp.toPx())
                                for (i in -1..7) {
                                    val x = i * step + (step * 0.5f)
                                    val isCenter = i == 3
                                    val radius = if (isCenter) 22.dp.toPx() else 15.dp.toPx()
                                    val beadColor = if ((i + shift) % 3 == 0) Gold else DeepEmerald
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(SoftGold, beadColor),
                                            center = Offset(x - radius * 0.25f, cy - radius * 0.25f),
                                            radius = radius * 1.4f
                                        ),
                                        radius = radius,
                                        center = Offset(x, cy)
                                    )
                                }
                            }
                        }
                    }

                    TasbihSkin.LANTERN -> {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .scale(rhythmScale * pulseAnim.value)
                                .clip(RoundedCornerShape(42.dp))
                                .clickable { performTap() }
                                .testTag("tasbih_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val glowAlpha = 0.16f + 0.52f * progress
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        listOf(SoftGold.copy(alpha = glowAlpha), zikrColor.copy(alpha = glowAlpha * 0.6f), Color.Transparent),
                                        center = Offset(cx, cy),
                                        radius = size.minDimension * 0.5f
                                    ),
                                    radius = size.minDimension * 0.5f,
                                    center = Offset(cx, cy)
                                )
                                val w = size.width * 0.54f
                                val h = size.height * 0.68f
                                val lantern = Path().apply {
                                    moveTo(cx, cy - h * 0.5f)
                                    lineTo(cx + w * 0.45f, cy - h * 0.22f)
                                    lineTo(cx + w * 0.36f, cy + h * 0.38f)
                                    lineTo(cx, cy + h * 0.5f)
                                    lineTo(cx - w * 0.36f, cy + h * 0.38f)
                                    lineTo(cx - w * 0.45f, cy - h * 0.22f)
                                    close()
                                }
                                drawPath(lantern, color = Gold.copy(alpha = 0.7f), style = Stroke(3.dp.toPx()))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                OdometerText(
                                    valueText = "${uiState.currentCount}",
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 58.sp
                                    ),
                                    color = SoftGold
                                )
                                Text(if (uiState.target > 0) "/ ${uiState.target}" else "∞", color = Ivory)
                            }
                        }
                    }

                    TasbihSkin.BLOOMING_STAR -> {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .scale(rhythmScale)
                                .clip(CircleShape)
                                .clickable { performTap() }
                                .testTag("tasbih_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cx = size.width / 2f
                                val cy = size.height / 2f
                                val maxR = size.minDimension * 0.45f
                                val petals = 12
                                val activePetals = (petals * progress).toInt().coerceAtLeast(1)
                                for (i in 0 until petals) {
                                    val ang = (i * (360.0 / petals)) * PI / 180.0
                                    val lit = i < activePetals
                                    val dist = maxR * 0.62f
                                    drawCircle(
                                        color = if (lit) zikrColor.copy(alpha = 0.85f) else zikrColor.copy(alpha = 0.16f),
                                        radius = if (lit) maxR * 0.22f else maxR * 0.16f,
                                        center = Offset(cx + (dist * cos(ang)).toFloat(), cy + (dist * sin(ang)).toFloat())
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.size(134.dp),
                                shape = CircleShape,
                                color = if (sahar.isDark) Midnight else Ivory,
                                border = BorderStroke(1.5.dp, zikrColor)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    OdometerText(
                                        valueText = "${uiState.currentCount}",
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 48.sp
                                        ),
                                        color = sahar.goldAccent
                                    )
                                    Text(if (uiState.target > 0) "/ ${uiState.target}" else "∞", style = MaterialTheme.typography.labelLarge, color = sahar.subtleText)
                                }
                            }
                        }
                    }

                    TasbihSkin.DIGITAL -> {
                        Surface(
                            modifier = Modifier
                                .widthIn(max = 320.dp)
                                .fillMaxWidth()
                                .scale(rhythmScale)
                                .clip(RoundedCornerShape(28.dp))
                                .clickable { performTap() }
                                .testTag("tasbih_tap_button"),
                            shape = RoundedCornerShape(28.dp),
                            color = Color(0xFF0C1F1A),
                            border = BorderStroke(2.dp, Gold)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFF15382E)
                                ) {
                                    OdometerText(
                                        valueText = uiState.currentCount.toString().padStart(4, '0'),
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 54.sp
                                        ),
                                        color = EmeraldGlow,
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp)
                                    )
                                }
                                Text(
                                    text = "Target: ${if (uiState.target > 0) uiState.target else "∞"}  •  Rounds: ${uiState.roundsCompleted}",
                                    color = SoftGold,
                                    style = MaterialTheme.typography.labelLarge
                                )
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(SoftGold, Gold))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("COUNT", color = Midnight, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    TasbihSkin.RING -> {
                        Box(
                            modifier = Modifier
                                .size(240.dp)
                                .scale(rhythmScale * pulseAnim.value)
                                .clip(CircleShape)
                                .clickable { performTap() }
                                .testTag("tasbih_tap_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val strokeW = 12.dp.toPx()
                                val pad = strokeW / 2f + 4.dp.toPx()
                                val arcSize = Size(size.width - pad * 2, size.height - pad * 2)
                                drawArc(
                                    color = zikrColor.copy(alpha = 0.16f),
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                                drawArc(
                                    brush = Brush.sweepGradient(listOf(zikrColor, SoftGold, zikrColor)),
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    topLeft = Offset(pad, pad),
                                    size = arcSize,
                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                )
                            }
                            Surface(
                                modifier = Modifier.size(192.dp),
                                shape = CircleShape,
                                color = if (sahar.isDark) Color(0xFF0F2138) else Color(0xFFFDF9F0),
                                border = BorderStroke(1.5.dp, zikrColor.copy(alpha = 0.65f)),
                                shadowElevation = 10.dp
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    OdometerText(
                                        valueText = "${uiState.currentCount}",
                                        style = MaterialTheme.typography.displayLarge.copy(
                                            fontFamily = CormorantGaramondFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 60.sp
                                        ),
                                        color = sahar.goldAccent
                                    )
                                    Text(
                                        text = if (uiState.target > 0) "/ ${uiState.target}" else "∞",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.subtleText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = S.t("Rounds: ${uiState.roundsCompleted}", "دور: ${uiState.roundsCompleted}", lang),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = sahar.emeraldGlow
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Action Controls (Supports Left-Handed Layout Flip + Share Progress Card)
            Row(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                horizontalArrangement = if (prefs.tasbihLeftHanded) Arrangement.SpaceBetween else Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val items = listOf(
                    Triple(Icons.Default.Undo, S.t("Undo", "واپس", lang), onUndo) to "tasbih_undo",
                    Triple(Icons.Default.Refresh, S.reset(lang), { showResetDialog = true }) to "tasbih_reset",
                    Triple(Icons.Default.SwapHoriz, S.t("Switch", "تبدیل", lang), { showZikrSheet = true }) to "tasbih_switch",
                    Triple(Icons.Default.Add, S.t("Custom", "نیا ذکر", lang), { showCreateSheet = true }) to "tasbih_custom",
                    Triple(Icons.Default.Share, S.share(lang), {
                        ShareCardGenerator.shareIslamicCard(
                            context = context,
                            badge = "Tasbih Progress",
                            arabic = uiState.activeZikr.arabic,
                            translation = "Today: ${uiState.todayTotal} • All-Time: ${uiState.allTimeTotal}" +
                                if (prefs.isalESawabName.isNotBlank()) "\nDedicated for: ${prefs.isalESawabName}" else "",
                            reference = uiState.activeZikr.transliteration,
                            showWatermark = prefs.cardWatermarkEnabled
                        )
                    }) to "tasbih_share"
                ).let { if (prefs.tasbihLeftHanded) it.reversed() else it }

                items.forEach { (triple, tag) ->
                    val (icon, label, action) = triple
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = sahar.glassSurface,
                        border = BorderStroke(1.dp, sahar.glassBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = action)
                            .testTag(tag)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(icon, contentDescription = label, tint = sahar.goldAccent, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.height(2.dp))
                            Text(label, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(S.t("Reset Counter?", "گنتی صفر کریں؟", lang)) },
            text = { Text(S.t("This resets the current round count to 0 while keeping your all-time total.", "موجودہ گنتی صفر ہو جائے گی جبکہ کل تعداد محفوظ رہے گی۔", lang)) },
            confirmButton = {
                TextButton(onClick = { onReset(); showResetDialog = false }) {
                    Text(S.reset(lang), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(S.cancel(lang)) }
            }
        )
    }

    if (showZikrSheet) {
        ZikrPickerSheet(
            lang = lang,
            uiState = uiState,
            onSelectZikr = { onSelectZikr(it); showZikrSheet = false },
            onSetTarget = onSetTarget,
            onDismiss = { showZikrSheet = false }
        )
    }

    if (showCreateSheet) {
        CreateCustomZikrSheet(
            lang = lang,
            onCreate = { name, arabic, meaning, target, colorHex ->
                onAddCustomZikr(name, arabic, meaning, target, colorHex)
                showCreateSheet = false
            },
            onDismiss = { showCreateSheet = false }
        )
    }

    if (showSettingsSheet) {
        TasbihSettingsSheet(
            prefs = prefs,
            onUpdatePrefs = onUpdatePrefs,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showStatsSheet) {
        TasbihStatsSheet(
            lang = lang,
            prefs = prefs,
            dailyLogs = dailyLogs,
            allStates = allStates,
            uiState = uiState,
            onUpdateGoal = { goal -> onUpdatePrefs { it.copy(tasbihDailyGoal = goal) } },
            onDismiss = { showStatsSheet = false }
        )
    }

    if (showWirdSheet) {
        WirdBuilderSheet(
            lang = lang,
            presets = uiState.presets,
            wirdRoutines = wirdRoutines,
            onSaveWird = onSaveWird,
            onDeleteWird = onDeleteWird,
            onStartWird = { w -> onStartWird(w); showWirdSheet = false },
            onDismiss = { showWirdSheet = false }
        )
    }

    if (showChallengeSheet) {
        TasbihChallengesSheet(
            lang = lang,
            prefs = prefs,
            todayKey = todayKey.ifBlank { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time) },
            onToggleChallenge = onToggleChallengeToday,
            onUpdateDedication = { name -> onUpdatePrefs { it.copy(isalESawabName = name.trim()) } },
            onDismiss = { showChallengeSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WirdBuilderSheet(
    lang: AppLang,
    presets: List<com.example.data.model.ZikrPreset>,
    wirdRoutines: List<WirdRoutineEntity>,
    onSaveWird: (String, List<WirdStep>) -> Unit,
    onDeleteWird: (String) -> Unit,
    onStartWird: (WirdRoutineEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    val selectedSteps = remember { mutableStateListOf<WirdStep>() }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(S.t("Wird Builder & Routines", "ورد اور وظائف", lang), fontFamily = CormorantGaramondFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)

            wirdRoutines.forEach { w ->
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(w.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Completed ${w.completedCount} times", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onStartWird(w) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Start Wird", tint = EmeraldGlow)
                        }
                        IconButton(onClick = { onDeleteWird(w.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(S.t("New Wird Name (e.g. Morning Wird)", "نئے ورد کا نام", lang)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Text(S.t("Pick steps to include:", "اذکار شامل کریں:", lang), style = MaterialTheme.typography.labelLarge)
            presets.take(8).forEach { p ->
                val added = selectedSteps.any { it.zikrId == p.id }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable {
                        if (added) selectedSteps.removeAll { it.zikrId == p.id }
                        else selectedSteps.add(WirdStep(p.id, p.transliteration, p.arabic, p.defaultTarget))
                    },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = added, onCheckedChange = null)
                    Spacer(Modifier.width(6.dp))
                    Text("${p.transliteration} (${p.defaultTarget})", style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(
                onClick = {
                    if (title.isNotBlank() && selectedSteps.isNotEmpty()) {
                        onSaveWird(title, selectedSteps.toList())
                        title = ""
                        selectedSteps.clear()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
            ) {
                Text(S.t("Save Wird Routine", "ورد محفوظ کریں", lang))
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasbihChallengesSheet(
    lang: AppLang,
    prefs: UserPreferences,
    todayKey: String,
    onToggleChallenge: (String, String) -> Unit,
    onUpdateDedication: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var dedicationInput by remember(prefs.isalESawabName) { mutableStateOf(prefs.isalESawabName) }
    val completedDays = remember(prefs.challengeDaysCsv) {
        prefs.challengeDaysCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    val challenges = listOf(
        Triple("istighfar_40", S.t("40-Day Istighfar Journey", "۴۰ روزہ استغفار چیلنج", lang), 40),
        Triple("friday_durood", S.t("Friday Salawat Challenge", "جمعہ درود شریف چیلنج", lang), 4),
        Triple("ramadan_dhikr", S.t("30-Day Dawn Dhikr", "۳۰ روزہ صبح کا ذکر", lang), 30)
    )

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(S.t("Challenges & Isal-e-Sawab", "چیلنجز اور ایصالِ ثواب", lang), fontFamily = CormorantGaramondFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)

            challenges.forEach { (id, title, goalDays) ->
                val isCurrent = prefs.activeChallengeId == id
                val count = if (isCurrent) completedDays.size else 0
                val doneToday = isCurrent && todayKey in completedDays
                GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LinearProgressIndicator(
                            progress = { (count.toFloat() / goalDays).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                            color = EmeraldGlow
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("$count / $goalDays days", style = MaterialTheme.typography.labelMedium)
                            Button(
                                onClick = { onToggleChallenge(id, todayKey) },
                                colors = ButtonDefaults.buttonColors(containerColor = if (doneToday) Gold else DeepEmerald)
                            ) {
                                Text(if (doneToday) S.completed(lang) else S.t("Mark Today", "آج مکمل کریں", lang))
                            }
                        }
                    }
                }
            }

            OutlinedTextField(
                value = dedicationInput,
                onValueChange = { dedicationInput = it },
                label = { Text(S.t("Isal-e-Sawab Dedication (Optional)", "ایصالِ ثواب کا نام (اختیاری)", lang)) },
                leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, tint = Gold) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = { onUpdateDedication(dedicationInput) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight)
            ) {
                Text(S.t("Save Dedication", "ایصالِ ثواب محفوظ کریں", lang), fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ZikrPickerSheet(
    lang: AppLang,
    uiState: TasbihUiState,
    onSelectZikr: (String) -> Unit,
    onSetTarget: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sahar = LocalSaharColors.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(S.t("Select Zikr & Target", "ذکر اور ہدف منتخب کریں", lang), fontFamily = CormorantGaramondFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf(33, 99, 100, 313, 1000, 0).forEach { tgt ->
                    FilterChip(
                        selected = uiState.target == tgt,
                        onClick = { onSetTarget(tgt) },
                        label = { Text(if (tgt == 0) "∞" else "$tgt") }
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(modifier = Modifier.fillMaxWidth().height(360.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(uiState.presets) { preset ->
                    val selected = preset.id == uiState.activeZikr.id
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp, onClick = { onSelectZikr(preset.id) }) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(if (lang == AppLang.UR) preset.titleUr else preset.titleEn, style = MaterialTheme.typography.titleMedium, color = if (selected) sahar.goldAccent else MaterialTheme.colorScheme.onSurface)
                                Text(if (lang == AppLang.UR) preset.meaningUr else preset.meaningEn, style = MaterialTheme.typography.bodyMedium, color = sahar.subtleText)
                            }
                            Text(preset.arabic, fontSize = 18.sp, color = sahar.goldAccent)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCustomZikrSheet(
    lang: AppLang,
    onCreate: (String, String, String, Int, Long) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var targetStr by remember { mutableStateOf("100") }
    var selectedColor by remember { mutableLongStateOf(0xFF34D399) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(S.t("Create Custom Zikr", "ذاتی ذکر شامل کریں", lang), fontFamily = CormorantGaramondFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(S.t("Zikr Name", "ذکر کا نام", lang)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text(S.t("Arabic Text (Optional)", "عربی متن (اختیاری)", lang)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = meaning, onValueChange = { meaning = it }, label = { Text(S.t("Meaning (Optional)", "معنی (اختیاری)", lang)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = targetStr, onValueChange = { targetStr = it.filter { ch -> ch.isDigit() } }, label = { Text(S.t("Target (0 for Unlimited)", "ہدف (لامحدود کے لیے 0)", lang)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(0xFF34D399L, 0xFFD9B45AL, 0xFFF6B8A0L, 0xFF818CF8L).forEach { hex ->
                    Box(
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(hex))
                            .border(if (selectedColor == hex) 3.dp else 0.dp, Color.White, CircleShape)
                            .clickable { selectedColor = hex }
                    )
                }
            }
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), arabic.trim(), meaning.trim(), targetStr.toIntOrNull() ?: 100, selectedColor) },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                shape = RoundedCornerShape(16.dp)
            ) { Text(S.save(lang), fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasbihSettingsSheet(
    prefs: UserPreferences,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onDismiss: () -> Unit
) {
    val lang = prefs.language
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(S.t("Tasbih Preferences", "تسبیح کی ترتیبات", lang), fontFamily = CormorantGaramondFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            ToggleRow(S.t("Tap Sound Effect", "ٹک کی آواز", lang), prefs.tasbihSound) { v -> onUpdatePrefs { it.copy(tasbihSound = v) } }
            ToggleRow(S.t("Haptic Vibration", "وائبریشن", lang), prefs.tasbihHaptics) { v -> onUpdatePrefs { it.copy(tasbihHaptics = v) } }
            ToggleRow(S.t("Tap Anywhere Mode", "کہیں بھی ٹیپ کریں", lang), prefs.tasbihTapAnywhere) { v -> onUpdatePrefs { it.copy(tasbihTapAnywhere = v) } }
            ToggleRow(S.t("Auto Next Round", "خودکار اگلا دور", lang), prefs.tasbihAutoNextRound) { v -> onUpdatePrefs { it.copy(tasbihAutoNextRound = v) } }
            ToggleRow(S.t("Left-Handed Controls", "بائیں ہاتھ کا لے آؤٹ", lang), prefs.tasbihLeftHanded) { v -> onUpdatePrefs { it.copy(tasbihLeftHanded = v) } }
            ToggleRow(S.t("Keep Screen Awake", "اسکرین روشن رکھیں", lang), prefs.keepScreenAwake) { v -> onUpdatePrefs { it.copy(keepScreenAwake = v) } }
            Text("${S.t("Rhythm Tempo Guide", "تال کی رفتار", lang)}: ${if (prefs.tasbihRhythmBpm == 0) "Off" else "${prefs.tasbihRhythmBpm} BPM"}")
            Slider(
                value = prefs.tasbihRhythmBpm.toFloat(),
                onValueChange = { v -> onUpdatePrefs { it.copy(tasbihRhythmBpm = if (v < 20) 0 else v.toInt()) } },
                valueRange = 0f..90f
            )
            Spacer(Modifier.height(18.dp))
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TasbihStatsSheet(
    lang: AppLang,
    prefs: UserPreferences,
    dailyLogs: List<TasbihDailyEntity>,
    allStates: List<TasbihStateEntity>,
    uiState: TasbihUiState,
    onUpdateGoal: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sahar = LocalSaharColors.current
    var rangeTab by remember { mutableIntStateOf(0) }
    val byDate = remember(dailyLogs) { dailyLogs.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.count } } }
    val bestDay = byDate.maxByOrNull { it.value }
    val streak = remember(byDate) { computeTasbihStreak(byDate) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(S.t("Tasbih Analytics", "تسبیح کے اعداد و شمار", lang), fontFamily = CormorantGaramondFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatChip(S.streak(lang), "$streak ${S.days(lang)}", Modifier.weight(1f))
                StatChip(S.t("Best Day", "بہترین دن", lang), "${bestDay?.value ?: 0}", Modifier.weight(1f))
                StatChip(S.allTime(lang), "${uiState.allTimeTotal}", Modifier.weight(1f))
            }
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(S.t("Daily Goal: ${uiState.todayTotal} / ${prefs.tasbihDailyGoal}", "روزانہ ہدف: ${uiState.todayTotal} / ${prefs.tasbihDailyGoal}", lang), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (uiState.todayTotal.toFloat() / prefs.tasbihDailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                        color = sahar.emeraldGlow
                    )
                    Slider(
                        value = prefs.tasbihDailyGoal.toFloat(),
                        onValueChange = { onUpdateGoal((it.toInt() / 33).coerceAtLeast(1) * 33) },
                        valueRange = 33f..1000f
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(S.t("Daily", "روزانہ", lang), S.t("Weekly", "ہفتہ وار", lang), S.t("Monthly", "ماہانہ", lang)).forEachIndexed { idx, label ->
                    FilterChip(selected = rangeTab == idx, onClick = { rangeTab = idx }, label = { Text(label) })
                }
            }
            val bars = remember(byDate, rangeTab) { buildBarSeries(byDate, rangeTab) }
            val maxBar = (bars.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                        val barCount = bars.size.coerceAtLeast(1)
                        val slot = size.width / barCount
                        val bw = (slot * 0.56f).coerceAtLeast(12f)
                        bars.forEachIndexed { i, (_, value) ->
                            val frac = value.toFloat() / maxBar.toFloat()
                            val bh = (size.height * 0.85f * frac).coerceAtLeast(6f)
                            val x = i * slot + (slot - bw) / 2f
                            drawRoundRect(
                                brush = Brush.verticalGradient(listOf(SoftGold, EmeraldGlow)),
                                topLeft = Offset(x, size.height - bh),
                                size = Size(bw, bh),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        bars.forEach { (lbl, v) ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$v", style = MaterialTheme.typography.labelSmall, color = sahar.goldAccent)
                                Text(lbl, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    val sahar = LocalSaharColors.current
    GlassCard(modifier = modifier, cornerRadius = 16.dp) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
            Text(value, style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
        }
    }
}

private fun computeTasbihStreak(byDate: Map<String, Int>): Int {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val cal = Calendar.getInstance()
    val today = sdf.format(cal.time)
    if ((byDate[today] ?: 0) <= 0) cal.add(Calendar.DAY_OF_YEAR, -1)
    var streak = 0
    for (i in 0..365) {
        val k = sdf.format(cal.time)
        if ((byDate[k] ?: 0) > 0) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
        } else break
    }
    return streak
}

private fun buildBarSeries(byDate: Map<String, Int>, rangeTab: Int): List<Pair<String, Int>> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val shortDay = SimpleDateFormat("EEE", Locale.US)
    val shortMonth = SimpleDateFormat("MMM", Locale.US)
    return when (rangeTab) {
        0 -> (6 downTo 0).map { ago ->
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -ago) }
            shortDay.format(c.time) to (byDate[sdf.format(c.time)] ?: 0)
        }
        1 -> (3 downTo 0).map { w ->
            var sum = 0
            for (d in 0..6) {
                val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -(w * 7 + d)) }
                sum += byDate[sdf.format(c.time)] ?: 0
            }
            "W${4 - w}" to sum
        }
        else -> (5 downTo 0).map { mAgo ->
            val c = Calendar.getInstance().apply { add(Calendar.MONTH, -mAgo) }
            val ym = SimpleDateFormat("yyyy-MM", Locale.US).format(c.time)
            val sum = byDate.filterKeys { it.startsWith(ym) }.values.sum()
            shortMonth.format(c.time) to sum
        }
    }
}

private fun triggerTapHaptic(context: Context, heavy: Boolean) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ms = if (heavy) 65L else 18L
            val amp = if (heavy) 210 else 90
            vibrator.vibrate(VibrationEffect.createOneShot(ms, amp))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(if (heavy) 60L else 15L)
        }
    }
}
