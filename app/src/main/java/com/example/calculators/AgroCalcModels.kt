package com.example.calculators

import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class AreaUnit(val label: String, val toSquareMeters: Double) {
  HECTARE("ha", 10_000.0),
  ARE("a", 100.0),
  M2("m²", 1.0),
}

enum class FieldShape(val label: String) {
  RECTANGLE("Rectangle / Carré"),
  TRIANGLE_BH("Triangle (B × H)"),
  TRIANGLE_3_SIDES("Triangle (3 côtés)"),
  TRAPEZOID("Trapèze"),
  CIRCLE("Cercle"),
  PARALLELOGRAM("Parallélogramme"),
  QUAD_DIAGONAL("4 côtés + diagonale"),
  IRREGULAR_GPS("GPS (toute forme)"),
  IRREGULAR_XY("Points X/Y (libre)"),
}

data class Point2D(val x: Double, val y: Double)

data class GpsCorner(val latitude: Double, val longitude: Double)

data class AreaResult(
  val areaM2: Double,
  val perimeterM: Double? = null,
  val localPoints: List<Point2D> = emptyList(),
  val error: String? = null,
)

enum class GranularDoseUnit(val label: String) {
  KG_PER_HA("kg / ha"),
  G_PER_M2("g / m²"),
  G_PER_PLANT("g / plant"),
}

enum class LiquidDoseUnit(val label: String) {
  L_PER_HA("L / ha"),
  ML_PER_HA("mL / ha"),
  ML_PER_L_WATER("mL / L d'eau"),
  ML_PER_SPRAYER("mL / pulv."),
}

enum class PhytoGranularDoseUnit(val label: String) {
  KG_PER_HA("kg / ha"),
  G_PER_HA("g / ha"),
  G_PER_100L("g / 100 L"),
  G_PER_SPRAYER("g / pulv."),
}

data class GranularFertilizerResult(
  val totalKg: Double,
  val totalGrams: Double,
  val bagsNeeded: Int,
  val bagWeightKg: Double,
  val remainderKg: Double,
  val perApplicationKg: Double,
  val estimatedCostFcfa: Double?,
)

data class LiquidInputResult(
  val totalProductL: Double,
  val totalProductMl: Double,
  val containersNeeded: Int,
  val containerSizeL: Double,
  val totalWaterL: Double,
  val sprayersTotalExact: Double,
  val fullSprayers: Int,
  val lastSprayerWaterL: Double,
  val dosePerFullSprayerMl: Double,
  val dosePerLastSprayerMl: Double,
  val estimatedCostFcfa: Double?,
)

data class PhytoGranularResult(
  val totalProductG: Double,
  val totalProductKg: Double,
  val packsNeeded: Int,
  val packSizeG: Double,
  val totalWaterL: Double,
  val sprayersTotalExact: Double,
  val fullSprayers: Int,
  val lastSprayerWaterL: Double,
  val dosePerFullSprayerG: Double,
  val dosePerLastSprayerG: Double,
  val estimatedCostFcfa: Double?,
)

data class SprayerCalcResult(
  val totalWaterL: Double,
  val exactSprayers: Double,
  val fullSprayers: Int,
  val lastSprayerWaterL: Double,
  val totalPassages: Int,
  val areaPerSprayerM2: Double,
  val estimatedMinutes: Int,
  val totalProductAmount: Double?,
)

object AgroCalcMath {

  fun parseDouble(raw: String): Double? {
    val normalized = raw.trim().replace(" ", "").replace(',', '.')
    if (normalized.isEmpty()) return null
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
  }

  fun toSquareMeters(value: Double, unit: AreaUnit): Double =
    (value.coerceAtLeast(0.0)) * unit.toSquareMeters

  fun formatFr(value: Double, decimals: Int = 2): String =
    String.format(Locale.FRENCH, "%.${decimals}f", value)

  fun formatAreaSummary(areaM2: Double): String {
    val ha = areaM2 / 10_000.0
    val ares = areaM2 / 100.0
    return "${formatFr(areaM2, if (areaM2 >= 100) 0 else 1)} m²  •  ${formatFr(ares, 2)} a  •  ${formatFr(ha, 4)} ha"
  }

