package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.PrayerPeriod
import com.example.data.remote.CitySearchResult
import com.example.i18n.S
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.LivingSkyPalettes
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.NotoNastaliqUrduFontFamily
import com.example.ui.theme.SoftGold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SaharNoorLogoMark(
    modifier: Modifier = Modifier,
    raysProgress: Float = 1f,
    showBadgeBackground: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = minOf(w, h) * 0.46f

        if (showBadgeBackground) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF14755E), DeepEmerald, Color(0xFF093A2E)),
                    center = Offset(cx, cy),
                    radius = r * 1.15f
                ),
                radius = r * 1.05f,
                center = Offset(cx, cy)
            )
            drawCircle(
                color = Gold.copy(alpha = 0.55f),
                radius = r * 1.02f,
                center = Offset(cx, cy),
                style = Stroke(width = 2.dp.toPx())
            )
        }

        // Soft golden rays expanding behind the sun
        val rayCount = 9
        val sunCenter = Offset(cx, cy + r * 0.04f)
        for (i in 0 until rayCount) {
            val angleDeg = -165f + (i * (150f / (rayCount - 1)))
            val rad = angleDeg * (PI / 180.0)
            val inner = r * 0.28f
            val outer = r * (0.45f + 0.32f * raysProgress)
            drawLine(
                color = SoftGold.copy(alpha = 0.45f * raysProgress),
                start = Offset(
                    sunCenter.x + (inner * cos(rad)).toFloat(),
                    sunCenter.y + (inner * sin(rad)).toFloat()
                ),
                end = Offset(
                    sunCenter.x + (outer * cos(rad)).toFloat(),
                    sunCenter.y + (outer * sin(rad)).toFloat()
                ),
                strokeWidth = 2.2.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Rising sun orb
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SoftGold, Gold, Color(0xFFB5862A)),
                center = sunCenter,
                radius = r * 0.3f
            ),
            radius = r * 0.24f,
            center = sunCenter
        )

        // Crescent cradling the rising sun
        val outerR = r * 0.62f
        val crescentPath = Path().apply {
            val steps = 48
            for (i in 0..steps) {
                val a = (-25.0 + (230.0 * i / steps)) * PI / 180.0
                val x = cx + (outerR * cos(a)).toFloat()
                val y = cy + (outerR * sin(a)).toFloat() + r * 0.08f
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            for (i in steps downTo 0) {
                val a = (-25.0 + (230.0 * i / steps)) * PI / 180.0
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
                colors = listOf(SoftGold, Gold),
                start = Offset(cx - outerR, cy),
                end = Offset(cx + outerR, cy + outerR)
            )
        )
    }
}

@Composable
fun IslamicStarPatternOverlay(
    modifier: Modifier = Modifier,
    alpha: Float = 0.05f,
    tint: Color = Gold
) {
    Canvas(modifier = modifier) {
        val step = 64.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2
        val starR = step * 0.32f

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * step + if (r % 2 == 1) step * 0.5f else 0f
                val cy = r * step
                val path = Path()
                for (i in 0 until 16) {
                    val rad = (i * 22.5) * PI / 180.0
                    val radius = if (i % 2 == 0) starR else starR * 0.45f
                    val x = cx + (radius * cos(rad)).toFloat()
                    val y = cy + (radius * sin(rad)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(
                    path = path,
                    color = tint.copy(alpha = alpha),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun LivingSkyHeroBackground(
    period: PrayerPeriod,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = when (period) {
        PrayerPeriod.FAJR -> LivingSkyPalettes.Fajr
        PrayerPeriod.SUNRISE -> LivingSkyPalettes.Sunrise
        PrayerPeriod.DHUHR -> LivingSkyPalettes.Dhuhr
        PrayerPeriod.ASR -> LivingSkyPalettes.Asr
        PrayerPeriod.MAGHRIB -> LivingSkyPalettes.Maghrib
        PrayerPeriod.ISHA -> LivingSkyPalettes.Isha
    }

    val showStars = period == PrayerPeriod.ISHA || period == PrayerPeriod.FAJR
    val infiniteTransition = rememberInfiniteTransition(label = "skyStars")
    val twinkle by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.verticalGradient(colors))
            .border(1.dp, Gold.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
    ) {
        IslamicStarPatternOverlay(
            modifier = Modifier.matchParentSize(),
            alpha = 0.06f,
            tint = SoftGold
        )
        if (showStars) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val starCoords = listOf(
                    0.12f to 0.16f, 0.28f to 0.10f, 0.48f to 0.22f,
                    0.72f to 0.14f, 0.86f to 0.24f, 0.22f to 0.34f,
                    0.64f to 0.31f, 0.91f to 0.12f
                )
                starCoords.forEachIndexed { idx, (fx, fy) ->
                    val a = if (idx % 2 == 0) twinkle else (1.15f - twinkle).coerceIn(0.2f, 0.9f)
                    drawCircle(
                        color = SoftGold.copy(alpha = a),
                        radius = (1.4f + (idx % 3) * 0.6f).dp.toPx(),
                        center = Offset(size.width * fx, size.height * fy)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val sahar = LocalSaharColors.current
    val shape = RoundedCornerShape(cornerRadius)
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = sahar.glassSurface,
        border = BorderStroke(1.dp, sahar.glassBorder),
        tonalElevation = 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Right,
    quranFont: Boolean = false
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier.fillMaxWidth(),
            fontFamily = if (quranFont) AmiriQuranFontFamily else AmiriFontFamily,
            fontSize = fontSize,
            lineHeight = fontSize * 1.75f,
            color = color,
            textAlign = textAlign
        )
    }
}

@Composable
fun UrduText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 16.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Right
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier.fillMaxWidth(),
            fontFamily = NotoNastaliqUrduFontFamily,
            fontSize = fontSize,
            lineHeight = fontSize * 2.2f,
            color = color,
            textAlign = textAlign
        )
    }
}

@Composable
fun SubScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    val sahar = LocalSaharColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = sahar.goldAccent
            )
        }
        Column(modifier = Modifier.weight(1f).padding(horizontal = 6.dp)) {
            Text(
                text = title,
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = sahar.subtleText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing?.invoke()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CityPickerBottomSheet(
    lang: AppLang,
    results: List<CitySearchResult>,
    busy: Boolean,
    message: String?,
    onSearch: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onRequestGps: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    var query by remember { mutableStateOf("") }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onRequestGps()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = S.t("Select City & Location", "شہر اور مقام منتخب کریں", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(12.dp))

            Button(
                onClick = {
                    permissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("use_gps_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepEmerald,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Gold,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(S.t("Use Current GPS Location", "موجودہ جی پی ایس لوکیشن استعمال کریں", lang))
            }

            if (!message.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = sahar.goldAccent
                )
            }

            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    onSearch(it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("city_search_input"),
                placeholder = { Text(S.t("Search city (e.g. Lahore, London)...", "شہر تلاش کریں...", lang)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(results) { city ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectCity(city)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = sahar.goldAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = city.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${String.format("%.2f", city.lat)}°, ${String.format("%.2f", city.lon)}° • ${city.timeZoneId}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
