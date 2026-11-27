package com.first72.data

/**
 * Fictional household used only to fill an empty install.
 * Phone fields are short placeholders, not real numbers.
 */
object DemoSampleData {
    const val DISPLAY_NAME = "Zehra Çiçek"

    fun familyPlan(): FamilyEmergencyPlan = FamilyEmergencyPlan(
        members = listOf(
            FamilyMember(
                id = "sample-zehra",
                name = "Zehra Çiçek",
                relationship = FamilyRelationship.Self,
                phone = "1111",
                notes = "Keeps the go-bag by the apartment door.",
            ),
            FamilyMember(
                id = "sample-kerem",
                name = "Kerem Yılmaz",
                relationship = FamilyRelationship.Spouse,
                phone = "2222",
                notes = "Works in Karaköy. Leaves on foot if transit stops.",
            ),
            FamilyMember(
                id = "sample-deniz",
                name = "Deniz Yılmaz",
                relationship = FamilyRelationship.Child,
                phone = "",
                notes = "Age 8. Blue inhaler is in the go-bag front pocket. School releases only to Zehra or Kerem.",
            ),
            FamilyMember(
                id = "sample-ayse",
                name = "Ayşe Demir",
                relationship = FamilyRelationship.Parent,
                phone = "4444",
                notes = "Grandmother. Lives two streets away. Needs help on stairs.",
            ),
        ),
        primaryMeeting = MeetingPointDetail(
            label = "Moda Park, main gate",
            address = "Moda Caddesi, Kadıköy, Istanbul",
            notes = "If phones fail, wait by the fountain. Do not stay inside the building.",
        ),
        secondaryMeeting = MeetingPointDetail(
            label = "School courtyard",
            address = "Caferağa, Kadıköy, Istanbul",
            notes = "Use this only if the park is closed or unsafe.",
        ),
        communication = CommunicationPlanDetail(
            outOfAreaName = "Leyla Demir",
            outOfAreaPhone = "5555",
            preferredMethod = "Text first, then a phone call. Do not count on social media.",
            schoolWorkNotes = "Deniz's school and Kerem's office both have Zehra and Kerem as contacts.",
            otherInstructions = "Call Leyla in Ankara to say you are safe, then go to the meeting point.",
        ),
        emergencyNotes = "Sample household for the First72 demo — not a real family. " +
            "Gas shutoff is beside the kitchen door. Use the stairs, not the elevator. " +
            "Whistle three short blasts if you need to be found.",
    )

    /** Before-phase items plus the checks this household has already practiced. 12 of 16. */
    val checklistIds: Set<String> = setOf(
        "chk_b_plan",
        "chk_b_water",
        "chk_b_food",
        "chk_b_meds",
        "chk_b_light",
        "chk_b_docs",
        "chk_d_safe",
        "chk_d_comms",
        "chk_d_battery",
        "chk_d_water",
        "chk_a_injuries",
        "chk_a_hazards",
    )

    /**
     * Old sample values that looked like real Turkish numbers.
     * Replaced in place so an already seeded demo does not keep them.
     */
    val retiredPhones: Map<String, String> = mapOf(
        "0532 000 11 01" to "1111",
        "0532 000 11 02" to "2222",
        "0532 000 11 04" to "4444",
        "0312 000 11 05" to "5555",
    )

    /** Packed go-bag pieces. Radio, power bank, and cash are still missing. 11 of 18. */
    val kitIds: Set<String> = setOf(
        "kit_water_bottles",
        "kit_food_bars",
        "kit_canned",
        "kit_can_opener",
        "kit_first_aid",
        "kit_meds",
        "kit_flashlight",
        "kit_batteries",
        "kit_whistle",
        "kit_hygiene",
        "kit_docs",
    )
}
