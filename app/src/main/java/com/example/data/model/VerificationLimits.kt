package com.example.data.model

import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val MAX_FREE_AI_DIAGNOSTICS_PER_DAY = 2
const val MAX_FREE_ACTIVE_B2B_LISTINGS = 2
const val VERIFICATION_WHATSAPP_NUMBER = "2250153317298"

enum class VerificationLimitReason {
  AI_DIAGNOSTIC,
  MARKETPLACE_B2B,
  WEATHER_FORECAST,
  PROFILE_REQUEST
}

fun todayIsoDate(nowMillis: Long = System.currentTimeMillis()): String {
  val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
  // Côte d'Ivoire (Africa/Abidjan) observes UTC+0 year-round.
  formatter.timeZone = TimeZone.getTimeZone("UTC")
  return formatter.format(Date(nowMillis))
}

fun effectiveDailyDiagnosticsCount(
  profile: UserProfile,
  today: String = todayIsoDate()
): Int {
  return if (profile.lastDiagnosticDate == today) {
    profile.dailyDiagnosticsCount.coerceAtLeast(0)
  } else {
    0
  }
}

fun remainingFreeDiagnostics(
  profile: UserProfile,
  today: String = todayIsoDate()
): Int {
  val used = effectiveDailyDiagnosticsCount(profile, today)
  return (MAX_FREE_AI_DIAGNOSTICS_PER_DAY - used).coerceAtLeast(0)
}

fun canRunAiDiagnostic(
  profile: UserProfile,
  isAdmin: Boolean,
  today: String = todayIsoDate(),
  nowMillis: Long = System.currentTimeMillis()
): Boolean {
  if (isAdmin || profile.isCurrentlyVerified(nowMillis)) return true
  return effectiveDailyDiagnosticsCount(profile, today) < MAX_FREE_AI_DIAGNOSTICS_PER_DAY
}

fun canCreateB2bListing(
  profile: UserProfile,
  isAdmin: Boolean,
  activeListingsCount: Int,
  nowMillis: Long = System.currentTimeMillis()
): Boolean {
  if (isAdmin || profile.isCurrentlyVerified(nowMillis)) return true
  return activeListingsCount < MAX_FREE_ACTIVE_B2B_LISTINGS
}

fun buildVerificationWhatsappUrl(
  fullName: String,
  role: String,
  email: String,
  city: String
): String {
  val safeName = fullName.trim().ifBlank { "Non renseigné" }
  val safeRole = role.trim().ifBlank { "Membre AgriIvoire" }
  val safeEmail = email.trim().ifBlank { "Non renseigné" }
  val safeCity = city.trim().ifBlank { "Non renseignée" }

  val message = buildString {
    append("Bonjour, je souhaite vérifier mon compte AgriIvoire.")
    append("\n\n")
    append("Nom : $safeName")
    append("\n")
    append("Rôle : $safeRole")
    append("\n")
    append("Email : $safeEmail")
    append("\n")
    append("Ville : $safeCity")
    append("\n\n")
    append("Paiement Wave (2 000 FCFA / mois) : ${IvorianConstants.WAVE_PAY_LINK_VERIFICATION}")
    append("\n")
    append("Lien Wave général : ${IvorianConstants.WAVE_PAY_LINK_BASE}")
    append("\n")
    append("Je joins la capture du dépôt Wave au ${IvorianConstants.WHATSAPP_ADMIN_SHORT}.")
  }
  val encoded = URLEncoder.encode(message, StandardCharsets.UTF_8.name())
    .replace("+", "%20")
  return "https://wa.me/$VERIFICATION_WHATSAPP_NUMBER?text=$encoded"
}
