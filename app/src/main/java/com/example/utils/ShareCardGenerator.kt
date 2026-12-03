/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.Brand
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class CardAspectRatio(val label: String, val widthPx: Int, val heightPx: Int) {
    SQUARE("1:1 Square", 1080, 1080),
    PORTRAIT("4:5 Post", 1080, 1350),
    STORY("9:16 Story", 1080, 1920)
}

enum class CardPaletteStyle(
    val label: String,
    val bgStart: Int,
    val bgMid: Int,
    val bgEnd: Int,
    val accent: Int,
    val bodyText: Int
) {
    MIDNIGHT_EMERALD("Midnight Noor", 0xFF0A1224.toInt(), 0xFF0F5C4A.toInt(), 0xFF0A1224.toInt(), 0xFFD9B45A.toInt(), 0xFFFBF7EE.toInt()),
    DAWN_ROSE("Fajr Horizon", 0xFF1A1738.toInt(), 0xFF5B4B8A.toInt(), 0xFFC77B6F.toInt(), 0xFFF3DC9A.toInt(), 0xFFFBF7EE.toInt()),
    WARM_PARCHMENT("Sahar Ivory", 0xFFFBF7EE.toInt(), 0xFFF2E6CE.toInt(), 0xFFE8D5B0.toInt(), 0xFF0F5C4A.toInt(), 0xFF1A2233.toInt()),
    OLED_GOLD("Pure Obsidian", 0xFF000000.toInt(), 0xFF091D1A.toInt(), 0xFF000000.toInt(), 0xFFD9B45A.toInt(), 0xFFFBF7EE.toInt())
}

enum class CardPatternStyle(val label: String) {
    EIGHT_POINT_STAR("8-Point Star"),
    ARCH_FRAME("Mihrab Arch"),
    SUNBURST("Dawn Rays"),
    MINIMAL("Minimal")
}

object ShareCardGenerator {

