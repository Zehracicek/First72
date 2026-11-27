package com.first72.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoSampleDataTest {
    @Test
    fun samplePlan_fillsEveryCheckpoint() {
        val plan = DemoSampleData.familyPlan()
        assertEquals(100, FamilyPlanCompletion.percent(plan))
        assertTrue(plan.emergencyNotes.contains("not a real family"))
        val phones = plan.members.map { it.phone }.filter { it.isNotBlank() } + plan.communication.outOfAreaPhone
        assertEquals(listOf("1111", "2222", "4444", "5555"), phones)
        assertTrue(phones.none { it.startsWith("05") || it.startsWith("03") })
    }

    @Test
    fun sampleChecks_matchRealItemIds() {
        val checklistIds = preparednessChecklist.map { it.id }.toSet()
        val kitIds = emergencyKitItems.map { it.id }.toSet()
        assertTrue(checklistIds.containsAll(DemoSampleData.checklistIds))
        assertTrue(kitIds.containsAll(DemoSampleData.kitIds))
        assertEquals(12, DemoSampleData.checklistIds.size)
        assertEquals(11, DemoSampleData.kitIds.size)
    }
}
