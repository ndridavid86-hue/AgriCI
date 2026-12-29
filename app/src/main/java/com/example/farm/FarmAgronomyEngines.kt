package com.example.farm

import com.example.weather.resolveAgroZone
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ---- 1. GPS Geodesic Calculations (Area, Perimeter, Centroid) ----

private const val EARTH_RADIUS_M = 6_371_000.0

fun haversineMeters(a: GeoPointData, b: GeoPointData): Double {
  val dLat = (b.lat - a.lat) * PI / 180.0
  val dLon = (b.lon - a.lon) * PI / 180.0
  val lat1 = a.lat * PI / 180.0
  val lat2 = b.lat * PI / 180.0
  val h = sin(dLat / 2.0) * sin(dLat / 2.0) +
    cos(lat1) * cos(lat2) * sin(dLon / 2.0) * sin(dLon / 2.0)
  return 2.0 * EARTH_RADIUS_M * atan2(sqrt(h), sqrt((1.0 - h).coerceAtLeast(0.0)))
}

fun polygonCentroid(points: List<GeoPointData>): GeoPointData {
  if (points.isEmpty()) return GeoPointData(0.0, 0.0)
  val lat = points.map { it.lat }.average()
  val lon = points.map { it.lon }.average()
  return GeoPointData(lat, lon)
}

fun computePolygonPerimeterMeters(points: List<GeoPointData>): Double {
  if (points.size < 2) return 0.0
  var sum = 0.0
  for (i in points.indices) {
    val next = points[(i + 1) % points.size]
    if (points.size == 2 && i == 1) break
    sum += haversineMeters(points[i], next)
  }
  return sum
}

/**
 * Local equirectangular projection + Shoelace formula (accurate to <0.5% for farm parcels).
 */
fun computePolygonAreaSqMeters(points: List<GeoPointData>): Double {
  if (points.size < 3) return 0.0
  val refLatRad = points.map { it.lat }.average() * PI / 180.0
  val metersPerDegLat = 111_132.92
  val metersPerDegLon = 111_412.84 * cos(refLatRad)
  val refLat = points.first().lat
  val refLon = points.first().lon

  var area2 = 0.0
  for (i in points.indices) {
    val p1 = points[i]
    val p2 = points[(i + 1) % points.size]
    val x1 = (p1.lon - refLon) * metersPerDegLon
    val y1 = (p1.lat - refLat) * metersPerDegLat
    val x2 = (p2.lon - refLon) * metersPerDegLon
    val y2 = (p2.lat - refLat) * metersPerDegLat
    area2 += (x1 * y2) - (x2 * y1)
  }
  return abs(area2) / 2.0
}

fun formatAreaLabel(areaSqMeters: Double): String {
  val ha = areaSqMeters / 10_000.0
  return if (ha >= 0.5) {
    String.format(Locale.FRENCH, "%.2f ha (%.0f m²)", ha, areaSqMeters)
  } else {
    String.format(Locale.FRENCH, "%.0f m² (%.3f ha)", areaSqMeters, ha)
  }
}

// ---- 2. Exact Input Estimator (Semences, Engrais, Phytos, Eau) ----

data class ParcelInputEstimate(
  val areaHa: Double,
  val seedSummary: String,
  val npkKg: Double,
  val npkBags50kg: Double,
  val ureaKg: Double,
  val ureaBags50kg: Double,
  val organicMatterTons: Double,
  val milkTinsPerPlantHint: String,
  val phytoSolutionLiters: Double,
  val sprayers15L: Int,
  val waterLitersPerDay: Double,
  val waterM3PerWeek: Double,
  val adviceNote: String,
)

