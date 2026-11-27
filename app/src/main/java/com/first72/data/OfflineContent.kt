package com.first72.data

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.first72.R

enum class GuidePhase(@StringRes val labelRes: Int) {
    Before(R.string.phase_before),
    During(R.string.phase_during),
    After(R.string.phase_after),
}

enum class ChecklistPhase(@StringRes val labelRes: Int) {
    Before(R.string.phase_before),
    During(R.string.phase_during),
    After(R.string.phase_after),
}

enum class KitCategory(@StringRes val labelRes: Int) {
    Water(R.string.kit_category_water),
    Food(R.string.kit_category_food),
    FirstAid(R.string.kit_category_first_aid),
    Lighting(R.string.kit_category_lighting),
    Communication(R.string.kit_category_communication),
    Personal(R.string.kit_category_personal),
}

data class Guide(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val summaryRes: Int,
    val beforeRes: List<Int>,
    val duringRes: List<Int>,
    val afterRes: List<Int>,
) {
    fun stepResFor(phase: GuidePhase): List<Int> = when (phase) {
        GuidePhase.Before -> beforeRes
        GuidePhase.During -> duringRes
        GuidePhase.After -> afterRes
    }
}

data class CheckItem(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val detailRes: Int,
    val phase: ChecklistPhase? = null,
    val kitCategory: KitCategory? = null,
)

data class LocalizedGuide(
    val id: String,
    val title: String,
    val summary: String,
    val before: List<String>,
    val during: List<String>,
    val after: List<String>,
) {
    fun stepsFor(phase: GuidePhase): List<String> = when (phase) {
        GuidePhase.Before -> before
        GuidePhase.During -> during
        GuidePhase.After -> after
    }
}

data class LocalizedCheckItem(
    val id: String,
    val title: String,
    val detail: String,
    val phase: ChecklistPhase? = null,
    val kitCategory: KitCategory? = null,
)

val emergencyGuides: List<Guide> = listOf(
    Guide(
        id = "earthquake",
        titleRes = R.string.guide_earthquake_title,
        summaryRes = R.string.guide_earthquake_summary,
        beforeRes = listOf(
            R.string.guide_earthquake_before_1,
            R.string.guide_earthquake_before_2,
            R.string.guide_earthquake_before_3,
            R.string.guide_earthquake_before_4,
        ),
        duringRes = listOf(
            R.string.guide_earthquake_during_1,
            R.string.guide_earthquake_during_2,
            R.string.guide_earthquake_during_3,
            R.string.guide_earthquake_during_4,
        ),
        afterRes = listOf(
            R.string.guide_earthquake_after_1,
            R.string.guide_earthquake_after_2,
            R.string.guide_earthquake_after_3,
            R.string.guide_earthquake_after_4,
        ),
    ),
    Guide(
        id = "flood",
        titleRes = R.string.guide_flood_title,
        summaryRes = R.string.guide_flood_summary,
        beforeRes = listOf(
            R.string.guide_flood_before_1,
            R.string.guide_flood_before_2,
            R.string.guide_flood_before_3,
            R.string.guide_flood_before_4,
        ),
        duringRes = listOf(
            R.string.guide_flood_during_1,
            R.string.guide_flood_during_2,
            R.string.guide_flood_during_3,
            R.string.guide_flood_during_4,
        ),
        afterRes = listOf(
            R.string.guide_flood_after_1,
            R.string.guide_flood_after_2,
            R.string.guide_flood_after_3,
            R.string.guide_flood_after_4,
        ),
    ),
    Guide(
        id = "fire",
        titleRes = R.string.guide_fire_title,
        summaryRes = R.string.guide_fire_summary,
        beforeRes = listOf(
            R.string.guide_fire_before_1,
            R.string.guide_fire_before_2,
            R.string.guide_fire_before_3,
            R.string.guide_fire_before_4,
        ),
        duringRes = listOf(
            R.string.guide_fire_during_1,
            R.string.guide_fire_during_2,
            R.string.guide_fire_during_3,
            R.string.guide_fire_during_4,
        ),
        afterRes = listOf(
            R.string.guide_fire_after_1,
            R.string.guide_fire_after_2,
            R.string.guide_fire_after_3,
            R.string.guide_fire_after_4,
        ),
    ),
    Guide(
        id = "power_outage",
        titleRes = R.string.guide_power_outage_title,
        summaryRes = R.string.guide_power_outage_summary,
        beforeRes = listOf(
            R.string.guide_power_outage_before_1,
            R.string.guide_power_outage_before_2,
            R.string.guide_power_outage_before_3,
            R.string.guide_power_outage_before_4,
        ),
        duringRes = listOf(
            R.string.guide_power_outage_during_1,
            R.string.guide_power_outage_during_2,
            R.string.guide_power_outage_during_3,
            R.string.guide_power_outage_during_4,
        ),
        afterRes = listOf(
            R.string.guide_power_outage_after_1,
            R.string.guide_power_outage_after_2,
            R.string.guide_power_outage_after_3,
            R.string.guide_power_outage_after_4,
        ),
    ),
    Guide(
        id = "first_72_hours",
        titleRes = R.string.guide_first_72_hours_title,
        summaryRes = R.string.guide_first_72_hours_summary,
        beforeRes = listOf(
            R.string.guide_first_72_hours_before_1,
            R.string.guide_first_72_hours_before_2,
            R.string.guide_first_72_hours_before_3,
            R.string.guide_first_72_hours_before_4,
        ),
        duringRes = listOf(
            R.string.guide_first_72_hours_during_1,
            R.string.guide_first_72_hours_during_2,
            R.string.guide_first_72_hours_during_3,
            R.string.guide_first_72_hours_during_4,
        ),
        afterRes = listOf(
            R.string.guide_first_72_hours_after_1,
            R.string.guide_first_72_hours_after_2,
            R.string.guide_first_72_hours_after_3,
            R.string.guide_first_72_hours_after_4,
        ),
    ),
)

