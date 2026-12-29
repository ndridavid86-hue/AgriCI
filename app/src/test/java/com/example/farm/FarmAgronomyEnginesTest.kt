package com.example.farm

import com.example.data.model.IvorianConstants
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FarmAgronomyEnginesTest {

  @Test
  fun polygonAreaAndPerimeter_squareParcelAround1Ha() {
    // Near Abidjan (lat ~ 5.36), ~100 m x ~100 m square
    val dLat = 100.0 / 111_132.92
    val dLon = 100.0 / (111_412.84 * kotlin.math.cos(Math.toRadians(5.36)))
    val square = listOf(
      GeoPointData(5.36, -4.00),
      GeoPointData(5.36 + dLat, -4.00),
      GeoPointData(5.36 + dLat, -4.00 + dLon),
      GeoPointData(5.36, -4.00 + dLon),
    )
    val area = computePolygonAreaSqMeters(square)
    val perimeter = computePolygonPerimeterMeters(square)
    assertTrue("Expected ~10000 m² but got $area", area in 9_800.0..10_200.0)
    assertTrue("Expected ~400 m perimeter but got $perimeter", perimeter in 390.0..410.0)
    assertTrue(formatAreaLabel(area).contains("ha"))
  }

  @Test
  fun estimateParcelInputs_returnsRealisticValues() {
    val est = estimateParcelInputs("Tomate", 10_000.0)
    assertEquals(1.0, est.areaHa, 0.01)
    assertEquals(300.0, est.npkKg, 0.1)
    assertEquals(150.0, est.ureaKg, 0.1)
    assertTrue(est.sprayers15L >= 26)
    assertTrue(est.waterLitersPerDay >= 40_000.0)
  }

  @Test
  fun recommendRotations_prioritizesDifferentBotanicalFamily() {
    val recs = recommendRotations("Tomate", latitude = 5.36, month1to12 = 1)
    assertTrue(recs.isNotEmpty())
    assertFalse(recs.first().crop.equals("Tomate", ignoreCase = true))
    assertFalse(recs.first().family == "Solanacées")
  }

  @Test
  fun generateCulturalCalendar_includesTransplantForSolanaceae() {
    val tasks = generateCulturalCalendar("Tomate", "2026-03-01")
    assertTrue(tasks.any { it.activityType == "semis" })
    assertTrue(tasks.any { it.activityType == "repiquage" })
    assertTrue(tasks.any { it.activityType == "recolte" })
  }

  @Test
  fun computeCertificationReadiness_scoresFullLogSetHigh() {
    val fullLogs = listOf(
      TraceabilityLog(activityType = "semis", operatorName = "Kouadio"),
      TraceabilityLog(activityType = "fertilisation", productName = "NPK 12-22-22", operatorName = "Kouadio"),
      TraceabilityLog(activityType = "traitement_phyto", productName = "Fongicide bio", phiDays = 7, operatorName = "Kouadio"),
      TraceabilityLog(activityType = "controle_qualite", lotNumber = "LOT-2026-01", operatorName = "Kouadio"),
      TraceabilityLog(activityType = "recolte", lotNumber = "LOT-2026-01", operatorName = "Kouadio"),
    )
    val readiness = computeCertificationReadiness(fullLogs)
    assertEquals(100, readiness.scorePct)
    assertTrue(readiness.label.contains("Prêt"))
  }

  @Test
  fun computeFinanceSummary_calculatesProfitRoiAndGroups() {
    val entries = listOf(
      FarmFinanceEntry(entryType = "depense", category = "intrants", amountFcfa = 100_000, parcelName = "Nord", cycleLabel = "Tomate 2026"),
      FarmFinanceEntry(entryType = "depense", category = "main_doeuvre", amountFcfa = 50_000, parcelName = "Nord", cycleLabel = "Tomate 2026"),
      FarmFinanceEntry(entryType = "revenu", category = "vente_recolte", amountFcfa = 300_000, parcelName = "Nord", cycleLabel = "Tomate 2026"),
    )
    val summary = computeFinanceSummary(entries)
    assertEquals(150_000L, summary.totalExpensesFcfa)
    assertEquals(300_000L, summary.totalRevenuesFcfa)
    assertEquals(150_000L, summary.netProfitFcfa)
    assertEquals(100, summary.roiPct)
    assertEquals(1, summary.byParcel.size)
    assertEquals(1, summary.byCycle.size)
  }

  @Test
  fun computeTrustScore_distinguishesReliableAndVigilance() {
    val good = listOf(
      UserReview(targetUserId = "u1", rating = 5),
      UserReview(targetUserId = "u1", rating = 4),
    )
    val goodSummary = computeTrustScore("u1", good, isVerified = false)
    assertEquals("Fiable", goodSummary.badgeLabel)
    assertTrue(goodSummary.isReliable)

    val bad = listOf(
      UserReview(targetUserId = "u2", rating = 1),
      UserReview(targetUserId = "u2", rating = 2),
    )
    val badSummary = computeTrustScore("u2", bad, isVerified = false)
    assertEquals("Vigilance", badSummary.badgeLabel)
    assertFalse(badSummary.isReliable)
  }

  @Test
  fun resolveRoleArchetype_mapsRolesCorrectly() {
    assertEquals(RoleArchetype.AGRICULTEUR, resolveRoleArchetype("Agriculteur / Planteur"))
    assertEquals(RoleArchetype.ACHETEUR, resolveRoleArchetype("Acheteur / Commerçant"))
    assertEquals(RoleArchetype.FOURNISSEUR, resolveRoleArchetype("Vendeur de produits phytosanitaires"))
    assertEquals(RoleArchetype.AGRONOME, resolveRoleArchetype("Technicien / Agronome / Formateur"))
  }

  @Test
  fun expertSpacePricingConstants_matchExactSpec() {
    assertEquals(25000, IvorianConstants.EXPERT_SPACE_PRICE_FCFA)
    assertTrue(IvorianConstants.EXPERT_SPACE_PRICE_DISPLAY.contains("25 000 FCFA"))
    assertEquals(30L, IvorianConstants.EXPERT_SPACE_DURATION_DAYS)
  }
}