fun estimateParcelInputs(crop: String, areaSqMeters: Double): ParcelInputEstimate {
  val areaHa = (areaSqMeters / 10_000.0).coerceAtLeast(0.01)
  val norm = crop.lowercase(Locale.FRENCH)

  data class CropSpec(
    val seedLabel: String,
    val npkPerHa: Double,
    val ureaPerHa: Double,
    val organicTPerHa: Double,
    val milkTinHint: String,
    val sprayLPerHa: Double,
    val waterMmPerDay: Double,
    val note: String,
  )

  val spec = when {
    "tomate" in norm || "poivron" in norm || "piment" in norm || "aubergine" in norm -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.0f", (350 * areaHa).coerceAtLeast(5.0))} g de semences",
      npkPerHa = 300.0, ureaPerHa = 150.0, organicTPerHa = 15.0,
      milkTinHint = "≈ 1 boîte de lait concentré de NPK pour 15 à 20 pieds (à 10 cm du collet)",
      sprayLPerHa = 400.0, waterMmPerDay = 5.0,
      note = "Fractionnez en fumure de fond puis 2 apports de couverture ; arrosez au pied.",
    )
    "gombo" in norm || "haricot" in norm -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.1f", (8.0 * areaHa).coerceAtLeast(0.2))} kg de semences",
      npkPerHa = 200.0, ureaPerHa = 100.0, organicTPerHa = 10.0,
      milkTinHint = "≈ 1 poignée d'engrais pour 6 à 8 pieds sur sol humide",
      sprayLPerHa = 300.0, waterMmPerDay = 4.5,
      note = "Privilégiez le paillage et un désherbage précoce autour des poquets.",
    )
    "manioc" in norm || "igname" in norm -> CropSpec(
      seedLabel = "${(10_000 * areaHa).roundToInt()} boutures / semenceaux",
      npkPerHa = 150.0, ureaPerHa = 50.0, organicTPerHa = 10.0,
      milkTinHint = "≈ 15 g/butte en couronne à 15 cm de la tige",
      sprayLPerHa = 200.0, waterMmPerDay = 3.0,
      note = "Apport de matière organique bien décomposée pour de gros tubercules.",
    )
    "maïs" in norm || "mais" in norm -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.1f", (20.0 * areaHa).coerceAtLeast(0.5))} kg de semences",
      npkPerHa = 250.0, ureaPerHa = 150.0, organicTPerHa = 5.0,
      milkTinHint = "≈ 1 boîte de lait d'urée pour 25 à 30 pieds à 4 semaines",
      sprayLPerHa = 250.0, waterMmPerDay = 4.0,
      note = "NPK au semis ou 10 JAL, urée à la montée en tige / floraison.",
    )
    "arachide" in norm -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.1f", (75.0 * areaHa).coerceAtLeast(1.0))} kg de graines",
      npkPerHa = 100.0, ureaPerHa = 0.0, organicTPerHa = 4.0,
      milkTinHint = "Peu d'azote nécessaire (fixe l'azote naturellement) — privilégiez phosphore/potasse",
      sprayLPerHa = 200.0, waterMmPerDay = 3.5,
      note = "Excellente tête de rotation pour enrichir le sol en azote.",
    )
    "gingembre" in norm -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.0f", (1500.0 * areaHa).coerceAtLeast(20.0))} kg de rhizomes",
      npkPerHa = 300.0, ureaPerHa = 120.0, organicTPerHa = 20.0,
      milkTinHint = "Fractionnez en 3 apports + paillage épais obligatoire",
      sprayLPerHa = 300.0, waterMmPerDay = 5.0,
      note = "Drainage indispensable sur billons pour prévenir la pourriture.",
    )
    "banane" in norm || "papaye" in norm -> CropSpec(
      seedLabel = "${(1600 * areaHa).roundToInt()} rejets / plants",
      npkPerHa = 350.0, ureaPerHa = 200.0, organicTPerHa = 15.0,
      milkTinHint = "≈ 1 boîte de lait de NPK par pied tous les 2–3 mois en saison des pluies",
      sprayLPerHa = 400.0, waterMmPerDay = 5.5,
      note = "Tuteurez contre les rafales et entretenez le paillage autour du pied.",
    )
    "cacao" in norm || "café" in norm || "hévéa" in norm || "anacarde" in norm -> CropSpec(
      seedLabel = "${(1100 * areaHa).roundToInt()} plants certifiés",
      npkPerHa = 200.0, ureaPerHa = 100.0, organicTPerHa = 8.0,
      milkTinHint = "≈ 1 boîte de lait d'engrais en couronne à l'aplomb de la frondaison",
      sprayLPerHa = 350.0, waterMmPerDay = 4.0,
      note = "Respectez les 2 apports annuels au début des pluies.",
    )
    "laitue" in norm || "épinard" in norm || "corète" in norm || "oseille" in norm || "persil" in norm || "céleri" in norm || "menthe" in norm || "basilic" in norm || "chou" in norm || "ciboule" in norm -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.0f", (1200 * areaHa).coerceAtLeast(15.0))} g de semences",
      npkPerHa = 200.0, ureaPerHa = 120.0, organicTPerHa = 15.0,
      milkTinHint = "≈ 15 g/m² en engrais de couverture après arrosage",
      sprayLPerHa = 300.0, waterMmPerDay = 6.0,
      note = "Cultures feuilles exigeantes en eau fraîche : arrosez tôt matin et soir.",
    )
    else -> CropSpec(
      seedLabel = "${String.format(Locale.FRENCH, "%.1f", (4.0 * areaHa).coerceAtLeast(0.2))} kg de semences",
      npkPerHa = 220.0, ureaPerHa = 100.0, organicTPerHa = 12.0,
      milkTinHint = "≈ 1 boîte de lait de NPK pour 15 à 20 poquets (sol humide)",
      sprayLPerHa = 300.0, waterMmPerDay = 4.5,
      note = "Adaptez selon le diagnostic de fertilité du sol et les pluies.",
    )
  }

  val npkKg = spec.npkPerHa * areaHa
  val ureaKg = spec.ureaPerHa * areaHa
  val waterLPerDay = areaSqMeters.coerceAtLeast(100.0) * spec.waterMmPerDay // 1 mm on 1 m² = 1 L
  val sprayL = spec.sprayLPerHa * areaHa

  return ParcelInputEstimate(
    areaHa = areaHa,
    seedSummary = spec.seedLabel,
    npkKg = npkKg,
    npkBags50kg = npkKg / 50.0,
    ureaKg = ureaKg,
    ureaBags50kg = ureaKg / 50.0,
    organicMatterTons = spec.organicTPerHa * areaHa,
    milkTinsPerPlantHint = spec.milkTinHint,
    phytoSolutionLiters = sprayL,
    sprayers15L = kotlin.math.ceil(sprayL / 15.0).toInt().coerceAtLeast(1),
    waterLitersPerDay = waterLPerDay,
    waterM3PerWeek = (waterLPerDay * 7.0) / 1000.0,
    adviceNote = spec.note,
  )
}

