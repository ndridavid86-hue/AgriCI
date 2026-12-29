package com.example.weather

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

object WeatherPreferencesStore {
  private const val PREFS_NAME = "agrici_weather_module"
  private const val KEY_PLOTS = "saved_plots_json"
  private const val KEY_ACTIVE_PLOT_ID = "active_plot_id"
  private const val KEY_THRESHOLDS = "admin_thresholds_json"
  private const val KEY_ALERTS_ENABLED = "weather_alerts_enabled"
  private const val KEY_LAST_ALERT_KEY = "last_notified_alert_key"
  private const val KEY_CACHE_PREFIX = "cached_report_"

  private fun prefs(context: Context) =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  // ---- Alert notification preference ----
  fun isAlertsEnabled(context: Context): Boolean =
    prefs(context).getBoolean(KEY_ALERTS_ENABLED, false)

  fun setAlertsEnabled(context: Context, enabled: Boolean) {
    prefs(context).edit().putBoolean(KEY_ALERTS_ENABLED, enabled).apply()
  }

  fun lastNotifiedAlertKey(context: Context): String =
    prefs(context).getString(KEY_LAST_ALERT_KEY, "").orEmpty()

  fun markAlertNotified(context: Context, key: String) {
    prefs(context).edit().putString(KEY_LAST_ALERT_KEY, key).apply()
  }

  // ---- Saved plots (multiple parcels) ----
  fun loadPlots(context: Context): List<WeatherPlot> {
    val raw = prefs(context).getString(KEY_PLOTS, "").orEmpty()
    if (raw.isBlank()) return emptyList()
    return runCatching {
      val arr = JSONArray(raw)
      buildList {
        for (i in 0 until arr.length()) {
          val o = arr.optJSONObject(i) ?: continue
          add(
            WeatherPlot(
              id = o.optString("id"),
              name = o.optString("name"),
              cityName = o.optString("cityName"),
              region = o.optString("region"),
              latitude = o.optDouble("latitude", 0.0),
              longitude = o.optDouble("longitude", 0.0),
              crop = o.optString("crop", "Maraîchage"),
            )
          )
        }
      }.filter { it.id.isNotBlank() && it.name.isNotBlank() }
    }.getOrDefault(emptyList())
  }

  fun savePlots(context: Context, plots: List<WeatherPlot>) {
    val arr = JSONArray()
    plots.forEach { p ->
      arr.put(
        JSONObject().apply {
          put("id", p.id)
          put("name", p.name)
          put("cityName", p.cityName)
          put("region", p.region)
          put("latitude", p.latitude)
          put("longitude", p.longitude)
          put("crop", p.crop)
        }
      )
    }
    prefs(context).edit().putString(KEY_PLOTS, arr.toString()).apply()
  }

  fun loadActivePlotId(context: Context): String? =
    prefs(context).getString(KEY_ACTIVE_PLOT_ID, null)?.takeIf { it.isNotBlank() }

  fun saveActivePlotId(context: Context, plotId: String?) {
    prefs(context).edit().putString(KEY_ACTIVE_PLOT_ID, plotId.orEmpty()).apply()
  }

  // ---- Admin thresholds & crop advice notes ----
  fun loadThresholds(context: Context): AgroWeatherThresholds {
    val raw = prefs(context).getString(KEY_THRESHOLDS, "").orEmpty()
    if (raw.isBlank()) return AgroWeatherThresholds()
    return runCatching {
      val o = JSONObject(raw)
      val defaults = AgroWeatherThresholds()
      val notesObj = o.optJSONObject("cropAdviceNotes")
      val notesMap = defaultCropAdviceNotes().toMutableMap()
      if (notesObj != null) {
        val keys = notesObj.keys()
        while (keys.hasNext()) {
          val k = keys.next()
          val v = notesObj.optString(k).trim()
          if (v.isNotEmpty()) notesMap[k] = v
        }
      }
      AgroWeatherThresholds(
        rainProb6hThresholdPct = o.optInt("rainProb6hThresholdPct", defaults.rainProb6hThresholdPct).coerceIn(10, 100),
        maxSprayWindKmh = o.optDouble("maxSprayWindKmh", defaults.maxSprayWindKmh).coerceIn(5.0, 50.0),
        skipIrrigationRainMm = o.optDouble("skipIrrigationRainMm", defaults.skipIrrigationRainMm).coerceIn(1.0, 100.0),
        cautionFertilizerRainMm = o.optDouble("cautionFertilizerRainMm", defaults.cautionFertilizerRainMm).coerceIn(5.0, 150.0),
        heavyRainAlertMm = o.optDouble("heavyRainAlertMm", defaults.heavyRainAlertMm).coerceIn(5.0, 150.0),
        strongWindAlertKmh = o.optDouble("strongWindAlertKmh", defaults.strongWindAlertKmh).coerceIn(15.0, 120.0),
        drySpellDays = o.optInt("drySpellDays", defaults.drySpellDays).coerceIn(2, 7),
        minSowingSoilMoisture = o.optDouble("minSowingSoilMoisture", defaults.minSowingSoilMoisture).coerceIn(0.05, 0.50),
        cropAdviceNotes = notesMap,
      )
    }.getOrDefault(AgroWeatherThresholds())
  }

