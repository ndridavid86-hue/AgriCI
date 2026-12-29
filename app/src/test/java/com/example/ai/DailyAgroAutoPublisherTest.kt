package com.example.ai

import com.example.admin.MarketPriceEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyAgroAutoPublisherTest {

  @Test
  fun maraichereSpecsContainTenDistinctCrops() {
    assertEquals(10, DailyAgroAutoPublisher.MARAICHERE_PRICE_SPECS.size)
    val distinctNames = DailyAgroAutoPublisher.MARAICHERE_PRICE_SPECS.map { it.displayName }.toSet()
    assertEquals(10, distinctNames.size)
  }

  @Test
  fun resolveVerifiedMaraicherePricesNeverInventsMissingOrUnreliableEntries() {
    val entries = listOf(
      MarketPriceEntry(
        id = "p1",
        cropTag = "Tomate",
        market = "Gouro",
        region = "Abidjan",
        priceFcfa = 800L,
        unit = "kg",
        recordedDateIso = "2026-12-27",
        source = "OCPV CI",
      ),
      MarketPriceEntry(
        id = "p2",
        cropTag = "Gombo",
        market = "Adjamé",
        region = "Abidjan",
        priceFcfa = 500L,
        unit = "tas",
        recordedDateIso = "2026-12-26",
        source = "Estimation fictive",
      ),
      MarketPriceEntry(
        id = "p3",
        cropTag = "N'drowa",
        market = "Bouaké",
        region = "Bouaké",
        priceFcfa = 450L,
        unit = "kg",
        recordedDateIso = "2026-12-27",
        source = "Abidjan.net",
      ),
    )

    val resolved = DailyAgroAutoPublisher.resolveVerifiedMaraicherePrices(entries)
    assertEquals(10, resolved.size)

    val tomate = resolved.first { it.displayName == "Tomate" }
    assertEquals(800L, tomate.priceFcfa)
    assertEquals("OCPV CI", tomate.source)

    val aubergine = resolved.first { it.displayName == "Aubergine africaine" }
    assertEquals(450L, aubergine.priceFcfa)

    // Unreliable source must be rejected -> null (no invented price)
    val gombo = resolved.first { it.displayName == "Gombo" }
    assertNull(gombo.priceFcfa)

    // Missing crop must stay null
    val poivron = resolved.first { it.displayName == "Poivron" }
    assertNull(poivron.priceFcfa)
  }

  @Test
  fun priceDigitsAppearInTextGuardsAgainstHallucinationsAndPartialMatches() {
    val notes = "Tomate : 1 200 FCFA/kg à Adjamé. Oignon : 950\u00A0FCFA/kg. Piment : 2.500 FCFA."
    assertTrue(DailyAgroAutoPublisher.priceDigitsAppearInText(1200L, notes))
    assertTrue(DailyAgroAutoPublisher.priceDigitsAppearInText(950L, notes))
    assertTrue(DailyAgroAutoPublisher.priceDigitsAppearInText(2500L, notes))
    assertFalse(DailyAgroAutoPublisher.priceDigitsAppearInText(200L, notes))
    assertFalse(DailyAgroAutoPublisher.priceDigitsAppearInText(500L, notes))
    assertFalse(DailyAgroAutoPublisher.priceDigitsAppearInText(1350L, notes))
  }

  @Test
  fun assembleDailyAdviceBodyContainsAllTenCropsWithinFirestoreLimit() {
    val prices = DailyAgroAutoPublisher.resolveVerifiedMaraicherePrices(
      listOf(
        MarketPriceEntry(
          id = "p1",
          cropTag = "Tomate",
          market = "Gouro",
          region = "Abidjan",
          priceFcfa = 800L,
          unit = "kg",
          recordedDateIso = "2026-12-27",
          source = "OCPV CI",
        ),
      ),
    )

    val body = DailyAgroAutoPublisher.assembleDailyAdviceBody(
      encouragementAndAdvice = "Courage à tous les producteurs ! Arrosez tôt le matin au pied des plants de tomate pour préserver l'humidité du sol et limiter l'apparition du mildiou.",
      trainingTakeaway = "Le paillage végétal réduit l'évaporation de l'eau et freine les mauvaises herbes. Portez toujours des EPI avant tout traitement homologué en Côte d'Ivoire.",
      maraicherePrices = prices,
      sources = listOf("ANADER", "OCPV CI", "CNRA"),
    )

    assertTrue(body.length <= 3850)
    assertTrue(body.contains(ADVICE_SECTION_TRAINING_HEADER))
    assertTrue(body.contains(ADVICE_SECTION_PRICES_HEADER))
    assertTrue(body.contains(ADVICE_SECTION_SOURCES_HEADER))
    assertTrue(body.contains("Tomate : 800 FCFA / kg (Gouro — OCPV CI — 2026-12-27)"))
    assertTrue(body.contains("Poivron : $UNAVAILABLE_PRICE_LABEL"))

    val priceLines = body
      .substringAfter(ADVICE_SECTION_PRICES_HEADER)
      .substringBefore(ADVICE_SECTION_SOURCES_HEADER)
      .lines()
      .filter { it.trim().startsWith("•") }
    assertEquals(10, priceLines.size)

    val preview = DailyAgroAutoPublisher.buildPushPreview(body, 220)
    assertNotNull(preview)
    assertFalse(preview.contains(ADVICE_SECTION_PRICES_HEADER))
    assertFalse(preview.contains(ADVICE_SECTION_TRAINING_HEADER))
    assertTrue(preview.length <= 221)
  }

  @Test
  fun fourDailySlotsDisambiguateMidiAndAfternoonWithLowTemperature() {
    assertEquals(4, PeakHourSlot.entries.size)
    assertTrue(DAILY_AGRO_TEMPERATURE in 0.2f..0.4f)

    val afternoonTitle = "Conseil d'après-midi — Cacao"
    assertTrue(DailyAgroAutoPublisher.matchesSlotText(afternoonTitle, "", PeakHourSlot.AFTERNOON))
    assertFalse(DailyAgroAutoPublisher.matchesSlotText(afternoonTitle, "", PeakHourSlot.NOON))

    val noonTitle = "Conseil du midi — Manioc"
    assertTrue(DailyAgroAutoPublisher.matchesSlotText(noonTitle, "", PeakHourSlot.NOON))
    assertFalse(DailyAgroAutoPublisher.matchesSlotText(noonTitle, "", PeakHourSlot.AFTERNOON))
  }
}