  fun formatFcfaDouble(amount: Double): String {
    val rounded = amount.roundToInt().toString()
    val sb = StringBuilder()
    var count = 0
    for (i in rounded.length - 1 downTo 0) {
      sb.append(rounded[i])
      count++
      if (count % 3 == 0 && i != 0) sb.append(' ')
    }
    return "${sb.reverse()} FCFA"
  }

  // ---- Shape Area Calculations ----

  fun rectangle(lengthM: Double, widthM: Double): AreaResult {
    if (lengthM <= 0 || widthM <= 0) return AreaResult(0.0, error = "Saisissez une longueur et une largeur positives.")
    val pts = listOf(Point2D(0.0, 0.0), Point2D(lengthM, 0.0), Point2D(lengthM, widthM), Point2D(0.0, widthM))
    return AreaResult(areaM2 = lengthM * widthM, perimeterM = 2.0 * (lengthM + widthM), localPoints = pts)
  }

  fun triangleBaseHeight(baseM: Double, heightM: Double): AreaResult {
    if (baseM <= 0 || heightM <= 0) return AreaResult(0.0, error = "Saisissez une base et une hauteur positives.")
    val pts = listOf(Point2D(0.0, 0.0), Point2D(baseM, 0.0), Point2D(baseM * 0.5, heightM))
    val side = hypot(baseM * 0.5, heightM)
    return AreaResult(areaM2 = (baseM * heightM) / 2.0, perimeterM = baseM + 2 * side, localPoints = pts)
  }

  fun triangleThreeSides(a: Double, b: Double, c: Double): AreaResult {
    if (a <= 0 || b <= 0 || c <= 0) return AreaResult(0.0, error = "Les 3 côtés doivent être positifs.")
    if (a + b <= c || a + c <= b || b + c <= a) {
      return AreaResult(0.0, error = "Ces 3 longueurs ne peuvent pas former un triangle (la somme de 2 côtés doit dépasser le 3e).")
    }
    val s = (a + b + c) / 2.0
    val area = sqrt((s * (s - a) * (s - b) * (s - c)).coerceAtLeast(0.0))
    // Place A(0,0), B(c,0), C(x,y)
    val x = (a * a - b * b + c * c) / (2.0 * c)
    val y = sqrt((a * a - x * x).coerceAtLeast(0.0))
    return AreaResult(areaM2 = area, perimeterM = a + b + c, localPoints = listOf(Point2D(0.0, 0.0), Point2D(c, 0.0), Point2D(x, y)))
  }

  fun trapezoid(bigBaseM: Double, smallBaseM: Double, heightM: Double): AreaResult {
    if (bigBaseM <= 0 || smallBaseM < 0 || heightM <= 0) {
      return AreaResult(0.0, error = "Saisissez des bases valides et une hauteur positive.")
    }
    val offset = (bigBaseM - smallBaseM) / 2.0
    val pts = listOf(
      Point2D(0.0, 0.0),
      Point2D(bigBaseM, 0.0),
      Point2D(bigBaseM - offset, heightM),
      Point2D(offset, heightM),
    )
    val side = hypot(abs(offset), heightM)
    return AreaResult(
      areaM2 = ((bigBaseM + smallBaseM) / 2.0) * heightM,
      perimeterM = bigBaseM + smallBaseM + 2.0 * side,
      localPoints = pts,
    )
  }

  fun circle(radiusM: Double): AreaResult {
    if (radiusM <= 0) return AreaResult(0.0, error = "Saisissez un rayon positif.")
    val pts = (0 until 32).map { i ->
      val angle = 2.0 * PI * i / 32.0
      Point2D(radiusM * cos(angle), radiusM * kotlin.math.sin(angle))
    }
    return AreaResult(areaM2 = PI * radiusM * radiusM, perimeterM = 2.0 * PI * radiusM, localPoints = pts)
  }

