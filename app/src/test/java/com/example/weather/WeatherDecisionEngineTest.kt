package com.example.weather

import com.example.data.model.IvorianConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeatherDecisionEngineTest {

  private fun sampleReport(
    latitude: Double = 5.36, // Abidjan (Sud forestier)
    windKmh: Double = 8.0,
    windGustKmh: Double = 14.0,
    humidityPct: Int = 70,
    rainProb6hPct: Int = 10,
    rainMmToday: Double = 0.0,
    next3DaysRainEach: Double = 4.0,
    soilMoisture: Double = 0.25,
    fetchedAtMillis: Long = System.currentTimeMillis(),
    weatherCode: Int = 1,
    dailyCount: Int = 7,
  ): WeatherReport {
    val hourly = (0 until 6).map { h ->
      HourlyForecastItem(
        timeIso = "2026-12-24T0${h}:00",
        hourLabel = "0${h}:00",
        tempC = 28.0,
        rainProbPct = rainProb6hPct,
        precipMm = if (rainProb6hPct >= 50) 1.5 else 0.0,
        windKmh = windKmh,
        weatherCode = weatherCode,
      )
    }
    val daily = (0 until dailyCount).map { d ->
      val precip = if (d == 0) rainMmToday else next3DaysRainEach
      DailyForecastItem(
        dateIso = "2026-12-${24 + d}",
        dayLabel = "J+$d",
        weatherCode = weatherCode,
        tempMaxC = 32.0,
        tempMinC = 23.0,
        rainProbMaxPct = if (precip >= 10.0) 80 else rainProb6hPct,
        precipSumMm = precip,
        uvMax = 7.0,
        windMaxKmh = windGustKmh,
        sunriseLabel = "06:15",
        sunsetLabel = "18:10",
        et0Mm = 3.8,
      )
    }
    return WeatherReport(
      locationName = "Test",
      latitude = latitude,
      longitude = -4.0,
      timezone = "GMT",
      updatedAtLabel = "08:00",
      currentTempC = 28.0,
      feelsLikeC = 30.0,
      humidityPct = humidityPct,
      precipMm = rainMmToday,
      cloudCoverPct = 40,
      pressureHpa = 1012.0,
      windKmh = windKmh,
      windGustKmh = windGustKmh,
      windDirectionDeg = 180,
      isDay = true,
      weatherCode = weatherCode,
      uvIndex = 6.0,
      soilTempC = 27.0,
      soilMoistureM3 = soilMoisture,
      todayEt0Mm = 3.8,
      hourly = hourly,
      daily = daily,
      advisories = emptyList(),
      fetchedAtMillis = fetchedAtMillis,
      fetchedDateTimeLabel = "24/12/2026 à 08:00",
      todayRainProbMaxPct = if (rainMmToday >= 10.0) 80 else rainProb6hPct,
      todayRainSumMm = rainMmToday,
    )
  }

  @Test
  fun treatment_discouragedWhenWindAbove15() {
    val report = sampleReport(windKmh = 18.0, rainProb6hPct = 10)
    val spray = buildAgroDecisions(report, "Cacao").first { it.task == AgroTask.TRAITER }
    assertEquals(AgroVerdict.DECONSEILLE, spray.verdict)
  }

  @Test
  fun treatment_discouragedWhenRainProbableIn6h() {
    val report = sampleReport(windKmh = 6.0, rainProb6hPct = 65)
    val spray = buildAgroDecisions(report, "Tomate").first { it.task == AgroTask.TRAITER }
    assertEquals(AgroVerdict.DECONSEILLE, spray.verdict)
  }

  @Test
  fun irrigation_postponedWhenRainAtLeast10Mm() {
    val report = sampleReport(rainMmToday = 12.0)
    val irrigation = buildAgroDecisions(report, "Maraîchage").first { it.task == AgroTask.ARROSER }
    assertEquals(AgroVerdict.DECONSEILLE, irrigation.verdict)
  }

  @Test
  fun fertilizer_cautionWhenHeavyRainAtLeast30Mm() {
    val report = sampleReport(rainMmToday = 35.0)
    val fert = buildAgroDecisions(report, "Maïs").first { it.task == AgroTask.FERTILISER }
    assertEquals(AgroVerdict.PRUDENCE, fert.verdict)
  }

  @Test
  fun staleForecastOver24h_hidesAdvice() {
    val now = 1_766_500_000_000L
    val old25h = now - (25L * 60L * 60L * 1000L)
    assertFalse(isForecastFreshForAdvice(old25h, now))

    val fresh2h = now - (2L * 60L * 60L * 1000L)
    assertTrue(isForecastFreshForAdvice(fresh2h, now))
  }

  @Test
  fun zoneChange_changesSowingContext() {
    val south = sampleReport(latitude = 5.36, rainMmToday = 0.0, next3DaysRainEach = 4.0)
    val north = sampleReport(latitude = 9.45, rainMmToday = 0.0, next3DaysRainEach = 4.0)
    val southSow = buildAgroDecisions(south, "Maïs").first { it.task == AgroTask.SEMER }
    val northSow = buildAgroDecisions(north, "Maïs").first { it.task == AgroTask.SEMER }
    assertTrue(southSow.reason.contains("Sud forestier"))
    assertTrue(northSow.reason.contains("Nord savanicole"))
  }

  @Test
  fun alerts_detectHeavyRainStrongWindAndDrySpell() {
    val stormy = sampleReport(rainMmToday = 32.0, windGustKmh = 42.0)
    val stormAlerts = buildWeatherAlerts(stormy)
    assertTrue(stormAlerts.any { it.kind == WeatherAlertKind.HEAVY_RAIN })
    assertTrue(stormAlerts.any { it.kind == WeatherAlertKind.STRONG_WIND })

    val dry = sampleReport(rainMmToday = 0.0, next3DaysRainEach = 0.5)
    val dryAlerts = buildWeatherAlerts(dry)
    assertTrue(dryAlerts.any { it.kind == WeatherAlertKind.DRY_SPELL })
  }

  @Test
  fun adminCustomThreshold_andCropNoteApplied() {
    val custom = AgroWeatherThresholds(
      maxSprayWindKmh = 25.0,
      cropAdviceNotes = mapOf("Cacao" to "Conseil admin personnalisé Cacao"),
    )
    val report = sampleReport(windKmh = 18.0, rainProb6hPct = 10, next3DaysRainEach = 5.0)
    val decisions = buildAgroDecisions(report, "Cacao", custom)
    assertEquals(AgroVerdict.FAVORABLE, decisions.first { it.task == AgroTask.TRAITER }.verdict)
    assertTrue(decisions.first { it.task == AgroTask.SEMER }.reason.contains("Conseil admin personnalisé Cacao"))
  }

  @Test
  fun all30RequestedCrops_haveWeatherAdviceAndProduceFiveDecisions() {
    val expectedCrops = listOf(
      "Aubergine africaine",
      "Gombo",
      "Piment",
      "Tomate",
      "Feuilles d'épinard (amarante)",
      "Chou pommé",
      "Oseille (dah)",
      "Concombre",
      "Corète (kplala)",
      "Feuilles de patate douce",
      "Laitue",
      "Oignon",
      "Ciboule",
      "Poivron",
      "Aubergine violette",
      "Carotte",
      "Pastèque",
      "Courgette",
      "Haricot vert",
      "Persil",
      "Céleri",
      "Courge",
      "Menthe",
      "Melon",
      "Navet",
      "Radis",
      "Betterave",
      "Poireau",
      "Basilic africain",
      "Chou chinois (pak-choï)",
    )
    assertEquals(expectedCrops, IvorianConstants.MARAICHERES_CROPS)
    val notes = defaultCropAdviceNotes()
    val report = sampleReport(rainMmToday = 0.0, next3DaysRainEach = 5.0, soilMoisture = 0.24)
    expectedCrops.forEach { crop ->
      assertTrue("Note manquante pour $crop", !notes[crop].isNullOrBlank())
      assertTrue("Culture absente de CROP_OPTIONS : $crop", crop in IvorianConstants.CROP_OPTIONS)
      assertTrue("Culture absente de FEED_FILTERS : $crop", crop in IvorianConstants.FEED_FILTERS)
      assertTrue("Culture absente de MARKETPLACE_CATEGORIES : $crop", crop in IvorianConstants.MARKETPLACE_CATEGORIES)
      val decisions = buildAgroDecisions(report, crop)
      assertEquals(6, decisions.size)
      assertTrue(decisions.any { it.task == AgroTask.REPIQUER })
    }

    val extraCrops = listOf("Manioc", "Gingembre", "Maïs", "Arachide", "Igname", "Papaye", "Banane")
    extraCrops.forEach { crop ->
      assertTrue("Note manquante pour $crop", !notes[crop].isNullOrBlank())
      assertTrue("Culture absente de CROP_OPTIONS : $crop", crop in IvorianConstants.CROP_OPTIONS)
      assertTrue("Culture absente de FEED_FILTERS : $crop", crop in IvorianConstants.FEED_FILTERS)
      assertTrue("Culture absente de MARKETPLACE_CATEGORIES : $crop", crop in IvorianConstants.MARKETPLACE_CATEGORIES)
      val decisions = buildAgroDecisions(report, crop)
      assertEquals(6, decisions.size)
      assertTrue(decisions.any { it.task == AgroTask.REPIQUER })
    }
  }

  @Test
  fun floodAndDroughtAlerts_detectedAccurately() {
    val flood = sampleReport(rainMmToday = 50.0, next3DaysRainEach = 20.0, soilMoisture = 0.42)
    assertTrue(buildWeatherAlerts(flood).any { it.kind == WeatherAlertKind.FLOOD_RISK })

    val drought = sampleReport(rainMmToday = 0.0, next3DaysRainEach = 0.2, soilMoisture = 0.10, dailyCount = 7)
    assertTrue(buildWeatherAlerts(drought).any { it.kind == WeatherAlertKind.DROUGHT_RISK })
  }

  @Test
  fun transplanting_discouragedInHeavyRainAndFavorableInMildConditions() {
    val heavy = sampleReport(rainMmToday = 35.0)
    assertEquals(
      AgroVerdict.DECONSEILLE,
      buildAgroDecisions(heavy, "Tomate").first { it.task == AgroTask.REPIQUER }.verdict,
    )
    val mild = sampleReport(rainMmToday = 0.0, humidityPct = 68, soilMoisture = 0.24)
    assertEquals(
      AgroVerdict.FAVORABLE,
      buildAgroDecisions(mild, "Tomate").first { it.task == AgroTask.REPIQUER }.verdict,
    )
  }
}
