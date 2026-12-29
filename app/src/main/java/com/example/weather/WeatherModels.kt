package com.example.weather

enum class WeatherConditionKind {
  CLEAR_DAY,
  CLEAR_NIGHT,
  PARTLY_CLOUDY,
  CLOUDY,
  FOG,
  RAIN,
  HEAVY_RAIN,
  STORM,
}

data class AgroWeatherCity(
  val name: String,
  val region: String,
  val latitude: Double,
  val longitude: Double,
)

val IVORIAN_WEATHER_CITIES = listOf(
  AgroWeatherCity("Abidjan", "Lagunes", 5.3600, -4.0083),
  AgroWeatherCity("Bouaké", "Gbêkê", 7.6939, -5.0303),
  AgroWeatherCity("Yamoussoukro", "Lacs", 6.8276, -5.2893),
  AgroWeatherCity("Daloa", "Haut-Sassandra", 6.8774, -6.4502),
  AgroWeatherCity("Korhogo", "Poro", 9.4580, -5.6296),
  AgroWeatherCity("San-Pédro", "San-Pédro", 4.7485, -6.6363),
  AgroWeatherCity("Man", "Tonkpi", 7.4125, -7.5538),
  AgroWeatherCity("Gagnoa", "Gôh", 6.1319, -5.9506),
  AgroWeatherCity("Soubré", "Nawa", 5.7856, -6.6084),
  AgroWeatherCity("Abengourou", "Indénié-Djuablin", 6.7297, -3.4964),
  AgroWeatherCity("Bondoukou", "Gontougo", 8.0402, -2.8000),
  AgroWeatherCity("Divo", "Lôh-Djiboua", 5.8374, -5.3572),
  AgroWeatherCity("Agboville", "Agnéby-Tiassa", 5.9280, -4.2132),
  AgroWeatherCity("Odienné", "Kabadougou", 9.5051, -7.5643),
  AgroWeatherCity("Séguéla", "Worodougou", 7.9611, -6.6731),
)

fun findMatchingIvorianCity(hint: String): AgroWeatherCity {
  val norm = normalizeCityText(hint)
  if (norm.isNotEmpty()) {
    ALL_IVORIAN_CITIES.firstOrNull {
      val cityNorm = normalizeCityText(it.name)
      cityNorm == norm || norm.contains(cityNorm) || cityNorm.contains(norm)
    }?.let { return it }
  }
  return ALL_IVORIAN_CITIES.first()
}

data class HourlyForecastItem(
  val timeIso: String,
  val hourLabel: String,
  val tempC: Double,
  val rainProbPct: Int,
  val precipMm: Double,
  val windKmh: Double,
  val weatherCode: Int,
)

data class DailyForecastItem(
  val dateIso: String,
  val dayLabel: String,
  val weatherCode: Int,
  val tempMaxC: Double,
  val tempMinC: Double,
  val rainProbMaxPct: Int,
  val precipSumMm: Double,
  val uvMax: Double,
  val windMaxKmh: Double,
  val sunriseLabel: String,
  val sunsetLabel: String,
  val et0Mm: Double?,
)

data class WeatherAdvisory(
  val title: String,
  val body: String,
  val isWarning: Boolean,
)

data class WeatherReport(
  val locationName: String,
  val latitude: Double,
  val longitude: Double,
  val timezone: String,
  val updatedAtLabel: String,
  val currentTempC: Double,
  val feelsLikeC: Double,
  val humidityPct: Int,
  val precipMm: Double,
  val cloudCoverPct: Int,
  val pressureHpa: Double,
  val windKmh: Double,
  val windGustKmh: Double,
  val windDirectionDeg: Int,
  val isDay: Boolean,
  val weatherCode: Int,
  val uvIndex: Double?,
  val soilTempC: Double?,
  val soilMoistureM3: Double?,
  val todayEt0Mm: Double?,
  val hourly: List<HourlyForecastItem>,
  val daily: List<DailyForecastItem>,
  val advisories: List<WeatherAdvisory>,
  val fetchedAtMillis: Long = System.currentTimeMillis(),
  val fetchedDateTimeLabel: String = updatedAtLabel,
  val isFromCache: Boolean = false,
  val sourceLabel: String = "Open-Meteo",
  val todayRainProbMaxPct: Int = daily.firstOrNull()?.rainProbMaxPct ?: 0,
  val todayRainSumMm: Double = daily.firstOrNull()?.precipSumMm ?: precipMm,
)

