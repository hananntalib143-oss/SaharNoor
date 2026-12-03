/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.UserPreferences
import com.example.domain.PrayerCalculator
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
import com.example.utils.CompassReading
import com.example.utils.QiblaSensorHelper
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QiblaScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var arMode by remember { mutableStateOf(false) }
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var arUnavailableReason by remember { mutableStateOf<String?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (granted) {
            arMode = true
            arUnavailableReason = null
        } else {
            arMode = false
            arUnavailableReason = S.t(
                "Camera permission declined — staying on 2D compass.",
                "کیمرہ کی اجازت نہیں ملی — کمپاس استعمال کریں۔",
                lang
            )
        }
    }

    val reading by remember(context) {
        QiblaSensorHelper.observeAzimuth(context)
    }.collectAsStateWithLifecycle(initialValue = CompassReading(0f, sensorAvailable = true, lowAccuracy = false))

    val qiblaBearing = remember(prefs.latitude, prefs.longitude) {
        PrayerCalculator.qiblaBearing(prefs.latitude, prefs.longitude).toFloat()
    }
    val distanceKm = remember(prefs.latitude, prefs.longitude) {
        PrayerCalculator.distanceToKaabaKm(prefs.latitude, prefs.longitude)
    }

    val relativeAngle = if (reading.sensorAvailable) {
        ((qiblaBearing - reading.azimuthDegrees) + 360f) % 360f
    } else {
        qiblaBearing
    }
    val signedDiff = if (relativeAngle > 180f) relativeAngle - 360f else relativeAngle
    val isAligned = reading.sensorAvailable && abs(signedDiff) <= 3f

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned && prefs.tasbihHaptics) {
            runCatching {
                val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vib?.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            }
        }
        wasAligned = isAligned
    }

    val animatedNeedleAngle by animateFloatAsState(
        targetValue = relativeAngle,
        animationSpec = spring(),
        label = "qiblaNeedle"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        SubScreenHeader(
            title = S.t("Qibla Compass", "قبلہ نما", lang),
            subtitle = prefs.cityName,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 2D vs AR Beta Mode Toggle
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !arMode,
                    onClick = { arMode = false },
                    leadingIcon = { Icon(Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(S.t("2D Compass", "کمپاس", lang)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                )
                FilterChip(
                    selected = arMode,
                    onClick = {
                        if (hasCameraPermission) {
                            arMode = true
                            arUnavailableReason = null
                        } else {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    leadingIcon = { Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(S.t("AR Qibla (Beta)", "اے آر قبلہ", lang)) },
                    modifier = Modifier.testTag("ar_qibla_toggle"),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                )
            }

            arUnavailableReason?.let { msg ->
                Text(msg, style = MaterialTheme.typography.labelMedium, color = sahar.goldAccent)
            }

            // Bearing & Distance Card
            GlassCard(modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(S.t("Qibla Bearing", "سمتِ قبلہ", lang), style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                        Text(
                            "${qiblaBearing.toInt()}°",
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = sahar.goldAccent
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(S.t("Distance to Kaaba", "خانہ کعبہ سے فاصلہ", lang), style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                        val distStr = if (prefs.useKm) {
                            "${distanceKm.toInt()} km"
                        } else {
                            "${(distanceKm * 0.621371).toInt()} mi"
                        }
                        Text(
                            distStr,
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = sahar.emeraldGlow
                        )
                    }
                }
            }

            if (arMode && hasCameraPermission) {
                ArQiblaCameraBox(
                    isAligned = isAligned,
                    signedDiff = signedDiff,
                    qiblaBearing = qiblaBearing,
                    sensorAvailable = reading.sensorAvailable,
                    lang = lang,
                    onCameraError = { errMsg ->
                        arUnavailableReason = errMsg
                        arMode = false
                    }
                )
            } else {
                // Animated 2D Compass Dial
                Box(
                    modifier = Modifier.size(290.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = size.minDimension * 0.44f

                        drawCircle(
                            color = if (isAligned) EmeraldGlow.copy(alpha = 0.22f) else Gold.copy(alpha = 0.1f),
                            radius = radius * 1.12f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = if (isAligned) EmeraldGlow else Gold.copy(alpha = 0.6f),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = if (isAligned) 4.dp.toPx() else 2.dp.toPx())
                        )

                        val dialRotation = if (reading.sensorAvailable) -reading.azimuthDegrees else 0f
                        rotate(degrees = dialRotation, pivot = Offset(cx, cy)) {
                            for (deg in 0 until 360 step 15) {
                                val rad = (deg - 90) * PI / 180.0
                                val major = deg % 90 == 0
                                val r1 = radius * if (major) 0.84f else 0.90f
                                val r2 = radius * 0.97f
                                drawLine(
                                    color = if (deg == 0) Color(0xFFE06C75) else Gold.copy(alpha = if (major) 0.9f else 0.4f),
                                    start = Offset(cx + (r1 * cos(rad)).toFloat(), cy + (r1 * sin(rad)).toFloat()),
                                    end = Offset(cx + (r2 * cos(rad)).toFloat(), cy + (r2 * sin(rad)).toFloat()),
                                    strokeWidth = if (major) 3.dp.toPx() else 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }
                        }

                        rotate(degrees = animatedNeedleAngle, pivot = Offset(cx, cy)) {
                            val needlePath = Path().apply {
                                moveTo(cx, cy - radius * 0.78f)
                                lineTo(cx - 14.dp.toPx(), cy)
                                lineTo(cx, cy + radius * 0.24f)
                                lineTo(cx + 14.dp.toPx(), cy)
                                close()
                            }
                            drawPath(
                                path = needlePath,
                                color = if (isAligned) EmeraldGlow else Gold
                            )
                            drawRect(
                                color = Color(0xFF101820),
                                topLeft = Offset(cx - 8.dp.toPx(), cy - radius * 0.85f),
                                size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 16.dp.toPx())
                            )
                            drawRect(
                                color = SoftGold,
                                topLeft = Offset(cx - 8.dp.toPx(), cy - radius * 0.85f),
                                size = androidx.compose.ui.geometry.Size(16.dp.toPx(), 16.dp.toPx()),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                        }

                        drawCircle(color = SoftGold, radius = 7.dp.toPx(), center = Offset(cx, cy))
                    }
                }
            }

            // Alignment Status Pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (isAligned) DeepEmerald else sahar.glassSurface,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isAligned) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(S.t("Facing Qibla!", "آپ قبلہ رخ ہیں!", lang), color = SoftGold, fontWeight = FontWeight.Bold)
                    } else if (reading.sensorAvailable) {
                        Text(
                            S.t(
                                "Turn ${abs(signedDiff).toInt()}° ${if (signedDiff > 0) "right" else "left"}",
                                "${abs(signedDiff).toInt()}° ${if (signedDiff > 0) "دائیں" else "بائیں"} مڑیں",
                                lang
                            ),
                            color = sahar.goldAccent,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            S.t("Static Bearing: ${qiblaBearing.toInt()}° clockwise from North", "شمال سے ${qiblaBearing.toInt()}° سمتِ قبلہ", lang),
                            color = sahar.goldAccent
                        )
                    }
                }
            }

            // Sensor / Calibration Hint
            GlassCard(modifier = Modifier.widthIn(max = 500.dp).fillMaxWidth()) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = sahar.goldAccent)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = if (!reading.sensorAvailable) {
                            S.t(
                                "Compass sensor unavailable on this device/preview. Use the static bearing (${qiblaBearing.toInt()}° from true North).",
                                "اس ڈیوائس پر کمپاس سینسر دستیاب نہیں ہے۔ شمال سے ${qiblaBearing.toInt()}° زاویہ استعمال کریں۔",
                                lang
                            )
                        } else {
                            S.t(
                                "Hold phone upright for AR Qibla or flat for 2D compass. Move in a figure-8 if calibration feels low.",
                                "درست سمت کے لیے فون کو سیدھا رکھیں اور ضرورت ہو تو 8 کی شکل میں گھمائیں۔",
                                lang
                            )
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = sahar.subtleText
                    )
                }
            }
        }
    }
}

