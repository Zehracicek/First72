package com.first72.data

import android.content.Context
import com.first72.R
import kotlinx.coroutines.flow.first

/**
 * Writes [DemoSampleData] once, and only when this device has no household data yet.
 * A later edit or a cleared field is left alone.
 */
class DemoSampleSeeder(private val context: Context) {
    suspend fun seedIfEmpty() {
        val preferences = UserPreferencesStore(context)
        val plans = FamilyPlanStore(context)
        val checks = CheckedItemsStore(context)
        val defaultName = context.getString(R.string.default_display_name)
        val name = preferences.displayName.first()
        val plan = plans.plan.first()
        val checklist = checks.snapshot(CheckedItemsStore.NAMESPACE_CHECKLIST)
        val kit = checks.snapshot(CheckedItemsStore.NAMESPACE_KIT)
        val untouched = (name.isBlank() || name == defaultName) &&
            FamilyPlanCompletion.filledCount(plan) == 0 &&
            checklist.isEmpty() &&
            kit.isEmpty()
        if (!untouched) return
        preferences.setDisplayName(DemoSampleData.DISPLAY_NAME)
        plans.save(DemoSampleData.familyPlan())
        checks.replaceAll(CheckedItemsStore.NAMESPACE_CHECKLIST, DemoSampleData.checklistIds)
        checks.replaceAll(CheckedItemsStore.NAMESPACE_KIT, DemoSampleData.kitIds)
    }
}
