package com.example.weather

import java.util.Locale
import kotlin.math.roundToInt

enum class AgroVerdict(val label: String) {
  FAVORABLE("Favorable"),
  PRUDENCE("Prudence"),
  DECONSEILLE("Déconseillé"),
}

enum class AgroTask(val label: String) {
  SEMER("Semer"),
  REPIQUER("Repiquer"),
  TRAITER("Traiter"),
  ARROSER("Arroser"),
  FERTILISER("Fertiliser"),
  RECOLTER("Récolter"),
}

enum class WeatherAlertKind(val label: String) {
  HEAVY_RAIN("Forte pluie"),
  FLOOD_RISK("Risque d'inondation"),
  STRONG_WIND("Vent violent"),
  DRY_SPELL("Période sèche"),
  DROUGHT_RISK("Risque de sécheresse"),
}

data class AgroDecision(
  val task: AgroTask,
  val verdict: AgroVerdict,
  val reason: String,
)

data class WeatherAlertItem(
  val kind: WeatherAlertKind,
  val title: String,
  val message: String,
  val isSevere: Boolean,
)

data class WeatherPlot(
  val id: String,
  val name: String,
  val cityName: String,
  val region: String,
  val latitude: Double,
  val longitude: Double,
  val crop: String,
)

data class AgroWeatherThresholds(
  val rainProb6hThresholdPct: Int = 50,
  val maxSprayWindKmh: Double = 15.0,
  val skipIrrigationRainMm: Double = 10.0,
  val cautionFertilizerRainMm: Double = 30.0,
  val heavyRainAlertMm: Double = 30.0,
  val strongWindAlertKmh: Double = 35.0,
  val drySpellDays: Int = 5,
  val minSowingSoilMoisture: Double = 0.18,
  val cropAdviceNotes: Map<String, String> = defaultCropAdviceNotes(),
)

fun defaultCropAdviceNotes(): Map<String, String> = mapOf(
  "Aubergine africaine" to "Surveillez les acariens en temps sec et drainez bien les planches pendant les fortes pluies.",
  "Gombo" to "Évitez l'excès d'eau au semis et arrosez régulièrement pendant la floraison en saison sèche.",
  "Piment" to "Maintenez un sol frais mais bien drainé pour éviter la chute des fleurs.",
  "Tomate" to "Arrosez au pied sans mouiller le feuillage pour limiter le mildiou.",
  "Feuilles d'épinard (amarante)" to "Gardez le sol humide avec un paillage léger ; récoltez tôt le matin quand il fait frais.",
  "Chou pommé" to "Évitez les fortes pluies au repiquage et surveillez la pourriture du cœur en période humide.",
  "Oseille (dah)" to "Culture résistante : évitez l'eau stagnante et arrosez modérément par temps chaud et sec.",
  "Concombre" to "Arrosez au pied sans mouiller les feuilles pour prévenir l'oïdium et le mildiou.",
  "Corète (kplala)" to "Apprécie la chaleur humide : arrosez régulièrement en saison sèche pour des feuilles tendres.",
  "Feuilles de patate douce" to "Plantez sur billons en saison des pluies pour un bon drainage et un feuillage vigoureux.",
  "Laitue" to "Privilégiez l'ombrière par forte chaleur et arrosez tôt le matin pour éviter la montée en graines.",
  "Oignon" to "Sol bien drainé indispensable ; réduisez l'arrosage avant récolte pour une meilleure conservation.",
  "Ciboule" to "Sol léger et frais sans engorgement ; arrosez le matin en période sèche.",
  "Poivron" to "Protégez les plants du vent fort et maintenez une humidité régulière pendant la nouaison.",
  "Aubergine violette" to "Tuteurez si le vent souffle fort et évitez de mouiller les feuilles en fin de journée.",
  "Carotte" to "Semis en sol fin et frais : évitez les fortes pluies qui tassent la terre et freinent la levée.",
  "Pastèque" to "Besoin de soleil et de sol drainé ; évitez l'excès d'eau en fin de cycle pour garder le sucre.",
  "Courgette" to "Arrosez régulièrement au pied sans mouiller le feuillage ; récoltez fréquemment.",
  "Haricot vert" to "Évitez les semis en sol détrempé et surveillez la rouille par forte humidité.",
  "Persil" to "Paillez légèrement et maintenez le sol frais ; utilisez une ombrière en plein soleil.",
  "Céleri" to "Exige un sol constamment frais mais non inondé ; arrosez tôt le matin en saison sèche.",
  "Courge" to "Prévoyez de l'espace et un bon drainage ; limitez les arrosages foliaires en temps humide.",
  "Menthe" to "Préférez un emplacement mi-ombragé et un sol frais avec des arrosages réguliers.",
  "Melon" to "Évitez l'humidité excessive sur les feuilles et réduisez l'eau à l'approche de la maturité.",
  "Navet" to "Arrosez régulièrement pour éviter les racines creuses ou fibreuses en période sèche.",
  "Radis" to "Arrosage régulier et léger pour une croissance rapide sans goût trop piquant.",
  "Betterave" to "Sol ameubli et fraîcheur constante ; évitez les à-coups d'arrosage qui fendent les racines.",
  "Poireau" to "Buttez légèrement après les pluies et maintenez le sol frais sans eau stagnante.",
  "Basilic africain" to "Arrosez le matin sans noyer les racines ; pincez les fleurs pour prolonger la récolte de feuilles.",
  "Chou chinois (pak-choï)" to "Arrosez régulièrement au pied ; protégez du soleil brûlant avec une légère ombrière.",
  "Cacao" to "Évitez les traitements fongicides juste avant la pluie et assurez le drainage contre la pourriture brune.",
  "Hévéa" to "Saignée plus délicate par forte pluie : attendez le ressuyage de l'écorce.",
  "Anacarde" to "Pendant la floraison et la récolte, protégez les noix de l'humidité et séchez rapidement au soleil.",
  "Maraîchage" to "Paillez les planches en période sèche et arrosez tôt le matin.",
  "Maïs" to "Semis conseillé dès que les pluies sont régulières et que le sol est bien humide.",
  "Riz" to "Bonne humidité du sol indispensable à la levée et au tallage.",
  "Manioc" to "Évitez l'engorgement des buttes en saison des pluies pour protéger les racines.",
  "Gingembre" to "Préférez les billons bien drainés et évitez l'eau stagnante après forte pluie.",
  "Arachide" to "Évitez les fortes pluies à la récolte et séchez rapidement les gousses pour limiter les moisissures.",
  "Igname" to "Surveillez le drainage des buttes en forte pluie et paillez pour garder la fraîcheur du sol en saison sèche.",
  "Papaye" to "Craignant l'eau stagnante et le vent fort : drainez bien et protégez les plants contre les rafales.",
  "Banane" to "Assurez un drainage efficace, tuteurez contre les vents violents et arrosez régulièrement en saison sèche.",
)