@Composable
private fun ArQiblaCameraBox(
    isAligned: Boolean,
    signedDiff: Float,
    qiblaBearing: Float,
    sensorAvailable: Boolean,
    lang: com.example.data.model.AppLang,
    onCameraError: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }

    DisposableEffect(lifecycleOwner) {
        val future = ProcessCameraProvider.getInstance(context)
        val executor = ContextCompat.getMainExecutor(context)
        var boundProvider: ProcessCameraProvider? = null
        future.addListener({
            runCatching {
                val provider = future.get()
                boundProvider = provider
                val preview = Preview.Builder().build().apply {
                    setSurfaceProvider(previewView.surfaceProvider)
                }
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview)
            }.onFailure {
                onCameraError(S.t("Rear camera unavailable; reverted to 2D compass.", "کیمرہ دستیاب نہیں؛ 2D کمپاس پر واپس۔", lang))
            }
        }, executor)

        onDispose {
            boundProvider?.unbindAll()
        }
    }

    Box(
        modifier = Modifier
            .widthIn(max = 500.dp)
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(24.dp))
            .border(2.dp, if (isAligned) EmeraldGlow else Gold.copy(alpha = 0.6f), RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // AR HUD Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f))
                .padding(16.dp)
        ) {
            Surface(
                modifier = Modifier.align(Alignment.TopCenter),
                shape = RoundedCornerShape(50),
                color = Color(0xAA0A1224)
            ) {
                Text(
                    text = "AR Qibla • ${qiblaBearing.toInt()}°",
                    color = SoftGold,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(20.dp),
                color = if (isAligned) DeepEmerald.copy(alpha = 0.88f) else Color(0xCC0A1224)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isAligned) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(36.dp))
                        Text(S.t("Kaaba Direction", "سمتِ کعبہ", lang), color = SoftGold, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    } else if (sensorAvailable) {
                        Icon(
                            imageVector = if (signedDiff > 0) Icons.AutoMirrored.Filled.ArrowForward else Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            tint = Gold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            S.t("${abs(signedDiff).toInt()}° ${if (signedDiff > 0) "Right" else "Left"}", "${abs(signedDiff).toInt()}°", lang),
                            color = Ivory,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    } else {
                        Text("${qiblaBearing.toInt()}° N", color = SoftGold, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }
            }
        }
    }
}
