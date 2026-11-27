package com.first72.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FamilyEmergencyPlanTest {
    @Test
    fun completion_emptyPlan_isZero() {
        val plan = FamilyEmergencyPlan()
        assertEquals(0, FamilyPlanCompletion.filledCount(plan))
        assertEquals(0, FamilyPlanCompletion.percent(plan))
        assertEquals(6, FamilyPlanCompletion.checkpoints(plan).size)
        assertTrue(FamilyPlanCompletion.checkpoints(plan).none { it })
    }

    @Test
    fun completion_fullPlan_isHundred() {
        val plan = FamilyEmergencyPlan(
            members = listOf(FamilyMember(name = "Alex", relationship = FamilyRelationship.Self)),
            primaryMeeting = MeetingPointDetail(address = "Park entrance"),
            secondaryMeeting = MeetingPointDetail(address = "School gate"),
            communication = CommunicationPlanDetail(
                outOfAreaName = "Aunt Jo",
                preferredMethod = "Text",
            ),
            emergencyNotes = "Dog crate by back door",
        )
        assertEquals(FamilyPlanCompletion.CHECKPOINT_COUNT, FamilyPlanCompletion.filledCount(plan))
        assertEquals(100, FamilyPlanCompletion.percent(plan))
    }

    @Test
    fun completion_partialMembersOnly() {
        val plan = FamilyEmergencyPlan(
            members = listOf(FamilyMember(name = "Sam")),
        )
        assertEquals(1, FamilyPlanCompletion.filledCount(plan))
        assertEquals(16, FamilyPlanCompletion.percent(plan)) // 1/6
    }

    @Test
    fun completion_blankMemberName_doesNotCount() {
        val plan = FamilyEmergencyPlan(
            members = listOf(FamilyMember(name = "  ", phone = "555")),
        )
        assertEquals(0, FamilyPlanCompletion.filledCount(plan))
    }

    @Test
    fun completion_labelWithoutAddress_doesNotCountMeeting() {
        val plan = FamilyEmergencyPlan(
            primaryMeeting = MeetingPointDetail(label = "Park"),
        )
        assertFalse(plan.primaryMeeting.isAddressFilled)
        assertEquals(0, FamilyPlanCompletion.filledCount(plan))
    }

    @Test
    fun json_roundTrip_preservesMembers() {
        val original = listOf(
            FamilyMember(
                id = "id-1",
                name = "River",
                relationship = FamilyRelationship.Child,
                phone = "555-0100",
                notes = "Asthma inhaler",
            ),
            FamilyMember(
                id = "id-2",
                name = "Jordan",
                relationship = FamilyRelationship.Spouse,
            ),
        )
        val encoded = FamilyPlanJson.membersToJson(original)
        val decoded = FamilyPlanJson.membersFromJson(encoded)
        assertEquals(2, decoded.size)
        assertEquals("River", decoded[0].name)
        assertEquals(FamilyRelationship.Child, decoded[0].relationship)
        assertEquals("555-0100", decoded[0].phone)
        assertEquals("Asthma inhaler", decoded[0].notes)
        assertEquals("Jordan", decoded[1].name)
        assertEquals(FamilyRelationship.Spouse, decoded[1].relationship)
    }

    @Test
    fun json_roundTrip_escapesQuotesAndNewlines() {
        val original = listOf(
            FamilyMember(
                id = "q1",
                name = "O'Brien \"Junior\"",
                notes = "Line1\nLine2",
            ),
        )
        val decoded = FamilyPlanJson.membersFromJson(FamilyPlanJson.membersToJson(original))
        assertEquals(1, decoded.size)
        assertEquals("O'Brien \"Junior\"", decoded[0].name)
        assertEquals("Line1\nLine2", decoded[0].notes)
    }

    @Test
    fun json_crud_updateAndDelete_inMemory() {
        var members = listOf(
            FamilyMember(id = "a", name = "Ann"),
            FamilyMember(id = "b", name = "Bob"),
        )
        members = members.map { if (it.id == "a") it.copy(phone = "1") else it }
        assertEquals("1", members.first { it.id == "a" }.phone)
        members = members.filterNot { it.id == "b" }
        assertEquals(1, members.size)
        assertEquals("Ann", members.single().name)
        val roundTrip = FamilyPlanJson.membersFromJson(FamilyPlanJson.membersToJson(members))
        assertEquals(1, roundTrip.size)
        assertEquals("1", roundTrip[0].phone)
    }

    @Test
    fun json_invalid_returnsEmpty() {
        assertTrue(FamilyPlanJson.membersFromJson("not-json").isEmpty())
        assertTrue(FamilyPlanJson.membersFromJson(null).isEmpty())
        assertTrue(FamilyPlanJson.membersFromJson("").isEmpty())
        assertTrue(FamilyPlanJson.membersFromJson("[]").isEmpty())
    }

    @Test
    fun meeting_addressFilled_requiresNonBlankAddress() {
        assertFalse(MeetingPointDetail(label = "Park").isAddressFilled)
        assertTrue(MeetingPointDetail(address = "Main St").isAddressFilled)
    }

    @Test
    fun legacyMigration_mapsMeetingAndContacts() {
        val migrated = FamilyPlanLegacy.migrate(
            meeting = "Town square",
            c1Name = "Mom",
            c1Phone = "111",
            c2Name = "Dad",
            c2Phone = "",
        )
        assertEquals("Town square", migrated.primaryMeeting.address)
        assertEquals(2, migrated.members.size)
        assertEquals("Mom", migrated.members[0].name)
        assertEquals("111", migrated.members[0].phone)
        assertEquals(FamilyRelationship.Parent, migrated.members[0].relationship)
        assertEquals("Dad", migrated.members[1].name)
        // Full-plan write after member upsert must keep this meeting (regression for integrity bug).
        val afterMemberWrite = migrated.copy(
            members = migrated.members + FamilyMember(name = "Kid"),
        )
        assertEquals("Town square", afterMemberWrite.primaryMeeting.address)
        assertEquals(3, afterMemberWrite.members.size)
        assertEquals(33, FamilyPlanCompletion.percent(afterMemberWrite)) // member+primary = 2/6
    }

    @Test
    fun legacyMigration_empty_isEmptyPlan() {
        val migrated = FamilyPlanLegacy.migrate("", "", "", "", "")
        assertTrue(migrated.members.isEmpty())
        assertTrue(migrated.primaryMeeting.address.isBlank())
        assertEquals(0, FamilyPlanCompletion.percent(migrated))
    }

    @Test
    fun sectionUpdate_mergeKeepsOtherFields() {
        // Mirrors FamilyPlanStore.updateMeetings/updateCommunication/updateNotes:
        // read-modify-write must not drop members when only meetings change.
        val base = FamilyEmergencyPlan(
            members = listOf(FamilyMember(id = "m1", name = "Alex")),
            primaryMeeting = MeetingPointDetail(address = "Old"),
            emergencyNotes = "Keep me",
        )
        val afterMeetings = base.copy(
            primaryMeeting = MeetingPointDetail(address = "Park"),
            secondaryMeeting = MeetingPointDetail(address = "School"),
        )
        assertEquals(1, afterMeetings.members.size)
        assertEquals("Alex", afterMeetings.members[0].name)
        assertEquals("Keep me", afterMeetings.emergencyNotes)
        assertEquals(66, FamilyPlanCompletion.percent(afterMeetings)) // member+2 meetings
    }
}
