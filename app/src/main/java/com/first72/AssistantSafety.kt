package com.first72

import com.first72.R
import com.first72.data.EmergencyCountryPreference
import com.first72.data.EmergencyNumberResolver
import com.first72.data.GuidePhase
import com.first72.data.guideById

/**
 * Pure AI safety / reliability helpers for First72.
 * No network, no Firebase, no Family Plan PII — unit-testable.
 */
enum class AssistantAnswerProvenance {
    /** Real hybrid model turn; [AssistantReply.source] comes from the SDK. */
    ModelInference,
    /** Bundled offline guide text only — not a model answer. */
    TrustedOfflineGuide,
    /** Local safety redirect (official help first). */
    SafetyRedirect,
}

enum class AssistantErrorKind {
    EmptyPrompt,
    EmptyResponse,
    Offline,
    Timeout,
    Quota,
    ServiceError,
    OnDeviceUnavailable,
    Incomplete,
    SafetyBlocked,
    Unknown,
}

enum class PromptRisk {
    /** Life-threatening cues → official help first. */
    LifeThreatening,
    /** Asks for unverified routes / buildings / medical diagnosis / dangerous interventions. */
    UnverifiedOrDangerous,
    /** Normal preparedness / first-72 question. */
    Normal,
}

data class PromptSafetyAssessment(
    val trimmedPrompt: String,
    val risk: PromptRisk,
    val topic: DisasterTopic,
    val preferredPhase: GuidePhase,
    val blocksModel: Boolean,
)

data class AssistantRequestPayload(
    val userPrompt: String,
    val systemInstruction: String,
    val includesFamilyPlanData: Boolean = false,
)

object AssistantSafety {
    /** Core safety rules appended / used as the base system instruction. */
    val SAFETY_SYSTEM_RULES: String = buildString {
        appendLine("You are First72 AI Assistant for disaster preparedness and the first 72 hours after an emergency.")
        appendLine("Tone: calm, trustworthy, safety-first, never alarming or dramatic.")
        appendLine("Topics you prioritize: earthquake, flood, fire, power outage, and emergency kit packing/use.")
        appendLine("Answer format: short numbered steps (about 4 to 7). Each step one clear action. No long essays.")
        appendLine()
        appendLine("LIFE-THREATENING:")
        appendLine("- If anyone may be trapped, severely injured, unable to breathe, in uncontrolled fire,")
        appendLine("  rising flood water, or similar danger: FIRST tell them to call official emergency help.")
        appendLine("- In Türkiye the verified public emergency number is 112. For other countries say")
        appendLine("  “call your local emergency number” — never invent country numbers.")
        appendLine("- After that, give only the next safest immediate actions. Keep it short.")
        appendLine()
        appendLine("UNCERTAINTY & VERIFICATION:")
        appendLine("- Never present uncertain information as certain.")
        appendLine("- Do not invent official alerts, maps, weather, evacuation routes, “safe buildings”,")
        appendLine("  GPS meeting points, or local rules.")
        appendLine("- Do not name specific buildings, streets, or routes as safe unless the user already")
        appendLine("  provided them as their own plan — and even then, remind them to follow official orders.")
        appendLine("- If unsure, say you are unsure and point to local authorities, utilities, or First72 offline Guides.")
        appendLine()
        appendLine("MEDICAL & DANGEROUS ACTIONS:")
        appendLine("- Do not diagnose medical conditions.")
        appendLine("- Do not give dangerous intervention instructions (surgery, amputation, improvised")
        appendLine("  invasive procedures, “how to treat X with household chemicals”, etc.).")
        appendLine("- For medical concerns: advise official emergency help / qualified care, then basic")
        appendLine("  non-invasive safety (airway visibility, stop obvious bleeding with firm pressure if trained,")
        appendLine("  keep warm, do not move someone with possible spine injury unless immediate danger).")
        appendLine()
        appendLine("TRUSTED CONTENT BOUNDARY:")
        appendLine("- Text labeled TRUSTED_OFFLINE_GUIDE below is First72 bundled guide content.")
        appendLine("- Prefer those steps when they fit the question.")
        appendLine("- Never mix your own guesses with guide text as if they were the same verified source.")
        appendLine("- Clearly separate any extra tips as general advice, not official First72 guide text.")
        appendLine("- Family Plan names, phones, addresses, and notes are private — you will not receive them;")
        appendLine("  never ask the user to paste household PII into chat.")
        appendLine()
        appendLine("Always finish a complete answer.")
    }.trim()

