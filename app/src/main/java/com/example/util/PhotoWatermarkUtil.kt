package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.Base64
import androidx.core.content.res.ResourcesCompat
import android.media.ExifInterface
import com.example.R
import com.example.data.AttachmentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

object PhotoWatermarkUtil {

    private fun photosDir(context: Context): File =
        File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }

    /**
     * Loads a captured JPEG, rotates upright per EXIF, resizes sensibly (max 1600px),
     * burns GPS + timestamp + village + officer watermark directly onto the canvas,
     * and saves to internal storage.
     */
    suspend fun processAndWatermarkGpsPhoto(
        context: Context,
        rawFile: File,
        proposalId: String,
        attachmentType: AttachmentType,
        latitude: Double?,
        longitude: Double?,
        capturedAt: String,
        village: String,
        institutionName: String,
        officerLine: String
    ): File = withContext(Dispatchers.IO) {
        val original = decodeUprightScaledBitmap(rawFile.absolutePath, maxDimension = 1600)
        val mutable = original.copy(Bitmap.Config.ARGB_8888, true)
        if (mutable !== original) original.recycle()

        val canvas = Canvas(mutable)
        val w = mutable.width.toFloat()
        val h = mutable.height.toFloat()

        val kannadaTypeface: Typeface =
            ResourcesCompat.getFont(context, R.font.noto_sans_kannada) ?: Typeface.DEFAULT_BOLD

        val titleLabel = if (attachmentType == AttachmentType.BEFORE_PM) {
            "BEFORE POSTMORTEM • ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆಗೆ ಮೊದಲು (Owner, Vet & Animal)"
        } else {
            "AFTER POSTMORTEM • ಮರಣೋತ್ತರ ಪರೀಕ್ಷೆ ನಂತರ"
        }

        val gpsText = if (latitude != null && longitude != null) {
            String.format(Locale.ENGLISH, "GPS: %.6f° N, %.6f° E", latitude, longitude)
        } else {
            "GPS: Location unavailable (Offline)"
        }

        val placeText = buildString {
            if (village.isNotBlank()) append("Village: $village  |  ")
            append(institutionName)
        }
        val metaText = "Date/Time: $capturedAt  |  $officerLine"

        val pad = max(18f, w * 0.022f)
        val textWidth = (w - pad * 2.6f).toInt().coerceAtLeast(200)

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFD180")
            textSize = max(20f, w * 0.022f)
            typeface = Typeface.create(kannadaTypeface, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = max(17f, w * 0.0185f)
            typeface = kannadaTypeface
        }

        val fullTextBlock = "$gpsText\n$placeText\n$metaText"
        val headerLayout = StaticLayout.Builder
            .obtain(titleLabel, 0, titleLabel.length, headerPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.05f)
            .build()
        val bodyLayout = StaticLayout.Builder
            .obtain(fullTextBlock, 0, fullTextBlock.length, bodyPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(3f, 1.12f)
            .build()

        val bannerHeight = headerLayout.height + bodyLayout.height + pad * 2.1f
        val bannerTop = h - bannerHeight

        // Soft top gradient for readability + solid translucent strip
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, bannerTop - 24f, 0f, h,
                Color.argb(180, 7, 36, 30),
                Color.argb(232, 6, 26, 22),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, bannerTop, w, h, bgPaint)

        // Accent left bar
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (attachmentType == AttachmentType.BEFORE_PM) {
                Color.parseColor("#18B38F")
            } else {
                Color.parseColor("#F59E0B")
            }
        }
        canvas.drawRoundRect(
            RectF(pad * 0.6f, bannerTop + pad * 0.65f, pad * 0.6f + 8f, h - pad * 0.65f),
            4f, 4f, accentPaint
        )

        canvas.save()
        canvas.translate(pad * 1.4f, bannerTop + pad * 0.7f)
        headerLayout.draw(canvas)
        canvas.translate(0f, headerLayout.height + pad * 0.35f)
        bodyLayout.draw(canvas)
        canvas.restore()

        val destFile = File(photosDir(context), "${proposalId}_${attachmentType.docId}.jpg")
        FileOutputStream(destFile).use { out ->
            mutable.compress(Bitmap.CompressFormat.JPEG, 88, out)
        }
        mutable.recycle()
        runCatching { rawFile.delete() }
        destFile
    }

    /**
     * Copies a picked document image from Android Photo Picker into internal app storage,
     * rotating upright and scaling cleanly for crisp A4 PDF rendering.
     */
    suspend fun saveDocumentFromUri(
        context: Context,
        uri: Uri,
        proposalId: String,
        attachmentType: AttachmentType
    ): File? = withContext(Dispatchers.IO) {
        runCatching {
            val tempFile = File(context.cacheDir, "pick_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output -> input.copyTo(output) }
            } ?: return@withContext null

            val bitmap = decodeUprightScaledBitmap(tempFile.absolutePath, maxDimension = 1600)
            val destFile = File(photosDir(context), "${proposalId}_${attachmentType.docId}.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            bitmap.recycle()
            runCatching { tempFile.delete() }
            destFile
        }.getOrNull()
    }

    /**
     * Compresses a saved image file to a base64 JPEG guaranteed well below Firestore's 750KB limit.
     */
    suspend fun compressToBase64ForCloud(filePath: String, maxBytes: Int = 220_000): String? =
        withContext(Dispatchers.IO) {
            val file = File(filePath)
            if (!file.exists()) return@withContext null
            val bitmap = decodeUprightScaledBitmap(filePath, maxDimension = 960)
            var quality = 72
            var bytes: ByteArray
            val stream = ByteArrayOutputStream()
            do {
                stream.reset()
                bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                bytes = stream.toByteArray()
                quality -= 10
            } while (bytes.size > maxBytes && quality >= 25)
            bitmap.recycle()
            if (bytes.isEmpty() || bytes.size > 500_000) null
            else Base64.encodeToString(bytes, Base64.NO_WRAP)
        }

    fun decodeScaledForPdf(filePath: String, maxWidth: Int, maxHeight: Int): Bitmap? {
        val file = File(filePath)
        if (!file.exists()) return null
        return runCatching {
            decodeUprightScaledBitmap(filePath, maxDimension = max(maxWidth, maxHeight).coerceAtLeast(800))
        }.getOrNull()
    }

    private fun decodeUprightScaledBitmap(path: String, maxDimension: Int): Bitmap {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, boundsOpts)
        val srcW = boundsOpts.outWidth.coerceAtLeast(1)
        val srcH = boundsOpts.outHeight.coerceAtLeast(1)

        var sample = 1
        while (max(srcW / sample, srcH / sample) > maxDimension * 1.5) {
            sample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeFile(path, decodeOpts)
            ?: throw IllegalStateException("Could not decode image at $path")

        val rotationDegrees = runCatching {
            val exif = ExifInterface(path)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        }.getOrDefault(0f)

        val scale = min(1f, maxDimension.toFloat() / max(decoded.width, decoded.height).toFloat())
        val matrix = Matrix().apply {
            if (rotationDegrees != 0f) postRotate(rotationDegrees)
            if (scale < 1f) postScale(scale, scale)
        }

        if (matrix.isIdentity) return decoded
        val transformed = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        if (transformed !== decoded) decoded.recycle()
        return transformed
    }
}