fun wmoCodeToFrenchLabel(code: Int): String = when (code) {
  0 -> "Ciel dégagé"
  1 -> "Peu nuageux"
  2 -> "Partiellement nuageux"
  3 -> "Ciel couvert"
  45, 48 -> "Brouillard / brume"
  51, 53, 55 -> "Bruine légère"
  56, 57 -> "Bruine fraîche"
  61 -> "Pluie faible"
  63 -> "Pluie modérée"
  65 -> "Forte pluie"
  66, 67 -> "Pluie froide"
  71, 73, 75, 77 -> "Précipitations fines"
  80 -> "Averses faibles"
  81 -> "Averses modérées"
  82 -> "Fortes averses"
  95 -> "Orage"
  96, 99 -> "Orage violent"
  else -> "Conditions variables"
}

fun wmoCodeToKind(code: Int, isDay: Boolean): WeatherConditionKind = when (code) {
  0 -> if (isDay) WeatherConditionKind.CLEAR_DAY else WeatherConditionKind.CLEAR_NIGHT
  1, 2 -> WeatherConditionKind.PARTLY_CLOUDY
  3 -> WeatherConditionKind.CLOUDY
  45, 48 -> WeatherConditionKind.FOG
  51, 53, 55, 56, 57, 61, 80 -> WeatherConditionKind.RAIN
  63, 65, 66, 67, 81, 82 -> WeatherConditionKind.HEAVY_RAIN
  95, 96, 99 -> WeatherConditionKind.STORM
  else -> WeatherConditionKind.PARTLY_CLOUDY
}

fun windDirectionToFrench(deg: Int): String {
  val normalized = ((deg % 360) + 360) % 360
  return when {
    normalized < 23 || normalized >= 338 -> "N"
    normalized < 68 -> "NE"
    normalized < 113 -> "E"
    normalized < 158 -> "SE"
    normalized < 203 -> "S"
    normalized < 248 -> "SO"
    normalized < 293 -> "O"
    else -> "NO"
  }
}

fun buildAgroAdvisories(
  currentTempC: Double,
  humidityPct: Int,
  windKmh: Double,
  precipMm: Double,
  todayRainProbMaxPct: Int,
  uvIndex: Double?,
  soilMoistureM3: Double?,
): List<WeatherAdvisory> {
  val list = mutableListOf<WeatherAdvisory>()

  if (precipMm >= 2.0 || todayRainProbMaxPct >= 65) {
    list.add(
      WeatherAdvisory(
        title = "Éviter les traitements foliaires",
        body = "Pluie probable (${todayRainProbMaxPct} %). Reportez les pulvérisations pour éviter le lessivage et économiser vos produits.",
        isWarning = true,
      )
    )
  } else if (windKmh >= 18.0) {
    list.add(
      WeatherAdvisory(
        title = "Vent soutenu (${windKmh.toInt()} km/h)",
        body = "Risque de dérive lors des traitements. Privilégiez tôt le matin ou en fin de journée quand l'air est calme.",
        isWarning = true,
      )
    )
  } else {
    list.add(
      WeatherAdvisory(
        title = "Bonne fenêtre de travail au champ",
        body = "Vent faible et faible risque de pluie immédiate : moment adapté pour le sarclage, l'apport d'engrais ou les soins.",
        isWarning = false,
      )
    )
  }

  when {
    soilMoistureM3 != null && soilMoistureM3 < 0.16 -> {
      list.add(
        WeatherAdvisory(
          title = "Sol sec — arroser tôt",
          body = "L'humidité du sol est basse (${(soilMoistureM3 * 100).toInt()} %). Arrosez de préférence entre 6 h et 8 h et paillez les planches maraîchères.",
          isWarning = true,
        )
      )
    }
    soilMoistureM3 != null && soilMoistureM3 > 0.36 -> {
      list.add(
        WeatherAdvisory(
          title = "Sol très humide",
          body = "Surveillez le drainage sur les parcelles basses et inspectez les jeunes plants pour prévenir la fonte des semis et le mildiou.",
          isWarning = true,
        )
      )
    }
    else -> {
      list.add(
        WeatherAdvisory(
          title = "Équilibre hydrique correct",
          body = "Maintenez un arrosage modéré selon le stade des cultures (plus régulier pour la tomate, la laitue et le gombo).",
          isWarning = false,
        )
      )
    }
  }

  if (humidityPct >= 82 && currentTempC in 22.0..32.0) {
    list.add(
      WeatherAdvisory(
        title = "Vigilance champignons",
        body = "Air chaud et très humide (${humidityPct} %) favorable au mildiou, à la pourriture brune et aux taches foliaires. Aérez bien les rangs.",
        isWarning = true,
      )
    )
  }

  if ((uvIndex ?: 0.0) >= 8.0 || currentTempC >= 34.0) {
    list.add(
      WeatherAdvisory(
        title = "Forte chaleur / UV élevé",
        body = "Évitez le repiquage en plein midi. Hydratez-vous régulièrement et protégez les pépinières avec une ombrière légère.",
        isWarning = true,
      )
    )
  }

  return list
}
