package com.first72.data

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.first72.R

data class First72Need(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val detailRes: Int,
)

data class LocalizedFirst72Need(
    val id: String,
    val title: String,
    val detail: String,
)

val first72Needs: List<First72Need> = listOf(
    First72Need(
        id = "water",
        titleRes = R.string.first72_need_water_title,
        detailRes = R.string.first72_need_water_detail,
    ),
    First72Need(
        id = "food",
        titleRes = R.string.first72_need_food_title,
        detailRes = R.string.first72_need_food_detail,
    ),
    First72Need(
        id = "shelter",
        titleRes = R.string.first72_need_shelter_title,
        detailRes = R.string.first72_need_shelter_detail,
    ),
    First72Need(
        id = "health",
        titleRes = R.string.first72_need_health_title,
        detailRes = R.string.first72_need_health_detail,
    ),
    First72Need(
        id = "communication",
        titleRes = R.string.first72_need_communication_title,
        detailRes = R.string.first72_need_communication_detail,
    ),
)

@Composable
fun localizedFirst72Need(need: First72Need): LocalizedFirst72Need =
    LocalizedFirst72Need(
        id = need.id,
        title = stringResource(need.titleRes),
        detail = stringResource(need.detailRes),
    )
