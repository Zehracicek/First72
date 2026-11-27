package com.first72.data

import androidx.annotation.StringRes
import com.first72.R
import java.util.UUID

enum class FamilyRelationship(@StringRes val labelRes: Int) {
    Self(R.string.family_rel_self),
    Spouse(R.string.family_rel_spouse),
    Parent(R.string.family_rel_parent),
    Child(R.string.family_rel_child),
    Sibling(R.string.family_rel_sibling),
    Grandparent(R.string.family_rel_grandparent),
    Other(R.string.family_rel_other),
    ;

    companion object {
        fun fromStorage(value: String?): FamilyRelationship =
            entries.find { it.name.equals(value, ignoreCase = true) } ?: Other
    }
}

data class FamilyMember(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val relationship: FamilyRelationship = FamilyRelationship.Other,
    val phone: String = "",
    val notes: String = "",
)

data class MeetingPointDetail(
    val label: String = "",
    val address: String = "",
    val notes: String = "",
    /** Optional coordinates as plain text only — no maps API / GPS write. */
    val latitude: String = "",
    val longitude: String = "",
) {
    val isAddressFilled: Boolean get() = address.isNotBlank()
}

data class CommunicationPlanDetail(
    val outOfAreaName: String = "",
    val outOfAreaPhone: String = "",
    val preferredMethod: String = "",
    val schoolWorkNotes: String = "",
    val otherInstructions: String = "",
) {
    val hasOutOfAreaContact: Boolean
        get() = outOfAreaName.isNotBlank() || outOfAreaPhone.isNotBlank()

    val hasMethodOrInstructions: Boolean
        get() = preferredMethod.isNotBlank() || otherInstructions.isNotBlank()
}

/**
 * Full offline Family Emergency Plan. Stored only on-device via DataStore.
 * Never uploaded to Firebase by this app.
 */
data class FamilyEmergencyPlan(
    val members: List<FamilyMember> = emptyList(),
    val primaryMeeting: MeetingPointDetail = MeetingPointDetail(),
    val secondaryMeeting: MeetingPointDetail = MeetingPointDetail(),
    val communication: CommunicationPlanDetail = CommunicationPlanDetail(),
    val emergencyNotes: String = "",
)

/**
 * Honest completion over **plan fields only** (not checklist/kit).
 * Six equal checkpoints → percent 0–100.
 */
object FamilyPlanCompletion {
    const val CHECKPOINT_COUNT = 6

    fun checkpoints(plan: FamilyEmergencyPlan): List<Boolean> = listOf(
        plan.members.any { it.name.isNotBlank() },
        plan.primaryMeeting.isAddressFilled,
        plan.secondaryMeeting.isAddressFilled,
        plan.communication.hasOutOfAreaContact,
        plan.communication.hasMethodOrInstructions,
        plan.emergencyNotes.isNotBlank(),
    )

    fun filledCount(plan: FamilyEmergencyPlan): Int = checkpoints(plan).count { it }

    fun percent(plan: FamilyEmergencyPlan): Int {
        val filled = filledCount(plan)
        return if (CHECKPOINT_COUNT == 0) 0 else (filled * 100) / CHECKPOINT_COUNT
    }
}

/**
 * Lightweight JSON array codec for members — pure Kotlin (unit-testable, no new deps).
 * Escapes strings so PII can contain quotes/newlines safely on-device.
 */
object FamilyPlanJson {
    fun membersToJson(members: List<FamilyMember>): String =
        members.joinToString(prefix = "[", postfix = "]") { member ->
            "{" +
                "\"id\":${jsonString(member.id)}," +
                "\"name\":${jsonString(member.name)}," +
                "\"relationship\":${jsonString(member.relationship.name)}," +
                "\"phone\":${jsonString(member.phone)}," +
                "\"notes\":${jsonString(member.notes)}" +
                "}"
        }

    fun membersFromJson(raw: String?): List<FamilyMember> {
        if (raw.isNullOrBlank()) return emptyList()
        val trimmed = raw.trim()
        if (!trimmed.startsWith("[") || !trimmed.endsWith("]")) return emptyList()
        val body = trimmed.substring(1, trimmed.length - 1).trim()
        if (body.isEmpty()) return emptyList()
        return try {
            splitObjects(body).mapNotNull { obj ->
                val map = parseObject(obj) ?: return@mapNotNull null
                FamilyMember(
                    id = map["id"].orEmpty().ifBlank { UUID.randomUUID().toString() },
                    name = map["name"].orEmpty(),
                    relationship = FamilyRelationship.fromStorage(map["relationship"]),
                    phone = map["phone"].orEmpty(),
                    notes = map["notes"].orEmpty(),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun jsonString(value: String): String =
        buildString {
            append('"')
            value.forEach { ch ->
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(ch)
                }
            }
            append('"')
        }

    private fun splitObjects(body: String): List<String> {
        val out = mutableListOf<String>()
        var depth = 0
        var inString = false
        var escape = false
        val current = StringBuilder()
        body.forEach { ch ->
            if (escape) {
                current.append(ch)
                escape = false
                return@forEach
            }
            when {
                ch == '\\' && inString -> {
                    current.append(ch)
                    escape = true
                }
                ch == '"' -> {
                    inString = !inString
                    current.append(ch)
                }
                !inString && ch == '{' -> {
                    depth++
                    current.append(ch)
                }
                !inString && ch == '}' -> {
                    depth--
                    current.append(ch)
                    if (depth == 0) {
                        out += current.toString().trim()
                        current.clear()
                    }
                }
                !inString && ch == ',' && depth == 0 -> Unit
                else -> if (depth > 0) current.append(ch)
            }
        }
        return out
    }

    private fun parseObject(raw: String): Map<String, String>? {
        val trimmed = raw.trim()
        if (!trimmed.startsWith("{") || !trimmed.endsWith("}")) return null
        val body = trimmed.substring(1, trimmed.length - 1)
        val map = linkedMapOf<String, String>()
        var i = 0
        while (i < body.length) {
            while (i < body.length && (body[i].isWhitespace() || body[i] == ',')) i++
            if (i >= body.length) break
            if (body[i] != '"') return null
            val key = readQuoted(body, i) ?: return null
            i = key.second
            while (i < body.length && body[i].isWhitespace()) i++
            if (i >= body.length || body[i] != ':') return null
            i++
            while (i < body.length && body[i].isWhitespace()) i++
            if (i >= body.length || body[i] != '"') return null
            val value = readQuoted(body, i) ?: return null
            i = value.second
            map[key.first] = value.first
        }
        return map
    }

    private fun readQuoted(source: String, start: Int): Pair<String, Int>? {
        if (start >= source.length || source[start] != '"') return null
        val out = StringBuilder()
        var i = start + 1
        while (i < source.length) {
            val ch = source[i]
            when {
                ch == '\\' && i + 1 < source.length -> {
                    when (val next = source[i + 1]) {
                        'n' -> out.append('\n')
                        'r' -> out.append('\r')
                        't' -> out.append('\t')
                        '"', '\\' -> out.append(next)
                        else -> out.append(next)
                    }
                    i += 2
                }
                ch == '"' -> return out.toString() to (i + 1)
                else -> {
                    out.append(ch)
                    i++
                }
            }
        }
        return null
    }
}