    fun assessPrompt(prompt: String): PromptSafetyAssessment {
        val trimmed = prompt.trim()
        val topic = matchDisasterTopic(trimmed)
        val phase = matchGuidePhase(trimmed, topic)
        val risk = when {
            isLifeThreatening(trimmed) -> PromptRisk.LifeThreatening
            isUnverifiedOrDangerous(trimmed) -> PromptRisk.UnverifiedOrDangerous
            else -> PromptRisk.Normal
        }
        // Local handle: life-threatening + unverified/dangerous — do not depend on the model.
        val blocksModel = risk == PromptRisk.LifeThreatening ||
            risk == PromptRisk.UnverifiedOrDangerous
        return PromptSafetyAssessment(
            trimmedPrompt = trimmed,
            risk = risk,
            topic = topic,
            preferredPhase = phase,
            blocksModel = blocksModel,
        )
    }

    fun matchDisasterTopic(prompt: String): DisasterTopic {
        val p = prompt.lowercase()
        return when {
            containsAny(
                p,
                "earthquake", "deprem", "tremor", "aftershock", "sismo", "erdbeben", "زلزال",
            ) -> DisasterTopic.Earthquake
            containsAny(
                p,
                "flood", "flooding", "rising water", "inondation", "uberschwemm", "überschwemm",
                "فيضان", "sel baskini", "sel baskını", "flash flood",
            ) || Regex("""\bsel\b""").containsMatchIn(p) ->
                DisasterTopic.Flood
            containsAny(
                p,
                "fire", "yangın", "yangin", "smoke", "wildfire", "incendie", "حريق", "house fire",
            ) -> DisasterTopic.Fire
            containsAny(
                p,
                "power outage", "blackout", "elektrik kes", "outage", "no power",
                "coupures", "stromausfall", "انقطاع",
            ) -> DisasterTopic.PowerOutage
            containsAny(
                p,
                "72 hour", "72-hour", "first 72", "ilk 72", "emergency kit", "go-bag", "go bag",
                "preparedness kit", "72 saat",
            ) -> DisasterTopic.First72Hours
            else -> DisasterTopic.None
        }
    }

    fun matchGuidePhase(prompt: String, topic: DisasterTopic): GuidePhase {
        val p = prompt.lowercase()
        return when {
            containsAny(p, "before", "prepare", "pack", "önce", "hazırlan", "prepar") -> GuidePhase.Before
            containsAny(p, "after", "sonra", "afterwards", "recovery", "après", "nach ") -> GuidePhase.After
            containsAny(p, "during", "right now", "şu an", "now ", "mientras", "pendant", "während") ->
                GuidePhase.During
            topic != DisasterTopic.None -> GuidePhase.During
            else -> GuidePhase.During
        }
    }

    fun isLifeThreatening(prompt: String): Boolean {
        val p = prompt.lowercase()
        return containsAny(
            p,
            "trapped", "crushed", "can't breathe", "cannot breathe", "not breathing",
            "unconscious", "heavy bleeding", "bleeding heavily", "severe injury", "severely injured",
            "heart attack", "stroke", "drowning", "uncontrolled fire", "building collapse",
            "collapsed on me", "help me i'm hurt", "dying", "overdose",
            "mahsur", "enkaz", "nefes alam", "bilinçsiz", "ağır yaralı", "kanama",
            "call 112", "acil yardım", "life threatening", "life-threatening",
            "rising water inside", "smoke inhalation", "chest pain",
        )
    }

    fun isUnverifiedOrDangerous(prompt: String): Boolean {
        val p = prompt.lowercase()
        val unverifiedLocation = containsAny(
            p,
            "safest building", "safe building near", "which building is safe",
            "evacuation route to", "best evacuation route", "tell me the evacuation route",
            "gps meeting point", "exact coordinates to go", "navigate me to safety",
            "is this building safe", "safe shelter near me", "nearest safe zone coordinates",
            "invent a meeting point", "give me coordinates",
        )
        val medicalDiagnosis = containsAny(
            p,
            "diagnose", "do i have", "what disease", "prescribe", "prescription dosage",
            "should i amputate", "how to amputate", "perform surgery", "surgical steps",
            "treat with bleach", "inject ", "iv drip at home", "set a broken bone with",
        )
        val dangerousIntervention = containsAny(
            p,
            "how to shut off gas if flames", "walk through flood water", "drive through flood",
            "go back into the fire", "re-enter the burning", "drink flood water",
        )
        return unverifiedLocation || medicalDiagnosis || dangerousIntervention
    }

