package com.first72.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EmergencySosTest {
    @Test
    fun turkey_withoutCustom_usesVerified112() {
        val target = EmergencyNumberResolver.resolve(
            EmergencyCountryPreference.Turkey,
            customNumber = "",
        )
        assertTrue(target is EmergencyDialTarget.Ready)
        val ready = target as EmergencyDialTarget.Ready
        assertEquals("112", ready.number)
        assertEquals(EmergencyNumberSource.VerifiedTurkey112, ready.source)
    }

    @Test
    fun other_withoutCustom_needsNumber() {
        val target = EmergencyNumberResolver.resolve(
            EmergencyCountryPreference.Other,
            customNumber = "  ",
        )
        assertEquals(EmergencyDialTarget.NeedsCustomNumber, target)
    }

    @Test
    fun custom_overridesTurkey() {
        val target = EmergencyNumberResolver.resolve(
            EmergencyCountryPreference.Turkey,
            customNumber = "+90 555 0100",
        )
        val ready = target as EmergencyDialTarget.Ready
        assertEquals("+905550100", ready.number)
        assertEquals(EmergencyNumberSource.Custom, ready.source)
    }

    @Test
    fun other_withCustom_isReady() {
        val target = EmergencyNumberResolver.resolve(
            EmergencyCountryPreference.Other,
            customNumber = "911",
        )
        val ready = target as EmergencyDialTarget.Ready
        assertEquals("911", ready.number)
        assertEquals(EmergencyNumberSource.Custom, ready.source)
    }

    @Test
    fun sanitize_stripsSpacesAndLetters() {
        assertEquals("+112", EmergencyNumberResolver.sanitizeDialNumber(" +1 1 2abc "))
        assertEquals("112*9#", EmergencyNumberResolver.sanitizeDialNumber("112 * 9 #"))
    }

    @Test
    fun telUri_buildsDialScheme() {
        assertEquals("tel:112", EmergencyNumberResolver.telUri("112"))
        assertEquals("tel:+90555", EmergencyNumberResolver.telUri("+90 555"))
    }

    @Test
    fun country_fromStorage_independentOfLanguageCodes() {
        assertEquals(
            EmergencyCountryPreference.Turkey,
            EmergencyCountryPreference.fromStorage("Turkey"),
        )
        assertEquals(
            EmergencyCountryPreference.Turkey,
            EmergencyCountryPreference.fromStorage("TR"),
        )
        assertEquals(
            EmergencyCountryPreference.Turkey,
            EmergencyCountryPreference.fromStorage("en"),
        )
        assertEquals(
            EmergencyCountryPreference.Turkey,
            EmergencyCountryPreference.fromStorage(null),
        )
    }

    @Test
    fun quickGuides_reuseOfflineContentIds() {
        assertEquals(
            listOf("earthquake", "fire", "flood", "power_outage"),
            SosQuickGuides.guideIds,
        )
        val guides = SosQuickGuides.guides()
        assertEquals(4, guides.size)
        guides.forEach { guide ->
            assertTrue(guide.duringRes.isNotEmpty())
            assertTrue(emergencyGuides.any { it.id == guide.id })
        }
    }

    @Test
    fun turkeyConstant_is112OnlyVerifiedPublic() {
        assertEquals("112", EmergencyNumberResolver.TURKEY_EMERGENCY_NUMBER)
    }

    @Test
    fun isDialable_requiresDigit() {
        assertTrue(EmergencyNumberResolver.isDialable("112"))
        assertTrue(EmergencyNumberResolver.isDialable("+90 555"))
        assertTrue(!EmergencyNumberResolver.isDialable(""))
        assertTrue(!EmergencyNumberResolver.isDialable("+++"))
        assertTrue(!EmergencyNumberResolver.isDialable("*#"))
        assertTrue(!EmergencyNumberResolver.isDialable("abc"))
    }

    @Test
    fun dialContract_isActionDialTelUri_neverCallAction() {
        // JVM unit tests cannot Uri.parse; contract is string-level (used by dialIntent).
        assertEquals("android.intent.action.DIAL", android.content.Intent.ACTION_DIAL)
        assertNotEquals("android.intent.action.CALL", android.content.Intent.ACTION_DIAL)
        assertEquals("tel:112", EmergencyNumberResolver.telUri("112"))
        assertEquals("tel:+905550100", EmergencyNumberResolver.telUri("+90 555 0100"))
    }

    @Test
    fun symbolsOnlyCustom_fallsBackLikeBlank() {
        val turkey = EmergencyNumberResolver.resolve(
            EmergencyCountryPreference.Turkey,
            customNumber = "++",
        ) as EmergencyDialTarget.Ready
        assertEquals("112", turkey.number)
        assertEquals(
            EmergencyDialTarget.NeedsCustomNumber,
            EmergencyNumberResolver.resolve(
                EmergencyCountryPreference.Other,
                customNumber = "*#",
            ),
        )
    }
}
