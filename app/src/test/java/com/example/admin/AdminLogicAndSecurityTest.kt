package com.example.admin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminLogicAndSecurityTest {

  @Test
  fun accessPolicy_deniesOrdinaryUserAndUnverifiedSpoof() {
    val ordinary = AdminAccessPolicy.evaluate("agriculteur@gmail.com", true)
    assertTrue(ordinary is AdminAccessDecision.Denied)

    val unverifiedSpoof = AdminAccessPolicy.evaluate("ndridavid86@gmail.com", false)
    assertTrue(unverifiedSpoof is AdminAccessDecision.Denied)

    val missingEmail = AdminAccessPolicy.evaluate(null, true)
    assertTrue(missingEmail is AdminAccessDecision.Denied)

    val validAdmin = AdminAccessPolicy.evaluate("ndridavid86@gmail.com", true)
    assertEquals(AdminAccessDecision.Allowed, validAdmin)
  }

  @Test
  fun passcodeHasher_saltsAndNeverExposesPlaintext() {
    val secret = "AgriCI_Test!2026"
    val hashed1 = AdminPasscodeHasher.hash(secret)
    val hashed2 = AdminPasscodeHasher.hash(secret)

    assertNotEquals(secret, hashed1.hashBase64)
    assertNotEquals(hashed1.saltBase64, hashed2.saltBase64)
    assertNotEquals(hashed1.hashBase64, hashed2.hashBase64)
    assertTrue(AdminPasscodeHasher.verify(secret, hashed1.saltBase64, hashed1.hashBase64))
    assertFalse(AdminPasscodeHasher.verify("MauvaisMotDePasse", hashed1.saltBase64, hashed1.hashBase64))
  }

  @Test
  fun auditLogPayload_capturesAllSensitiveFields() {
    val payload = buildAuditLogPayload(
      actorUid = "admin_1",
      actorEmail = "ndridavid86@gmail.com",
      action = "suspend_user",
      targetType = "user",
      targetId = "user_42",
      summary = "Suspension pour tentative d'arnaque",
    )
    assertEquals("admin_1", payload["actorUid"])
    assertEquals("suspend_user", payload["action"])
    assertEquals("user_42", payload["targetId"])
    assertEquals("Suspension pour tentative d'arnaque", payload["summary"])
  }

  @Test
  fun csvImport_validatesLinesAndDetectsStaleAndAbnormalPrices() {
    val csv = """
      culture,marche,region,prix_fcfa,unite,date,source
      Tomate,Adjamé,Abidjan,600,kg,2026-12-24,Terrain
      Tomate,Bouaké,Bouaké,abc,kg,2026-12-24,Terrain
      Gombo,Daloa,Daloa,500,kg,24/12/2026,Terrain
      Gombo,Man,Man,450,kg
    """.trimIndent()

    val res = MarketPriceCsvParser.parse(csv)
    assertEquals(1, res.validRows.size)
    assertEquals(3, res.errors.size)

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val today = sdf.format(Date())
    val prices = listOf(
      MarketPriceEntry(id = "p1", cropTag = "Tomate", market = "Adjamé", region = "Abidjan", priceFcfa = 500, unit = "kg", recordedDateIso = today, source = "Terrain"),
      MarketPriceEntry(id = "p2", cropTag = "Tomate", market = "Cocody", region = "Abidjan", priceFcfa = 550, unit = "kg", recordedDateIso = today, source = "Terrain"),
      MarketPriceEntry(id = "p3", cropTag = "Tomate", market = "Bouaké", region = "Bouaké", priceFcfa = 1500, unit = "kg", recordedDateIso = "2020-01-01", source = "Archive"),
    )
    val anomalies = MarketPriceCsvParser.detectAnomalies(prices, stalePriceDays = 7, anomalyPct = 40)
    assertTrue(anomalies["p3"]?.isStale == true)
    assertTrue(anomalies["p3"]?.isAbnormal == true)
    assertFalse(anomalies.containsKey("p1"))
  }

  @Test
  fun csvExporter_preventsFormulaInjection() {
    assertEquals("'=SUM(A1:A2)", AdminCsvExporter.escapeCell("=SUM(A1:A2)"))
    assertEquals("'+cmd", AdminCsvExporter.escapeCell("+cmd"))
    val csv = AdminCsvExporter.buildStatsCsv(10, 8, 3, 25000L, listOf("=Malveillant" to 4, "Tomate" to 9))
    assertTrue(csv.contains("'=Malveillant,4"))
    assertTrue(csv.contains("Tomate,9"))
  }

  @Test
  fun backupSerializer_roundTripsAndVerifiesRestorability() {
    val samplePrices = listOf(
      MarketPriceEntry(id = "p1", cropTag = "Gombo", market = "Adjamé", region = "Abidjan", priceFcfa = 600, unit = "kg", recordedDateIso = "2026-12-24", source = "Terrain"),
      MarketPriceEntry(id = "p2", cropTag = "Piment", market = "Korhogo", region = "Korhogo", priceFcfa = 1200, unit = "kg", recordedDateIso = "2026-12-24", source = "Terrain"),
    )
    val json = AdminBackupSerializer.serialize(
      prices = samplePrices,
      contentsCount = 4,
      manualsCount = 2,
      notificationsCount = 3,
      settings = AdminGlobalSettings(stalePriceDays = 10, priceAnomalyPct = 50, backupDailyEnabled = true),
    )

    val preview = AdminBackupSerializer.parseAndVerify(json)
    assertTrue(preview.isValid)
    assertEquals(2, preview.payload?.prices?.size)
    assertEquals(10, preview.payload?.stalePriceDays)
    assertEquals(50, preview.payload?.priceAnomalyPct)
    assertEquals("Gombo", preview.payload?.prices?.first()?.cropTag)

    val broken = AdminBackupSerializer.parseAndVerify("{broken-json")
    assertFalse(broken.isValid)
  }

  @Test
  fun navigationContainsAll12RequiredSections() {
    assertEquals(
      listOf(
        "Accueil",
        "Utilisateurs",
        "Contenus",
        "Prix",
        "Annonces",
        "Assistance",
        "Météo",
        "Notifications",
        "Boutique",
        "Statistiques",
        "Paramètres",
        "Journal",
      ),
      AdminSection.entries.map { it.label },
    )
  }

  @Test
  fun deterministicMarketPriceId_matchesFirestoreValidIdRules() {
    val id1 = buildDeterministicMarketPriceId("Aubergine africaine (N'drowa)", "Adjamé / Gouro", "sac 50kg")
    val id2 = buildDeterministicMarketPriceId("Aubergine africaine (N'drowa)", "Adjamé / Gouro", "sac 50kg")
    assertEquals(id1, id2)
    assertTrue(id1.length in 1..128)
    assertTrue(id1.matches(Regex("^[a-zA-Z0-9_\\-]+$")))

    val accented = buildDeterministicMarketPriceId("Maïs égrené", "San-Pédro", "kg")
    assertTrue(accented.startsWith("ai_mais_egrene_san_pedro_kg"))
    assertTrue(accented.matches(Regex("^[a-zA-Z0-9_\\-]+$")))
  }
}
