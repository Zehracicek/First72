package com.first72.data

import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import com.first72.R

/**
 * Emergency country preference — **independent of UI language**.
 * Only Türkiye has a verified public emergency number in this app (112).
 * Do not invent numbers for other countries; users enter a custom dial number.
 */
enum class EmergencyCountryPreference(
    val isoCode: String,
    @StringRes val labelRes: Int,
) {
    Turkey("TR", R.string.emergency_country_turkey),
    Other("OTHER", R.string.emergency_country_other),
    ;

    companion object {
        fun fromStorage(value: String?): EmergencyCountryPreference =
            entries.find { it.name.equals(value, ignoreCase = true) }
                ?: entries.find { it.isoCode.equals(value, ignoreCase = true) }
                // Unset → Türkiye (only verified public number). Language remains independent.
                ?: Turkey
    }
}

enum class EmergencyNumberSource {
    /** Verified public number for Türkiye only. */
    VerifiedTurkey112,
    /** User-entered number stored on-device. */
    Custom,
}

sealed class EmergencyDialTarget {
    data class Ready(
        val number: String,
        val source: EmergencyNumberSource,
    ) : EmergencyDialTarget()

    /** Other country (or blank custom) with no inventable public number. */
    data object NeedsCustomNumber : EmergencyDialTarget()
}

/**
 * Pure resolver for unit tests — no Context, no network, no invented country numbers.
 */
object EmergencyNumberResolver {
    const val TURKEY_EMERGENCY_NUMBER = "112"

    fun resolve(
        country: EmergencyCountryPreference,
        customNumber: String,
    ): EmergencyDialTarget {
        val custom = sanitizeDialNumber(customNumber)
        if (isDialable(custom)) {
            return EmergencyDialTarget.Ready(custom, EmergencyNumberSource.Custom)
        }
        return when (country) {
            EmergencyCountryPreference.Turkey -> EmergencyDialTarget.Ready(
                number = TURKEY_EMERGENCY_NUMBER,
                source = EmergencyNumberSource.VerifiedTurkey112,
            )
            EmergencyCountryPreference.Other -> EmergencyDialTarget.NeedsCustomNumber
        }
    }

    /**
     * Keep characters that are valid in a `tel:` URI for [ACTION_DIAL].
     * Strips spaces and decorative punctuation; does not place a call.
     */
    fun sanitizeDialNumber(raw: String): String =
        raw.filter { ch ->
            ch.isDigit() || ch == '+' || ch == '*' || ch == '#'
        }

    /** True when sanitized value contains at least one digit (not only + * #). */
    fun isDialable(raw: String): Boolean =
        sanitizeDialNumber(raw).any { it.isDigit() }

    fun telUri(number: String): String = "tel:${sanitizeDialNumber(number)}"

    /**
     * Explicit dialer intent — always [Intent.ACTION_DIAL] + sanitized `tel:` URI.
     * Never [Intent.ACTION_CALL].
     */
    fun dialIntent(number: String): Intent =
        Intent(Intent.ACTION_DIAL, Uri.parse(telUri(number)))
}

/** OfflineContent guide ids surfaced as SOS quick tips (During phase, first step). */
object SosQuickGuides {
    val guideIds: List<String> = listOf(
        "earthquake",
        "fire",
        "flood",
        "power_outage",
    )

    fun guides(): List<Guide> = guideIds.mapNotNull { guideById(it) }
}
