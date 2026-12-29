package com.example.weather

import android.content.Context
import android.location.Geocoder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class WeatherRepository(
  private val client: OkHttpClient = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .build(),
) {

  suspend fun fetchWeather(
    context: Context,
    latitude: Double,
    longitude: Double,
    fallbackLocationName: String? = null,
  ): Result<WeatherReport> = withContext(Dispatchers.IO) {
    try {
      val lat = String.format(Locale.US, "%.5f", latitude)
      val lon = String.format(Locale.US, "%.5f", longitude)
      val url = buildString {
        append("https://api.open-meteo.com/v1/forecast?")
        append("latitude=$lat&longitude=$lon")
        append("&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,weather_code,cloud_cover,surface_pressure,wind_speed_10m,wind_direction_10m,wind_gusts_10m")
        append("&hourly=temperature_2m,precipitation_probability,precipitation,weather_code,wind_speed_10m,uv_index,soil_temperature_0cm,soil_moisture_0_to_1cm")
        append("&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_sum,precipitation_probability_max,wind_speed_10m_max,et0_fao_evapotranspiration")
        append("&timezone=auto&forecast_days=7")
      }

      val request = Request.Builder()
        .url(url)
        .header("Accept", "application/json")
        .build()

      val bodyStr = client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) {
          throw IllegalStateException("Service météo indisponible (code ${response.code}).")
        }
        response.body?.string() ?: throw IllegalStateException("Réponse météo vide.")
      }

      val json = JSONObject(bodyStr)
      val timezone = json.optString("timezone", "GMT")
      val current = json.getJSONObject("current")
      val hourlyJson = json.getJSONObject("hourly")
      val dailyJson = json.getJSONObject("daily")

      val currentTimeIso = current.optString("time", "")
      val currentTemp = current.optDouble("temperature_2m", 0.0)
      val feelsLike = current.optDouble("apparent_temperature", currentTemp)
      val humidity = current.optInt("relative_humidity_2m", 0)
      val precip = current.optDouble("precipitation", 0.0)
      val cloudCover = current.optInt("cloud_cover", 0)
      val pressure = current.optDouble("surface_pressure", 1013.0)
      val windKmh = current.optDouble("wind_speed_10m", 0.0)
      val windGust = current.optDouble("wind_gusts_10m", windKmh)
      val windDir = current.optInt("wind_direction_10m", 0)
      val isDay = current.optInt("is_day", 1) == 1
      val weatherCode = current.optInt("weather_code", 0)

      val hourlyTimes = hourlyJson.optJSONArray("time") ?: JSONArray()
      val hourlyTemps = hourlyJson.optJSONArray("temperature_2m") ?: JSONArray()
      val hourlyRainProb = hourlyJson.optJSONArray("precipitation_probability") ?: JSONArray()
      val hourlyPrecip = hourlyJson.optJSONArray("precipitation") ?: JSONArray()
      val hourlyCodes = hourlyJson.optJSONArray("weather_code") ?: JSONArray()
      val hourlyWind = hourlyJson.optJSONArray("wind_speed_10m") ?: JSONArray()
      val hourlyUv = hourlyJson.optJSONArray("uv_index") ?: JSONArray()
      val hourlySoilTemp = hourlyJson.optJSONArray("soil_temperature_0cm") ?: JSONArray()
      val hourlySoilMoisture = hourlyJson.optJSONArray("soil_moisture_0_to_1cm") ?: JSONArray()

      val currentHourPrefix = currentTimeIso.take(13)
      var startIdx = 0
      for (i in 0 until hourlyTimes.length()) {
        if (hourlyTimes.optString(i).startsWith(currentHourPrefix)) {
          startIdx = i
          break
        }
      }

      val uvNow = optDoubleOrNull(hourlyUv, startIdx)
      val soilTempNow = optDoubleOrNull(hourlySoilTemp, startIdx)
      val soilMoistureNow = optDoubleOrNull(hourlySoilMoisture, startIdx)

      val hourlyItems = mutableListOf<HourlyForecastItem>()
      val maxEnd = (startIdx + 24).coerceAtMost(hourlyTimes.length())
      for (i in startIdx until maxEnd) {
        val tIso = hourlyTimes.optString(i)
        val hhmm = if (tIso.length >= 16) tIso.substring(11, 16) else tIso
        hourlyItems.add(
          HourlyForecastItem(
            timeIso = tIso,
            hourLabel = if (i == startIdx) "Maint." else hhmm,
            tempC = hourlyTemps.optDouble(i, currentTemp),
            rainProbPct = hourlyRainProb.optInt(i, 0),
            precipMm = hourlyPrecip.optDouble(i, 0.0),
            windKmh = hourlyWind.optDouble(i, 0.0),
            weatherCode = hourlyCodes.optInt(i, 0),
          )
        )
      }

      val dailyDates = dailyJson.optJSONArray("time") ?: JSONArray()
      val dailyCodes = dailyJson.optJSONArray("weather_code") ?: JSONArray()
      val dailyMax = dailyJson.optJSONArray("temperature_2m_max") ?: JSONArray()
      val dailyMin = dailyJson.optJSONArray("temperature_2m_min") ?: JSONArray()
      val dailyRainProb = dailyJson.optJSONArray("precipitation_probability_max") ?: JSONArray()
      val dailyPrecip = dailyJson.optJSONArray("precipitation_sum") ?: JSONArray()
      val dailyUv = dailyJson.optJSONArray("uv_index_max") ?: JSONArray()
      val dailyWind = dailyJson.optJSONArray("wind_speed_10m_max") ?: JSONArray()
      val dailySunrise = dailyJson.optJSONArray("sunrise") ?: JSONArray()
      val dailySunset = dailyJson.optJSONArray("sunset") ?: JSONArray()
      val dailyEt0 = dailyJson.optJSONArray("et0_fao_evapotranspiration") ?: JSONArray()

      val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
      val outDayFmt = SimpleDateFormat("EEE dd MMM", Locale.FRENCH)

      val dailyItems = mutableListOf<DailyForecastItem>()
      for (i in 0 until dailyDates.length()) {
        val dateStr = dailyDates.optString(i)
        val dayLabel = when (i) {
          0 -> "Aujourd'hui"
          1 -> "Demain"
          else -> try {
            val parsed = inFmt.parse(dateStr)
            if (parsed != null) {
              outDayFmt.format(parsed).replaceFirstChar { it.titlecase(Locale.FRENCH) }
            } else {
              dateStr
            }
          } catch (_: Exception) {
            dateStr
          }
        }
        val sr = dailySunrise.optString(i)
        val ss = dailySunset.optString(i)
        dailyItems.add(
          DailyForecastItem(
            dateIso = dateStr,
            dayLabel = dayLabel,
            weatherCode = dailyCodes.optInt(i, 0),
            tempMaxC = dailyMax.optDouble(i, currentTemp),
            tempMinC = dailyMin.optDouble(i, currentTemp),
            rainProbMaxPct = dailyRainProb.optInt(i, 0),
            precipSumMm = dailyPrecip.optDouble(i, 0.0),
            uvMax = dailyUv.optDouble(i, 0.0),
            windMaxKmh = dailyWind.optDouble(i, 0.0),
            sunriseLabel = if (sr.length >= 16) sr.substring(11, 16) else sr,
            sunsetLabel = if (ss.length >= 16) ss.substring(11, 16) else ss,
            et0Mm = optDoubleOrNull(dailyEt0, i),
          )
        )
      }

      val todayRainProbMax = dailyItems.firstOrNull()?.rainProbMaxPct ?: 0
      val todayRainSum = dailyItems.firstOrNull()?.precipSumMm ?: precip
      val todayEt0 = dailyItems.firstOrNull()?.et0Mm
      val advisories = buildAgroAdvisories(
        currentTempC = currentTemp,
        humidityPct = humidity,
        windKmh = windKmh,
        precipMm = precip,
        todayRainProbMaxPct = todayRainProbMax,
        uvIndex = uvNow,
        soilMoistureM3 = soilMoistureNow,
      )

      val locationName = if (!fallbackLocationName.isNullOrBlank()) {
        fallbackLocationName
      } else {
        resolveLocationName(context, latitude, longitude)
      }
      val fetchedAtMillis = System.currentTimeMillis()
      val fetchedDate = Date(fetchedAtMillis)
      val updatedLabel = SimpleDateFormat("HH:mm", Locale.FRENCH).format(fetchedDate)
      val fullDateTimeLabel = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRENCH).format(fetchedDate)

      val report = WeatherReport(
        locationName = locationName,
        latitude = latitude,
        longitude = longitude,
        timezone = timezone,
        updatedAtLabel = updatedLabel,
        currentTempC = currentTemp,
        feelsLikeC = feelsLike,
        humidityPct = humidity,
        precipMm = precip,
        cloudCoverPct = cloudCover,
        pressureHpa = pressure,
        windKmh = windKmh,
        windGustKmh = windGust,
        windDirectionDeg = windDir,
        isDay = isDay,
        weatherCode = weatherCode,
        uvIndex = uvNow,
        soilTempC = soilTempNow,
        soilMoistureM3 = soilMoistureNow,
        todayEt0Mm = todayEt0,
        hourly = hourlyItems,
        daily = dailyItems,
        advisories = advisories,
        fetchedAtMillis = fetchedAtMillis,
        fetchedDateTimeLabel = fullDateTimeLabel,
        isFromCache = false,
        sourceLabel = "Open-Meteo (API météo publique)",
        todayRainProbMaxPct = todayRainProbMax,
        todayRainSumMm = todayRainSum,
      )
      WeatherPreferencesStore.saveCachedReport(context, report)
      Result.success(report)
    } catch (e: Exception) {
      val cached = WeatherPreferencesStore.loadCachedReport(context, latitude, longitude)
        ?: WeatherPreferencesStore.loadLatestCachedReport(context)
      if (cached != null) {
        Result.success(cached)
      } else {
        Result.failure(e)
      }
    }
  }

  private fun optDoubleOrNull(arr: JSONArray, index: Int): Double? {
    if (index < 0 || index >= arr.length() || arr.isNull(index)) return null
    val value = arr.optDouble(index, Double.NaN)
    return if (value.isNaN()) null else value
  }

  @Suppress("DEPRECATION")
  private fun resolveLocationName(context: Context, lat: Double, lon: Double): String {
    return try {
      val geocoder = Geocoder(context, Locale.FRENCH)
      val results = geocoder.getFromLocation(lat, lon, 1)
      val addr = results?.firstOrNull()
      val locality = listOfNotNull(
        addr?.subLocality?.takeIf { it.isNotBlank() },
        addr?.locality?.takeIf { it.isNotBlank() } ?: addr?.subAdminArea?.takeIf { it.isNotBlank() },
      ).distinct().joinToString(", ")
      when {
        locality.isNotBlank() -> locality
        !addr?.adminArea.isNullOrBlank() -> addr.adminArea
        else -> formatCoords(lat, lon)
      }
    } catch (_: Exception) {
      formatCoords(lat, lon)
    }
  }

  suspend fun searchIvorianCitiesOnline(query: String): List<AgroWeatherCity> = withContext(Dispatchers.IO) {
    val clean = query.trim()
    if (clean.length < 2) return@withContext emptyList()
    try {
      val encoded = java.net.URLEncoder.encode(clean, "UTF-8")
      val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&countryCode=CI&language=fr&count=12&format=json"
      val request = Request.Builder()
        .url(url)
        .header("Accept", "application/json")
        .build()
      val bodyStr = client.newCall(request).execute().use { response ->
        if (!response.isSuccessful) return@withContext emptyList()
        response.body?.string() ?: return@withContext emptyList()
      }
      val results = JSONObject(bodyStr).optJSONArray("results") ?: return@withContext emptyList()
      val list = mutableListOf<AgroWeatherCity>()
      for (i in 0 until results.length()) {
        val obj = results.optJSONObject(i) ?: continue
        val name = obj.optString("name").trim()
        val region = obj.optString("admin1").ifBlank { obj.optString("admin2") }.ifBlank { "Côte d'Ivoire" }
        val lat = obj.optDouble("latitude", Double.NaN)
        val lon = obj.optDouble("longitude", Double.NaN)
        if (name.isNotEmpty() && !lat.isNaN() && !lon.isNaN()) {
          list.add(AgroWeatherCity(name = name, region = region, latitude = lat, longitude = lon))
        }
      }
      list.distinctBy { normalizeCityText(it.name) }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun formatCoords(lat: Double, lon: Double): String {
    val ns = if (lat >= 0) "N" else "S"
    val ew = if (lon >= 0) "E" else "O"
    return String.format(Locale.US, "%.2f°%s, %.2f°%s", abs(lat), ns, abs(lon), ew)
  }
}