val preparednessChecklist: List<CheckItem> = listOf(
    CheckItem("chk_b_plan", R.string.checklist_chk_b_plan_title, R.string.checklist_chk_b_plan_detail, ChecklistPhase.Before),
    CheckItem("chk_b_water", R.string.checklist_chk_b_water_title, R.string.checklist_chk_b_water_detail, ChecklistPhase.Before),
    CheckItem("chk_b_food", R.string.checklist_chk_b_food_title, R.string.checklist_chk_b_food_detail, ChecklistPhase.Before),
    CheckItem("chk_b_meds", R.string.checklist_chk_b_meds_title, R.string.checklist_chk_b_meds_detail, ChecklistPhase.Before),
    CheckItem("chk_b_light", R.string.checklist_chk_b_light_title, R.string.checklist_chk_b_light_detail, ChecklistPhase.Before),
    CheckItem("chk_b_docs", R.string.checklist_chk_b_docs_title, R.string.checklist_chk_b_docs_detail, ChecklistPhase.Before),
    CheckItem("chk_d_safe", R.string.checklist_chk_d_safe_title, R.string.checklist_chk_d_safe_detail, ChecklistPhase.During),
    CheckItem("chk_d_comms", R.string.checklist_chk_d_comms_title, R.string.checklist_chk_d_comms_detail, ChecklistPhase.During),
    CheckItem("chk_d_radio", R.string.checklist_chk_d_radio_title, R.string.checklist_chk_d_radio_detail, ChecklistPhase.During),
    CheckItem("chk_d_battery", R.string.checklist_chk_d_battery_title, R.string.checklist_chk_d_battery_detail, ChecklistPhase.During),
    CheckItem("chk_d_water", R.string.checklist_chk_d_water_title, R.string.checklist_chk_d_water_detail, ChecklistPhase.During),
    CheckItem("chk_a_injuries", R.string.checklist_chk_a_injuries_title, R.string.checklist_chk_a_injuries_detail, ChecklistPhase.After),
    CheckItem("chk_a_hazards", R.string.checklist_chk_a_hazards_title, R.string.checklist_chk_a_hazards_detail, ChecklistPhase.After),
    CheckItem("chk_a_restock", R.string.checklist_chk_a_restock_title, R.string.checklist_chk_a_restock_detail, ChecklistPhase.After),
    CheckItem("chk_a_neighbors", R.string.checklist_chk_a_neighbors_title, R.string.checklist_chk_a_neighbors_detail, ChecklistPhase.After),
    CheckItem("chk_a_update_plan", R.string.checklist_chk_a_update_plan_title, R.string.checklist_chk_a_update_plan_detail, ChecklistPhase.After),
)

