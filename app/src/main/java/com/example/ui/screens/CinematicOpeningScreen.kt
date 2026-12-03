/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Brand
import com.example.data.model.AppLang
import com.example.data.model.PrayerPeriod
import com.example.i18n.S
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LivingSkyPalettes
import com.example.ui.theme.Midnight
import com.example.ui.theme.NotoNastaliqUrduFontFamily
import com.example.ui.theme.SoftGold
import com.example.utils.SoundEffects
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SPLASH_CREATOR_LINE = "Created & Developed by Hanan Talib"
private const val SPLASH_COPYRIGHT_LINE = "Copyright 2026 by Hanan Talib. All Rights Reserved"

/**
 * Animated Launch Splash Screen for SaharNoor:
 * - Shown on every app launch (~2.35s total including smooth exit transition)
 * - Upper/center area: Animated crescent-sun logo, SaharNoor branding, tagline & Bismillah
 * - Bottom area: Always displays creator & copyright lines clearly spaced above system bars
 * - Automatic coroutine/animation cleanup on dispose or skip to prevent leaks or duplicate calls
 */
@Composable
fun CinematicOpeningScreen(
    isReturningLaunch: Boolean,
    period: PrayerPeriod,
    lang: AppLang,
    soundEnabled: Boolean,
    reduceMotion: Boolean,
    onFinished: () -> Unit
) {
    // Keep total splash duration around 2.0 to 2.5 seconds on every launch
    val totalMs = if (reduceMotion) 1850 else 2100
    val exitMs = if (reduceMotion) 180 else 250

    val masterProgress = remember { Animatable(0f) }
    val irisExit = remember { Animatable(0f) }
    var finishedTriggered by remember { mutableStateOf(false) }
    val currentOnFinished by rememberUpdatedState(onFinished)

    fun completeSplash() {
        if (!finishedTriggered) {
            finishedTriggered = true
            currentOnFinished()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            finishedTriggered = true
        }
    }

    LaunchedEffect(Unit) {
        if (soundEnabled && !reduceMotion && !isReturningLaunch) {
            SoundEffects.playTargetChime()
        }
        masterProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = totalMs, easing = LinearEasing)
        )
        irisExit.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = exitMs, easing = FastOutSlowInEasing)
        )
        completeSplash()
    }

    val p = masterProgress.value
    val starDrawProgress = (p / 0.30f).coerceIn(0f, 1f)
    val emblemProgress = ((p - 0.08f) / 0.36f).coerceIn(0f, 1f)
    val titleProgress = ((p - 0.18f) / 0.34f).coerceIn(0f, 1f)
    val bismillahProgress = ((p - 0.38f) / 0.32f).coerceIn(0f, 1f)
    val creditProgress = (p / 0.22f).coerceIn(0f, 1f)

    val skyPalette = when (period) {
        PrayerPeriod.FAJR -> LivingSkyPalettes.Fajr
        PrayerPeriod.SUNRISE -> LivingSkyPalettes.Sunrise
        PrayerPeriod.DHUHR -> listOf(Midnight, DeepEmerald, Color(0xFF145448))
        PrayerPeriod.ASR -> listOf(Midnight, Color(0xFF184A45), Color(0xFF6B5628))
        PrayerPeriod.MAGHRIB -> LivingSkyPalettes.Maghrib
        PrayerPeriod.ISHA -> LivingSkyPalettes.Isha
    }

    val bismillahWords = remember { listOf("بِسْمِ", "اللَّهِ", "الرَّحْمَٰنِ", "الرَّحِيمِ") }
    val appTitle = Brand.APP_NAME

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Midnight) + skyPalette))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                completeSplash()
            }
            .graphicsLayer {
                val exitAlpha = 1f - irisExit.value
                alpha = exitAlpha
                if (!reduceMotion) {
                    scaleX = 1f + irisExit.value * 0.04f
                    scaleY = 1f + irisExit.value * 0.04f
                }
            }
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("cinematic_opening")
    ) {
        // Upper/Center Sky & Crescent-Sun Logo Artwork
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.30f
            val r = minOf(w, h) * 0.20f

            // Parallax stars
            val stars = listOf(
                0.10f to 0.12f, 0.24f to 0.08f, 0.42f to 0.15f,
                0.68f to 0.11f, 0.85f to 0.17f, 0.18f to 0.27f,
                0.78f to 0.26f, 0.90f to 0.08f, 0.34f to 0.21f,
                0.56f to 0.09f, 0.14f to 0.46f, 0.88f to 0.43f
            )
            stars.forEachIndexed { idx, (fx, fy) ->
                val driftY = if (reduceMotion) 0f else (p * (6f + (idx % 3) * 4f))
                val twinkle = 0.35f + 0.55f * ((sin(p * 6.0 + idx) + 1.0) * 0.5).toFloat()
                drawCircle(
                    color = SoftGold.copy(alpha = twinkle),
                    radius = (1.2f + (idx % 3) * 0.7f).dp.toPx(),
                    center = Offset(w * fx, h * fy - driftY)
                )
            }

            // Self-drawing 8-point Islamic star behind emblem
            val starRadius = r * 1.48f
            val starPath = Path().apply {
                for (i in 0 until 16) {
                    val rad = (i * 22.5 - 90.0) * PI / 180.0
                    val radLen = if (i % 2 == 0) starRadius else starRadius * 0.54f
                    val x = cx + (radLen * cos(rad)).toFloat()
                    val y = cy + (radLen * sin(rad)).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            val measure = PathMeasure()
            measure.setPath(starPath, false)
            val partialStar = Path()
            measure.getSegment(0f, measure.length * starDrawProgress, partialStar, true)
            drawPath(
                path = partialStar,
                color = Gold.copy(alpha = 0.42f),
                style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
            )

            // Volumetric glow + expanding ripple rings + rising sun + gold gradient crescent
            val effectiveEmblem = if (reduceMotion) 1f else emblemProgress
            if (effectiveEmblem > 0f) {
                val sunRiseOffset = r * 0.28f * (1f - effectiveEmblem)
                val sunCenter = Offset(cx, cy + sunRiseOffset)

                for (ring in 1..2) {
                    val ringProgress = ((effectiveEmblem - ring * 0.18f) / 0.82f).coerceIn(0f, 1f)
                    if (ringProgress > 0f) {
                        drawCircle(
                            color = SoftGold.copy(alpha = (1f - ringProgress) * 0.28f),
                            radius = r * (0.6f + ringProgress * 1.15f),
                            center = sunCenter,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SoftGold.copy(alpha = 0.38f * effectiveEmblem),
                            EmeraldGlow.copy(alpha = 0.14f * effectiveEmblem),
                            Color.Transparent
                        ),
                        center = sunCenter,
                        radius = r * 1.65f
                    ),
                    radius = r * 1.65f,
                    center = sunCenter
                )

                val rayCount = 11
                for (i in 0 until rayCount) {
                    val angleDeg = -170f + i * (160f / (rayCount - 1))
                    val rad = angleDeg * PI / 180.0
                    val inner = r * 0.32f
                    val outer = r * (0.48f + 0.48f * effectiveEmblem)
                    drawLine(
                        color = SoftGold.copy(alpha = 0.55f * effectiveEmblem),
                        start = Offset(
                            sunCenter.x + (inner * cos(rad)).toFloat(),
                            sunCenter.y + (inner * sin(rad)).toFloat()
                        ),
                        end = Offset(
                            sunCenter.x + (outer * cos(rad)).toFloat(),
                            sunCenter.y + (outer * sin(rad)).toFloat()
                        ),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Ivory, SoftGold, Gold),
                        center = sunCenter,
                        radius = r * 0.36f
                    ),
                    radius = r * 0.28f * (0.4f + 0.6f * effectiveEmblem),
                    center = sunCenter
                )

                val outerR = r * 0.72f
                val crescentPath = Path().apply {
                    val steps = 48
                    for (i in 0..steps) {
                        val a = (-24.0 + (228.0 * i / steps)) * PI / 180.0
                        val x = cx + (outerR * cos(a)).toFloat()
                        val y = cy + (outerR * sin(a)).toFloat() + r * 0.10f
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                    for (i in steps downTo 0) {
                        val a = (-24.0 + (228.0 * i / steps)) * PI / 180.0
                        val innerR = outerR * 0.78f
                        val x = cx + (innerR * cos(a)).toFloat()
                        val y = cy + (innerR * sin(a)).toFloat() - r * 0.02f
                        lineTo(x, y)
                    }
                    close()
                }
                drawPath(
                    path = crescentPath,
                    brush = Brush.linearGradient(
                        colors = listOf(SoftGold.copy(alpha = effectiveEmblem), Gold.copy(alpha = effectiveEmblem)),
                        start = Offset(cx - outerR, cy),
                        end = Offset(cx + outerR, cy + outerR)
                    )
                )
            }
        }

        // Skip Pill Top-Right
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .clickable { completeSplash() }
                .testTag("skip_intro_button"),
            shape = RoundedCornerShape(50),
            color = Color(0x440A1224),
            border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f))
        ) {
            Text(
                text = S.t4("Skip", "چھوڑیں", "Skip", "تخطي", lang),
                color = SoftGold,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
            )
        }

        // Center Brand Reveal + Bottom Developer/Copyright Credits
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Space reserved for upper crescent-sun emblem drawn on Canvas
            Spacer(modifier = Modifier.weight(1.18f))

            // Center Branding with smooth fade-in + subtle scale + slide animation
            val brandAlpha = if (reduceMotion) 1f else titleProgress
            val brandScale = if (reduceMotion) 1f else (0.94f + 0.06f * titleProgress)
            val brandSlideY = if (reduceMotion) 0f else (1f - titleProgress) * 20f

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        alpha = brandAlpha
                        scaleX = brandScale
                        scaleY = brandScale
                        translationY = brandSlideY
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.Center) {
                    appTitle.forEachIndexed { idx, ch ->
                        val charThreshold = idx.toFloat() / appTitle.length
                        val charAlpha = ((titleProgress - charThreshold * 0.55f) / 0.45f).coerceIn(0f, 1f)
                        Text(
                            text = ch.toString(),
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 44.sp,
                            color = SoftGold,
                            modifier = Modifier
                                .alpha(if (reduceMotion) 1f else charAlpha)
                                .graphicsLayer {
                                    if (!reduceMotion) {
                                        translationY = (1f - charAlpha) * 12f
                                    }
                                }
                        )
                    }
                }

                Text(
                    text = Brand.APP_NAME_UR,
                    fontFamily = NotoNastaliqUrduFontFamily,
                    fontSize = 24.sp,
                    color = Ivory
                )

                Text(
                    text = "${Brand.TAGLINE_EN}  •  ${Brand.TAGLINE_UR}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Gold.copy(alpha = 0.92f),
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bismillahWords.forEachIndexed { idx, word ->
                        val threshold = idx.toFloat() / bismillahWords.size
                        val wordAlpha = ((bismillahProgress - threshold * 0.65f) / 0.35f).coerceIn(0f, 1f)
                        Text(
                            text = word,
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = 23.sp,
                            color = Ivory,
                            modifier = Modifier.alpha(if (reduceMotion) 1f else wordAlpha)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.82f))

            // Bottom area: clearly visible and well-spaced on every app launch
            AnimatedVisibility(
                visible = creditProgress > 0.02f || reduceMotion,
                enter = fadeIn(tween(durationMillis = if (reduceMotion) 180 else 420))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 26.dp, top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = SPLASH_CREATOR_LINE,
                        style = MaterialTheme.typography.labelLarge,
                        color = SoftGold,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("splash_creator_line")
                    )
                    Text(
                        text = SPLASH_COPYRIGHT_LINE,
                        style = MaterialTheme.typography.labelSmall,
                        color = Ivory.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("splash_copyright_line")
                    )
                }
            }
        }
    }
}
