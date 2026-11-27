@file:OptIn(PublicPreviewAPI::class)

package com.first72

import android.util.Log
import com.first72.data.EmergencyCountryPreference
import com.google.firebase.Firebase
import com.google.firebase.ai.InferenceMode
import com.google.firebase.ai.InferenceSource
import com.google.firebase.ai.OnDeviceConfig
import com.google.firebase.ai.OnDeviceModelOption
import com.google.firebase.ai.OnDeviceModelStatus
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FinishReason
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PublicPreviewAPI
import com.google.firebase.ai.type.RequestOptions
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig

private const val TAG = "AssistantInference"

/** Cloud answer budget for hybrid / cloud-only turns. */
private const val CLOUD_MAX_OUTPUT_TOKENS = 1024

/**
 * Short on-device budget for emergency Q&A.
 * Official hybrid config uses [OnDeviceConfig.maxOutputTokens] separately from cloud
 * [generationConfig] (see Firebase AI Logic hybrid Android configuration-options).
 */
private const val ON_DEVICE_MAX_OUTPUT_TOKENS = 256

enum class AssistantInferenceMode {
    PreferOnDevice,
    PreferCloud,
    OnDeviceOnly,
    CloudOnly,
}

data class AssistantReply(
    val text: String,
    val source: InferenceSource? = null,
    val provenance: AssistantAnswerProvenance = AssistantAnswerProvenance.ModelInference,
    /**
     * AICore model id from [com.google.firebase.ai.OnDeviceExtension.getModelName].
     * Set only when this turn's [source] is on-device. Never filled with a guessed Nano 4 name.
     */
    val onDeviceModelName: String? = null,
)

/** User-safe generation failure. Message is suitable to show in the UI. */
class AssistantGenerationException(
    message: String,
    cause: Throwable? = null,
    val kind: AssistantErrorKind = AssistantErrorKind.Unknown,
) : Exception(message, cause)

/**
 * Maps UI mode chips → official [OnDeviceConfig] / [InferenceMode].
 *
 * For modes that may run on-device, [ON_DEVICE_MODEL_CATEGORY] is [OnDeviceModelOption.PREVIEW].
 * That category asks AICore for Gemini Nano 4 Full (`nano-v4-full`) on an enrolled, supported
 * device. Phones without that model stay unavailable; [InferenceMode.PREFER_ON_DEVICE] then
 * uses the explicit cloud model. This process does not substitute a fake on-device success.
 *
 * Docs: https://firebase.google.com/docs/ai-logic/hybrid/android/configuration-options
 */
/**
 * Nano 4 category for every mode that is allowed to run on-device.
 * `STABLE` would select Nano 3 / Nano 2 and is intentionally not used.
 */
private val ON_DEVICE_MODEL_CATEGORY = OnDeviceModelOption.PREVIEW

private fun AssistantInferenceMode.toOnDeviceConfig(): OnDeviceConfig {
    return when (this) {
        AssistantInferenceMode.PreferOnDevice -> OnDeviceConfig(
            mode = InferenceMode.PREFER_ON_DEVICE,
            maxOutputTokens = ON_DEVICE_MAX_OUTPUT_TOKENS,
            modelOption = ON_DEVICE_MODEL_CATEGORY,
        )
        AssistantInferenceMode.PreferCloud -> OnDeviceConfig(
            mode = InferenceMode.PREFER_IN_CLOUD,
            maxOutputTokens = ON_DEVICE_MAX_OUTPUT_TOKENS,
            modelOption = ON_DEVICE_MODEL_CATEGORY,
        )
        AssistantInferenceMode.OnDeviceOnly -> OnDeviceConfig(
            mode = InferenceMode.ONLY_ON_DEVICE,
            maxOutputTokens = ON_DEVICE_MAX_OUTPUT_TOKENS,
            modelOption = ON_DEVICE_MODEL_CATEGORY,
        )
        AssistantInferenceMode.CloudOnly -> OnDeviceConfig(
            mode = InferenceMode.ONLY_IN_CLOUD,
        )
    }
}