    fun shareIslamicCard(
        context: Context,
        badge: String,
        arabic: String,
        translation: String,
        reference: String,
        showWatermark: Boolean = true,
        aspectRatio: CardAspectRatio = CardAspectRatio.PORTRAIT,
        palette: CardPaletteStyle = CardPaletteStyle.MIDNIGHT_EMERALD,
        pattern: CardPatternStyle = CardPatternStyle.EIGHT_POINT_STAR
    ) {
        val bitmap = renderIslamicCardBitmap(
            context = context,
            badge = badge,
            arabic = arabic,
            translation = translation,
            reference = reference,
            showWatermark = showWatermark,
            aspectRatio = aspectRatio,
            palette = palette,
            pattern = pattern
        )

        val shareDir = File(context.cacheDir, "share").apply { mkdirs() }
        val outFile = File(shareDir, "saharnoor_card_${System.currentTimeMillis()}.png")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(
                Intent.EXTRA_TEXT,
                buildString {
                    if (arabic.isNotBlank()) append("$arabic\n\n")
                    if (translation.isNotBlank()) append("$translation\n")
                    if (reference.isNotBlank()) append("— $reference\n")
                    append("\nShared via SaharNoor")
                }
            )
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    fun saveCardToPictures(context: Context, bitmap: Bitmap): Boolean {
        val filename = "SaharNoor_${System.currentTimeMillis()}.png"
        return runCatching {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SaharNoor")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                ?: return false
            resolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 96, out)
            } ?: return false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)
            }
            true
        }.getOrDefault(false)
    }

    fun renderIslamicCardBitmap(
        context: Context,
        badge: String,
        arabic: String,
        translation: String,
        reference: String,
        showWatermark: Boolean = true,
        aspectRatio: CardAspectRatio = CardAspectRatio.PORTRAIT,
        palette: CardPaletteStyle = CardPaletteStyle.MIDNIGHT_EMERALD,
        pattern: CardPatternStyle = CardPatternStyle.EIGHT_POINT_STAR
    ): Bitmap {
        val width = aspectRatio.widthPx
        val height = aspectRatio.heightPx
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(palette.bgStart, palette.bgMid, palette.bgEnd),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Procedural geometric pattern overlay (6% opacity)
        drawGeometricPattern(canvas, width.toFloat(), height.toFloat(), palette.accent, pattern)

        // Subtle border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = (palette.accent and 0x00FFFFFF) or (0x88 shl 24)
            strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 44f, 44f, borderPaint)

        val amiri = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull() ?: Typeface.SERIF
        val jakarta = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull() ?: Typeface.SANS_SERIF
        val cormorant = runCatching { ResourcesCompat.getFont(context, R.font.cormorant_garamond) }.getOrNull() ?: Typeface.SERIF

        // Badge text
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.accent
            textSize = 32f
            typeface = Typeface.create(jakarta, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.14f
        }
        canvas.drawText(badge.uppercase(), width / 2f, if (aspectRatio == CardAspectRatio.STORY) 220f else 145f, badgePaint)

        var currentY = if (aspectRatio == CardAspectRatio.STORY) 320f else 220f
        if (arabic.isNotBlank()) {
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.bodyText
                textSize = when {
                    arabic.length > 220 -> 40f
                    arabic.length > 130 -> 48f
                    else -> 58f
                }
                typeface = amiri
            }
            val arabicLayout = StaticLayout.Builder.obtain(
                arabic, 0, arabic.length, arabicPaint, width - 180
            )
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(12f, 1.38f)
                .build()
            canvas.save()
            canvas.translate(90f, currentY)
            arabicLayout.draw(canvas)
            canvas.restore()
            currentY += arabicLayout.height + 48f
        }

        if (translation.isNotBlank()) {
            val transColor = (palette.bodyText and 0x00FFFFFF) or (0xDD shl 24)
            val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = transColor
                textSize = when {
                    translation.length > 320 -> 28f
                    translation.length > 200 -> 33f
                    else -> 38f
                }
                typeface = jakarta
            }
            val transLayout = StaticLayout.Builder.obtain(
                translation, 0, translation.length, transPaint, width - 190
            )
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(10f, 1.32f)
                .build()
            canvas.save()
            canvas.translate(95f, currentY)
            transLayout.draw(canvas)
            canvas.restore()
        }

        // Reference
        if (reference.isNotBlank()) {
            val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent
                textSize = 31f
                typeface = Typeface.create(jakarta, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            val refY = if (showWatermark) height - 190f else height - 130f
            canvas.drawText(reference, width / 2f, refY, refPaint)
        }

        // Optional Brand + Creator Watermark (toggleable in Settings)
        if (showWatermark) {
            val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.accent
                textSize = 36f
                typeface = Typeface.create(cormorant, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("${Brand.APP_NAME}  •  ${Brand.TAGLINE_EN}", width / 2f, height - 122f, brandPaint)

            val creatorPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = (palette.accent and 0x00FFFFFF) or (0xAA shl 24)
                textSize = 22f
                typeface = jakarta
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("${Brand.CREATOR_EN}  •  ${Brand.COPYRIGHT_EN}", width / 2f, height - 80f, creatorPaint)
        }

        return bitmap
    }

    private fun drawGeometricPattern(
        canvas: Canvas,
        w: Float,
        h: Float,
        accentColor: Int,
        pattern: CardPatternStyle
    ) {
        val patternPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = (accentColor and 0x00FFFFFF) or (0x16 shl 24)
            strokeWidth = 2f
        }
        when (pattern) {
            CardPatternStyle.EIGHT_POINT_STAR -> {
                val step = 180f
                val starR = 54f
                var r = 0
                while (r * step <= h + step) {
                    var c = 0
                    while (c * step <= w + step) {
                        val cx = c * step + if (r % 2 == 1) step * 0.5f else 0f
                        val cy = r * step
                        val path = Path()
                        for (i in 0 until 16) {
                            val rad = (i * 22.5) * PI / 180.0
                            val radLen = if (i % 2 == 0) starR else starR * 0.45f
                            val x = cx + (radLen * cos(rad)).toFloat()
                            val y = cy + (radLen * sin(rad)).toFloat()
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        canvas.drawPath(path, patternPaint)
                        c++
                    }
                    r++
                }
            }
            CardPatternStyle.ARCH_FRAME -> {
                val archPath = Path().apply {
                    moveTo(96f, h - 96f)
                    lineTo(96f, h * 0.28f)
                    quadTo(96f, 110f, w / 2f, 92f)
                    quadTo(w - 96f, 110f, w - 96f, h * 0.28f)
                    lineTo(w - 96f, h - 96f)
                    close()
                }
                canvas.drawPath(archPath, patternPaint)
            }
            CardPatternStyle.SUNBURST -> {
                val cx = w / 2f
                val cy = h * 0.18f
                for (i in 0 until 18) {
                    val angle = (-180.0 + i * (180.0 / 17.0)) * PI / 180.0
                    canvas.drawLine(
                        cx,
                        cy,
                        cx + (w * 0.8f * cos(angle)).toFloat(),
                        cy + (w * 0.8f * sin(angle)).toFloat(),
                        patternPaint
                    )
                }
            }
            CardPatternStyle.MINIMAL -> Unit
        }
    }
}
