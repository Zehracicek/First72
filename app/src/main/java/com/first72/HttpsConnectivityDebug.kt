package com.first72

import android.os.SystemClock
import android.util.Log
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val TAG = "HttpsConnectivityDebug"
private const val DEBUG_URL = "https://firebasevertexai.googleapis.com/"
private const val TIMEOUT_MS = 15_000

/**
 * Temporary manual HTTPS connectivity probe.
 * Uses HttpURLConnection only — no API key, App Check token, or other credentials.
 */
suspend fun runHttpsConnectivityDebug() {
    withContext(Dispatchers.IO) {
        val startedAt = SystemClock.elapsedRealtime()
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(DEBUG_URL).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                instanceFollowRedirects = true
                useCaches = false
            }
            val statusCode = connection.responseCode
            val durationMs = SystemClock.elapsedRealtime() - startedAt
            Log.i(TAG, "HTTPS GET status=$statusCode durationMs=$durationMs")
        } catch (error: Exception) {
            val durationMs = SystemClock.elapsedRealtime() - startedAt
            Log.e(
                TAG,
                "HTTPS GET failed after ${durationMs}ms: ${error.javaClass.name}: ${error.message}",
                error,
            )
        } finally {
            connection?.disconnect()
        }
    }
}