fun labelForInferenceSource(source: InferenceSource): String {
    val ctx = localizedAppContext()
    return when {
        source == InferenceSource.ON_DEVICE -> ctx.getString(R.string.inference_source_on_device)
        source == InferenceSource.IN_CLOUD -> ctx.getString(R.string.inference_source_cloud)
        source.toString().contains("device", ignoreCase = true) ->
            ctx.getString(R.string.inference_source_on_device)
        source.toString().contains("cloud", ignoreCase = true) ->
            ctx.getString(R.string.inference_source_cloud)
        else -> source.toString()
    }
}

fun labelForOnDeviceStatus(status: OnDeviceModelStatus): String {
    val ctx = localizedAppContext()
    return when (status) {
        OnDeviceModelStatus.AVAILABLE -> ctx.getString(R.string.on_device_status_available)
        OnDeviceModelStatus.DOWNLOADABLE -> ctx.getString(R.string.on_device_status_downloadable)
        OnDeviceModelStatus.DOWNLOADING -> ctx.getString(R.string.on_device_status_downloading)
        OnDeviceModelStatus.UNAVAILABLE -> ctx.getString(R.string.on_device_status_unavailable)
        else -> status.toString()
    }
}

private fun localizedAppContext() =
    LocaleManager.wrap(First72Application.instance)

/** Thin wrapper kept for callers; prefer [OnDeviceReadiness.refreshAndPrepare]. */
suspend fun checkOnDeviceModelStatus(): OnDeviceModelStatus? {
    return try {
        val model = buildAssistantModel(AssistantInferenceMode.PreferOnDevice)
        model.onDeviceExtension?.checkStatus()
    } catch (error: Exception) {
        Log.w(TAG, "Unable to check on-device model status")
        null
    }
}

/**
 * Hybrid inference with safety pre-checks, trusted-guide grounding, and privacy-safe logging.
 *
 * Does **not** accept Family Plan data. Local redirects handle unverified/dangerous asks;
 * life-threatening prompts still may use the model with strengthened instructions, or a
 * local guide-backed redirect when the model path fails.
 */
