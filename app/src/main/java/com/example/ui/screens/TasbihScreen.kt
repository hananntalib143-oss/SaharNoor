package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TasbihDailyEntity
import com.example.data.local.TasbihStateEntity
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.ZikrData
import com.example.i18n.S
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
    onAddCustomZikr: (String, String, String, Int, Long) -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var showZikrSheet by remember { mutableStateOf(false) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showStatsSheet by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val pulseAnim = remember { Animatable(1f) }
    val rippleAnim = remember { Animatable(0f) }
    val particleAnim = remember { Animatable(0f) }

    LaunchedEffect(uiState.celebrationNonce) {
        if (uiState.celebrationNonce > 0L) {
            particleAnim.snapTo(0f)
            particleAnim.animateTo(1f, tween(950))
        }
    }

    val performTap: () -> Unit = {
        if (prefs.tasbihHaptics) triggerTapHaptic(context, heavy = false)
        onTap {
            if (prefs.tasbihHaptics) triggerTapHaptic(context, heavy = true)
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
            // Top bar (hidden in focus mode except exit icon)
            if (uiState.focusMode) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onToggleFocus, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.FullscreenExit, contentDescription = "Exit Focus Mode", tint = sahar.goldAccent)
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .padding(top = 8.dp),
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
                            onClick = { onUpdatePrefs { it.copy(tasbihSound = !it.tasbihSound) } },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                if (prefs.tasbihSound) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Sound Toggle",
                                tint = sahar.goldAccent
                            )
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
                            Text(
                                "${uiState.todayTotal} / ${prefs.tasbihDailyGoal}",
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.emeraldGlow
                            )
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
                            Text(
                                "${uiState.allTimeTotal}",
                                style = MaterialTheme.typography.titleMedium,
                                color = sahar.goldAccent
                            )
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
            }

            Spacer(Modifier.height(10.dp))

            // Active Zikr Card
            GlassCard(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .testTag("tasbih_zikr_selector"),
                onClick = { showZikrSheet = true }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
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
                        fontSize = 26.sp,
                        textAlign = TextAlign.Center,
                        color = sahar.goldAccent
                    )
                    Text(
                        text = uiState.activeZikr.transliteration,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = if (lang == AppLang.UR) uiState.activeZikr.meaningUr else uiState.activeZikr.meaningEn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = sahar.subtleText,
                        textAlign = TextAlign.Center,
                        maxLines = 2
                    )
                }
            }

            // Center Interactive Counter (Circular Ring OR Sliding Beads Skin)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                // Celebration Golden Particle Burst
                if (particleAnim.value > 0f && particleAnim.value < 1f) {
                    Canvas(modifier = Modifier.size(280.dp)) {
                        val p = particleAnim.value
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        for (i in 0 until 18) {
                            val angle = (i * 20.0) * PI / 180.0
                            val dist = (55.dp.toPx() + 100.dp.toPx() * p)
                            val x = cx + (dist * cos(angle)).toFloat()
                            val y = cy + (dist * sin(angle)).toFloat()
                            drawCircle(
                                color = SoftGold.copy(alpha = (1f - p).coerceIn(0f, 1f)),
                                radius = (5.dp.toPx() * (1f - p * 0.5f)),
                                center = Offset(x, y)
                            )
                        }
                    }
                }

                if (prefs.tasbihBeadsSkin) {
                    // Classic Sliding Beads Skin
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
                        Text(
                            text = "${uiState.currentCount}",
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 68.sp,
                            color = sahar.goldAccent
                        )
                        Text(
                            text = if (uiState.target > 0) "/ ${uiState.target}  •  Rounds: ${uiState.roundsCompleted}" else "Rounds: ${uiState.roundsCompleted}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = sahar.subtleText
                        )
                        Spacer(Modifier.height(18.dp))
                        Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                            val cy = size.height / 2f
                            val step = size.width / 7f
                            val shift = (uiState.currentCount % 7)
                            // String line
                            drawLine(
                                color = Gold.copy(alpha = 0.5f),
                                start = Offset(0f, cy),
                                end = Offset(size.width, cy),
                                strokeWidth = 3.dp.toPx()
                            )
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
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = S.t("Tap beads to count", "تسبیح کے دانے دبا کر گنیں", lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = sahar.emeraldGlow
                        )
                    }
                } else {
                    // Big Luminous Circular Tap Button
                    Box(
                        modifier = Modifier
                            .size(246.dp)
                            .scale(pulseAnim.value)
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
                            modifier = Modifier.size(196.dp),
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
                                Text(
                                    text = "${uiState.currentCount}",
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 62.sp,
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

            // Bottom Action Controls (Supports Left-Handed Layout Flip!)
            val controlsRow = @Composable {
                Row(
                    modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                    horizontalArrangement = if (prefs.tasbihLeftHanded) Arrangement.SpaceBetween else Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val items = listOf(
                        Triple(Icons.Default.Undo, S.t("Undo", "واپس", lang), onUndo) to "tasbih_undo",
                        Triple(Icons.Default.Refresh, S.reset(lang), { showResetDialog = true }) to "tasbih_reset",
                        Triple(Icons.Default.SwapHoriz, S.t("Switch", "تبدیل", lang), { showZikrSheet = true }) to "tasbih_switch",
                        Triple(Icons.Default.Add, S.t("Custom", "نیا ذکر", lang), { showCreateSheet = true }) to "tasbih_custom"
                    ).let { if (prefs.tasbihLeftHanded) it.reversed() else it }

                    items.forEach { (triple, tag) ->
                        val (icon, label, action) = triple
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = sahar.glassSurface,
                            border = BorderStroke(1.dp, sahar.glassBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(onClick = action)
                                .testTag(tag)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(icon, contentDescription = label, tint = sahar.goldAccent, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.height(2.dp))
                                Text(label, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
            controlsRow()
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
                TextButton(onClick = { showResetDialog = false }) {
                    Text(S.cancel(lang))
                }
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
            Text(
                S.t("Select Zikr & Target", "ذکر اور ہدف منتخب کریں", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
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
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.presets) { preset ->
                    val selected = preset.id == uiState.activeZikr.id
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        onClick = { onSelectZikr(preset.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (lang == AppLang.UR) preset.titleUr else preset.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) sahar.goldAccent else MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (lang == AppLang.UR) preset.meaningUr else preset.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                            }
                            Text(
                                text = preset.arabic,
                                fontSize = 18.sp,
                                color = sahar.goldAccent
                            )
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
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                S.t("Create Custom Zikr", "ذاتی ذکر شامل کریں", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(S.t("Zikr Name", "ذکر کا نام", lang)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = arabic,
                onValueChange = { arabic = it },
                label = { Text(S.t("Arabic Text (Optional)", "عربی متن (اختیاری)", lang)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = meaning,
                onValueChange = { meaning = it },
                label = { Text(S.t("Meaning (Optional)", "معنی (اختیاری)", lang)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = targetStr,
                onValueChange = { targetStr = it.filter { ch -> ch.isDigit() } },
                label = { Text(S.t("Target (0 for Unlimited)", "ہدف (لامحدود کے لیے 0)", lang)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(0xFF34D399L, 0xFFD9B45AL, 0xFFF6B8A0L, 0xFF818CF8L).forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                if (selectedColor == hex) 3.dp else 0.dp,
                                Color.White,
                                CircleShape
                            )
                            .clickable { selectedColor = hex }
                    )
                }
            }
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name.trim(), arabic.trim(), meaning.trim(), targetStr.toIntOrNull() ?: 100, selectedColor)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(S.save(lang), fontWeight = FontWeight.Bold)
            }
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
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                S.t("Tasbih Preferences", "تسبیح کی ترتیبات", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            ToggleRow(S.t("Tap Sound Effect", "ٹک کی آواز", lang), prefs.tasbihSound) { v ->
                onUpdatePrefs { it.copy(tasbihSound = v) }
            }
            ToggleRow(S.t("Haptic Vibration", "وائبریشن", lang), prefs.tasbihHaptics) { v ->
                onUpdatePrefs { it.copy(tasbihHaptics = v) }
            }
            ToggleRow(S.t("Tap Anywhere Mode", "کہیں بھی ٹیپ کریں", lang), prefs.tasbihTapAnywhere) { v ->
                onUpdatePrefs { it.copy(tasbihTapAnywhere = v) }
            }
            ToggleRow(S.t("Auto Next Round", "خودکار اگلا دور", lang), prefs.tasbihAutoNextRound) { v ->
                onUpdatePrefs { it.copy(tasbihAutoNextRound = v) }
            }
            ToggleRow(S.t("Classic Beads Skin", "تسبیح کے دانے", lang), prefs.tasbihBeadsSkin) { v ->
                onUpdatePrefs { it.copy(tasbihBeadsSkin = v) }
            }
            ToggleRow(S.t("Left-Handed Controls", "بائیں ہاتھ کا لے آؤٹ", lang), prefs.tasbihLeftHanded) { v ->
                onUpdatePrefs { it.copy(tasbihLeftHanded = v) }
            }
            ToggleRow(S.t("Keep Screen Awake", "اسکرین روشن رکھیں", lang), prefs.keepScreenAwake) { v ->
                onUpdatePrefs { it.copy(keepScreenAwake = v) }
            }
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
    var rangeTab by remember { mutableIntStateOf(0) } // 0=Daily(7d), 1=Weekly(4w), 2=Monthly(6m)

    val byDate = remember(dailyLogs) {
        dailyLogs.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.count } }
    }
    val bestDay = byDate.maxByOrNull { it.value }
    val streak = remember(byDate) { computeTasbihStreak(byDate) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                S.t("Tasbih Analytics", "تسبیح کے اعداد و شمار", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                StatChip(S.streak(lang), "$streak ${S.days(lang)}", Modifier.weight(1f))
                StatChip(S.t("Best Day", "بہترین دن", lang), "${bestDay?.value ?: 0}", Modifier.weight(1f))
                StatChip(S.allTime(lang), "${uiState.allTimeTotal}", Modifier.weight(1f))
            }

            // Daily Goal Progress
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        S.t("Daily Goal: ${uiState.todayTotal} / ${prefs.tasbihDailyGoal}", "روزانہ ہدف: ${uiState.todayTotal} / ${prefs.tasbihDailyGoal}", lang),
                        style = MaterialTheme.typography.titleMedium
                    )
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

            // Daily / Weekly / Monthly Bar Chart
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    S.t("Daily", "روزانہ", lang),
                    S.t("Weekly", "ہفتہ وار", lang),
                    S.t("Monthly", "ماہانہ", lang)
                ).forEachIndexed { idx, label ->
                    FilterChip(
                        selected = rangeTab == idx,
                        onClick = { rangeTab = idx },
                        label = { Text(label) }
                    )
                }
            }

            val bars = remember(byDate, rangeTab) {
                buildBarSeries(byDate, rangeTab)
            }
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

            // 28-Day Calendar Heatmap
            Text(S.t("28-Day Zikr Heatmap", "۲۸ دن کا تسلسل", lang), style = MaterialTheme.typography.titleMedium)
            val heatCells = remember(byDate) {
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                (27 downTo 0).map { ago ->
                    val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -ago) }
                    val k = sdf.format(c.time)
                    k to (byDate[k] ?: 0)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                heatCells.chunked(7).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (_, cnt) ->
                            val intensity = when {
                                cnt == 0 -> 0.12f
                                cnt < 50 -> 0.35f
                                cnt < 150 -> 0.65f
                                else -> 1.0f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(26.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(EmeraldGlow.copy(alpha = intensity))
                            )
                        }
                    }
                }
            }

            // Per-Zikr History
            Text(S.t("Per-Zikr History", "ہر ذکر کی تفصیل", lang), style = MaterialTheme.typography.titleMedium)
            allStates.filter { it.allTimeTotal > 0 }.forEach { st ->
                val preset = ZikrData.presets.find { it.id == st.zikrId }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(preset?.titleEn ?: st.zikrId, style = MaterialTheme.typography.bodyLarge)
                    Text("${st.allTimeTotal} (${st.roundsCompleted} rounds)", color = sahar.goldAccent)
                }
            }
            Spacer(Modifier.height(20.dp))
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
    var streak = 0
    val cal = Calendar.getInstance()
    for (i in 0..365) {
        val k = sdf.format(cal.time)
        val count = byDate[k] ?: 0
        if (count > 0) {
            streak++
        } else if (i > 0) {
            break
        }
        cal.add(Calendar.DAY_OF_MONTH, -1)
    }
    return streak
}

private fun buildBarSeries(byDate: Map<String, Int>, tab: Int): List<Pair<String, Int>> {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    return when (tab) {
        0 -> (6 downTo 0).map { ago ->
            val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -ago) }
            val label = SimpleDateFormat("EE", Locale.US).format(c.time).take(2)
            label to (byDate[sdf.format(c.time)] ?: 0)
        }
        1 -> (3 downTo 0).map { wAgo ->
            var sum = 0
            for (d in 0..6) {
                val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_MONTH, -(wAgo * 7 + d)) }
                sum += byDate[sdf.format(c.time)] ?: 0
            }
            "W-${wAgo}" to sum
        }
        else -> (5 downTo 0).map { mAgo ->
            val c = Calendar.getInstance().apply { add(Calendar.MONTH, -mAgo) }
            val ym = SimpleDateFormat("yyyy-MM", Locale.US).format(c.time)
            val lbl = SimpleDateFormat("MMM", Locale.US).format(c.time)
            val sum = byDate.filterKeys { it.startsWith(ym) }.values.sum()
            lbl to sum
        }
    }
}

@Suppress("DEPRECATION")
private fun triggerTapHaptic(context: Context, heavy: Boolean) {
    runCatching {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (heavy) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 45, 50, 70), -1))
            } else {
                vibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
            }
        } else {
            vibrator.vibrate(if (heavy) 60L else 18L)
        }
    }
}
