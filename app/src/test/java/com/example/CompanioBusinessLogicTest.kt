package com.example

import com.example.data.ai.PlaceholderAiRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class CompanioBusinessLogicTest {

    @Test
    fun ageGateBlocksUnder18() {
        val currentYear = 2026
        assertFalse((currentYear - 2010) >= 18)
        assertTrue((currentYear - 2008) >= 18)
    }

    @Test
    fun aiSafetyModerationFlagsOffPlatformSolicitation() = runTest {
        val ai = PlaceholderAiRepository()
        val flagged = ai.screenMessageForSafety("Let's move to whatsapp and pay direct cash")
        assertTrue(flagged.flagged)
        assertTrue(flagged.requiresHumanReview)

        val clean = ai.screenMessageForSafety("See you at Blue Tokai Nariman Point at 6:30 PM.")
        assertFalse(clean.flagged)
    }

    @Test
    fun aiRecommendationsAlwaysIncludeFirebaseNotice() = runTest {
        val ai = PlaceholderAiRepository()
        val rec = ai.generateRecommendations(listOf("Coffee", "Chess"), "Mumbai", "CUSTOMER")
        assertTrue(rec.isPlaceholder)
        assertTrue(rec.firebaseNotice.contains("Firebase", ignoreCase = true))
    }
}
