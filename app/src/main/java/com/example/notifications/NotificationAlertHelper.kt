package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object NotificationAlertHelper {
  const val CHANNEL_ID = "agrici_alerts_sound_v1"
  private const val PREFS_NAME = "agrici_alert_seen_prefs"
  private const val MAX_SEEN_IDS = 200

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
    val existing = manager.getNotificationChannel(CHANNEL_ID)
    if (existing != null && existing.importance >= NotificationManager.IMPORTANCE_HIGH) return

    val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
    val audioAttributes = AudioAttributes.Builder()
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
      .setUsage(AudioAttributes.USAGE_NOTIFICATION)
      .build()

    val channel = NotificationChannel(
      CHANNEL_ID,
      context.getString(R.string.notif_channel_name),
      NotificationManager.IMPORTANCE_HIGH,
    ).apply {
      description = context.getString(R.string.notif_channel_desc)
      enableVibration(true)
      vibrationPattern = longArrayOf(0L, 250L, 150L, 250L)
      enableLights(true)
      setSound(soundUri, audioAttributes)
      lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
    }
    manager.createNotificationChannel(channel)
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.POST_NOTIFICATIONS,
      ) == PackageManager.PERMISSION_GRANTED
    } else {
      true
    }
  }

  fun notifyWithSound(
    context: Context,
    alertKey: String,
    title: String,
    body: String,
  ) {
    ensureChannel(context)
    val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

    if (hasNotificationPermission(context)) {
      val launchIntent = Intent(context, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
      }
      val pendingIntent = PendingIntent.getActivity(
        context,
        alertKey.hashCode(),
        launchIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )

      val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notif_leaf)
        .setContentTitle(title.ifBlank { context.getString(R.string.app_name) })
        .setContentText(body.ifBlank { "Nouvelle notification sur AgriCI." })
        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_MESSAGE)
        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
        .setDefaults(NotificationCompat.DEFAULT_ALL)
        .setSound(soundUri)
        .setVibrate(longArrayOf(0L, 250L, 150L, 250L))
        .setOnlyAlertOnce(false)
        .setAutoCancel(true)
        .setContentIntent(pendingIntent)
        .build()

      try {
        NotificationManagerCompat.from(context).notify(alertKey.hashCode(), notification)
      } catch (_: SecurityException) {
        playDirectSoundAndVibrate(context, soundUri)
      }
    } else {
      // Fallback when Android 13+ notification permission is denied while app is open.
      playDirectSoundAndVibrate(context, soundUri)
    }
  }

  private fun playDirectSoundAndVibrate(context: Context, soundUri: android.net.Uri?) {
    if (soundUri != null) {
      try {
        val ringtone = RingtoneManager.getRingtone(context, soundUri)
        ringtone?.play()
      } catch (_: Exception) {
      }
    }
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator?.vibrate(
          VibrationEffect.createWaveform(longArrayOf(0L, 250L, 150L, 250L), -1)
        )
      } else {
        @Suppress("DEPRECATION")
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          v?.vibrate(VibrationEffect.createWaveform(longArrayOf(0L, 250L, 150L, 250L), -1))
        } else {
          @Suppress("DEPRECATION")
          v?.vibrate(longArrayOf(0L, 250L, 150L, 250L), -1)
        }
      }
    } catch (_: Exception) {
    }
  }

  /**
   * Checks incoming IDs against persisted seen IDs for a given user and stream bucket.
   * On the very first sync for that bucket, marks all existing IDs as seen without ringing.
   * On subsequent syncs, returns newly arrived IDs so the phone rings for each one.
   */
  fun consumeNewAlertIds(
    context: Context,
    userId: String,
    bucket: String,
    currentIds: List<String>,
  ): List<String> {
    val cleanIds = currentIds.filter { it.isNotBlank() }
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val initKey = "${userId}_${bucket}_init"
    val idsKey = "${userId}_${bucket}_ids"

    if (!prefs.getBoolean(initKey, false)) {
      prefs.edit()
        .putBoolean(initKey, true)
        .putString(idsKey, cleanIds.take(MAX_SEEN_IDS).joinToString(","))
        .apply()
      return emptyList()
    }

    val seen = prefs.getString(idsKey, "")
      .orEmpty()
      .split(",")
      .filter { it.isNotBlank() }
      .toMutableSet()

    val newIds = cleanIds.filter { it !in seen }
    if (newIds.isNotEmpty()) {
      seen.addAll(newIds)
      val bounded = (cleanIds + seen).distinct().take(MAX_SEEN_IDS)
      prefs.edit()
        .putString(idsKey, bounded.joinToString(","))
        .apply()
    }
    return newIds
  }

  /**
   * Sends a push notification with sound at most once per unique [alertKey]
   * for the given user and bucket (does NOT skip the very first key like [consumeNewAlertIds]).
   */
  fun notifyOnceForKey(
    context: Context,
    userId: String,
    bucket: String,
    alertKey: String,
    title: String,
    body: String,
  ): Boolean {
    if (alertKey.isBlank()) return false
    val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    val idsKey = "${userId}_${bucket}_pushed_ids"
    val seen = prefs.getString(idsKey, "")
      .orEmpty()
      .split(",")
      .filter { it.isNotBlank() }
      .toMutableSet()
    if (alertKey in seen) return false
    seen.add(alertKey)
    val bounded = (listOf(alertKey) + seen).distinct().take(MAX_SEEN_IDS)
    prefs.edit()
      .putString(idsKey, bounded.joinToString(","))
      .apply()
    notifyWithSound(context, "${bucket}_${alertKey}", title, body)
    return true
  }
}
