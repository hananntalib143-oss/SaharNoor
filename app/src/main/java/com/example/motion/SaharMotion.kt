/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.motion

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Shared Motion System for SaharNoor v2.0.
 * Standardized durations, spring presets, adaptive device quality, haptics, and micro-interactions.
 */
object SaharMotion {
    const val DUR_INSTANT = 120
    const val DUR_FAST = 200
    const val DUR_MEDIUM = 320
    const val DUR_SLOW = 520
    const val DUR_EPIC = 800

    val springSnappy = spring<Float>(dampingRatio = 0.78f, stiffness = Spring.StiffnessMedium)
    val springSoft = spring<Float>(dampingRatio = 0.88f, stiffness = Spring.StiffnessLow)
    val springBouncy = spring<Float>(dampingRatio = 0.56f, stiffness = Spring.StiffnessMediumLow)

    fun duration(baseMs: Int, reduceMotion: Boolean): Int =
        if (reduceMotion) 60 else baseMs

    fun isLowEndDevice(context: Context): Boolean {
        val cores = Runtime.getRuntime().availableProcessors()
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem / (1024.0 * 1024.0 * 1024.0)
        return cores <= 4 || totalRamGb < 3.0 || (am?.isLowRamDevice == true)
    }
}

object SaharHaptics {
    enum class Pattern { TAP, SUCCESS, WARNING, MILESTONE }

    fun trigger(context: Context, pattern: Pattern, enabled: Boolean = true) {
        if (!enabled) return
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                when (pattern) {
                    Pattern.TAP -> vibrator.vibrate(VibrationEffect.createOneShot(18, 80))
                    Pattern.SUCCESS -> vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 30, 40, 45), intArrayOf(0, 120, 0, 180), -1)
                    )
                    Pattern.WARNING -> vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 50, 50, 50), intArrayOf(0, 160, 0, 160), -1)
                    )
                    Pattern.MILESTONE -> vibrator.vibrate(
                        VibrationEffect.createWaveform(longArrayOf(0, 40, 50, 70, 50, 90), intArrayOf(0, 140, 0, 200, 0, 255), -1)
                    )
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(
                    when (pattern) {
                        Pattern.TAP -> 18L
                        Pattern.SUCCESS -> 50L
                        Pattern.WARNING -> 70L
                        Pattern.MILESTONE -> 100L
                    }
                )
            }
        }
    }
}

/**
 * Tactile press scale micro-interaction respecting reduceMotion.
 */
fun Modifier.saharPressScale(
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null
): Modifier = composed {
    val sahar = LocalSaharColors.current
    var targetScale by remember { mutableFloatStateOf(1f) }
    val scaleAnim = remember { Animatable(1f) }

    LaunchedEffect(targetScale) {
        if (sahar.reduceMotion) {
            scaleAnim.snapTo(1f)
        } else {
            scaleAnim.animateTo(targetScale, SaharMotion.springSnappy)
        }
    }

    this
        .graphicsLayer {
            scaleX = scaleAnim.value
            scaleY = scaleAnim.value
        }
        .pointerInput(enabled, onClick) {
            if (enabled && onClick != null) {
                detectTapGestures(
                    onPress = {
                        targetScale = 0.96f
                        tryAwaitRelease()
                        targetScale = 1f
                    },
                    onTap = { onClick() }
                )
            }
        }
}

/**
 * Odometer-style vertical digit/value transition.
 */
@Composable
fun OdometerText(
    valueText: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier
) {
    val reduceMotion = LocalSaharColors.current.reduceMotion
    AnimatedContent(
        targetState = valueText,
        modifier = modifier,
        transitionSpec = {
            if (reduceMotion) {
                ContentTransform(fadeIn(tween(60)), fadeOut(tween(60)))
            } else {
                (slideInVertically(tween(SaharMotion.DUR_FAST)) { it / 2 } + fadeIn(tween(SaharMotion.DUR_FAST)))
                    .togetherWith(slideOutVertically(tween(SaharMotion.DUR_FAST)) { -it / 2 } + fadeOut(tween(SaharMotion.DUR_FAST)))
            }
        },
        label = "odometer"
    ) { txt ->
        Text(text = txt, style = style, color = color)
    }
}

private data class BurstParticle(
    val angleRad: Float,
    val speedFactor: Float,
    val radiusDp: Float,
    val color: Color
)

/**
 * Golden particle burst for milestones (33/99/100 Tasbih, Achievement unlock, Khatam/Wird completion).
 */
@Composable
fun GoldenParticleBurst(
    triggerKey: Long,
    modifier: Modifier = Modifier,
    particleCount: Int = 26
) {
    val reduceMotion = LocalSaharColors.current.reduceMotion
    if (triggerKey <= 0L || reduceMotion) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val particles = remember(triggerKey) {
        val rnd = Random(triggerKey)
        val colors = listOf(Gold, SoftGold, EmeraldGlow, Color(0xFFF6B8A0))
        List(particleCount) { idx ->
            BurstParticle(
                angleRad = ((idx.toFloat() / particleCount) * 2f * PI.toFloat()) + rnd.nextFloat() * 0.25f,
                speedFactor = 0.55f + rnd.nextFloat() * 0.65f,
                radiusDp = 2.5f + rnd.nextFloat() * 3.5f,
                color = colors[idx % colors.size]
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(SaharMotion.DUR_EPIC, easing = FastOutSlowInEasing))
    }

    val p = progress.value
    if (p < 0.99f) {
        Box(modifier = modifier) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxDist = minOf(size.width, size.height) * 0.48f
                val alpha = (1f - p).coerceIn(0f, 1f)
                particles.forEach { pt ->
                    val dist = maxDist * p * pt.speedFactor
                    val x = cx + cos(pt.angleRad) * dist
                    val y = cy + sin(pt.angleRad) * dist
                    drawCircle(
                        color = pt.color.copy(alpha = alpha),
                        radius = pt.radiusDp * density * (1f - p * 0.3f),
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