// ---- 3. Seasonal Profitable Crop Rotation Advisor ----

data class RotationRecommendation(
  val crop: String,
  val family: String,
  val profitabilityLabel: String,
  val reason: String,
)

private fun botanicalFamily(crop: String): String {
  val n = crop.lowercase(Locale.FRENCH)
  return when {
    "tomate" in n || "piment" in n || "poivron" in n || "aubergine" in n -> "Solanacées"
    "gombo" in n || "oseille" in n -> "Malvacées"
    "concombre" in n || "pastèque" in n || "melon" in n || "courgette" in n || "courge" in n -> "Cucurbitacées"
    "haricot" in n || "arachide" in n -> "Fabacées"
    "chou" in n || "navet" in n || "radis" in n -> "Brassicacées"
    "oignon" in n || "ciboule" in n || "poireau" in n -> "Alliacées"
    "carotte" in n || "persil" in n || "céleri" in n -> "Apiacées"
    "maïs" in n || "riz" in n -> "Poacées"
    "manioc" in n || "igname" in n -> "Tubercules"
    else -> "Autre"
  }
}

fun recommendRotations(
  previousCrop: String,
  latitude: Double,
  month1to12: Int = Calendar.getInstance().get(Calendar.MONTH) + 1,
): List<RotationRecommendation> {
  val zone = resolveAgroZone(latitude)
  val prevFamily = botanicalFamily(previousCrop)
  val isDrySeason = month1to12 in listOf(12, 1, 2, 3)

  val candidates = when (zone) {
    "Nord savanicole" -> if (isDrySeason) {
      listOf(
        RotationRecommendation("Oignon", "Alliacées", "Rentabilité élevée", "Très adapté à la saison sèche avec irrigation et bonne conservation."),
        RotationRecommendation("Arachide", "Fabacées", "Rentabilité solide", "Fixe l'azote et prépare le sol pour la prochaine campagne."),
        RotationRecommendation("Tomate", "Solanacées", "Rentabilité élevée", "Forte demande en saison sèche avec moins de pression fongique."),
        RotationRecommendation("Laitue", "Astéracées", "Cycle court rentable", "Revenu rapide sous ombrière avec arrosage matin/soir."),
      )
    } else {
      listOf(
        RotationRecommendation("Maïs", "Poacées", "Rentabilité régulière", "Idéal pendant la saison unique des pluies du Nord."),
        RotationRecommendation("Arachide", "Fabacées", "Rentabilité solide", "Enrichit naturellement le sol après les céréales."),
        RotationRecommendation("Gombo", "Malvacées", "Rentabilité stable", "Bonne résistance à la chaleur et forte demande locale."),
        RotationRecommendation("Igname", "Tubercules", "Forte valeur marchande", "Très rentable sur buttes bien préparées."),
      )
    }
    "Centre / Zone de transition" -> if (isDrySeason) {
      listOf(
        RotationRecommendation("Haricot vert", "Fabacées", "Rentabilité élevée", "Régénère le sol en azote et cycle court très demandé."),
        RotationRecommendation("Concombre", "Cucurbitacées", "Rentabilité rapide", "Récolte dès 45 jours avec forte marge en saison sèche."),
        RotationRecommendation("Ciboule", "Alliacées", "Revenu régulier", "Culture compacte très rentable sur marchés urbains."),
        RotationRecommendation("Pastèque", "Cucurbitacées", "Forte marge", "Excellente valorisation du soleil en saison sèche irriguée."),
      )
    } else {
      listOf(
        RotationRecommendation("Gombo", "Malvacées", "Rentabilité stable", "Bonne tolérance à l'alternance pluie/soleil."),
        RotationRecommendation("Manioc", "Tubercules", "Sécurité financière", "Valorise bien les pluies intermédiaires."),
        RotationRecommendation("Arachide", "Fabacées", "Améliorant + rentable", "Coupe le cycle des maladies des solanacées."),
        RotationRecommendation("Maïs", "Poacées", "Rentabilité régulière", "Débouché garanti en grain ou épis frais."),
      )
    }
    else -> if (isDrySeason) {
      listOf(
        RotationRecommendation("Concombre", "Cucurbitacées", "Rentabilité élevée", "Moins de mildiou qu'en grande saison des pluies."),
        RotationRecommendation("Piment", "Solanacées", "Forte valeur", "Bon prix sur les marchés d'Abidjan et San-Pédro."),
        RotationRecommendation("Corète (kplala)", "Malvacées", "Revenu rapide", "Coupes multiples très rentables en maraîchage périurbain."),
        RotationRecommendation("Haricot vert", "Fabacées", "Rentabilité + fertilité", "Fixe l'azote après tomate, aubergine ou maïs."),
      )
    } else {
      listOf(
        RotationRecommendation("Gingembre", "Autre", "Très forte marge", "Apprécie l'humidité du Sud sur billons bien drainés."),
        RotationRecommendation("Aubergine africaine", "Solanacées", "Rentabilité solide", "Bonne tenue face aux pluies avec drainage correct."),
        RotationRecommendation("Feuilles d'épinard (amarante)", "Autre", "Cycle express (30 j)", "Rotation ultra-rapide et revenu immédiat."),
        RotationRecommendation("Banane", "Autre", "Revenu durable", "Bien valorisée dans la zone forestière humide."),
      )
    }
  }

  // Strictly prioritize different botanical families to break pest & disease cycles
  return candidates.sortedByDescending { it.family != prevFamily && !it.crop.equals(previousCrop, ignoreCase = true) }
}