const val MAX_ADVICE_CACHE_AGE_MILLIS = 24L * 60L * 60L * 1000L

fun isForecastFreshForAdvice(fetchedAtMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
  if (fetchedAtMillis <= 0L) return false
  val age = (nowMillis - fetchedAtMillis).coerceAtLeast(0L)
  return age <= MAX_ADVICE_CACHE_AGE_MILLIS
}

fun resolveAgroZone(latitude: Double): String = when {
  latitude >= 8.3 -> "Nord savanicole"
  latitude >= 6.5 -> "Centre / Zone de transition"
  else -> "Sud forestier"
}

fun buildAgroDecisions(
  report: WeatherReport,
  crop: String,
  thresholds: AgroWeatherThresholds = AgroWeatherThresholds(),
): List<AgroDecision> {
  val zone = resolveAgroZone(report.latitude)
  val next6h = report.hourly.take(6)
  val maxRainProb6h = next6h.maxOfOrNull { it.rainProbPct } ?: report.todayRainProbMaxPct
  val sumRain6h = next6h.sumOf { it.precipMm }
  val maxWind6h = maxOf(report.windKmh, next6h.maxOfOrNull { it.windKmh } ?: report.windKmh)
  val todayRainMm = report.todayRainSumMm.coerceAtLeast(report.precipMm)
  val next3DaysRainMm = report.daily.take(3).sumOf { it.precipSumMm }
  val soilMoisture = report.soilMoistureM3
  val cropNote = thresholds.cropAdviceNotes[crop]
    ?: thresholds.cropAdviceNotes.entries.firstOrNull { it.key.equals(crop, ignoreCase = true) }?.value

  // 1. TRAITEMENT
  val sprayDecision = when {
    maxRainProb6h >= thresholds.rainProb6hThresholdPct || sumRain6h >= 1.0 -> AgroDecision(
      task = AgroTask.TRAITER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Pluie probable dans les 6 h ($maxRainProb6h %, ${formatMm(sumRain6h)}) : risque de lessivage du produit.",
    )
    maxWind6h > thresholds.maxSprayWindKmh -> AgroDecision(
      task = AgroTask.TRAITER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Vent supérieur à ${thresholds.maxSprayWindKmh.roundToInt()} km/h (${maxWind6h.roundToInt()} km/h) : risque de dérive.",
    )
    maxWind6h >= (thresholds.maxSprayWindKmh - 3.0) || maxRainProb6h >= (thresholds.rainProb6hThresholdPct - 15) -> AgroDecision(
      task = AgroTask.TRAITER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Conditions limites (vent ${maxWind6h.roundToInt()} km/h, pluie $maxRainProb6h % dans 6 h). Traitez tôt si l'air est calme.",
    )
    else -> AgroDecision(
      task = AgroTask.TRAITER,
      verdict = AgroVerdict.FAVORABLE,
      reason = "Air calme (${maxWind6h.roundToInt()} km/h) et faible risque de pluie dans les 6 h ($maxRainProb6h %).",
    )
  }

  // 2. ARROSAGE
  val irrigationDecision = when {
    todayRainMm >= thresholds.skipIrrigationRainMm -> AgroDecision(
      task = AgroTask.ARROSER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Reportez l'arrosage : ${formatMm(todayRainMm)} de pluie prévus aujourd'hui (seuil ${formatMm(thresholds.skipIrrigationRainMm)}).",
    )
    todayRainMm >= 4.0 -> AgroDecision(
      task = AgroTask.ARROSER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Pluie modérée attendue (${formatMm(todayRainMm)}). Réduisez la dose et vérifiez le sol avant d'arroser.",
    )
    soilMoisture != null && soilMoisture < thresholds.minSowingSoilMoisture -> AgroDecision(
      task = AgroTask.ARROSER,
      verdict = AgroVerdict.FAVORABLE,
      reason = "Sol sec (${(soilMoisture * 100).roundToInt()} %) et peu de pluie (${formatMm(todayRainMm)}). Arrosez tôt le matin.",
    )
    else -> AgroDecision(
      task = AgroTask.ARROSER,
      verdict = AgroVerdict.FAVORABLE,
      reason = "Faible pluie (${formatMm(todayRainMm)}). Arrosez selon les besoins de la parcelle.",
    )
  }

  // 3. ENGRAIS / FERTILISATION
  val fertilizerDecision = when {
    todayRainMm >= thresholds.cautionFertilizerRainMm -> AgroDecision(
      task = AgroTask.FERTILISER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Forte pluie prévue (${formatMm(todayRainMm)}, seuil ${formatMm(thresholds.cautionFertilizerRainMm)}) : risque de lessivage de l'engrais. Fractionnez ou reportez.",
    )
    soilMoisture != null && soilMoisture < 0.12 && todayRainMm < 2.0 -> AgroDecision(
      task = AgroTask.FERTILISER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Sol très sec (${(soilMoisture * 100).roundToInt()} %) : attendez une petite pluie ou arrosez pour éviter les brûlures.",
    )
    else -> AgroDecision(
      task = AgroTask.FERTILISER,
      verdict = AgroVerdict.FAVORABLE,
      reason = "Conditions adaptées pour un apport modéré sans forte pluie (${formatMm(todayRainMm)}).",
    )
  }

  // 4. SEMIS (culture + zone + humidité du sol + pluies des 3 prochains jours)
  val cropLabel = crop.ifBlank { "votre culture" }
  val minNext3DaysRain = when (zone) {
    "Nord savanicole" -> 12.0
    "Centre / Zone de transition" -> 10.0
    else -> 8.0
  }
  val sowingDecision = when {
    todayRainMm >= thresholds.cautionFertilizerRainMm -> AgroDecision(
      task = AgroTask.SEMER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Forte pluie prévue (${formatMm(todayRainMm)}) : risque d'entraînement des semences en zone $zone.",
    )
    soilMoisture != null && soilMoisture >= thresholds.minSowingSoilMoisture && next3DaysRainMm >= minNext3DaysRain -> AgroDecision(
      task = AgroTask.SEMER,
      verdict = AgroVerdict.FAVORABLE,
      reason = buildString {
        append("Bonne fenêtre pour $cropLabel ($zone) : sol humide (${(soilMoisture * 100).roundToInt()} %) et ${formatMm(next3DaysRainMm)} attendus sur 3 jours.")
        if (!cropNote.isNullOrBlank()) append(" $cropNote")
      },
    )
    next3DaysRainMm >= minNext3DaysRain && (soilMoisture == null || soilMoisture >= 0.14) -> AgroDecision(
      task = AgroTask.SEMER,
      verdict = AgroVerdict.FAVORABLE,
      reason = buildString {
        append("Pluies favorables pour $cropLabel ($zone) : ${formatMm(next3DaysRainMm)} prévus sur 3 jours.")
        if (!cropNote.isNullOrBlank()) append(" $cropNote")
      },
    )
    next3DaysRainMm < 3.0 && (soilMoisture == null || soilMoisture < thresholds.minSowingSoilMoisture) -> AgroDecision(
      task = AgroTask.SEMER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Sol trop sec et pluies insuffisantes sur 3 jours (${formatMm(next3DaysRainMm)}) pour $cropLabel ($zone), sauf avec irrigation.",
    )
    else -> AgroDecision(
      task = AgroTask.SEMER,
      verdict = AgroVerdict.PRUDENCE,
      reason = buildString {
        append("Humidité moyenne pour $cropLabel ($zone) : ${formatMm(next3DaysRainMm)} attendus sur 3 jours.")
        if (!cropNote.isNullOrBlank()) append(" $cropNote")
      },
    )
  }

  // 5. RÉCOLTE
  val isStormCode = report.weatherCode in listOf(95, 96, 99)
  val harvestDecision = when {
    isStormCode || todayRainMm >= 15.0 -> AgroDecision(
      task = AgroTask.RECOLTER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Pluie abondante (${formatMm(todayRainMm)}) ou orage : risque de pertes et de séchage difficile.",
    )
    todayRainMm >= 2.0 || report.humidityPct >= 86 -> AgroDecision(
      task = AgroTask.RECOLTER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Air très humide (${report.humidityPct} %) ou petite pluie (${formatMm(todayRainMm)}). Protégez rapidement la récolte.",
    )
    else -> AgroDecision(
      task = AgroTask.RECOLTER,
      verdict = AgroVerdict.FAVORABLE,
      reason = "Temps sec (${formatMm(todayRainMm)}) et bonne ventilation : idéal pour récolter et sécher.",
    )
  }

  // 4b. REPIQUAGE
  val transplantingDecision = when {
    report.currentTempC >= 33.5 || (report.uvIndex ?: 0.0) >= 9.0 -> AgroDecision(
      task = AgroTask.REPIQUER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Forte chaleur (${report.currentTempC.roundToInt()} °C). Repiquez exclusivement après 16 h 30 avec ombrière et arrosage au pied.",
    )
    isStormCode || todayRainMm >= thresholds.heavyRainAlertMm -> AgroDecision(
      task = AgroTask.REPIQUER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Risque de forte pluie ou orage (${formatMm(todayRainMm)}) : les jeunes plants risquent d'être déracinés ou asphyxiés.",
    )
    maxWind6h > thresholds.strongWindAlertKmh -> AgroDecision(
      task = AgroTask.REPIQUER,
      verdict = AgroVerdict.DECONSEILLE,
      reason = "Vent fort (${maxWind6h.roundToInt()} km/h) : risque de dessèchement rapide des plantules.",
    )
    (soilMoisture == null || soilMoisture >= 0.16) && report.humidityPct >= 55 -> AgroDecision(
      task = AgroTask.REPIQUER,
      verdict = AgroVerdict.FAVORABLE,
      reason = "Conditions douces pour repiquer $cropLabel en fin d'après-midi (humidité ${report.humidityPct} %).",
    )
    else -> AgroDecision(
      task = AgroTask.REPIQUER,
      verdict = AgroVerdict.PRUDENCE,
      reason = "Air ou sol un peu sec : arrosez bien la planche avant et juste après le repiquage de $cropLabel.",
    )
  }

  return listOf(sprayDecision, irrigationDecision, fertilizerDecision, sowingDecision, transplantingDecision, harvestDecision)
}