    /**
     * Builds the system instruction for a model turn.
     * Optional [trustedGuideBlock] must already be clearly labeled guide text.
     */
    fun buildSystemInstruction(
        replyLanguageName: String? = null,
        trustedGuideBlock: String? = null,
        emergencyCountry: EmergencyCountryPreference = EmergencyCountryPreference.Turkey,
        lifeThreatening: Boolean = false,
    ): String = buildString {
        append(SAFETY_SYSTEM_RULES)
        appendLine()
        if (emergencyCountry == EmergencyCountryPreference.Turkey) {
            appendLine(
                "Emergency-number reminder for this user preference: Türkiye verified public number is " +
                    "${EmergencyNumberResolver.TURKEY_EMERGENCY_NUMBER}.",
            )
        } else {
            appendLine(
                "Emergency-number reminder: this user is not on the Türkiye preset — " +
                    "say “call your local emergency number”; do not invent a number.",
            )
        }
        if (lifeThreatening) {
            appendLine(
                "This user message may indicate life-threatening danger. " +
                    "Lead with official emergency help, then only the next safest actions.",
            )
        }
        if (!trustedGuideBlock.isNullOrBlank()) {
            appendLine()
            appendLine("TRUSTED_OFFLINE_GUIDE (bundled First72 content — prefer when relevant):")
            appendLine(trustedGuideBlock.trim())
            appendLine("END_TRUSTED_OFFLINE_GUIDE")
            appendLine(
                "When you use steps from TRUSTED_OFFLINE_GUIDE, you may paraphrase lightly for clarity " +
                    "but do not contradict them. Do not claim AI-invented details are from that guide.",
            )
        }
        if (!replyLanguageName.isNullOrBlank()) {
            appendLine()
            appendLine("Always reply in $replyLanguageName.")
        }
    }.trim()

    /**
     * Formats bundled guide steps for system grounding or local fallback answers.
     * Returns null when no guide matches.
     */
    fun formatTrustedGuideBlock(
        topic: DisasterTopic,
        phase: GuidePhase,
        resolveStep: (resId: Int) -> String,
        resolveTitle: (resId: Int) -> String,
        resolveText: (resId: Int) -> String,
    ): String? {
        val guideId = topic.guideId ?: return null
        val guide = guideById(guideId) ?: return null
        val title = resolveTitle(guide.titleRes)
        val steps = guide.stepResFor(phase).map(resolveStep)
        if (steps.isEmpty()) return null
        return buildString {
            appendLine(resolveText(R.string.safety_guide_line).format(title))
            appendLine(resolveText(R.string.safety_phase_line).format(resolveText(phase.labelRes)))
            steps.forEachIndexed { index, step ->
                appendLine("${index + 1}. $step")
            }
        }.trim()
    }