  fun saveThresholds(context: Context, thresholds: AgroWeatherThresholds) {
    val notesObj = JSONObject()
    thresholds.cropAdviceNotes.forEach { (k, v) -> notesObj.put(k, v.trim()) }
    val obj = JSONObject().apply {
      put("rainProb6hThresholdPct", thresholds.rainProb6hThresholdPct)
      put("maxSprayWindKmh", thresholds.maxSprayWindKmh)
      put("skipIrrigationRainMm", thresholds.skipIrrigationRainMm)
      put("cautionFertilizerRainMm", thresholds.cautionFertilizerRainMm)
      put("heavyRainAlertMm", thresholds.heavyRainAlertMm)
      put("strongWindAlertKmh", thresholds.strongWindAlertKmh)
      put("drySpellDays", thresholds.drySpellDays)
      put("minSowingSoilMoisture", thresholds.minSowingSoilMoisture)
      put("cropAdviceNotes", notesObj)
    }
    prefs(context).edit().putString(KEY_THRESHOLDS, obj.toString()).apply()
  }

  fun resetThresholds(context: Context) {
    prefs(context).edit().remove(KEY_THRESHOLDS).apply()
  }

  // ---- Offline weather cache per coordinates ----
  private fun locationKey(lat: Double, lon: Double): String =
    String.format(Locale.US, "%.2f_%.2f", lat, lon)

  fun saveCachedReport(context: Context, report: WeatherReport) {
    val key = KEY_CACHE_PREFIX + locationKey(report.latitude, report.longitude)
    val json = serializeReport(report).toString()
    prefs(context).edit()
      .putString(key, json)
      .putString(KEY_CACHE_PREFIX + "latest", json)
      .apply()
  }

  fun loadCachedReport(context: Context, lat: Double, lon: Double): WeatherReport? {
    val key = KEY_CACHE_PREFIX + locationKey(lat, lon)
    val raw = prefs(context).getString(key, null)
      ?: return null
    return deserializeReport(raw)?.copy(isFromCache = true)
  }

  fun loadLatestCachedReport(context: Context): WeatherReport? {
    val raw = prefs(context).getString(KEY_CACHE_PREFIX + "latest", null) ?: return null
    return deserializeReport(raw)?.copy(isFromCache = true)
  }

  private fun serializeReport(r: WeatherReport): JSONObject {
    val hourlyArr = JSONArray()
    r.hourly.forEach { h ->
      hourlyArr.put(
        JSONObject().apply {
          put("timeIso", h.timeIso)
          put("hourLabel", h.hourLabel)
          put("tempC", h.tempC)
          put("rainProbPct", h.rainProbPct)
          put("precipMm", h.precipMm)
          put("windKmh", h.windKmh)
          put("weatherCode", h.weatherCode)
        }
      )
    }
    val dailyArr = JSONArray()
    r.daily.forEach { d ->
      dailyArr.put(
        JSONObject().apply {
          put("dateIso", d.dateIso)
          put("dayLabel", d.dayLabel)
          put("weatherCode", d.weatherCode)
          put("tempMaxC", d.tempMaxC)
          put("tempMinC", d.tempMinC)
          put("rainProbMaxPct", d.rainProbMaxPct)
          put("precipSumMm", d.precipSumMm)
          put("uvMax", d.uvMax)
          put("windMaxKmh", d.windMaxKmh)
          put("sunriseLabel", d.sunriseLabel)
          put("sunsetLabel", d.sunsetLabel)
          if (d.et0Mm != null) put("et0Mm", d.et0Mm)
        }
      )
    }
    val advArr = JSONArray()
    r.advisories.forEach { a ->
      advArr.put(
        JSONObject().apply {
          put("title", a.title)
          put("body", a.body)
          put("isWarning", a.isWarning)
        }
      )
    }
    return JSONObject().apply {
      put("locationName", r.locationName)
      put("latitude", r.latitude)
      put("longitude", r.longitude)
      put("timezone", r.timezone)
      put("updatedAtLabel", r.updatedAtLabel)
      put("fetchedAtMillis", r.fetchedAtMillis)
      put("fetchedDateTimeLabel", r.fetchedDateTimeLabel)
      put("sourceLabel", r.sourceLabel)
      put("todayRainProbMaxPct", r.todayRainProbMaxPct)
      put("todayRainSumMm", r.todayRainSumMm)
      put("currentTempC", r.currentTempC)
      put("feelsLikeC", r.feelsLikeC)
      put("humidityPct", r.humidityPct)
      put("precipMm", r.precipMm)
      put("cloudCoverPct", r.cloudCoverPct)
      put("pressureHpa", r.pressureHpa)
      put("windKmh", r.windKmh)
      put("windGustKmh", r.windGustKmh)
      put("windDirectionDeg", r.windDirectionDeg)
      put("isDay", r.isDay)
      put("weatherCode", r.weatherCode)
      if (r.uvIndex != null) put("uvIndex", r.uvIndex)
      if (r.soilTempC != null) put("soilTempC", r.soilTempC)
      if (r.soilMoistureM3 != null) put("soilMoistureM3", r.soilMoistureM3)
      if (r.todayEt0Mm != null) put("todayEt0Mm", r.todayEt0Mm)
      put("hourly", hourlyArr)
      put("daily", dailyArr)
      put("advisories", advArr)
    }
  }