fun buildOverallVerdict(decisions: List<AgroDecision>): Pair<AgroVerdict, String> {
  val spray = decisions.firstOrNull { it.task == AgroTask.TRAITER }
  val discouragedCount = decisions.count { it.verdict == AgroVerdict.DECONSEILLE }
  val cautionCount = decisions.count { it.verdict == AgroVerdict.PRUDENCE }
  return when {
    discouragedCount >= 2 || (spray != null && spray.verdict == AgroVerdict.DECONSEILLE && discouragedCount >= 1) -> {
      val firstReason = decisions.firstOrNull { it.verdict == AgroVerdict.DECONSEILLE }?.reason
        ?: "Plusieurs travaux sont déconseillés aujourd'hui."
      AgroVerdict.DECONSEILLE to firstReason
    }
    discouragedCount == 1 || cautionCount >= 2 -> {
      val firstReason = decisions.firstOrNull { it.verdict == AgroVerdict.DECONSEILLE || it.verdict == AgroVerdict.PRUDENCE }?.reason
        ?: "Adaptez vos travaux aux conditions météo."
      AgroVerdict.PRUDENCE to firstReason
    }
    else -> {
      AgroVerdict.FAVORABLE to "Les conditions du jour sont globales favorables pour la plupart des travaux au champ."
    }
  }
}

