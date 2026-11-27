package com.first72.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.familyPlanDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "first72_family_plan",
)

/**
 * Offline-first Family Emergency Plan store (DataStore Preferences).
 * PII stays on device — never logged and never uploaded by this class.
 */
class FamilyPlanStore(private val context: Context) {
    val plan: Flow<FamilyEmergencyPlan> =
        context.familyPlanDataStore.data.map { prefs -> mapPrefs(prefs) }

    fun emptyPlan(): FamilyEmergencyPlan = FamilyEmergencyPlan()

    suspend fun save(plan: FamilyEmergencyPlan) {
        context.familyPlanDataStore.edit { prefs ->
            writePlan(prefs, plan)
        }
    }

    /**
     * Insert or update one member, then persist the **full** plan snapshot.
     * Writing only `members_json` would flip the store into “modern” mode and drop
     * in-memory legacy meeting/contact migration on the next read.
     */
    suspend fun upsertMember(member: FamilyMember) {
        context.familyPlanDataStore.edit { prefs ->
            val current = mapPrefs(prefs)
            val nextMembers = if (current.members.any { it.id == member.id }) {
                current.members.map { if (it.id == member.id) member else it }
            } else {
                current.members + member
            }
            writePlan(prefs, current.copy(members = nextMembers))
        }
    }

    suspend fun deleteMember(memberId: String) {
        context.familyPlanDataStore.edit { prefs ->
            val current = mapPrefs(prefs)
            writePlan(
                prefs,
                current.copy(members = current.members.filterNot { it.id == memberId }),
            )
        }
    }

    /**
     * Section updates read-modify-write inside [edit] so a stale UI snapshot cannot
     * overwrite concurrent member/meeting/comms/notes changes.
     */
    suspend fun updateMeetings(primary: MeetingPointDetail, secondary: MeetingPointDetail) {
        context.familyPlanDataStore.edit { prefs ->
            writePlan(
                prefs,
                mapPrefs(prefs).copy(
                    primaryMeeting = primary,
                    secondaryMeeting = secondary,
                ),
            )
        }
    }

    suspend fun updateCommunication(communication: CommunicationPlanDetail) {
        context.familyPlanDataStore.edit { prefs ->
            writePlan(prefs, mapPrefs(prefs).copy(communication = communication))
        }
    }

    suspend fun updateNotes(notes: String) {
        context.familyPlanDataStore.edit { prefs ->
            writePlan(prefs, mapPrefs(prefs).copy(emergencyNotes = notes))
        }
    }

    private fun writePlan(prefs: MutablePreferences, plan: FamilyEmergencyPlan) {
        prefs[KEY_MEMBERS_JSON] = FamilyPlanJson.membersToJson(plan.members)
        writeMeeting(prefs, KEY_PRIMARY_PREFIX, plan.primaryMeeting)
        writeMeeting(prefs, KEY_SECONDARY_PREFIX, plan.secondaryMeeting)
        prefs[KEY_OUT_NAME] = plan.communication.outOfAreaName
        prefs[KEY_OUT_PHONE] = plan.communication.outOfAreaPhone
        prefs[KEY_PREF_METHOD] = plan.communication.preferredMethod
        prefs[KEY_SCHOOL_WORK] = plan.communication.schoolWorkNotes
        prefs[KEY_OTHER_INSTRUCTIONS] = plan.communication.otherInstructions
        prefs[KEY_EMERGENCY_NOTES] = plan.emergencyNotes
        // Clear legacy simple-plan keys after a successful modern write.
        prefs.remove(KEY_LEGACY_MEETING)
        prefs.remove(KEY_LEGACY_C1_NAME)
        prefs.remove(KEY_LEGACY_C1_PHONE)
        prefs.remove(KEY_LEGACY_C2_NAME)
        prefs.remove(KEY_LEGACY_C2_PHONE)
    }

    private fun mapPrefs(prefs: Preferences): FamilyEmergencyPlan {
        val membersJson = prefs[KEY_MEMBERS_JSON]
        val hasModern = membersJson != null ||
            prefs[KEY_PRIMARY_ADDRESS] != null ||
            prefs[KEY_EMERGENCY_NOTES] != null ||
            prefs[KEY_OUT_NAME] != null

        if (!hasModern) {
            return FamilyPlanLegacy.migrate(prefs)
        }

        return FamilyEmergencyPlan(
            members = FamilyPlanJson.membersFromJson(membersJson),
            primaryMeeting = readMeeting(prefs, KEY_PRIMARY_PREFIX),
            secondaryMeeting = readMeeting(prefs, KEY_SECONDARY_PREFIX),
            communication = CommunicationPlanDetail(
                outOfAreaName = prefs[KEY_OUT_NAME].orEmpty(),
                outOfAreaPhone = prefs[KEY_OUT_PHONE].orEmpty(),
                preferredMethod = prefs[KEY_PREF_METHOD].orEmpty(),
                schoolWorkNotes = prefs[KEY_SCHOOL_WORK].orEmpty(),
                otherInstructions = prefs[KEY_OTHER_INSTRUCTIONS].orEmpty(),
            ),
            emergencyNotes = prefs[KEY_EMERGENCY_NOTES].orEmpty(),
        )
    }

