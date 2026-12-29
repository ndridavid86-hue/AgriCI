package com.example

import com.example.data.model.IvorianConstants
import com.example.data.model.MobileMoneyOperator
import com.example.data.model.UserProfile
import com.example.data.model.formatRemainingCountdown
import com.example.data.seed.IvorianSeedData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VerificationAndPricingTest {

  @Test
  fun guidesCatalog_isShowcaseAndFreeSheetsAndWhatsappLinksAreConfigured() {
    assertEquals(15, IvorianSeedData.guides.size)
    IvorianSeedData.guides.forEach { guide ->
      assertEquals(
        "Showcase guide ${guide.id} should have no in-app price",
        0,
        guide.priceFcfa,
      )
      assertFalse(
        "Showcase guide ${guide.id} should remain showcase-only",
        guide.freeGuide,
      )
      assertEquals(
        "Showcase guide ${guide.id} should use Vitrine PDF format",
        "Vitrine PDF",
        guide.format,
      )
    }

    assertEquals(2, IvorianSeedData.freeTechnicalSheets.size)
    IvorianSeedData.freeTechnicalSheets.forEach { sheet ->
      assertTrue("Free sheet ${sheet.id} should be freeGuide", sheet.freeGuide)
      assertEquals("Free sheet ${sheet.id} should cost 0 FCFA", 0, sheet.priceFcfa)
      assertEquals("Free sheet ${sheet.id} should have 4 chapters", 4, sheet.chapters.size)
    }

    assertEquals(4, IvorianSeedData.davagroShowcaseManuals.size)

    assertEquals(
      "https://wa.me/2250153317298?text=Bonjour%20M.%20N%27dri%2C%20je%20viens%20de%20l%27application%20AgriCI%20et%20je%20souhaite%20des%20informations%20sur%20vos%20guides%20et%20formations.",
      com.example.ui.screens.DavagroLinks.CATALOG_INQUIRY_WHATSAPP_URL,
    )
    val packUrl = com.example.ui.screens.DavagroLinks.manualInquiryWhatsappUrl("Pack Gingembre")
    assertTrue(packUrl.startsWith("https://wa.me/2250153317298?text="))
    assertTrue(packUrl.contains("Pack%20Gingembre"))
    assertFalse(packUrl.contains("+"))
  }

  @Test
  fun verificationConstants_andWaveLinksMatchRequirements() {
    assertEquals(1, IvorianConstants.VERIFICATION_PLANS.size)
    val plan = IvorianConstants.VERIFICATION_PLANS.first()
    assertEquals(2000, plan.priceFcfa)
    assertEquals(30L, plan.durationDays)

    assertEquals(
      "https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=2000",
      IvorianConstants.WAVE_PAY_LINK_VERIFICATION,
    )
    assertEquals(
      "https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=500",
      IvorianConstants.WAVE_PAY_LINK_DOCUMENT,
    )
    assertEquals(
      "Veuillez Payer Chez David 2000F avec Wave en cliquant sur ce lien : https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=2000",
      IvorianConstants.WAVE_VERIFICATION_MESSAGE,
    )
    assertEquals(
      "Veuillez Payer Chez David 500F avec Wave en cliquant sur ce lien https://pay.wave.com/m/M_mC8hSNzT5XjW/c/ci/?amount=500",
      IvorianConstants.WAVE_DOCUMENT_MESSAGE,
    )
    assertEquals("01 53 31 72 98", IvorianConstants.WHATSAPP_ADMIN_SHORT)
    assertEquals("01 53 31 72 98", IvorianConstants.VERIFICATION_WAVE_SHORT)
    assertEquals("2250153317298", IvorianConstants.WHATSAPP_PAYMENT_WA_ID)
    assertEquals(5, IvorianConstants.MAX_FREE_PRODUCER_POSTS_PER_DAY)
    assertEquals(10, IvorianConstants.MAX_FREE_PRODUCER_COMMENTS_PER_DAY)
    assertEquals("wave", MobileMoneyOperator.WAVE.id)
  }

  @Test
  fun formatRemainingCountdown_handlesActiveAndExpiredTimestamps() {
    val base = 1_700_000_000_000L
    val activeExpiry = base + (2L * 86_400_000L) + (3L * 3_600_000L) + (4L * 60_000L) + 5_000L
    assertEquals("2j 03h 04m 05s", formatRemainingCountdown(activeExpiry, base))

    val subDayExpiry = base + (5L * 3_600_000L) + (12L * 60_000L) + 9_000L
    assertEquals("05h 12m 09s", formatRemainingCountdown(subDayExpiry, base))

    assertEquals("Expiré", formatRemainingCountdown(base, base))
    assertEquals("Expiré", formatRemainingCountdown(base - 1_000L, base))
    assertEquals("", formatRemainingCountdown(0L, base))
  }

  @Test
  fun userProfile_verificationExpiryAndProducerRoleChecks() {
    val now = 1_700_000_000_000L
    val activeProducer = UserProfile(
      role = "Producteur",
      verifiedMember = true,
      verifiedAccount = true,
      verifiedUntilMillis = now + 60_000L,
    )
    assertTrue(activeProducer.isProducerRole())
    assertTrue(activeProducer.isCurrentlyVerified(now))
    assertFalse(activeProducer.isCurrentlyVerified(now + 60_000L))
    assertFalse(activeProducer.isCurrentlyVerified(now + 120_000L))

    val agriculteur = UserProfile(roles = listOf("Agriculteur"))
    assertTrue(agriculteur.isProducerRole())
    assertFalse(agriculteur.isCurrentlyVerified(now))

    val buyer = UserProfile(role = "Acheteur / Grossiste")
    assertFalse(buyer.isProducerRole())
    assertFalse(buyer.isCurrentlyVerified(now))

    val activeBuyer = buyer.copy(
      verifiedMember = true,
      verifiedAccount = true,
      verifiedUntilMillis = now + 60_000L,
    )
    assertTrue(activeBuyer.isCurrentlyVerified(now))
    assertFalse(activeBuyer.isCurrentlyVerified(now + 60_000L))

    val supplier = UserProfile(role = "Fournisseur d'intrants")
    assertFalse(supplier.isProducerRole())
    assertFalse(supplier.isCurrentlyVerified(now))

    val advisor = UserProfile(role = "Conseiller agricole")
    assertFalse(advisor.isProducerRole())
    assertFalse(advisor.isCurrentlyVerified(now))
  }
}
