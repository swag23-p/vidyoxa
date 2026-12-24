package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Announcement
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object NoticeNotificationHelper {

    const val CHANNEL_ID = "vidyoxa_notices"
    const val EXTRA_OPEN_NOTICES = "vidyoxa_open_notices"

    private const val PREFS_NAME = "vidyoxa_notice_prefs"
    private const val KEY_INITIALIZED = "initialized"
    private const val KEY_NOTIFIED_IDS = "notified_ids"
    private const val KEY_PROMPTED_PERMISSION = "prompted_permission"
    private const val MAX_TRACKED_IDS = 120

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun hasAutoPromptedPermission(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PROMPTED_PERMISSION, false)
    }

    fun markAutoPromptedPermission(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_PROMPTED_PERMISSION, true).apply()
    }

    fun openAppNotificationSettings(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
        }.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "VIDYOXA Notices",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts and quick-share notifications when new notices are published"
                    enableVibration(true)
                    enableLights(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    /**
     * Detects newly published notices across Teacher and Student devices.
     * On the very first snapshot after install, records existing notice IDs as the baseline
     * so older notices do not flood the notification shade. Any subsequent new notice
     * immediately triggers a device notification with Share & WhatsApp actions.
     */
    @Synchronized
    fun processAnnouncementsSnapshot(
        context: Context,
        announcements: List<Announcement>
    ): List<Announcement> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val initialized = prefs.getBoolean(KEY_INITIALIZED, false)
        val storedIds = prefs.getStringSet(KEY_NOTIFIED_IDS, emptySet()).orEmpty().toMutableSet()

        val validAnnouncements = announcements.filter { it.id.isNotBlank() }
        if (!initialized) {
            val baseline = validAnnouncements.map { it.id }.take(MAX_TRACKED_IDS).toSet()
            prefs.edit()
                .putBoolean(KEY_INITIALIZED, true)
                .putStringSet(KEY_NOTIFIED_IDS, baseline)
                .apply()
            return emptyList()
        }

        val newNotices = validAnnouncements.filter { it.id !in storedIds }
        if (newNotices.isEmpty()) return emptyList()

        val updatedIds = (newNotices.map { it.id } + storedIds).distinct().take(MAX_TRACKED_IDS).toSet()
        prefs.edit().putStringSet(KEY_NOTIFIED_IDS, updatedIds).apply()

        newNotices.reversed().forEach { notice ->
            showNoticeNotification(context, notice)
        }
        return newNotices
    }

    @SuppressLint("MissingPermission")
    fun showNoticeNotification(context: Context, announcement: Announcement) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val baseCode = announcement.id.hashCode()
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_NOTICES, true)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            baseCode,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val shareText = ExternalLinks.formatAnnouncementWhatsAppMessage(
            title = announcement.title,
            body = announcement.body
        )
        val shareSendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "VIDYOXA Notice: ${announcement.title}")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        val shareChooserIntent = Intent.createChooser(shareSendIntent, "Share VIDYOXA Notice").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val sharePendingIntent = PendingIntent.getActivity(
            context,
            baseCode * 31 + 1,
            shareChooserIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val encodedWhatsApp = URLEncoder.encode(shareText, StandardCharsets.UTF_8.toString())
        val whatsAppIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://api.whatsapp.com/send?text=$encodedWhatsApp")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val whatsAppPendingIntent = PendingIntent.getActivity(
            context,
            baseCode * 31 + 2,
            whatsAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val author = announcement.authorName.ifBlank { "Teacher" }
        val bigText = "${announcement.body}\n\n— Published by $author"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notice_notification)
            .setColor(0xFF3730A3.toInt())
            .setContentTitle("VIDYOXA Notice: ${announcement.title}")
            .setContentText(announcement.body)
            .setSubText("By $author")
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .addAction(0, "Share", sharePendingIntent)
            .addAction(0, "WhatsApp", whatsAppPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(baseCode, notification)
        }
    }
}
