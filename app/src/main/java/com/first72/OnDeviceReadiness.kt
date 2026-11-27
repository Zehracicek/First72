@file:OptIn(PublicPreviewAPI::class)

package com.first72

import android.util.Log
import androidx.annotation.StringRes
import com.google.firebase.ai.DownloadStatus
import com.google.firebase.ai.OnDeviceModelStatus
import com.google.firebase.ai.type.PublicPreviewAPI
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex

private const val TAG = "OnDeviceReadiness"

/**
 * Honest, non-blocking on-device readiness using official hybrid Android APIs:
 * [com.google.firebase.ai.OnDeviceExtension.checkStatus],
 * [com.google.firebase.ai.OnDeviceExtension.download],
 * [com.google.firebase.ai.OnDeviceExtension.warmUp].
 *
 * Docs:
 * - https://firebase.google.com/docs/ai-logic/hybrid/android/get-started (Step 4 + warmUp)
 * - https://firebase.google.com/docs/ai-logic/hybrid/android/configuration-options
 *
 * Never invents “On-device ready” / Nano 4 success. Inference remains free to run;
 * PREFER_ON_DEVICE still falls back to cloud when the model is unavailable.
 */
data class OnDeviceReadinessSnapshot(
    val sdkStatus: OnDeviceModelStatus? = null,
    val phase: OnDeviceReadinessPhase = OnDeviceReadinessPhase.Idle,
    val userLabel: String = "",
    val detail: String? = null,
    val onDeviceModelName: String? = null,
    val lastError: String? = null,
    val bytesHint: String? = null,
    val warmedUp: Boolean = false,
)

enum class OnDeviceReadinessPhase {
    Idle,
    Checking,
    Downloadable,
    Downloading,
    Available,
    WarmingUp,
    Unavailable,
    Unknown,
}

object OnDeviceReadiness {
    private val mutex = Mutex()
    private val _snapshot = MutableStateFlow(OnDeviceReadinessSnapshot())
    val snapshot: StateFlow<OnDeviceReadinessSnapshot> = _snapshot.asStateFlow()

    private fun str(@StringRes id: Int): String =
        LocaleManager.wrap(First72Application.instance).getString(id)

    private fun str(@StringRes id: Int, vararg args: Any): String =
        LocaleManager.wrap(First72Application.instance).getString(id, *args)

    /**
     * Check status; if DOWNLOADABLE/DOWNLOADING, collect [download]; if AVAILABLE, optional [warmUp].
     * Safe to call from Application or AI screen — never blocks the UI thread caller.
     * Concurrent callers skip (observe [snapshot]) so a second open does not reset status mid-prep.
     */
    suspend fun refreshAndPrepare(
        reason: String,
        warmUpWhenAvailable: Boolean = true,
        downloadIfNeeded: Boolean = true,
    ): OnDeviceReadinessSnapshot {
        if (!mutex.tryLock()) {
            Log.i(TAG, "refreshAndPrepare skipped (already in progress) reason=$reason")
            return _snapshot.value
        }
        try {
            return refreshAndPrepareLocked(reason, warmUpWhenAvailable, downloadIfNeeded)
        } finally {
            mutex.unlock()
        }
    }

