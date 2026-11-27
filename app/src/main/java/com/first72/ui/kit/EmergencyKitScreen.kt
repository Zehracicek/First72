package com.first72.ui.kit

import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.first72.R
import com.first72.data.CheckedItemsStore
import com.first72.data.KitCategory
import com.first72.data.emergencyKitItems
import com.first72.data.kitByCategory
import com.first72.ui.components.GroupHeader
import com.first72.ui.components.HeroKitBadge
import com.first72.ui.components.PersistedCheckList
import com.first72.ui.components.PrimaryGreenButton
import com.first72.ui.components.ProgressSummary
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import kotlinx.coroutines.launch

@Composable
fun EmergencyKitScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = remember(context.applicationContext) {
        CheckedItemsStore(context.applicationContext)
    }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val checkedIds by store.checkedIds(CheckedItemsStore.NAMESPACE_KIT)
        .collectAsState(initial = emptySet())
    val packed = checkedIds.count { id -> emergencyKitItems.any { it.id == id } }
    val grouped = remember { kitByCategory() }
    val packedLabel = stringResource(R.string.kit_progress_label_packed)
    val snackbarSaved = stringResource(R.string.kit_snackbar_saved)

    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.kit_screen_title),
            subtitle = stringResource(R.string.kit_screen_subtitle),
        )
        HeroKitBadge()
        ProgressSummary(
            completed = packed,
            total = emergencyKitItems.size,
            label = packedLabel,
        )
        KitCategory.entries.forEach { category ->
            val items = grouped[category].orEmpty()
            if (items.isEmpty()) return@forEach
            val categoryPacked = items.count { checkedIds.contains(it.id) }
            val categoryLabel = stringResource(category.labelRes)
            GroupHeader(
                text = stringResource(
                    R.string.kit_group_header,
                    categoryLabel,
                    categoryPacked,
                    items.size,
                ),
            )
            PersistedCheckList(
                items = items,
                checkedIds = checkedIds,
                onToggle = { id, checked ->
                    scope.launch {
                        store.setChecked(CheckedItemsStore.NAMESPACE_KIT, id, checked)
                    }
                },
            )
        }
        PrimaryGreenButton(
            text = stringResource(R.string.kit_save_list),
            onClick = {
                scope.launch {
                    snackbar.showSnackbar(snackbarSaved)
                }
            },
        )
        Text(text = stringResource(R.string.kit_auto_save_note))
        SnackbarHost(hostState = snackbar)
    }
}