package com.first72.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.first72.LocaleManager
import com.first72.R
import com.first72.data.CheckedItemsStore
import com.first72.data.UserPreferencesStore
import com.first72.data.preparednessChecklist
import com.first72.ui.components.LinkRow
import com.first72.ui.components.PrimaryActionTile
import com.first72.ui.components.ReadinessStatusCard
import com.first72.ui.components.SafeLifeCard
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.theme.BrandNavy
import com.first72.ui.theme.BrandOrange
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.EmergencyRed
import com.first72.ui.theme.First72Dimens
import com.first72.ui.theme.SafetyGreen

@Composable
fun HomeScreen(
    onOpenGuides: () -> Unit,
    onOpenGuide: (String) -> Unit,
    onOpenChecklist: () -> Unit,
    onOpenEmergencyKit: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenFirst72Hours: () -> Unit,
    onOpenFamilyPlan: () -> Unit,
    onOpenSosSafety: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val defaultName = remember(context) {
        LocaleManager.wrap(context).getString(R.string.default_display_name)
    }
    val prefs = remember(context.applicationContext) {
        UserPreferencesStore(context.applicationContext)
    }
    val store = remember(context.applicationContext) {
        CheckedItemsStore(context.applicationContext)
    }
    val displayName by prefs.displayName.collectAsState(initial = defaultName)
    val checkedIds by store.checkedIds(CheckedItemsStore.NAMESPACE_CHECKLIST)
        .collectAsState(initial = emptySet())
    val completed = checkedIds.count { id -> preparednessChecklist.any { it.id == id } }
    val total = preparednessChecklist.size
    val percent = if (total == 0) 0 else (completed * 100) / total

    ScreenScrollColumn(modifier = modifier) {
        Text(
            text = stringResource(R.string.home_greeting, displayName),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = DeepForest,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(R.string.home_tagline),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        ReadinessStatusCard(
            percent = percent,
            onClick = onOpenChecklist,
        )

        // Mockup 2×2 primary actions — AI / Guides / Family / 112
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(First72Dimens.itemGap),
        ) {
            PrimaryActionTile(
                title = stringResource(R.string.home_action_ai),
                subtitle = stringResource(R.string.home_action_ai_sub),
                icon = Icons.Filled.Star,
                containerColor = BrandNavy,
                onClick = onOpenAiAssistant,
                modifier = Modifier.weight(1f),
            )
            PrimaryActionTile(
                title = stringResource(R.string.home_action_guides),
                subtitle = stringResource(R.string.home_action_guides_sub),
                icon = Icons.Filled.Info,
                containerColor = BrandOrange,
                onClick = onOpenGuides,
                modifier = Modifier.weight(1f),
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(First72Dimens.itemGap),
        ) {
            PrimaryActionTile(
                title = stringResource(R.string.home_action_family),
                subtitle = stringResource(R.string.home_action_family_sub),
                icon = Icons.Filled.Home,
                containerColor = SafetyGreen,
                onClick = onOpenFamilyPlan,
                modifier = Modifier.weight(1f),
            )
            PrimaryActionTile(
                title = stringResource(R.string.home_action_112),
                subtitle = stringResource(R.string.home_action_112_sub),
                icon = Icons.Filled.Phone,
                containerColor = EmergencyRed,
                onClick = onOpenSosSafety,
                modifier = Modifier.weight(1f),
            )
        }

        SafeLifeCard(onClick = onOpenFirst72Hours)

        // Preserve remaining home destinations below the mockup grid
        LinkRow(
            title = stringResource(R.string.nav_checklist),
            subtitle = stringResource(R.string.home_link_checklist_subtitle),
            icon = Icons.Filled.Info,
            onClick = onOpenChecklist,
        )
        LinkRow(
            title = stringResource(R.string.home_link_kit_title),
            subtitle = stringResource(R.string.home_link_kit_subtitle),
            icon = Icons.Filled.Warning,
            onClick = onOpenEmergencyKit,
        )
        LinkRow(
            title = stringResource(R.string.title_first_72_hours),
            subtitle = stringResource(R.string.home_link_first_72_subtitle),
            icon = Icons.Filled.Info,
            onClick = onOpenFirst72Hours,
        )
        LinkRow(
            title = stringResource(hazardTitleRes("earthquake")),
            subtitle = stringResource(R.string.home_hazard_quick_subtitle),
            icon = Icons.Filled.Home,
            onClick = { onOpenGuide("earthquake") },
        )
    }
}

@androidx.annotation.StringRes
private fun hazardTitleRes(guideId: String): Int = when (guideId) {
    "earthquake" -> R.string.guide_earthquake_title
    "fire" -> R.string.guide_fire_title
    "flood" -> R.string.guide_flood_title
    "power_outage" -> R.string.home_hazard_power_outage
    else -> R.string.guide_earthquake_title
}
