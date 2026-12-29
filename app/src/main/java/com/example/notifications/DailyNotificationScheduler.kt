package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.weather.WeatherPreferencesStore
import com.example.weather.buildWeatherAlerts
import com.example.weather.isForecastFreshForAdvice
import java.util.Calendar

object DailyNotificationScheduler {
  private const val PREFS_NAME = "agrici_daily_push_prefs"
  private const val KEY_WEATHER_PUSH = "push_weather_enabled"
  private const val KEY_MARKET_PUSH = "push_market_enabled"
  private const val KEY_PARCEL_PUSH = "push_parcel_enabled"
  private const val KEY_DAILY_TIP_PUSH = "push_daily_tip_enabled"

  const val ACTION_WEATHER = "com.example.ACTION_DAILY_WEATHER_ALERT"
  const val ACTION_MARKET = "com.example.ACTION_DAILY_MARKET_ALERT"
  const val ACTION_PARCEL = "com.example.ACTION_DAILY_PARCEL_ALERT"
  const val ACTION_DAILY_TIP = "com.example.ACTION_DAILY_TIP_ALERT"

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun isWeatherPushEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_WEATHER_PUSH, true)

  fun isMarketPushEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_MARKET_PUSH, true)

  fun isParcelPushEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_PARCEL_PUSH, true)

  fun isDailyTipPushEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_DAILY_TIP_PUSH, true)

  fun setWeatherPushEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_WEATHER_PUSH, enabled).apply()
    if (enabled) scheduleDaily(context, ACTION_WEATHER, 1001, hour = 6, minute = 30)
    else cancelDaily(context, ACTION_WEATHER, 1001)
  }

  fun setMarketPushEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_MARKET_PUSH, enabled).apply()
    if (enabled) scheduleDaily(context, ACTION_MARKET, 1002, hour = 7, minute = 30)
    else cancelDaily(context, ACTION_MARKET, 1002)
  }

  fun setParcelPushEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_PARCEL_PUSH, enabled).apply()
    if (enabled) scheduleDaily(context, ACTION_PARCEL, 1003, hour = 8, minute = 0)
    else cancelDaily(context, ACTION_PARCEL, 1003)
  }

  fun setDailyTipPushEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_DAILY_TIP_PUSH, enabled).apply()
    cancelDaily(context, ACTION_DAILY_TIP, 1005)
    cancelDaily(context, ACTION_DAILY_TIP, 1006)
    cancelDaily(context, ACTION_DAILY_TIP, 1007)
    if (enabled) {
      scheduleDaily(context, ACTION_DAILY_TIP, 1004, hour = 8, minute = 0)
    } else {
      cancelDaily(context, ACTION_DAILY_TIP, 1004)
    }
  }

  fun syncAllSchedules(context: Context) {
    if (isWeatherPushEnabled(context)) scheduleDaily(context, ACTION_WEATHER, 1001, 6, 30)
    if (isMarketPushEnabled(context)) scheduleDaily(context, ACTION_MARKET, 1002, 7, 30)
    if (isParcelPushEnabled(context)) scheduleDaily(context, ACTION_PARCEL, 1003, 8, 0)
    cancelDaily(context, ACTION_DAILY_TIP, 1005)
    cancelDaily(context, ACTION_DAILY_TIP, 1006)
    cancelDaily(context, ACTION_DAILY_TIP, 1007)
    if (isDailyTipPushEnabled(context)) {
      scheduleDaily(context, ACTION_DAILY_TIP, 1004, 8, 0)
    }
  }

  private fun scheduleDaily(context: Context, action: String, requestCode: Int, hour: Int, minute: Int) {
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, DailyNotificationReceiver::class.java).apply { this.action = action }
    val pending = PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    val cal = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
    }
    try {
      alarm.setInexactRepeating(
        AlarmManager.RTC_WAKEUP,
        cal.timeInMillis,
        AlarmManager.INTERVAL_DAY,
        pending,
      )
    } catch (_: SecurityException) {
    }
  }

  private fun cancelDaily(context: Context, action: String, requestCode: Int) {
    val alarm = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, DailyNotificationReceiver::class.java).apply { this.action = action }
    val pending = PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    alarm.cancel(pending)
  }
}

class DailyNotificationReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    when (intent.action) {
      DailyNotificationScheduler.ACTION_WEATHER -> {
        if (!DailyNotificationScheduler.isWeatherPushEnabled(context)) return
        val cached = WeatherPreferencesStore.loadLatestCachedReport(context)
        val thresholds = WeatherPreferencesStore.loadThresholds(context)
        val title: String
        val body: String
        if (cached != null && isForecastFreshForAdvice(cached.fetchedAtMillis)) {
          val alert = buildWeatherAlerts(cached, thresholds).firstOrNull()
          title = alert?.title ?: "Bulletin météo parcelle — ${cached.locationName}"
          body = alert?.message ?: "Vérifiez vos créneaux de semis, repiquage, traitement et récolte du jour."
        } else {
          title = "Météo agricole AgriCI"
          body = "Consultez la météo de vos parcelles avant de semer, repiquer ou traiter."
        }
        NotificationAlertHelper.notifyWithSound(context, "daily_weather_${System.currentTimeMillis() / 86_400_000}", title, body)
      }
      DailyNotificationScheduler.ACTION_MARKET -> {
        if (!DailyNotificationScheduler.isMarketPushEnabled(context)) return
        NotificationAlertHelper.notifyWithSound(
          context,
          "daily_market_${System.currentTimeMillis() / 86_400_000}",
          "Prix des marchés du jour",
          "Les prix actualisés des denrées sont prêts. Comparez les marchés avant de négocier votre récolte.",
        )
      }
      DailyNotificationScheduler.ACTION_PARCEL -> {
        if (!DailyNotificationScheduler.isParcelPushEnabled(context)) return
        val count = WeatherPreferencesStore.loadPlots(context).size
        val body = if (count > 0) {
          "Vérifiez les tâches du calendrier cultural et les besoins en eau/intrants pour vos $count parcelle(s)."
        } else {
          "Ouvrez le suivi des parcelles et votre calendrier cultural pour planifier vos travaux."
        }
        NotificationAlertHelper.notifyWithSound(
          context,
          "daily_parcel_${System.currentTimeMillis() / 86_400_000}",
          "Suivi parcelles & calendrier cultural",
          body,
        )
      }
      DailyNotificationScheduler.ACTION_DAILY_TIP -> {
        if (!DailyNotificationScheduler.isDailyTipPushEnabled(context)) return
        val dayKey = com.example.data.model.dailyTipDateKey()
        NotificationAlertHelper.notifyWithSound(
          context,
          "daily_tip_sched_$dayKey",
          "Conseil agricole du jour",
          "Ouvrez AgriCI pour lire le conseil agricole publié aujourd'hui par l'administrateur.",
        )
      }
    }
  }
}