suspend fun requestAssistantInference(
    prompt: String,
    preferredMode: AssistantInferenceMode = AssistantInferenceMode.PreferOnDevice,
    replyLanguageName: String? = null,
    emergencyCountry: EmergencyCountryPreference = EmergencyCountryPreference.Turkey,
): AssistantReply {
    val assessment = AssistantSafety.assessPrompt(prompt)
    if (assessment.trimmedPrompt.isEmpty()) {
        throw AssistantGenerationException(
            message = localizedAppContext().getString(R.string.assistant_error_empty_prompt),
            kind = AssistantErrorKind.EmptyPrompt,
        )
    }

    val ctx = localizedAppContext()
    val resolveStep: (Int) -> String = { resId -> ctx.getString(resId) }
    val resolveTitle: (Int) -> String = { resId -> ctx.getString(resId) }
    val resolveText: (Int) -> String = { resId -> ctx.getString(resId) }

    // Block unverified / dangerous asks locally — do not send to the model.
    if (assessment.blocksModel) {
        val (text, provenance) = AssistantSafety.buildLocalSafetyRedirect(
            assessment = assessment,
            emergencyCountry = emergencyCountry,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        Log.i(TAG, "assistant local safety redirect risk=${assessment.risk}")
        return AssistantReply(text = text, source = null, provenance = provenance)
    }

    // Life-threatening: still allow model, but ground with emergency + guide rules.
    val trustedGuide = AssistantSafety.formatTrustedGuideBlock(
        topic = assessment.topic,
        phase = assessment.preferredPhase,
        resolveStep = resolveStep,
        resolveTitle = resolveTitle,
        resolveText = resolveText,
    )
    val systemInstruction = AssistantSafety.buildSystemInstruction(
        replyLanguageName = replyLanguageName,
        trustedGuideBlock = trustedGuide,
        emergencyCountry = emergencyCountry,
        lifeThreatening = assessment.risk == PromptRisk.LifeThreatening,
    )
    val payload = AssistantSafety.buildRequestPayload(
        userPrompt = assessment.trimmedPrompt,
        systemInstruction = systemInstruction,
        familyPlanSnippet = null,
    )

    val model = buildAssistantModel(
        preferredMode = preferredMode,
        systemInstructionOverride = payload.systemInstruction,
    )
    val startedAt = System.currentTimeMillis()
    Log.i(TAG, "assistant generateContent starting mode=$preferredMode risk=${assessment.risk}")
    return try {
        val response = model.generateContent(payload.userPrompt)
        val finishReason = response.candidates.firstOrNull()?.finishReason
        if (finishReason != null && finishReason != FinishReason.STOP) {
            Log.e(TAG, "assistant generateContent incomplete finishReason=${finishReason.name}")
            throw AssistantGenerationException(
                message = messageForIncompleteFinish(finishReason),
                kind = if (
                    finishReason == FinishReason.SAFETY ||
                    finishReason == FinishReason.BLOCKLIST ||
                    finishReason == FinishReason.PROHIBITED_CONTENT
                ) {
                    AssistantErrorKind.SafetyBlocked
                } else {
                    AssistantErrorKind.Incomplete
                },
            )
        }
        val text = response.text?.trim().orEmpty()
        if (text.isEmpty()) {
            throw AssistantGenerationException(
                message = ctx.getString(R.string.assistant_error_empty_answer),
                kind = AssistantErrorKind.EmptyResponse,
            )
        }
        val onDeviceModelName = reportedOnDeviceModelName(model, response.inferenceSource)
        val finishedAt = System.currentTimeMillis()
        Log.i(
            TAG,
            "assistant generateContent completed after ${finishedAt - startedAt} ms " +
                "source=${response.inferenceSource} onDeviceModel=${onDeviceModelName ?: "none"}",
        )
        AssistantReply(
            text = text,
            source = response.inferenceSource,
            provenance = AssistantAnswerProvenance.ModelInference,
            onDeviceModelName = onDeviceModelName,
        )
    } catch (error: AssistantGenerationException) {
        maybeGuideFallbackOrThrow(
            error, assessment, emergencyCountry, resolveStep, resolveTitle, resolveText,
        )
    } catch (error: ResponseStoppedException) {
        val failedAt = System.currentTimeMillis()
        val finishReason = error.response.candidates.firstOrNull()?.finishReason
        Log.e(
            TAG,
            AssistantSafety.safeLogMessage(AssistantErrorKind.Incomplete, failedAt - startedAt),
        )
        maybeGuideFallbackOrThrow(
            AssistantGenerationException(
                message = messageForIncompleteFinish(finishReason),
                cause = error,
                kind = AssistantErrorKind.Incomplete,
            ),
            assessment,
            emergencyCountry,
            resolveStep,
            resolveTitle,
            resolveText,
        )
    } catch (error: Exception) {
        val failedAt = System.currentTimeMillis()
        val kind = AssistantSafety.classifyThrowable(error, preferredMode)
        Log.e(TAG, AssistantSafety.safeLogMessage(kind, failedAt - startedAt))
        maybeGuideFallbackOrThrow(
            AssistantGenerationException(
                message = messageForErrorKind(kind),
                cause = error,
                kind = kind,
            ),
            assessment,
            emergencyCountry,
            resolveStep,
            resolveTitle,
            resolveText,
        )
    }
}

private fun maybeGuideFallbackOrThrow(
    error: AssistantGenerationException,
    assessment: PromptSafetyAssessment,
    emergencyCountry: EmergencyCountryPreference,
    resolveStep: (Int) -> String,
    resolveTitle: (Int) -> String,
    resolveText: (Int) -> String,
): AssistantReply {
    val offlineLike = error.kind == AssistantErrorKind.Offline ||
        error.kind == AssistantErrorKind.Timeout ||
        error.kind == AssistantErrorKind.ServiceError ||
        error.kind == AssistantErrorKind.OnDeviceUnavailable ||
        error.kind == AssistantErrorKind.Quota ||
        error.kind == AssistantErrorKind.EmptyResponse
    if (offlineLike && assessment.topic != DisasterTopic.None) {
        val fallback = AssistantSafety.buildOfflineGuideFallback(
            assessment = assessment,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        if (fallback != null) {
            Log.i(TAG, "assistant trusted-guide fallback after kind=${error.kind}")
            return AssistantReply(
                text = fallback,
                source = null,
                provenance = AssistantAnswerProvenance.TrustedOfflineGuide,
            )
        }
    }
    if (assessment.risk == PromptRisk.LifeThreatening) {
        val (text, provenance) = AssistantSafety.buildLocalSafetyRedirect(
            assessment = assessment,
            emergencyCountry = emergencyCountry,
            resolveStep = resolveStep,
            resolveTitle = resolveTitle,
            resolveText = resolveText,
        )
        Log.i(TAG, "assistant life-threatening local fallback after kind=${error.kind}")
        return AssistantReply(text = text, source = null, provenance = provenance)
    }
    throw error
}

private fun messageForIncompleteFinish(finishReason: FinishReason?): String {
    val ctx = localizedAppContext()
    return when (finishReason) {
        FinishReason.MAX_TOKENS -> ctx.getString(R.string.assistant_error_max_tokens)
        FinishReason.SAFETY, FinishReason.BLOCKLIST, FinishReason.PROHIBITED_CONTENT ->
            ctx.getString(R.string.assistant_error_safety)
        else -> ctx.getString(R.string.assistant_error_incomplete)
    }
}

fun messageForErrorKind(kind: AssistantErrorKind): String {
    val ctx = localizedAppContext()
    return when (kind) {
        AssistantErrorKind.EmptyPrompt -> ctx.getString(R.string.assistant_error_empty_prompt)
        AssistantErrorKind.EmptyResponse -> ctx.getString(R.string.assistant_error_empty_answer)
        AssistantErrorKind.Offline -> ctx.getString(R.string.assistant_error_offline)
        AssistantErrorKind.Timeout -> ctx.getString(R.string.assistant_error_timeout)
        AssistantErrorKind.Quota -> ctx.getString(R.string.assistant_error_quota)
        AssistantErrorKind.ServiceError -> ctx.getString(R.string.assistant_error_service)
        AssistantErrorKind.OnDeviceUnavailable ->
            ctx.getString(R.string.assistant_error_on_device_unavailable)
        AssistantErrorKind.Incomplete -> ctx.getString(R.string.assistant_error_incomplete)
        AssistantErrorKind.SafetyBlocked -> ctx.getString(R.string.assistant_error_safety)
        AssistantErrorKind.Unknown -> ctx.getString(R.string.ai_error_generic)
    }
}

/**
 * Model id for an on-device turn only. Cloud turns stay unnamed so the UI cannot
 * present a Nano 4 id for a request that actually ran in the cloud.
 */
private suspend fun reportedOnDeviceModelName(
    model: com.google.firebase.ai.GenerativeModel,
    source: InferenceSource?,
): String? {
    if (source != InferenceSource.ON_DEVICE) return null
    return try {
        model.onDeviceExtension?.getModelName()?.trim()?.takeIf { it.isNotEmpty() }
    } catch (error: Exception) {
        Log.w(TAG, "getModelName failed after an on-device turn")
        null
    }
}

/**
 * Official hybrid entry point and shared builder for readiness (check/download/warmUp).
 *
 * Cloud model name is required for PREFER_ON_DEVICE / PREFER_IN_CLOUD / ONLY_IN_CLOUD.
 * [ON_DEVICE_MODEL_CATEGORY] is [OnDeviceModelOption.PREVIEW] (Gemini Nano 4 Full category).
 * [com.google.firebase.ai.type.GenerateContentResponse.inferenceSource] is
 * [InferenceSource.ON_DEVICE] or [InferenceSource.IN_CLOUD].
 */
internal fun buildAssistantModel(
    preferredMode: AssistantInferenceMode,
    replyLanguageName: String? = null,
    systemInstructionOverride: String? = null,
) =
    Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            // Explicit cloud-hosted model (no SDK default). Shared with CloudInference.kt.
            modelName = CLOUD_TEST_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = CLOUD_MAX_OUTPUT_TOKENS
                // Keep cloud output budget for the user-visible answer.
                thinkingConfig = thinkingConfig {
                    thinkingBudget = 0
                }
            },
            systemInstruction = content {
                text(
                    systemInstructionOverride
                        ?: AssistantSafety.buildSystemInstruction(replyLanguageName = replyLanguageName),
                )
            },
            requestOptions = RequestOptions(timeoutInMillis = 180_000),
            onDeviceConfig = preferredMode.toOnDeviceConfig(),
        )