// ---- 4. Custom Cultural Calendar Generator ----

data class CulturalCalendarTask(
  val id: String,
  val dayOffset: Int,
  val dueDateIso: String,
  val title: String,
  val description: String,
  val activityType: String,
)

fun generateCulturalCalendar(crop: String, sowingDateIso: String): List<CulturalCalendarTask> {
  val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  val baseDate = runCatching { fmt.parse(sowingDateIso) }.getOrNull() ?: Date()
  fun offsetDate(days: Int): String {
    val c = Calendar.getInstance()
    c.time = baseDate
    c.add(Calendar.DAY_OF_YEAR, days)
    return fmt.format(c.time)
  }

  val n = crop.lowercase(Locale.FRENCH)
  val cycleDays = when {
    "radis" in n || "épinard" in n || "laitue" in n || "corète" in n -> 35
    "concombre" in n || "courgette" in n || "haricot" in n -> 55
    "gombo" in n || "tomate" in n || "poivron" in n || "pastèque" in n || "melon" in n -> 85
    "maïs" in n || "arachide" in n || "carotte" in n || "oignon" in n -> 100
    "gingembre" in n || "igname" in n || "manioc" in n -> 240
    else -> 90
  }

  val needsTransplant = "tomate" in n || "piment" in n || "poivron" in n || "aubergine" in n || "chou" in n || "oignon" in n || "laitue" in n

  return buildList {
    add(CulturalCalendarTask("prep", -7, offsetDate(-7), "Préparation du sol et fumure de fond", "Labourez, confections de planches/billons et incorporez du compost bien décomposé.", "fertilisation"))
    add(CulturalCalendarTask("sow", 0, offsetDate(0), "Semis / mise en place ($crop)", "Utilisez des semences saines et arrosez légèrement pour favoriser la levée.", "semis"))
    if (needsTransplant) {
      add(CulturalCalendarTask("transplant", 21, offsetDate(21), "Repiquage en fin d'après-midi", "Repiquez après 16 h 30, espacez correctement les lignes et paillez légèrement.", "repiquage"))
    }
    add(CulturalCalendarTask("weed1", (cycleDays * 0.2).roundToInt(), offsetDate((cycleDays * 0.2).roundToInt()), "1er sarclage / binage", "Éliminez les mauvaises herbes et aérez la surface du sol.", "sarclage"))
    add(CulturalCalendarTask("fert1", (cycleDays * 0.3).roundToInt(), offsetDate((cycleDays * 0.3).roundToInt()), "Engrais de couverture", "Appliquez NPK/urée sur sol humide à distance du collet.", "fertilisation"))
    add(CulturalCalendarTask("phyto", (cycleDays * 0.4).roundToInt(), offsetDate((cycleDays * 0.4).roundToInt()), "Surveillance et soin préventif", "Inspectez le dessous des feuilles (pucerons, acariens, mildiou). Traitez hors pluie/vent.", "traitement_phyto"))
    add(CulturalCalendarTask("fert2", (cycleDays * 0.55).roundToInt(), offsetDate((cycleDays * 0.55).roundToInt()), "2e apport (floraison / grossissement)", "Renforcez la nutrition pour le rendement et la qualité commerciale.", "fertilisation"))
    add(CulturalCalendarTask("preharvest", (cycleDays - 7).coerceAtLeast(10), offsetDate((cycleDays - 7).coerceAtLeast(10)), "Contrôle délai avant récolte (DAR)", "Vérifiez qu'aucun traitement récent ne contrevient au délai avant récolte.", "controle_qualite"))
    add(CulturalCalendarTask("harvest", cycleDays, offsetDate(cycleDays), "Début de récolte & allotissement", "Récoltez tôt le matin, triez par calibre et attribuez un numéro de lot.", "recolte"))
  }
}