fun buildWeatherAlerts(
  report: WeatherReport,
  thresholds: AgroWeatherThresholds = AgroWeatherThresholds(),
): List<WeatherAlertItem> {
  val alerts = mutableListOf<WeatherAlertItem>()

  // Forte pluie
  val peakRainMm = maxOf(
    report.todayRainSumMm,
    report.daily.take(2).maxOfOrNull { it.precipSumMm } ?: 0.0,
  )
  if (peakRainMm >= thresholds.heavyRainAlertMm) {
    alerts.add(
      WeatherAlertItem(
        kind = WeatherAlertKind.HEAVY_RAIN,
        title = "Alerte forte pluie",
        message = "Cumul élevé prévu (${formatMm(peakRainMm)}). Protégez les pépinières, débouchez les drains et reportez l'engrais.",
        isSevere = true,
      )
    )
  }

  // Vent violent
  val peakWindKmh = maxOf(
    report.windGustKmh,
    report.daily.take(2).maxOfOrNull { it.windMaxKmh } ?: 0.0,
  )
  if (peakWindKmh >= thresholds.strongWindAlertKmh) {
    alerts.add(
      WeatherAlertItem(
        kind = WeatherAlertKind.STRONG_WIND,
        title = "Alerte vent violent",
        message = "Rafales jusqu'à ${peakWindKmh.roundToInt()} km/h. Évitez tout traitement et tuteurez les jeunes plants.",
        isSevere = true,
      )
    )
  }

  // Période sèche
  val lookDays = thresholds.drySpellDays.coerceIn(2, 7)
  val dryWindow = report.daily.take(lookDays)
  if (dryWindow.size >= lookDays && dryWindow.all { it.precipSumMm < 2.0 }) {
    alerts.add(
      WeatherAlertItem(
        kind = WeatherAlertKind.DRY_SPELL,
        title = "Alerte période sèche",
        message = "Moins de 2 mm de pluie par jour prévus sur les $lookDays prochains jours. Paillez et anticipez l'arrosage.",
        isSevere = false,
      )
    )
  }

  // Risque d'inondation (cumul 3 jours élevé ou pluie extrême sur sol saturé)
  val rain3Days = report.daily.take(3).sumOf { it.precipSumMm }
  val saturatedSoil = report.soilMoistureM3 != null && report.soilMoistureM3 >= 0.38
  if (rain3Days >= 70.0 || (peakRainMm >= 45.0 && saturatedSoil)) {
    alerts.add(
      WeatherAlertItem(
        kind = WeatherAlertKind.FLOOD_RISK,
        title = "Risque d'inondation",
        message = "Cumul très élevé sur 3 jours (${formatMm(rain3Days)}). Dégagez les canaux de drainage, surélevez les billons et mettez le matériel à l'abri.",
        isSevere = true,
      )
    )
  }

  // Risque de sécheresse prolongée (7 jours très secs + sol très sec)
  val rain7Days = report.daily.take(7).sumOf { it.precipSumMm }
  val veryDrySoil = report.soilMoistureM3 != null && report.soilMoistureM3 < 0.14
  if (report.daily.size >= 6 && rain7Days < 5.0 && (veryDrySoil || report.currentTempC >= 34.0)) {
    alerts.add(
      WeatherAlertItem(
        kind = WeatherAlertKind.DROUGHT_RISK,
        title = "Risque de sécheresse",
        message = "Cumul très faible sur 7 jours (${formatMm(rain7Days)}) et stress thermique. Renforcez le paillage, privilégiez le goutte-à-goutte et l'arrosage à l'aube.",
        isSevere = true,
      )
    )
  }

  return alerts
}

private fun formatMm(value: Double): String =
  String.format(Locale.FRENCH, "%.1f mm", value)
