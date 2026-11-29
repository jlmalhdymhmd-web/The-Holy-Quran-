package com.example.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

object ShareHelper {

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun shareText(context: Context, text: String, targetPackage: String? = null) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            if (targetPackage != null) {
                setPackage(targetPackage)
            }
        }
        try {
            if (targetPackage != null && intent.resolveActivity(context.packageManager) != null) {
                context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } else {
                val chooser = Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    },
                    "مشاركة عبر"
                )
                context.startActivity(chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
        } catch (_: Exception) {
            val fallback = Intent.createChooser(
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                },
                "مشاركة عبر"
            )
            context.startActivity(fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun shareAyahAsIslamicImage(
        context: Context,
        ayahText: String,
        surahNameAndRef: String
    ) {
        val width = 1200
        val height = 900
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw generated Islamic manuscript frame background
        val bgRaw = BitmapFactory.decodeResource(context.resources, R.drawable.img_ayah_share_frame)
        if (bgRaw != null) {
            canvas.drawBitmap(bgRaw, null, Rect(0, 0, width, height), null)
        } else {
            canvas.drawColor(Color.parseColor("#0A3627"))
        }

        val uthmanicTypeface = ResourcesCompat.getFont(context, R.font.uthmanic_hafs)
        val quranTypeface = ResourcesCompat.getFont(context, R.font.amiri_quran)
        val cairoTypeface = ResourcesCompat.getFont(context, R.font.cairo)

        // Header: Bismillah / Title
        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F3D578")
            textSize = 36f
            typeface = quranTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("﴿ وَقُل رَّبِّ زِدْنِي عِلْمًا ﴾ • القرآن الكريم", width / 2f, 165f, headerPaint)

        // Ayah body text wrapped inside ornate central area using Uthmanic Hafs
        val bodySize = when {
            ayahText.length > 260 -> 38f
            ayahText.length > 140 -> 46f
            else -> 56f
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = bodySize
            typeface = uthmanicTypeface ?: quranTypeface
        }
        val formattedAyah = "\u06DD $ayahText \u06DD"
        val textWidth = (width * 0.72f).toInt()
        val staticLayout = StaticLayout.Builder
            .obtain(formattedAyah, 0, formattedAyah.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1.25f)
            .build()

        canvas.save()
        val startY = ((height - staticLayout.height) / 2f).coerceIn(210f, 360f)
        canvas.translate((width - textWidth) / 2f, startY)
        staticLayout.draw(canvas)
        canvas.restore()

        // Surah & Ayah reference footer
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D4AF37")
            textSize = 32f
            typeface = cairoTypeface
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(surahNameAndRef, width / 2f, height - 150f, footerPaint)

        val dir = File(context.cacheDir, "shared_ayahs").apply { mkdirs() }
        val file = File(dir, "ayah_card_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$ayahText\n$surahNameAndRef")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "مشاركة صورة الآية")
        context.startActivity(chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