  private fun deserializeReport(raw: String): WeatherReport? = runCatching {
    val o = JSONObject(raw)
    val hourlyArr = o.optJSONArray("hourly") ?: JSONArray()
    val hourly = buildList {
      for (i in 0 until hourlyArr.length()) {
        val h = hourlyArr.optJSONObject(i) ?: continue
        add(
          HourlyForecastItem(
            timeIso = h.optString("timeIso"),
            hourLabel = h.optString("hourLabel"),
            tempC = h.optDouble("tempC", 0.0),
            rainProbPct = h.optInt("rainProbPct", 0),
            precipMm = h.optDouble("precipMm", 0.0),
            windKmh = h.optDouble("windKmh", 0.0),
            weatherCode = h.optInt("weatherCode", 0),
          )
        )
      }
    }
    val dailyArr = o.optJSONArray("daily") ?: JSONArray()
    val daily = buildList {
      for (i in 0 until dailyArr.length()) {
        val d = dailyArr.optJSONObject(i) ?: continue
        add(
          DailyForecastItem(
            dateIso = d.optString("dateIso"),
            dayLabel = d.optString("dayLabel"),
            weatherCode = d.optInt("weatherCode", 0),
            tempMaxC = d.optDouble("tempMaxC", 0.0),
            tempMinC = d.optDouble("tempMinC", 0.0),
            rainProbMaxPct = d.optInt("rainProbMaxPct", 0),
            precipSumMm = d.optDouble("precipSumMm", 0.0),
            uvMax = d.optDouble("uvMax", 0.0),
            windMaxKmh = d.optDouble("windMaxKmh", 0.0),
            sunriseLabel = d.optString("sunriseLabel"),
            sunsetLabel = d.optString("sunsetLabel"),
            et0Mm = if (d.has("et0Mm")) d.optDouble("et0Mm") else null,
          )
        )
      }
    }
    val advArr = o.optJSONArray("advisories") ?: JSONArray()
    val advisories = buildList {
      for (i in 0 until advArr.length()) {
        val a = advArr.optJSONObject(i) ?: continue
        add(
          WeatherAdvisory(
            title = a.optString("title"),
            body = a.optString("body"),
            isWarning = a.optBoolean("isWarning", false),
          )
        )
      }
    }
    WeatherReport(
      locationName = o.optString("locationName"),
      latitude = o.optDouble("latitude", 0.0),
      longitude = o.optDouble("longitude", 0.0),
      timezone = o.optString("timezone", "GMT"),
      updatedAtLabel = o.optString("updatedAtLabel"),
      currentTempC = o.optDouble("currentTempC", 0.0),
      feelsLikeC = o.optDouble("feelsLikeC", 0.0),
      humidityPct = o.optInt("humidityPct", 0),
      precipMm = o.optDouble("precipMm", 0.0),
      cloudCoverPct = o.optInt("cloudCoverPct", 0),
      pressureHpa = o.optDouble("pressureHpa", 1013.0),
      windKmh = o.optDouble("windKmh", 0.0),
      windGustKmh = o.optDouble("windGustKmh", 0.0),
      windDirectionDeg = o.optInt("windDirectionDeg", 0),
      isDay = o.optBoolean("isDay", true),
      weatherCode = o.optInt("weatherCode", 0),
      uvIndex = if (o.has("uvIndex")) o.optDouble("uvIndex") else null,
      soilTempC = if (o.has("soilTempC")) o.optDouble("soilTempC") else null,
      soilMoistureM3 = if (o.has("soilMoistureM3")) o.optDouble("soilMoistureM3") else null,
      todayEt0Mm = if (o.has("todayEt0Mm")) o.optDouble("todayEt0Mm") else null,
      hourly = hourly,
      daily = daily,
      advisories = advisories,
      fetchedAtMillis = o.optLong("fetchedAtMillis", 0L),
      fetchedDateTimeLabel = o.optString("fetchedDateTimeLabel", o.optString("updatedAtLabel")),
      isFromCache = true,
      sourceLabel = o.optString("sourceLabel", "Open-Meteo"),
      todayRainProbMaxPct = o.optInt("todayRainProbMaxPct", daily.firstOrNull()?.rainProbMaxPct ?: 0),
      todayRainSumMm = o.optDouble("todayRainSumMm", daily.firstOrNull()?.precipSumMm ?: 0.0),
    )
  }.getOrNull()
}