  fun parallelogram(baseM: Double, heightM: Double, sideM: Double?): AreaResult {
    if (baseM <= 0 || heightM <= 0) return AreaResult(0.0, error = "Saisissez une base et une hauteur positives.")
    val skew = if (sideM != null && sideM > heightM) {
      sqrt((sideM * sideM - heightM * heightM).coerceAtLeast(0.0))
    } else {
      heightM * 0.35
    }
    val pts = listOf(
      Point2D(0.0, 0.0),
      Point2D(baseM, 0.0),
      Point2D(baseM + skew, heightM),
      Point2D(skew, heightM),
    )
    val effectiveSide = sideM?.takeIf { it >= heightM } ?: hypot(skew, heightM)
    return AreaResult(areaM2 = baseM * heightM, perimeterM = 2.0 * (baseM + effectiveSide), localPoints = pts)
  }

  /** Irregular quadrilateral split into two triangles (a,b,diag) and (c,d,diag). */
  fun quadWithDiagonal(a: Double, b: Double, c: Double, d: Double, diag: Double): AreaResult {
    if (a <= 0 || b <= 0 || c <= 0 || d <= 0 || diag <= 0) {
      return AreaResult(0.0, error = "Saisissez les 4 côtés et la diagonale (tous positifs).")
    }
    val t1 = triangleThreeSides(a, b, diag)
    if (t1.error != null) return AreaResult(0.0, error = "Triangle 1 (côtés A, B et diagonale) invalide.")
    val t2 = triangleThreeSides(c, d, diag)
    if (t2.error != null) return AreaResult(0.0, error = "Triangle 2 (côtés C, D et diagonale) invalide.")

    // Reconstruct polygon vertices placing diag along X-axis: P0(0,0), P2(diag,0)
    val x1 = (a * a - b * b + diag * diag) / (2.0 * diag)
    val y1 = sqrt((a * a - x1 * x1).coerceAtLeast(0.0))
    val x3 = (d * d - c * c + diag * diag) / (2.0 * diag)
    val y3 = -sqrt((d * d - x3 * x3).coerceAtLeast(0.0))
    val pts = listOf(Point2D(0.0, 0.0), Point2D(x1, y1), Point2D(diag, 0.0), Point2D(x3, y3))

    return AreaResult(
      areaM2 = t1.areaM2 + t2.areaM2,
      perimeterM = a + b + c + d,
      localPoints = pts,
    )
  }

  fun polygonXY(points: List<Point2D>): AreaResult {
    if (points.size < 3) return AreaResult(0.0, localPoints = points, error = "Ajoutez au moins 3 sommets.")
    var area2 = 0.0
    var perim = 0.0
    for (i in points.indices) {
      val p1 = points[i]
      val p2 = points[(i + 1) % points.size]
      area2 += (p1.x * p2.y) - (p2.x * p1.y)
      perim += hypot(p2.x - p1.x, p2.y - p1.y)
    }
    return AreaResult(areaM2 = abs(area2) / 2.0, perimeterM = perim, localPoints = points)
  }

  fun polygonGps(corners: List<GpsCorner>): AreaResult {
    if (corners.size < 3) {
      return AreaResult(0.0, error = "Ajoutez au moins 3 coins GPS pour calculer la surface.")
    }
    val earthRadiusM = 6_371_000.0
    val refLat = corners.map { it.latitude }.average()
    val refLon = corners.map { it.longitude }.average()
    val refLatRad = Math.toRadians(refLat)
    val localPts = corners.map { c ->
      val x = Math.toRadians(c.longitude - refLon) * earthRadiusM * cos(refLatRad)
      val y = Math.toRadians(c.latitude - refLat) * earthRadiusM
      Point2D(x, y)
    }
    return polygonXY(localPts)
  }

  // ---- Fertilizer & Phytosanitary Calculations ----

