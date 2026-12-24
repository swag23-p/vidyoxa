package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ExternalLinks {

    private const val JOIN_CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val secureRandom = SecureRandom()

    fun generateJoinCode(): String {
        val suffix = buildString {
            repeat(6) {
                append(JOIN_CODE_ALPHABET[secureRandom.nextInt(JOIN_CODE_ALPHABET.length)])
            }
        }
        return "VX$suffix"
    }

    fun buildJoinLink(joinCode: String): String {
        val clean = joinCode.trim().uppercase()
        return "https://vidyoxa.app/join/$clean"
    }

    fun extractJoinCode(rawInput: String?): String {
        val text = rawInput.orEmpty().trim()
        if (text.isEmpty()) return ""

        // Match https://vidyoxa.app/join/<CODE> or vidyoxa://join/<CODE>
        val urlRegex = Regex("""(?:https?://vidyoxa\.app/join/|vidyoxa://join/)([A-Za-z0-9_\-]+)""", RegexOption.IGNORE_CASE)
        urlRegex.find(text)?.groupValues?.getOrNull(1)?.let { match ->
            return match.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(20)
        }

        // Match "Join Code: VX..." inside pasted WhatsApp text
        val codeLabelRegex = Regex("""Join\s*Code\s*:\s*([A-Za-z0-9_\-]+)""", RegexOption.IGNORE_CASE)
        codeLabelRegex.find(text)?.groupValues?.getOrNull(1)?.let { match ->
            return match.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(20)
        }

        // Fallback: direct token or last path segment
        val cleaned = text.substringAfterLast("/").substringBefore("?").trim()
        return cleaned.uppercase().filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(20)
    }

    fun normalizeMeetUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun isValidMeetUrl(rawUrl: String): Boolean {
        val normalized = normalizeMeetUrl(rawUrl)
        return normalized.startsWith("https://meet.google.com/") && normalized.length > "https://meet.google.com/".length
    }

    fun openMeetLink(context: Context, rawUrl: String): Boolean {
        val normalized = normalizeMeetUrl(rawUrl)
        if (normalized.isBlank()) return false
        return openUrl(context, normalized)
    }

    fun openMeetCreator(context: Context): Boolean {
        return openUrl(context, "https://meet.google.com/new") ||
            openUrl(context, "https://meet.google.com/")
    }

    fun readMeetLinkFromClipboard(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        val text = clip.getItemAt(0).coerceToText(context)?.toString()?.trim().orEmpty()
        if (text.isBlank()) return null
        val match = Regex("""(?:https?://)?meet\.google\.com/[a-zA-Z0-9\-]+""", RegexOption.IGNORE_CASE)
            .find(text)?.value ?: return null
        return normalizeMeetUrl(match)
    }

    fun openWhatsAppDirect(context: Context, phone: String?, message: String): Boolean {
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
        val digits = phone.orEmpty().filter { it.isDigit() }
        val url = if (digits.length >= 8) {
            "https://wa.me/$digits?text=$encoded"
        } else {
            "https://api.whatsapp.com/send?text=$encoded"
        }
        return openUrl(context, url)
    }

    fun openWhatsAppBroadcast(context: Context, message: String): Boolean {
        val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.toString())
        val url = "https://api.whatsapp.com/send?text=$encoded"
        return openUrl(context, url)
    }

    fun shareText(context: Context, subject: String, text: String, chooserTitle: String = "Share"): Boolean {
        return try {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, text)
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun formatJoinLinkWhatsAppMessage(
        subject: String,
        topic: String,
        teacherName: String,
        scheduledAtEpochMs: Long,
        joinCode: String,
        meetLink: String = ""
    ): String {
        val schedule = formatEpochDateTime(scheduledAtEpochMs)
        val joinUrl = buildJoinLink(joinCode)
        return buildString {
            append("*VIDYOXA Class Invite*\n")
            append("Subject: $subject\n")
            append("Topic: $topic\n")
            append("Teacher: $teacherName\n")
            append("Schedule: $schedule\n\n")
            append("Tap to join in VIDYOXA:\n")
            append("$joinUrl\n")
            append("Join Code: ${joinCode.trim().uppercase()}")
            if (meetLink.isNotBlank()) {
                append("\nMeet Link: ${normalizeMeetUrl(meetLink)}")
            }
        }
    }

    fun formatAnnouncementWhatsAppMessage(
        title: String,
        body: String
    ): String {
        return buildString {
            append("*VIDYOXA Notice*\n")
            append("$title\n\n")
            append(body)
        }
    }

    fun formatNoteWhatsAppMessage(
        subject: String,
        title: String,
        content: String,
        resourceUrl: String,
        pdfFileName: String = "",
        hasImage: Boolean = false,
        streamLabel: String = "",
        classLabel: String = ""
    ): String {
        return buildString {
            append("*VIDYOXA Study Note*\n")
            if (classLabel.isNotBlank()) {
                append("Class: $classLabel\n")
            }
            if (streamLabel.isNotBlank()) {
                append("Part: $streamLabel\n")
            }
            append("Subject: $subject\n")
            append("$title")
            if (content.isNotBlank()) {
                append("\n\n")
                append(content.take(500))
                if (content.length > 500) append("...")
            }
            if (hasImage) {
                append("\n\n[Image attached inside VIDYOXA Notes]")
            }
            if (pdfFileName.isNotBlank()) {
                append("\n[PDF attached: $pdfFileName]")
            }
            if (resourceUrl.isNotBlank()) {
                append("\n\nResource Link: ${normalizeHttpUrl(resourceUrl)}")
            }
        }
    }

    fun formatExamWhatsAppMessage(
        subject: String,
        title: String,
        totalMarks: Long,
        instructions: String
    ): String {
        return buildString {
            append("*VIDYOXA Exam Test*\n")
            append("Subject: $subject\n")
            append("Exam: $title\n")
            append("Total Marks: $totalMarks")
            if (instructions.isNotBlank()) {
                append("\n\nInstructions:\n")
                append(instructions.take(400))
                if (instructions.length > 400) append("...")
            }
            append("\n\nOpen VIDYOXA Exams tab to view the question paper photo and upload your answer sheet.")
        }
    }

    fun normalizeHttpUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun openResourceUrl(context: Context, rawUrl: String): Boolean {
        val normalized = normalizeHttpUrl(rawUrl)
        if (normalized.isBlank()) return false
        val parsed = Uri.parse(normalized)
        val scheme = parsed.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return false
        return openUrl(context, normalized)
    }

    fun formatEpochDateTime(epochMs: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun formatEpochDate(epochMs: Long): String {
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    fun formatEpochTime(epochMs: Long): String {
        val sdf = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return sdf.format(Date(epochMs))
    }

    private fun openUrl(context: Context, url: String): Boolean {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
