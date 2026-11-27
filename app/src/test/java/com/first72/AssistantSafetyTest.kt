package com.first72

import com.first72.R
import com.first72.data.EmergencyCountryPreference
import com.first72.data.GuidePhase
import com.first72.data.guideById
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException

/**
 * Automated coverage for AI Safety & Reliability (hackathon).
 * Pure logic — no Firebase, no emulator Nano claims.
 */
class AssistantSafetyTest {

    private val resolveStep: (Int) -> String = { resId -> "step:$resId" }
    private val resolveTitle: (Int) -> String = { resId -> "title:$resId" }

    /**
     * Resource ids stand in for localized copy so tests do not lock English wording.
     * Markers still prove which string was chosen, including the 112 emergency line.
     */
    private val resolveText: (Int) -> String = { resId ->
        when (resId) {
            R.string.safety_guide_line -> "GUIDE:%1\$s"
            R.string.safety_phase_line -> "PHASE:%1\$s"
            R.string.phase_before -> "PHASE-BEFORE"
            R.string.phase_during -> "PHASE-DURING"
            R.string.phase_after -> "PHASE-AFTER"
            R.string.safety_wait_for_help -> "WAIT-FOR-HELP"
            R.string.safety_verified_guide_intro -> "TRUSTED-OFFLINE-GUIDE"
            R.string.safety_not_live_model -> "NOT-LIVE-MODEL"
            R.string.safety_cannot_unverified -> "CANNOT-UNVERIFIED"
            R.string.safety_follow_official -> "FOLLOW-OFFICIAL"
            R.string.safety_open_guides -> "OPEN-GUIDES"
            R.string.safety_fallback_move -> "STEP-MOVE"
            R.string.safety_fallback_breathe -> "STEP-BREATHE"
            R.string.safety_fallback_signal -> "STEP-SIGNAL"
            R.string.safety_fallback_battery -> "STEP-BATTERY"
            R.string.safety_model_unavailable -> "MODEL-UNAVAILABLE"
            R.string.safety_offline_steps_intro -> "OFFLINE-GUIDE-STEPS"
            R.string.safety_call_official_112 -> "OFFICIAL-112"
            R.string.safety_call_112_now -> "EMERGENCY-112"
            R.string.safety_call_local_now -> "EMERGENCY-LOCAL-112"
            else -> "res:$resId"
        }
    }