  fun calculateGranularFertilizer(
    areaM2: Double,
    doseValue: Double,
    doseUnit: GranularDoseUnit,
    plantCount: Double?,
    bagWeightKg: Double,
    applicationsCount: Int,
    bagPriceFcfa: Double?,
  ): GranularFertilizerResult? {
    if (areaM2 <= 0 || doseValue <= 0 || bagWeightKg <= 0) return null
    val areaHa = areaM2 / 10_000.0
    val totalKg = when (doseUnit) {
      GranularDoseUnit.KG_PER_HA -> doseValue * areaHa
      GranularDoseUnit.G_PER_M2 -> (doseValue * areaM2) / 1000.0
      GranularDoseUnit.G_PER_PLANT -> {
        val count = plantCount?.takeIf { it > 0 } ?: return null
        (doseValue * count) / 1000.0
      }
    }
    val bagsFloat = totalKg / bagWeightKg
    val bagsNeeded = kotlin.math.ceil(bagsFloat - 1e-9).toInt().coerceAtLeast(1)
    val remainderKg = (bagsNeeded * bagWeightKg - totalKg).coerceAtLeast(0.0)
    val apps = applicationsCount.coerceAtLeast(1)
    val cost = bagPriceFcfa?.takeIf { it > 0 }?.let { it * bagsNeeded }
    return GranularFertilizerResult(
      totalKg = totalKg,
      totalGrams = totalKg * 1000.0,
      bagsNeeded = bagsNeeded,
      bagWeightKg = bagWeightKg,
      remainderKg = remainderKg,
      perApplicationKg = totalKg / apps,
      estimatedCostFcfa = cost,
    )
  }

  fun calculateLiquidInput(
    areaM2: Double,
    doseValue: Double,
    doseUnit: LiquidDoseUnit,
    waterPerHaL: Double,
    sprayerCapacityL: Double,
    containerSizeL: Double,
    containerPriceFcfa: Double?,
  ): LiquidInputResult? {
    if (areaM2 <= 0 || doseValue <= 0 || waterPerHaL <= 0 || sprayerCapacityL <= 0 || containerSizeL <= 0) {
      return null
    }
    val areaHa = areaM2 / 10_000.0
    val totalWaterL = waterPerHaL * areaHa
    val sprayersExact = totalWaterL / sprayerCapacityL
    val fullSprayers = kotlin.math.floor(sprayersExact + 1e-9).toInt()
    val remainderWaterL = (totalWaterL - fullSprayers * sprayerCapacityL).coerceAtLeast(0.0)
    val lastSprayerL = if (remainderWaterL > 0.05) remainderWaterL else 0.0

    val totalProductMl = when (doseUnit) {
      LiquidDoseUnit.L_PER_HA -> doseValue * 1000.0 * areaHa
      LiquidDoseUnit.ML_PER_HA -> doseValue * areaHa
      LiquidDoseUnit.ML_PER_L_WATER -> doseValue * totalWaterL
      LiquidDoseUnit.ML_PER_SPRAYER -> doseValue * sprayersExact
    }
    val totalProductL = totalProductMl / 1000.0
    val dosePerLiterMl = if (totalWaterL > 0) totalProductMl / totalWaterL else 0.0
    val dosePerFullMl = dosePerLiterMl * sprayerCapacityL
    val dosePerLastMl = dosePerLiterMl * lastSprayerL
    val containersNeeded = kotlin.math.ceil((totalProductL / containerSizeL) - 1e-9).toInt().coerceAtLeast(1)
    val cost = containerPriceFcfa?.takeIf { it > 0 }?.let { it * containersNeeded }

    return LiquidInputResult(
      totalProductL = totalProductL,
      totalProductMl = totalProductMl,
      containersNeeded = containersNeeded,
      containerSizeL = containerSizeL,
      totalWaterL = totalWaterL,
      sprayersTotalExact = sprayersExact,
      fullSprayers = fullSprayers,
      lastSprayerWaterL = lastSprayerL,
      dosePerFullSprayerMl = dosePerFullMl,
      dosePerLastSprayerMl = dosePerLastMl,
      estimatedCostFcfa = cost,
    )
  }