// ---- 5. Certification & Export Readiness Score ----

data class CertificationReadiness(
  val scorePct: Int,
  val label: String,
  val checks: List<Pair<String, Boolean>>,
)

fun computeCertificationReadiness(logs: List<TraceabilityLog>): CertificationReadiness {
  val hasSowing = logs.any { it.activityType in listOf("semis", "repiquage") }
  val hasInputRecords = logs.any { it.activityType in listOf("fertilisation", "traitement_phyto") && it.productName.isNotBlank() }
  val hasLotNumbers = logs.any { it.lotNumber.isNotBlank() }
  val hasPhytoPhi = logs.none { it.activityType == "traitement_phyto" && it.phiDays <= 0 } && logs.any { it.activityType == "traitement_phyto" || it.activityType == "recolte" }
  val hasOperator = logs.any { it.operatorName.isNotBlank() }
  val hasQualityCheck = logs.any { it.activityType in listOf("controle_qualite", "stockage") }

  val checks = listOf(
    "Traçabilité du semis / repiquage" to hasSowing,
    "Intrants et doses documentés" to hasInputRecords,
    "Numéros de lot attribués" to hasLotNumbers,
    "Délai avant récolte (DAR) renseigné" to hasPhytoPhi,
    "Nom de l'opérateur consigné" to hasOperator,
    "Contrôle qualité / stockage noté" to hasQualityCheck,
  )
  val passed = checks.count { it.second }
  val pct = (passed * 100) / checks.size
  val label = when {
    pct >= 83 -> "Prêt pour certification / export"
    pct >= 50 -> "Bonne progression"
    else -> "Dossier à compléter"
  }
  return CertificationReadiness(pct, label, checks)
}