    private suspend fun refreshAndPrepareLocked(
        reason: String,
        warmUpWhenAvailable: Boolean,
        downloadIfNeeded: Boolean,
    ): OnDeviceReadinessSnapshot {
        Log.i(TAG, "refreshAndPrepare reason=$reason")
        _snapshot.update {
            it.copy(
                phase = OnDeviceReadinessPhase.Checking,
                userLabel = str(R.string.readiness_label_checking),
                lastError = null,
                bytesHint = null,
            )
        }

        val extension = try {
            buildAssistantModel(AssistantInferenceMode.PreferOnDevice).onDeviceExtension
        } catch (error: Exception) {
            Log.w(TAG, "Unable to build hybrid model for readiness", error)
            return publishUnknown(
                str(R.string.readiness_detail_api_error, error.message.orEmpty()),
            )
        }

        if (extension == null) {
            return publishUnavailable(
                label = str(R.string.readiness_label_extension_unavailable),
                detail = str(R.string.readiness_detail_extension_unavailable),
            )
        }

        val status = try {
            extension.checkStatus()
        } catch (error: Exception) {
            Log.w(TAG, "checkStatus failed", error)
            return publishUnknown(
                str(R.string.readiness_detail_status_check_failed, error.message.orEmpty()),
            )
        }

        Log.i(TAG, "checkStatus=$status reason=$reason")

        when (status) {
            OnDeviceModelStatus.UNAVAILABLE -> {
                return publishUnavailable(
                    label = str(R.string.readiness_label_unavailable_device),
                    detail = str(R.string.readiness_detail_unavailable_nano),
                )
            }

            OnDeviceModelStatus.DOWNLOADING, OnDeviceModelStatus.DOWNLOADABLE -> {
                val alreadyDownloading = status == OnDeviceModelStatus.DOWNLOADING
                _snapshot.update {
                    it.copy(
                        sdkStatus = status,
                        phase = if (alreadyDownloading) {
                            OnDeviceReadinessPhase.Downloading
                        } else {
                            OnDeviceReadinessPhase.Downloadable
                        },
                        userLabel = if (alreadyDownloading) {
                            str(R.string.readiness_label_downloading)
                        } else {
                            str(R.string.readiness_label_downloadable)
                        },
                        detail = when {
                            !downloadIfNeeded -> str(R.string.readiness_detail_download_skip)
                            alreadyDownloading -> str(R.string.readiness_detail_download_in_progress)
                            else -> str(R.string.readiness_detail_download_starting)
                        },
                        warmedUp = false,
                    )
                }
                if (!downloadIfNeeded) return _snapshot.value

                val downloadOk = collectDownload(extension)
                if (!downloadOk) return _snapshot.value

                val after = runCatching { extension.checkStatus() }.getOrNull()
                if (after == OnDeviceModelStatus.AVAILABLE) {
                    return finishAvailable(extension, warmUpWhenAvailable)
                }
                return _snapshot.value
            }

            OnDeviceModelStatus.AVAILABLE -> {
                return finishAvailable(extension, warmUpWhenAvailable)
            }

            else -> {
                return publishUnknown(
                    str(R.string.readiness_detail_unrecognized_status, status.toString()),
                )
            }
        }
    }

    /** @return false if download failed or was interrupted (snapshot already updated). */
    private suspend fun collectDownload(
        extension: com.google.firebase.ai.OnDeviceExtension,
    ): Boolean {
        var failed = false
        try {
            extension.download().collect { downloadStatus ->
                when (downloadStatus) {
                    is DownloadStatus.DownloadStarted -> {
                        Log.i(TAG, "download started bytes=${downloadStatus.bytesToDownload}")
                        _snapshot.update {
                            it.copy(
                                phase = OnDeviceReadinessPhase.Downloading,
                                userLabel = str(R.string.readiness_label_downloading),
                                bytesHint = str(
                                    R.string.readiness_bytes_starting,
                                    downloadStatus.bytesToDownload,
                                ),
                                detail = str(R.string.readiness_detail_download_bg),
                                lastError = null,
                            )
                        }
                    }
                    is DownloadStatus.DownloadInProgress -> {
                        _snapshot.update {
                            it.copy(
                                phase = OnDeviceReadinessPhase.Downloading,
                                userLabel = str(R.string.readiness_label_downloading),
                                bytesHint = str(
                                    R.string.readiness_bytes_downloaded,
                                    downloadStatus.totalBytesDownloaded,
                                ),
                            )
                        }
                    }
                    is DownloadStatus.DownloadCompleted -> {
                        Log.i(TAG, "download completed")
                        _snapshot.update {
                            it.copy(
                                sdkStatus = OnDeviceModelStatus.AVAILABLE,
                                phase = OnDeviceReadinessPhase.Available,
                                userLabel = str(R.string.readiness_label_available),
                                detail = str(R.string.readiness_detail_download_finished),
                                bytesHint = null,
                                lastError = null,
                            )
                        }
                    }
                    is DownloadStatus.DownloadFailed -> {
                        failed = true
                        Log.e(TAG, "download failed", downloadStatus.exception)
                        _snapshot.update {
                            it.copy(
                                phase = OnDeviceReadinessPhase.Downloadable,
                                userLabel = str(R.string.readiness_label_download_failed),
                                detail = str(R.string.readiness_detail_download_failed),
                                lastError = downloadStatus.exception.message,
                                bytesHint = null,
                            )
                        }
                    }
                }
            }
        } catch (error: Exception) {
            Log.e(TAG, "download collect failed", error)
            _snapshot.update {
                it.copy(
                    userLabel = str(R.string.readiness_label_download_interrupted),
                    detail = str(R.string.readiness_detail_download_interrupted),
                    lastError = error.message,
                )
            }
            return false
        }
        return !failed
    }

