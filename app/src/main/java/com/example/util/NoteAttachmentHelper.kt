package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

data class LoadedPdf(
    val fileName: String,
    val sizeBytes: Long,
    val chunks: List<String>
)

object NoteAttachmentHelper {

    const val MAX_IMAGE_BASE64_CHARS = 350_000
    const val MAX_PDF_BYTES = 4 * 1024 * 1024 // 4 MB
    const val PDF_CHUNK_CHAR_SIZE = 400_000
    private const val MAX_IMAGE_DIMENSION_PX = 1280

    fun compressImageFromUri(context: Context, uri: Uri): Result<String> {
        return try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalArgumentException("Unable to read selected image."))
            compressImageFromBytes(rawBytes)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun compressImageFromBytes(rawBytes: ByteArray): Result<String> {
        return try {
            if (rawBytes.isEmpty()) {
                return Result.failure(IllegalArgumentException("Selected image is empty."))
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                return Result.failure(IllegalArgumentException("Unsupported image format."))
            }

            var inSampleSize = 1
            while ((bounds.outWidth / inSampleSize) > MAX_IMAGE_DIMENSION_PX * 2 ||
                (bounds.outHeight / inSampleSize) > MAX_IMAGE_DIMENSION_PX * 2
            ) {
                inSampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: return Result.failure(IllegalArgumentException("Could not decode image."))

            val scaled = scaleDownIfNeeded(decoded, MAX_IMAGE_DIMENSION_PX)
            if (scaled !== decoded) decoded.recycle()

            var currentBitmap = scaled
            var encoded = ""
            val qualities = listOf(80, 65, 50, 35)
            for (q in qualities) {
                val out = ByteArrayOutputStream()
                currentBitmap.compress(Bitmap.CompressFormat.JPEG, q, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                if (b64.length <= MAX_IMAGE_BASE64_CHARS) {
                    encoded = b64
                    break
                }
                encoded = b64
            }

            if (encoded.length > MAX_IMAGE_BASE64_CHARS) {
                val smaller = scaleDownIfNeeded(currentBitmap, 800)
                if (smaller !== currentBitmap) {
                    currentBitmap.recycle()
                    currentBitmap = smaller
                }
                val out = ByteArrayOutputStream()
                currentBitmap.compress(Bitmap.CompressFormat.JPEG, 40, out)
                encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            }
            currentBitmap.recycle()

            if (encoded.length > MAX_IMAGE_BASE64_CHARS) {
                Result.failure(IllegalArgumentException("Image is too large even after compression."))
            } else {
                Result.success(encoded)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        val targetW = (bitmap.width * ratio).roundToInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    fun decodeImageBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    fun readImageFromClipboard(context: Context): Result<String?> {
        return try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return Result.success(null)
            val clip = clipboard.primaryClip ?: return Result.success(null)
            val descriptionHasImage = clip.description?.let { desc ->
                (0 until desc.mimeTypeCount).any { desc.getMimeType(it).startsWith("image/", ignoreCase = true) }
            } == true

            for (i in 0 until clip.itemCount) {
                val item = clip.getItemAt(i)
                val uri = item.uri
                if (uri != null) {
                    val mime = context.contentResolver.getType(uri).orEmpty()
                    if (mime.startsWith("image/", ignoreCase = true) || descriptionHasImage) {
                        return compressImageFromUri(context, uri).map { it }
                    }
                }
                val text = item.text?.toString()?.trim().orEmpty()
                if (text.startsWith("data:image/", ignoreCase = true) && text.contains(";base64,")) {
                    val b64Payload = text.substringAfter(";base64,").trim()
                    val decoded = Base64.decode(b64Payload, Base64.DEFAULT)
                    return compressImageFromBytes(decoded).map { it }
                }
            }
            Result.success(null)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun copyNoteImageToClipboard(context: Context, noteId: String, imageBase64: String): Boolean {
        return try {
            val bytes = Base64.decode(imageBase64, Base64.DEFAULT)
            val cacheFolder = File(context.cacheDir, "notes_cache").apply { mkdirs() }
            val safeId = noteId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "note" }
            val imageFile = File(cacheFolder, "note_img_$safeId.jpg")
            imageFile.writeBytes(bytes)

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: return false
            clipboard.setPrimaryClip(ClipData.newUri(context.contentResolver, "VIDYOXA Note Image", uri))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun readPdfFromUri(context: Context, uri: Uri): Result<LoadedPdf> {
        return try {
            var displayName = "study_note.pdf"
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) displayName = name
                    }
                }
            }

            val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                val out = ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    total += read
                    if (total > MAX_PDF_BYTES) {
                        return Result.failure(IllegalArgumentException("PDF exceeds the 4 MB upload limit."))
                    }
                    out.write(buffer, 0, read)
                }
                out.toByteArray()
            } ?: return Result.failure(IllegalArgumentException("Unable to read selected PDF."))

            if (bytes.isEmpty()) {
                return Result.failure(IllegalArgumentException("Selected PDF file is empty."))
            }

            val header = String(bytes.take(4).toByteArray(), Charsets.US_ASCII)
            val mime = context.contentResolver.getType(uri).orEmpty()
            if (header != "%PDF" && !mime.equals("application/pdf", ignoreCase = true) && !displayName.endsWith(".pdf", ignoreCase = true)) {
                return Result.failure(IllegalArgumentException("Please select a valid PDF file."))
            }

            val safeName = displayName.trim().take(160).ifBlank { "study_note.pdf" }
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val chunks = encoded.chunked(PDF_CHUNK_CHAR_SIZE)
            if (chunks.size > 16) {
                return Result.failure(IllegalArgumentException("PDF exceeds maximum allowed upload size."))
            }
            Result.success(
                LoadedPdf(
                    fileName = safeName,
                    sizeBytes = bytes.size.toLong(),
                    chunks = chunks
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun writePdfToCache(context: Context, noteId: String, fileName: String, pdfBytes: ByteArray): File {
        val cacheFolder = File(context.cacheDir, "notes_cache").apply { mkdirs() }
        val safeBase = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "study_note.pdf" }
        val safeId = noteId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.ifBlank { "doc" }
        val target = File(cacheFolder, "${safeId}_$safeBase")
        target.writeBytes(pdfBytes)
        return target
    }

    fun openPdfExternally(context: Context, file: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun sharePdfFile(context: Context, title: String, file: File): Boolean {
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(intent, "Share PDF Note").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "PDF"
        val kb = bytes / 1024.0
        return if (kb < 1024.0) {
            String.format(Locale.US, "%.0f KB", kb.coerceAtLeast(1.0))
        } else {
            String.format(Locale.US, "%.1f MB", kb / 1024.0)
        }
    }
}