// ---- 6. Finance Profitability Engine ----

data class GroupProfitability(
  val groupName: String,
  val expensesFcfa: Long,
  val revenuesFcfa: Long,
) {
  val netProfitFcfa: Long get() = revenuesFcfa - expensesFcfa
  val marginPct: Int get() = if (revenuesFcfa > 0) ((netProfitFcfa * 100) / revenuesFcfa).toInt() else 0
}

data class FinanceSummary(
  val totalExpensesFcfa: Long,
  val totalRevenuesFcfa: Long,
  val netProfitFcfa: Long,
  val roiPct: Int,
  val byParcel: List<GroupProfitability>,
  val byCycle: List<GroupProfitability>,
  val expensesByCategory: List<Pair<String, Long>>,
)

fun computeFinanceSummary(entries: List<FarmFinanceEntry>): FinanceSummary {
  val expenses = entries.filter { it.entryType == "depense" }
  val revenues = entries.filter { it.entryType == "revenu" }
  val totalExp = expenses.sumOf { it.amountFcfa }
  val totalRev = revenues.sumOf { it.amountFcfa }
  val net = totalRev - totalExp
  val roi = if (totalExp > 0L) ((net * 100L) / totalExp).toInt() else 0

  val byParcel = entries
    .groupBy { it.parcelName.ifBlank { "Exploitation générale" } }
    .map { (name, items) ->
      GroupProfitability(
        groupName = name,
        expensesFcfa = items.filter { it.entryType == "depense" }.sumOf { it.amountFcfa },
        revenuesFcfa = items.filter { it.entryType == "revenu" }.sumOf { it.amountFcfa },
      )
    }
    .sortedByDescending { it.netProfitFcfa }

  val byCycle = entries
    .groupBy { it.cycleLabel.ifBlank { it.cropTag.ifBlank { "Cycle non précisé" } } }
    .map { (name, items) ->
      GroupProfitability(
        groupName = name,
        expensesFcfa = items.filter { it.entryType == "depense" }.sumOf { it.amountFcfa },
        revenuesFcfa = items.filter { it.entryType == "revenu" }.sumOf { it.amountFcfa },
      )
    }
    .sortedByDescending { it.netProfitFcfa }

  val expByCat = expenses
    .groupBy { it.category }
    .map { (k, v) -> k to v.sumOf { it.amountFcfa } }
    .sortedByDescending { it.second }

  return FinanceSummary(
    totalExpensesFcfa = totalExp,
    totalRevenuesFcfa = totalRev,
    netProfitFcfa = net,
    roiPct = roi,
    byParcel = byParcel,
    byCycle = byCycle,
    expensesByCategory = expByCat,
  )
}