    private fun writeMeeting(
        prefs: MutablePreferences,
        prefix: String,
        point: MeetingPointDetail,
    ) {
        prefs[stringPreferencesKey("${prefix}_label")] = point.label
        prefs[stringPreferencesKey("${prefix}_address")] = point.address
        prefs[stringPreferencesKey("${prefix}_notes")] = point.notes
        prefs[stringPreferencesKey("${prefix}_lat")] = point.latitude
        prefs[stringPreferencesKey("${prefix}_lng")] = point.longitude
    }

    private fun readMeeting(prefs: Preferences, prefix: String): MeetingPointDetail =
        MeetingPointDetail(
            label = prefs[stringPreferencesKey("${prefix}_label")].orEmpty(),
            address = prefs[stringPreferencesKey("${prefix}_address")].orEmpty(),
            notes = prefs[stringPreferencesKey("${prefix}_notes")].orEmpty(),
            latitude = prefs[stringPreferencesKey("${prefix}_lat")].orEmpty(),
            longitude = prefs[stringPreferencesKey("${prefix}_lng")].orEmpty(),
        )

    companion object {
        private const val KEY_PRIMARY_PREFIX = "primary"
        private const val KEY_SECONDARY_PREFIX = "secondary"

        private val KEY_MEMBERS_JSON = stringPreferencesKey("members_json")
        private val KEY_PRIMARY_ADDRESS = stringPreferencesKey("primary_address")
        private val KEY_OUT_NAME = stringPreferencesKey("out_of_area_name")
        private val KEY_OUT_PHONE = stringPreferencesKey("out_of_area_phone")
        private val KEY_PREF_METHOD = stringPreferencesKey("preferred_method")
        private val KEY_SCHOOL_WORK = stringPreferencesKey("school_work_notes")
        private val KEY_OTHER_INSTRUCTIONS = stringPreferencesKey("other_instructions")
        private val KEY_EMERGENCY_NOTES = stringPreferencesKey("emergency_notes")

        internal val KEY_LEGACY_MEETING = stringPreferencesKey("meeting_point")
        internal val KEY_LEGACY_C1_NAME = stringPreferencesKey("contact1_name")
        internal val KEY_LEGACY_C1_PHONE = stringPreferencesKey("contact1_phone")
        internal val KEY_LEGACY_C2_NAME = stringPreferencesKey("contact2_name")
        internal val KEY_LEGACY_C2_PHONE = stringPreferencesKey("contact2_phone")
    }
}

/** Pure legacy → modern mapping for unit tests (no Context). */
internal object FamilyPlanLegacy {
    fun migrate(
        meeting: String,
        c1Name: String,
        c1Phone: String,
        c2Name: String,
        c2Phone: String,
    ): FamilyEmergencyPlan {
        if (meeting.isBlank() && c1Name.isBlank() && c2Name.isBlank()) {
            return FamilyEmergencyPlan()
        }
        val members = buildList {
            if (c1Name.isNotBlank() || c1Phone.isNotBlank()) {
                add(
                    FamilyMember(
                        name = c1Name,
                        relationship = FamilyRelationship.Parent,
                        phone = c1Phone,
                    ),
                )
            }
            if (c2Name.isNotBlank() || c2Phone.isNotBlank()) {
                add(
                    FamilyMember(
                        name = c2Name,
                        relationship = FamilyRelationship.Parent,
                        phone = c2Phone,
                    ),
                )
            }
        }
        return FamilyEmergencyPlan(
            members = members,
            primaryMeeting = MeetingPointDetail(address = meeting),
        )
    }

    fun migrate(prefs: Preferences): FamilyEmergencyPlan = migrate(
        meeting = prefs[FamilyPlanStore.KEY_LEGACY_MEETING].orEmpty(),
        c1Name = prefs[FamilyPlanStore.KEY_LEGACY_C1_NAME].orEmpty(),
        c1Phone = prefs[FamilyPlanStore.KEY_LEGACY_C1_PHONE].orEmpty(),
        c2Name = prefs[FamilyPlanStore.KEY_LEGACY_C2_NAME].orEmpty(),
        c2Phone = prefs[FamilyPlanStore.KEY_LEGACY_C2_PHONE].orEmpty(),
    )
}