  fun calculatePhytoGranular(
    areaM2: Double,
    doseValue: Double,
    doseUnit: PhytoGranularDoseUnit,
    waterPerHaL: Double,
    sprayerCapacityL: Double,
    packSizeG: Double,
    packPriceFcfa: Double?,
  ): PhytoGranularResult? {
    if (areaM2 <= 0 || doseValue <= 0 || waterPerHaL <= 0 || sprayerCapacityL <= 0 || packSizeG <= 0) {
      return null
    }
    val areaHa = areaM2 / 10_000.0
    val totalWaterL = waterPerHaL * areaHa
    val sprayersExact = totalWaterL / sprayerCapacityL
    val fullSprayers = kotlin.math.floor(sprayersExact + 1e-9).toInt()
    val remainderWaterL = (totalWaterL - fullSprayers * sprayerCapacityL).coerceAtLeast(0.0)
    val lastSprayerL = if (remainderWaterL > 0.05) remainderWaterL else 0.0

    val totalProductG = when (doseUnit) {
      PhytoGranularDoseUnit.KG_PER_HA -> doseValue * 1000.0 * areaHa
      PhytoGranularDoseUnit.G_PER_HA -> doseValue * areaHa
      PhytoGranularDoseUnit.G_PER_100L -> (doseValue / 100.0) * totalWaterL
      PhytoGranularDoseUnit.G_PER_SPRAYER -> doseValue * sprayersExact
    }
    val dosePerLiterG = if (totalWaterL > 0) totalProductG / totalWaterL else 0.0
    val packsNeeded = kotlin.math.ceil((totalProductG / packSizeG) - 1e-9).toInt().coerceAtLeast(1)
    val cost = packPriceFcfa?.takeIf { it > 0 }?.let { it * packsNeeded }

    return PhytoGranularResult(
      totalProductG = totalProductG,
      totalProductKg = totalProductG / 1000.0,
      packsNeeded = packsNeeded,
      packSizeG = packSizeG,
      totalWaterL = totalWaterL,
      sprayersTotalExact = sprayersExact,
      fullSprayers = fullSprayers,
      lastSprayerWaterL = lastSprayerL,
      dosePerFullSprayerG = dosePerLiterG * sprayerCapacityL,
      dosePerLastSprayerG = dosePerLiterG * lastSprayerL,
      estimatedCostFcfa = cost,
    )
  }

  fun calculateSprayers(
    areaM2: Double,
    sprayerCapacityL: Double,
    byWaterPerHa: Boolean,
    waterPerHaOrAreaPerSprayerM2: Double,
    productDosePerSprayer: Double?,
  ): SprayerCalcResult? {
    if (areaM2 <= 0 || sprayerCapacityL <= 0 || waterPerHaOrAreaPerSprayerM2 <= 0) return null
    val areaHa = areaM2 / 10_000.0
    val totalWaterL: Double
    val exactSprayers: Double
    val areaPerSprayerM2: Double
    if (byWaterPerHa) {
      totalWaterL = waterPerHaOrAreaPerSprayerM2 * areaHa
      exactSprayers = totalWaterL / sprayerCapacityL
      areaPerSprayerM2 = if (waterPerHaOrAreaPerSprayerM2 > 0) {
        (sprayerCapacityL / waterPerHaOrAreaPerSprayerM2) * 10_000.0
      } else {
        0.0
      }
    } else {
      areaPerSprayerM2 = waterPerHaOrAreaPerSprayerM2
      exactSprayers = areaM2 / areaPerSprayerM2
      totalWaterL = exactSprayers * sprayerCapacityL
    }
    val fullSprayers = kotlin.math.floor(exactSprayers + 1e-9).toInt()
    val remainderL = (totalWaterL - fullSprayers * sprayerCapacityL).coerceAtLeast(0.0)
    val lastL = if (remainderL > 0.05) remainderL else 0.0
    val totalPassages = fullSprayers + if (lastL > 0.0) 1 else 0
    val totalProduct = productDosePerSprayer?.takeIf { it > 0 }?.let { it * exactSprayers }
    val estMinutes = (exactSprayers * 12.0).roundToInt().coerceAtLeast(1)

    return SprayerCalcResult(
      totalWaterL = totalWaterL,
      exactSprayers = exactSprayers,
      fullSprayers = fullSprayers,
      lastSprayerWaterL = lastL,
      totalPassages = totalPassages.coerceAtLeast(1),
      areaPerSprayerM2 = areaPerSprayerM2,
      estimatedMinutes = estMinutes,
      totalProductAmount = totalProduct,
    )
  }
}