    private suspend fun finishAvailable(
        extension: com.google.firebase.ai.OnDeviceExtension,
        warmUpWhenAvailable: Boolean,
    ): OnDeviceReadinessSnapshot {
        val modelName = runCatching { extension.getModelName() }.getOrNull()
        _snapshot.update {
            it.copy(
                sdkStatus = OnDeviceModelStatus.AVAILABLE,
                phase = OnDeviceReadinessPhase.Available,
                userLabel = str(R.string.readiness_label_available),
                detail = str(R.string.readiness_detail_available_disclaimer),
                onDeviceModelName = modelName,
                lastError = null,
            )
        }
        if (!warmUpWhenAvailable) return _snapshot.value

        _snapshot.update {
            it.copy(
                phase = OnDeviceReadinessPhase.WarmingUp,
                userLabel = str(R.string.readiness_label_warming_up),
                detail = str(R.string.readiness_detail_warming_up),
            )
        }
        return try {
            extension.warmUp()
            Log.i(TAG, "warmUp completed modelName=$modelName")
            _snapshot.update {
                it.copy(
                    phase = OnDeviceReadinessPhase.Available,
                    userLabel = str(R.string.readiness_label_available_warmed),
                    detail = str(R.string.readiness_detail_warmup_done),
                    warmedUp = true,
                    onDeviceModelName = modelName,
                )
            }
            _snapshot.value
        } catch (error: Exception) {
            Log.w(TAG, "warmUp failed (non-fatal)", error)
            _snapshot.update {
                it.copy(
                    phase = OnDeviceReadinessPhase.Available,
                    userLabel = str(R.string.readiness_label_available),
                    detail = str(R.string.readiness_detail_warmup_failed),
                    lastError = error.message,
                    warmedUp = false,
                    onDeviceModelName = modelName,
                )
            }
            _snapshot.value
        }
    }

    private fun publishUnavailable(label: String, detail: String): OnDeviceReadinessSnapshot {
        _snapshot.update {
            it.copy(
                sdkStatus = OnDeviceModelStatus.UNAVAILABLE,
                phase = OnDeviceReadinessPhase.Unavailable,
                userLabel = label,
                detail = detail,
                warmedUp = false,
                onDeviceModelName = null,
            )
        }
        return _snapshot.value
    }

    private fun publishUnknown(detail: String): OnDeviceReadinessSnapshot {
        _snapshot.update {
            it.copy(
                sdkStatus = null,
                phase = OnDeviceReadinessPhase.Unknown,
                userLabel = str(R.string.readiness_label_unknown),
                detail = detail,
                warmedUp = false,
            )
        }
        return _snapshot.value
    }
}

/** Developer-facing summary for Settings diagnostics (AICore Preview enrollment). */
fun onDeviceReadinessDeveloperBlurb(snapshot: OnDeviceReadinessSnapshot): String {
    val ctx = LocaleManager.wrap(First72Application.instance)
    return buildString {
        appendLine(
            ctx.getString(
                R.string.readiness_dev_blurb_sdk_status,
                snapshot.sdkStatus?.toString() ?: "null",
            ),
        )
        appendLine(ctx.getString(R.string.readiness_dev_blurb_phase, snapshot.phase.toString()))
        appendLine(ctx.getString(R.string.readiness_dev_blurb_label, snapshot.userLabel))
        appendLine(
            ctx.getString(
                R.string.readiness_dev_blurb_model_name,
                snapshot.onDeviceModelName
                    ?: ctx.getString(R.string.readiness_dev_blurb_model_none),
            ),
        )
        appendLine(
            ctx.getString(R.string.readiness_dev_blurb_warmed_up, snapshot.warmedUp.toString()),
        )
        if (snapshot.bytesHint != null) {
            appendLine(ctx.getString(R.string.readiness_dev_blurb_bytes, snapshot.bytesHint))
        }
        if (snapshot.detail != null) {
            appendLine(ctx.getString(R.string.readiness_dev_blurb_detail, snapshot.detail))
        }
        if (snapshot.lastError != null) {
            appendLine(ctx.getString(R.string.readiness_dev_blurb_last_error, snapshot.lastError))
        }
        appendLine()
        appendLine(ctx.getString(R.string.readiness_dev_blurb_hybrid_config))
        appendLine(ctx.getString(R.string.readiness_dev_blurb_preview_note))
        appendLine(ctx.getString(R.string.readiness_dev_blurb_emulator_note))
    }
}