val emergencyKitItems: List<CheckItem> = listOf(
    CheckItem("kit_water_bottles", R.string.kit_kit_water_bottles_title, R.string.kit_kit_water_bottles_detail, kitCategory = KitCategory.Water),
    CheckItem("kit_water_purify", R.string.kit_kit_water_purify_title, R.string.kit_kit_water_purify_detail, kitCategory = KitCategory.Water),
    CheckItem("kit_food_bars", R.string.kit_kit_food_bars_title, R.string.kit_kit_food_bars_detail, kitCategory = KitCategory.Food),
    CheckItem("kit_canned", R.string.kit_kit_canned_title, R.string.kit_kit_canned_detail, kitCategory = KitCategory.Food),
    CheckItem("kit_can_opener", R.string.kit_kit_can_opener_title, R.string.kit_kit_can_opener_detail, kitCategory = KitCategory.Food),
    CheckItem("kit_first_aid", R.string.kit_kit_first_aid_title, R.string.kit_kit_first_aid_detail, kitCategory = KitCategory.FirstAid),
    CheckItem("kit_meds", R.string.kit_kit_meds_title, R.string.kit_kit_meds_detail, kitCategory = KitCategory.FirstAid),
    CheckItem("kit_masks", R.string.kit_kit_masks_title, R.string.kit_kit_masks_detail, kitCategory = KitCategory.FirstAid),
    CheckItem("kit_flashlight", R.string.kit_kit_flashlight_title, R.string.kit_kit_flashlight_detail, kitCategory = KitCategory.Lighting),
    CheckItem("kit_lantern", R.string.kit_kit_lantern_title, R.string.kit_kit_lantern_detail, kitCategory = KitCategory.Lighting),
    CheckItem("kit_batteries", R.string.kit_kit_batteries_title, R.string.kit_kit_batteries_detail, kitCategory = KitCategory.Lighting),
    CheckItem("kit_radio", R.string.kit_kit_radio_title, R.string.kit_kit_radio_detail, kitCategory = KitCategory.Communication),
    CheckItem("kit_power_bank", R.string.kit_kit_power_bank_title, R.string.kit_kit_power_bank_detail, kitCategory = KitCategory.Communication),
    CheckItem("kit_whistle", R.string.kit_kit_whistle_title, R.string.kit_kit_whistle_detail, kitCategory = KitCategory.Communication),
    CheckItem("kit_clothes", R.string.kit_kit_clothes_title, R.string.kit_kit_clothes_detail, kitCategory = KitCategory.Personal),
    CheckItem("kit_hygiene", R.string.kit_kit_hygiene_title, R.string.kit_kit_hygiene_detail, kitCategory = KitCategory.Personal),
    CheckItem("kit_cash", R.string.kit_kit_cash_title, R.string.kit_kit_cash_detail, kitCategory = KitCategory.Personal),
    CheckItem("kit_docs", R.string.kit_kit_docs_title, R.string.kit_kit_docs_detail, kitCategory = KitCategory.Personal),
)

fun guideById(id: String): Guide? = emergencyGuides.find { it.id == id }

fun checklistByPhase(): Map<ChecklistPhase, List<CheckItem>> =
    ChecklistPhase.entries.associateWith { phase ->
        preparednessChecklist.filter { it.phase == phase }
    }

fun kitByCategory(): Map<KitCategory, List<CheckItem>> =
    KitCategory.entries.associateWith { category ->
        emergencyKitItems.filter { it.kitCategory == category }
    }

@Composable
fun rememberLocalizedGuide(guide: Guide): LocalizedGuide {
    val title = stringResource(guide.titleRes)
    val summary = stringResource(guide.summaryRes)
    val before = guide.beforeRes.map { stringResource(it) }
    val during = guide.duringRes.map { stringResource(it) }
    val after = guide.afterRes.map { stringResource(it) }
    return remember(guide.id, title, summary, before, during, after) {
        LocalizedGuide(guide.id, title, summary, before, during, after)
    }
}

@Composable
fun localizedCheckItem(item: CheckItem): LocalizedCheckItem =
    LocalizedCheckItem(
        id = item.id,
        title = stringResource(item.titleRes),
        detail = stringResource(item.detailRes),
        phase = item.phase,
        kitCategory = item.kitCategory,
    )