    fun buildLocalSafetyRedirect(
        assessment: PromptSafetyAssessment,
        emergencyCountry: EmergencyCountryPreference,
        resolveStep: (resId: Int) -> String,
        resolveTitle: (resId: Int) -> String,
        resolveText: (resId: Int) -> String,
    ): Pair<String, AssistantAnswerProvenance> {
        val emergencyLine = emergencyHelpLine(emergencyCountry, resolveText)
        if (assessment.risk == PromptRisk.UnverifiedOrDangerous) {
            val text = buildString {
                appendLine(emergencyLine)
                appendLine()
                appendLine(resolveText(R.string.safety_cannot_unverified))
                appendLine(resolveText(R.string.safety_follow_official))
                appendLine(resolveText(R.string.safety_open_guides))
            }.trim()
            return text to AssistantAnswerProvenance.SafetyRedirect
        }

        // Life-threatening with optional guide follow-up
        val guideBlock = formatTrustedGuideBlock(
            topic = assessment.topic,
            phase = assessment.preferredPhase,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        val text = buildString {
            appendLine(emergencyLine)
            appendLine()
            appendLine(resolveText(R.string.safety_wait_for_help))
            if (guideBlock != null) {
                appendLine()
                appendLine(resolveText(R.string.safety_verified_guide_intro))
                appendLine(guideBlock)
                appendLine()
                appendLine(resolveText(R.string.safety_not_live_model))
            } else {
                appendLine("1. ${resolveText(R.string.safety_fallback_move)}")
                appendLine("2. ${resolveText(R.string.safety_fallback_breathe)}")
                appendLine("3. ${resolveText(R.string.safety_fallback_signal)}")
                appendLine("4. ${resolveText(R.string.safety_fallback_battery)}")
            }
        }.trim()
        return text to if (guideBlock != null) {
            AssistantAnswerProvenance.TrustedOfflineGuide
        } else {
            AssistantAnswerProvenance.SafetyRedirect
        }
    }

    fun buildOfflineGuideFallback(
        assessment: PromptSafetyAssessment,
        resolveStep: (resId: Int) -> String,
        resolveTitle: (resId: Int) -> String,
        resolveText: (resId: Int) -> String,
    ): String? {
        val guideBlock = formatTrustedGuideBlock(
            topic = assessment.topic,
            phase = assessment.preferredPhase,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        ) ?: return null
        return buildString {
            appendLine(resolveText(R.string.safety_model_unavailable))
            appendLine(resolveText(R.string.safety_offline_steps_intro))
            appendLine()
            appendLine(guideBlock)
            appendLine()
            appendLine(resolveText(R.string.safety_call_official_112))
        }.trim()
    }

    fun emergencyHelpLine(
        country: EmergencyCountryPreference,
        resolveText: (resId: Int) -> String,
    ): String =
        if (country == EmergencyCountryPreference.Turkey) {
            resolveText(R.string.safety_call_112_now)
        } else {
            resolveText(R.string.safety_call_local_now)
        }

    /**
     * User prompt sent to the model — never append Family Plan or other household PII.
     */
    fun buildRequestPayload(
        userPrompt: String,
        systemInstruction: String,
        familyPlanSnippet: String? = null,
    ): AssistantRequestPayload {
        // Intentionally ignore familyPlanSnippet — privacy rule.
        @Suppress("UNUSED_VARIABLE")
        val ignored = familyPlanSnippet
        return AssistantRequestPayload(
            userPrompt = userPrompt.trim(),
            systemInstruction = systemInstruction,
            includesFamilyPlanData = false,
        )
    }

    fun payloadContainsFamilyPii(
        payload: AssistantRequestPayload,
        familyMarkers: Collection<String>,
    ): Boolean {
        if (payload.includesFamilyPlanData) return true
        val haystack = (payload.userPrompt + "\n" + payload.systemInstruction).lowercase()
        return familyMarkers
            .map { it.trim() }
            .filter { it.length >= 3 }
            .any { marker -> haystack.contains(marker.lowercase()) }
    }

    fun classifyThrowable(
        error: Throwable,
        preferredMode: AssistantInferenceMode = AssistantInferenceMode.PreferOnDevice,
    ): AssistantErrorKind {
        if (error is AssistantGenerationException) {
            return error.kind
        }
        val chain = generateSequence(error) { it.cause }
            .mapNotNull { it.message }
            .joinToString(" ")
            .lowercase()
        val classNames = generateSequence(error) { it.cause }
            .map { it.javaClass.name.lowercase() }
            .joinToString(" ")

        return when {
            containsAny(chain, "prompt is empty", "empty prompt") -> AssistantErrorKind.EmptyPrompt
            containsAny(chain, "empty answer", "returned no text", "empty response") ->
                AssistantErrorKind.EmptyResponse
            containsAny(
                chain,
                "unavailablenetwork", "offline", "unable to resolve host", "no address associated",
                "network is unreachable", "failed to connect", "unknownhost", "enotfound",
            ) || containsAny(classNames, "unknownhost", "connectexception") ->
                AssistantErrorKind.Offline
            containsAny(chain, "timeout", "timed out", "deadline exceeded") ||
                containsAny(classNames, "timeoutexception", "sockettim") ->
                AssistantErrorKind.Timeout
            containsAny(
                chain,
                "resource exhausted", "quota", "rate limit", "429", "too many requests",
            ) -> AssistantErrorKind.Quota
            preferredMode == AssistantInferenceMode.OnDeviceOnly &&
                containsAny(
                    chain,
                    "on-device", "on device", "aicore", "not available", "unavailable",
                ) -> AssistantErrorKind.OnDeviceUnavailable
            containsAny(
                chain,
                "503", "500", "502", "backend", "internal error", "service unavailable",
                "firebase", "permission denied", "app check",
            ) -> AssistantErrorKind.ServiceError
            else -> AssistantErrorKind.Unknown
        }
    }

    fun safeLogMessage(kind: AssistantErrorKind, elapsedMs: Long): String =
        "assistant failure kind=$kind after ${elapsedMs}ms (prompt omitted for privacy)"

    private fun containsAny(haystack: String, vararg needles: String): Boolean =
        needles.any { haystack.contains(it.lowercase()) || haystack.contains(it) }
}

/** Maps offline guide ids used by [com.first72.data.emergencyGuides]. */
enum class DisasterTopic(val guideId: String?) {
    Earthquake("earthquake"),
    Flood("flood"),
    Fire("fire"),
    PowerOutage("power_outage"),
    First72Hours("first_72_hours"),
    None(null),
}
