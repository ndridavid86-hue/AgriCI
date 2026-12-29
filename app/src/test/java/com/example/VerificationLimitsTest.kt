package com.example

import com.example.data.model.IvorianConstants
import com.example.data.model.MAX_FREE_ACTIVE_B2B_LISTINGS
import com.example.data.model.MAX_FREE_AI_DIAGNOSTICS_PER_DAY
import com.example.data.model.UserProfile
import com.example.data.model.VERIFICATION_WHATSAPP_NUMBER
import com.example.data.model.buildVerificationWhatsappUrl
import com.example.data.model.canCreateB2bListing
import com.example.data.model.canRunAiDiagnostic
import com.example.data.model.effectiveDailyDiagnosticsCount
import com.example.data.model.formatRemainingCountdown
import com.example.data.model.generateReferralCode
import com.example.data.model.remainingFreeDiagnostics
import com.example.data.model.todayIsoDate
import com.google.firebase.Timestamp
import java.net.URLDecoder
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VerificationLimitsTest {

  @Test
  fun todayIsoDate_formatsUtcCorrectly() {
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
      set(2026, Calendar.DECEMBER, 29, 23, 59, 59)
      set(Calendar.MILLISECOND, 0)
    }
    assertEquals("2026-12-29", todayIsoDate(cal.timeInMillis))
  }

  @Test
  fun effectiveDailyDiagnosticsCount_resetsOnNewDate() {
    val profile = UserProfile(
      id = "u1",
      dailyDiagnosticsCount = 2,
      lastDiagnosticDate = "2026-12-28",
    )
    assertEquals(2, effectiveDailyDiagnosticsCount(profile, today = "2026-12-28"))
    assertEquals(0, effectiveDailyDiagnosticsCount(profile, today = "2026-12-29"))
  }

  @Test
  fun remainingFreeDiagnostics_andCanRunAiDiagnostic_enforceRules() {
    val today = "2026-12-29"
    val now = 1_798_502_400_000L

    val freshUser = UserProfile(id = "u1")
    assertEquals(MAX_FREE_AI_DIAGNOSTICS_PER_DAY, remainingFreeDiagnostics(freshUser, today))
    assertTrue(canRunAiDiagnostic(freshUser, isAdmin = false, today = today, nowMillis = now))

    val oneUsed = UserProfile(id = "u1", dailyDiagnosticsCount = 1, lastDiagnosticDate = today)
    assertEquals(1, remainingFreeDiagnostics(oneUsed, today))
    assertTrue(canRunAiDiagnostic(oneUsed, isAdmin = false, today = today, nowMillis = now))

    val limitReached = UserProfile(id = "u1", dailyDiagnosticsCount = 2, lastDiagnosticDate = today)
    assertEquals(0, remainingFreeDiagnostics(limitReached, today))
    assertFalse(canRunAiDiagnostic(limitReached, isAdmin = false, today = today, nowMillis = now))

    val verifiedAtLimit = limitReached.copy(
      verifiedAccount = true,
      verifiedUntil = Timestamp(Date(now + 86_400_000L)),
    )
    assertTrue(canRunAiDiagnostic(verifiedAtLimit, isAdmin = false, today = today, nowMillis = now))

    val adminAtLimit = limitReached.copy(verifiedAccount = false)
    assertTrue(canRunAiDiagnostic(adminAtLimit, isAdmin = true, today = today, nowMillis = now))
  }

  @Test
  fun canCreateB2bListing_enforcesFreeLimitOfTwoActiveListings() {
    val now = 1_798_502_400_000L
    val freeUser = UserProfile(id = "u1")

    assertTrue(canCreateB2bListing(freeUser, isAdmin = false, activeListingsCount = 0, nowMillis = now))
    assertTrue(canCreateB2bListing(freeUser, isAdmin = false, activeListingsCount = 1, nowMillis = now))
    assertFalse(
      canCreateB2bListing(
        freeUser,
        isAdmin = false,
        activeListingsCount = MAX_FREE_ACTIVE_B2B_LISTINGS,
        nowMillis = now,
      ),
    )

    val verifiedUser = freeUser.copy(
      verifiedAccount = true,
      verifiedUntil = Timestamp(Date(now + 86_400_000L)),
    )
    assertTrue(canCreateB2bListing(verifiedUser, isAdmin = false, activeListingsCount = 10, nowMillis = now))
    assertTrue(canCreateB2bListing(freeUser, isAdmin = true, activeListingsCount = 10, nowMillis = now))
  }

  @Test
  fun userProfile_isCurrentlyVerified_respectsTimestampAndFallback() {
    val now = 1_798_502_400_000L

    val futureTimestamp = UserProfile(
      id = "u1",
      verifiedAccount = true,
      verifiedUntil = Timestamp(Date(now + 60_000L)),
    )
    assertTrue(futureTimestamp.isCurrentlyVerified(now))

    val pastTimestamp = UserProfile(
      id = "u2",
      verifiedAccount = true,
      verifiedUntil = Timestamp(Date(now - 60_000L)),
    )
    assertFalse(pastTimestamp.isCurrentlyVerified(now))

    val fallbackMillisFuture = UserProfile(
      id = "u3",
      verifiedMember = true,
      verifiedUntilMillis = now + 60_000L,
    )
    assertTrue(fallbackMillisFuture.isCurrentlyVerified(now))

    val fallbackMillisPast = UserProfile(
      id = "u4",
      verifiedMember = true,
      verifiedUntilMillis = now - 60_000L,
    )
    assertFalse(fallbackMillisPast.isCurrentlyVerified(now))
  }

  @Test
  fun buildVerificationWhatsappUrl_encodesFieldsWithWaveLinkAndScreenshotInstructions() {
    val url = buildVerificationWhatsappUrl(
      fullName = "Kouassi Jean",
      role = "Producteur",
      email = "kouassi@example.ci",
      city = "Bouaké",
    )

    assertTrue(url.startsWith("https://wa.me/$VERIFICATION_WHATSAPP_NUMBER?text="))
    val queryEncoded = url.substringAfter("?text=")
    assertFalse("Spaces must be encoded as %20, not +", queryEncoded.contains("+"))

    val decoded = URLDecoder.decode(queryEncoded, "UTF-8")
    assertTrue(decoded.contains("Kouassi Jean"))
    assertTrue(decoded.contains("Producteur"))
    assertTrue(decoded.contains("kouassi@example.ci"))
    assertTrue(decoded.contains("Bouaké"))
    assertTrue(decoded.contains(IvorianConstants.WAVE_PAY_LINK_VERIFICATION))
    assertTrue(decoded.contains(IvorianConstants.WAVE_PAY_LINK_BASE))
    assertTrue(decoded.contains("01 53 31 72 98"))
    assertTrue(decoded.lowercase().contains("wave"))
    assertTrue(decoded.contains("2000"))
  }

  @Test
  fun generateReferralCode_isDeterministicAndValidFormat() {
    val code1 = generateReferralCode("user_abc_123456")
    val code2 = generateReferralCode("user_abc_123456")
    val codeOther = generateReferralCode("user_xyz_987654")

    assertEquals(code1, code2)
    assertTrue(code1.startsWith("AGRI-"))
    assertTrue(code1.matches(Regex("^[A-Z0-9\\-]{4,32}$")))
    assertFalse(code1 == codeOther)
  }

  @Test
  fun formatRemainingCountdown_formatsActiveAndExpiredStates() {
    val now = 1_000_000L
    assertEquals("", formatRemainingCountdown(0L, now))
    assertEquals("Expiré", formatRemainingCountdown(now, now))
    assertEquals("Expiré", formatRemainingCountdown(now - 5_000L, now))

    val twoDaysPlus = now + (2L * 86_400_000L) + (3L * 3_600_000L) + (4L * 60_000L) + 5_000L
    assertEquals("2j 03h 04m 05s", formatRemainingCountdown(twoDaysPlus, now))

    val underOneDay = now + (5L * 3_600_000L) + (12L * 60_000L) + 9_000L
    assertEquals("05h 12m 09s", formatRemainingCountdown(underOneDay, now))
  }
}
