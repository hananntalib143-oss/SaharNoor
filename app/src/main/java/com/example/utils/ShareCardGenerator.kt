package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

object ShareCardGenerator {

    fun shareIslamicCard(
        context: Context,
        badge: String,
        arabic: String,
        translation: String,
        reference: String
    ) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep Midnight to Deep Emerald gradient background
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(0xFF0A1224.toInt(), 0xFF0F5C4A.toInt(), 0xFF0A1224.toInt()),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle gold border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = 0x88D9B45A.toInt()
            strokeWidth = 3f
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 44f, 44f, borderPaint)

        val amiri = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull() ?: Typeface.SERIF
        val jakarta = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull() ?: Typeface.SANS_SERIF
        val cormorant = runCatching { ResourcesCompat.getFont(context, R.font.cormorant_garamond) }.getOrNull() ?: Typeface.SERIF

        // Badge text
        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD9B45A.toInt()
            textSize = 34f
            typeface = Typeface.create(jakarta, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.14f
        }
        canvas.drawText(badge.uppercase(), width / 2f, 150f, badgePaint)

        // Arabic block
        var currentY = 230f
        if (arabic.isNotBlank()) {
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFBF7EE.toInt()
                textSize = if (arabic.length > 180) 44f else 56f
                typeface = amiri
            }
            val arabicLayout = StaticLayout.Builder.obtain(
                arabic, 0, arabic.length, arabicPaint, width - 180
            )
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(12f, 1.35f)
                .build()
            canvas.save()
            canvas.translate(90f, currentY)
            arabicLayout.draw(canvas)
            canvas.restore()
            currentY += arabicLayout.height + 56f
        }

        // Translation block
        val transPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFE6DEC8.toInt()
            textSize = if (translation.length > 260) 32f else 38f
            typeface = jakarta
        }
        val transLayout = StaticLayout.Builder.obtain(
            translation, 0, translation.length, transPaint, width - 190
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1.3f)
            .build()
        canvas.save()
        canvas.translate(95f, currentY)
        transLayout.draw(canvas)
        canvas.restore()

        // Reference
        val refPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF3DC9A.toInt()
            textSize = 32f
            typeface = Typeface.create(jakarta, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(reference, width / 2f, height - 185f, refPaint)

        // SaharNoor watermark
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD9B45A.toInt()
            textSize = 38f
            typeface = Typeface.create(cormorant, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("SaharNoor  •  Har Sahar, Ek Noor", width / 2f, height - 105f, brandPaint)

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
            putExtra(Intent.EXTRA_TEXT, "$arabic\n\n$translation\n— $reference\n\nShared via SaharNoor")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }
}
