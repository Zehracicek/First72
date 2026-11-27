package com.first72

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.RequestOptions
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig

private const val TAG = "CloudInference"

const val CLOUD_TEST_MODEL = "gemini-4-hydrogen"

const val CLOUD_TEST_PROMPT =
    "Reply with one short English sentence confirming that you received this message."

suspend fun requestCloudInference(
    prompt: String = CLOUD_TEST_PROMPT,
): String {
    val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(
            modelName = CLOUD_TEST_MODEL,
            generationConfig = generationConfig {
                maxOutputTokens = 64
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            requestOptions = RequestOptions(timeoutInMillis = 180_000),
        )
    val startedAt = System.currentTimeMillis()
    Log.i(TAG, "generateContent starting at $startedAt")
    val text = try {
        val responseText = model.generateContent(prompt).text
        val finishedAt = System.currentTimeMillis()
        Log.i(
            TAG,
            "generateContent completed at $finishedAt after ${finishedAt - startedAt} ms, " +
                "textPresent=${responseText != null}",
        )
        responseText
    } catch (error: Exception) {
        val failedAt = System.currentTimeMillis()
        // Privacy: log exception types only — never prompt text or full user messages.
        Log.e(
            TAG,
            "generateContent failed at $failedAt after ${failedAt - startedAt} ms " +
                "types=${error.describeTypesOnly()}",
        )
        throw error
    }
    return text ?: throw IllegalStateException("Cloud model returned no text.")
}

private fun Throwable.describeTypesOnly(): String {
    val seen = HashSet<Throwable>()
    return buildString {
        var current: Throwable? = this@describeTypesOnly
        var depth = 0
        while (current != null && seen.add(current)) {
            if (depth > 0) append(" <- ")
            append(current.javaClass.simpleName)
            current = current.cause
            depth++
        }
    }
}