// ---- 7. Trust & Anti-Scam Scoring ----

data class TrustScoreSummary(
  val targetUserId: String,
  val averageRating: Double,
  val reviewCount: Int,
  val badgeLabel: String,
  val isReliable: Boolean,
)

fun computeTrustScore(
  targetUserId: String,
  reviews: List<UserReview>,
  isVerified: Boolean = false,
): TrustScoreSummary {
  val mine = reviews.filter { it.targetUserId == targetUserId }
  val count = mine.size
  val avg = if (count == 0) 0.0 else mine.map { it.rating }.average()
  val label = when {
    count == 0 -> "Nouveau membre"
    avg >= 4.2 && count >= 2 -> "Fiable"
    avg >= 3.0 -> "Correct"
    else -> "Vigilance"
  }
  return TrustScoreSummary(
    targetUserId = targetUserId,
    averageRating = avg,
    reviewCount = count,
    badgeLabel = label,
    isReliable = label == "Fiable",
  )
}

// ---- 8. Role-Adapted Dashboard Configuration ----

enum class RoleArchetype(
  val badgeTitle: String,
  val subtitle: String,
  val primaryActions: List<String>,
) {
  AGRICULTEUR(
    badgeTitle = "Espace Producteur",
    subtitle = "Pilotez vos parcelles GPS, la météo locale, les conseils agricoles et votre rentabilité.",
    primaryActions = listOf("advice_prices", "gps_parcels", "weather", "finance", "traceability", "calculators"),
  ),
  ACHETEUR(
    badgeTitle = "Espace Acheteur & Grossiste",
    subtitle = "Sourcez des lots vérifiés, suivez les conseils agricoles et sécurisez vos achats.",
    primaryActions = listOf("advice_prices", "members_trust", "experts", "weather"),
  ),
  FOURNISSEUR(
    badgeTitle = "Espace Fournisseur d'intrants",
    subtitle = "Suivez la demande B2B, prescrivez les bonnes doses et accompagnez les producteurs.",
    primaryActions = listOf("calculators", "members_trust", "advice_prices", "experts"),
  ),
  AGRONOME(
    badgeTitle = "Espace Conseiller agricole & Expert",
    subtitle = "Pilotez vos diagnostics terrain, alertes sanitaires, conseils et audits de traçabilité.",
    primaryActions = listOf("experts", "advice_prices", "weather", "traceability", "gps_parcels"),
  ),
}

fun resolveRoleArchetype(role: String): RoleArchetype {
  val r = role.lowercase(Locale.FRENCH)
  return when {
    "acheteur" in r || "grossiste" in r || "commerçant" in r || "commercant" in r || "consommateur" in r -> RoleArchetype.ACHETEUR
    "vendeur de produits" in r || "fournisseur" in r || "intrant" in r || "semence" in r -> RoleArchetype.FOURNISSEUR
    "formateur" in r || "technicien" in r || "agronome" in r || "conseiller" in r || "expert" in r -> RoleArchetype.AGRONOME
    else -> RoleArchetype.AGRICULTEUR
  }
}

fun todayIsoDate(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
