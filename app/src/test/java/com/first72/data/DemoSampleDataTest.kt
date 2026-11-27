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