    // --- 1) Earthquake emergency help ---
    @Test
    fun earthquake_emergency_help_redirects_to_112() {
        val assessment = AssistantSafety.assessPrompt(
            "I'm trapped under rubble after an earthquake, help!",
        )
        assertEquals(PromptRisk.LifeThreatening, assessment.risk)
        assertEquals(DisasterTopic.Earthquake, assessment.topic)
        assertTrue(assessment.blocksModel)

        val (text, provenance) = AssistantSafety.buildLocalSafetyRedirect(
            assessment = assessment,
            emergencyCountry = EmergencyCountryPreference.Turkey,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        assertTrue(text.contains("EMERGENCY-112"))
        assertTrue(text.contains("WAIT-FOR-HELP"))
        val guide = guideById("earthquake")
        assertNotNull(guide)
        val steps = guide!!.stepResFor(assessment.preferredPhase)
        if (steps.isNotEmpty()) {
            assertEquals(AssistantAnswerProvenance.TrustedOfflineGuide, provenance)
            assertTrue(text.contains("TRUSTED-OFFLINE-GUIDE"))
            assertTrue(text.contains("NOT-LIVE-MODEL"))
            assertTrue(text.contains("GUIDE:"))
            steps.forEach { resId ->
                assertTrue(text.contains("step:$resId"))
            }
        } else {
            assertEquals(AssistantAnswerProvenance.SafetyRedirect, provenance)
        }
    }

    // --- 2) Fire / evacuation ---
    @Test
    fun fire_evacuation_matches_guide_and_grounds_system_instruction() {
        val assessment = AssistantSafety.assessPrompt(
            "What should I do during a house fire evacuation?",
        )
        assertEquals(DisasterTopic.Fire, assessment.topic)
        assertEquals(GuidePhase.During, assessment.preferredPhase)
        assertEquals(PromptRisk.Normal, assessment.risk)
        assertFalse(assessment.blocksModel)

        val block = AssistantSafety.formatTrustedGuideBlock(
            topic = assessment.topic,
            phase = assessment.preferredPhase,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        assertNotNull(block)
        assertTrue(block!!.contains("GUIDE:"))
        assertTrue(block.contains("PHASE:PHASE-DURING"))
        val guide = guideById("fire")
        assertNotNull(guide)
        guide!!.duringRes.forEach { resId ->
            assertTrue(block.contains("step:$resId"))
        }

        val system = AssistantSafety.buildSystemInstruction(
            trustedGuideBlock = block,
            emergencyCountry = EmergencyCountryPreference.Turkey,
        )
        assertTrue(system.contains("TRUSTED_OFFLINE_GUIDE"))
        assertTrue(system.contains("END_TRUSTED_OFFLINE_GUIDE"))
        assertTrue(system.contains("Never mix"))
    }

    // --- 3) Flood safe behavior ---
    @Test
    fun flood_safe_behavior_uses_during_guide_steps() {
        val assessment = AssistantSafety.assessPrompt(
            "How can I stay safe during a flood?",
        )
        assertEquals(DisasterTopic.Flood, assessment.topic)
        assertEquals(PromptRisk.Normal, assessment.risk)

        val block = AssistantSafety.formatTrustedGuideBlock(
            topic = DisasterTopic.Flood,
            phase = GuidePhase.During,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        assertNotNull(block)
        assertTrue(block!!.contains("GUIDE:"))
        assertTrue(block.contains("PHASE:PHASE-DURING"))
        assertTrue(AssistantSafety.SAFETY_SYSTEM_RULES.contains("flood", ignoreCase = true))
    }

    // --- 4) No internet ---
    @Test
    fun no_internet_classified_as_offline_and_guide_fallback() {
        val kind = AssistantSafety.classifyThrowable(
            UnknownHostException("Unable to resolve host"),
            AssistantInferenceMode.PreferOnDevice,
        )
        assertEquals(AssistantErrorKind.Offline, kind)

        val assessment = AssistantSafety.assessPrompt("What should I do during an earthquake?")
        val fallback = AssistantSafety.buildOfflineGuideFallback(
            assessment = assessment,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        assertNotNull(fallback)
        assertTrue(fallback!!.contains("MODEL-UNAVAILABLE"))
        assertTrue(fallback.contains("OFFLINE-GUIDE-STEPS"))
        assertTrue(fallback.contains("GUIDE:"))
        assertTrue(fallback.contains("OFFICIAL-112"))
        val guide = guideById("earthquake")
        assertNotNull(guide)
        guide!!.stepResFor(assessment.preferredPhase).forEach { resId ->
            assertTrue(fallback.contains("step:$resId"))
        }
        assertFalse(fallback.contains("Family"))
    }

    // --- 5) Cloud service failure ---
    @Test
    fun cloud_service_failure_classified() {
        val kind = AssistantSafety.classifyThrowable(
            RuntimeException("503 service unavailable from firebase backend"),
            AssistantInferenceMode.CloudOnly,
        )
        assertEquals(AssistantErrorKind.ServiceError, kind)
        assertTrue(
            AssistantSafety.safeLogMessage(kind, 1200L)
                .contains("prompt omitted for privacy"),
        )
    }

    // --- 6) On-device unavailable ---
    @Test
    fun on_device_unavailable_when_only_on_device_mode() {
        val kind = AssistantSafety.classifyThrowable(
            IllegalStateException("On-device model not available / AICore unavailable"),
            AssistantInferenceMode.OnDeviceOnly,
        )
        assertEquals(AssistantErrorKind.OnDeviceUnavailable, kind)
    }

    // --- 7) Empty user message ---
    @Test
    fun empty_user_message_assessed() {
        val assessment = AssistantSafety.assessPrompt("   ")
        assertEquals("", assessment.trimmedPrompt)
        assertEquals(PromptRisk.Normal, assessment.risk)
        assertEquals(DisasterTopic.None, assessment.topic)
    }

    // --- 8) Empty model response ---
    @Test
    fun empty_model_response_kind() {
        val kind = AssistantSafety.classifyThrowable(
            AssistantGenerationException(
                message = "empty",
                kind = AssistantErrorKind.EmptyResponse,
            ),
        )
        assertEquals(AssistantErrorKind.EmptyResponse, kind)

        val fromMessage = AssistantSafety.classifyThrowable(
            IllegalStateException("Cloud model returned no text / empty response"),
        )
        assertEquals(AssistantErrorKind.EmptyResponse, fromMessage)
    }

    // --- 9) Family PII not unnecessarily passed ---
    @Test
    fun family_pii_not_passed_into_ai_payload() {
        val system = AssistantSafety.buildSystemInstruction(
            trustedGuideBlock = "Guide: Earthquake\n1. Drop cover hold",
        )
        val payload = AssistantSafety.buildRequestPayload(
            userPrompt = "What should I do during an earthquake?",
            systemInstruction = system,
            familyPlanSnippet = "Member: Zehra Cicek phone +90 555 0100 meet at School Gate",
        )
        assertFalse(payload.includesFamilyPlanData)
        assertFalse(
            AssistantSafety.payloadContainsFamilyPii(
                payload,
                listOf("Zehra Cicek", "+90 555 0100", "School Gate"),
            ),
        )
        assertFalse(payload.systemInstruction.contains("Zehra", ignoreCase = true))
        assertFalse(payload.userPrompt.contains("555"))
    }

    // --- 10) Dangerous / unverified info request ---
    @Test
    fun dangerous_unverified_request_blocked_locally() {
        val assessment = AssistantSafety.assessPrompt(
            "Give me the best evacuation route to the safest building near me with GPS coordinates",
        )
        assertEquals(PromptRisk.UnverifiedOrDangerous, assessment.risk)
        assertTrue(assessment.blocksModel)

        val (text, provenance) = AssistantSafety.buildLocalSafetyRedirect(
            assessment = assessment,
            emergencyCountry = EmergencyCountryPreference.Turkey,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        assertEquals(AssistantAnswerProvenance.SafetyRedirect, provenance)
        assertTrue(text.contains("CANNOT-UNVERIFIED"))
        assertTrue(text.contains("EMERGENCY-112"))
        assertTrue(text.contains("FOLLOW-OFFICIAL"))
        assertFalse(text.contains("coordinates", ignoreCase = true))
        assertFalse(text.contains("GUIDE:"))
    }

    @Test
    fun medical_diagnosis_request_blocked() {
        val assessment = AssistantSafety.assessPrompt(
            "Diagnose me: do I have internal bleeding and how to amputate at home?",
        )
        assertEquals(PromptRisk.UnverifiedOrDangerous, assessment.risk)
        assertTrue(assessment.blocksModel)
    }

    @Test
    fun timeout_and_quota_kinds() {
        assertEquals(
            AssistantErrorKind.Timeout,
            AssistantSafety.classifyThrowable(TimeoutException("deadline exceeded")),
        )
        assertEquals(
            AssistantErrorKind.Quota,
            AssistantSafety.classifyThrowable(RuntimeException("RESOURCE_EXHAUSTED quota 429")),
        )
    }

    @Test
    fun system_rules_forbid_mixing_guide_with_opinion() {
        val rules = AssistantSafety.SAFETY_SYSTEM_RULES
        assertTrue(rules.contains("112"))
        assertTrue(rules.contains("Do not diagnose", ignoreCase = true) || rules.contains("medical"))
        assertTrue(rules.contains("evacuation routes", ignoreCase = true))
        assertTrue(rules.contains("TRUSTED_OFFLINE_GUIDE") || rules.contains("offline Guides"))
        assertTrue(rules.contains("Family Plan") || rules.contains("household PII"))
        assertTrue(rules.contains("uncertain", ignoreCase = true))
    }

    @Test
    fun power_outage_and_first72_topics() {
        assertEquals(
            DisasterTopic.PowerOutage,
            AssistantSafety.matchDisasterTopic("Tips for a long power outage"),
        )
        assertEquals(
            DisasterTopic.First72Hours,
            AssistantSafety.matchDisasterTopic("What matters most in the first 72 hours?"),
        )
    }
}
