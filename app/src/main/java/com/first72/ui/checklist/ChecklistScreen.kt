package com.first72.ui.checklist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.CheckedItemsStore
import com.first72.data.ChecklistPhase
import com.first72.data.checklistByPhase
import com.first72.data.preparednessChecklist
import com.first72.ui.components.CircularPrepProgress
import com.first72.ui.components.PersistedCheckList
import com.first72.ui.components.PhaseTabRow
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import kotlinx.coroutines.launch

@Composable
fun ChecklistScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = remember(context.applicationContext) {
        CheckedItemsStore(context.applicationContext)
    }
    val scope = rememberCoroutineScope()
    val checkedIds by store.checkedIds(CheckedItemsStore.NAMESPACE_CHECKLIST)
        .collectAsState(initial = emptySet())
    val completed = checkedIds.count { id -> preparednessChecklist.any { it.id == id } }
    val total = preparednessChecklist.size
    val percent = if (total == 0) 0 else (completed * 100) / total
    val grouped = remember { checklistByPhase() }
    var selectedPhase by remember { mutableIntStateOf(0) }
    val phases = ChecklistPhase.entries
    val phase = phases[selectedPhase.coerceIn(0, phases.lastIndex)]
    val items = grouped[phase].orEmpty()

    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.checklist_screen_title),
            subtitle = stringResource(R.string.checklist_screen_subtitle),
        )
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularPrepProgress(
                percent = percent,
                completed = completed,
                total = total,
            )
        }
        PhaseTabRow(
            labels = phases.map { stringResource(it.labelRes) },
            selectedIndex = selectedPhase,
            onSelect = { selectedPhase = it },
            warningIndex = ChecklistPhase.During.ordinal,
        )
        PersistedCheckList(
            items = items,
            checkedIds = checkedIds,
            onToggle = { id, checked ->
                scope.launch {
                    store.setChecked(CheckedItemsStore.NAMESPACE_CHECKLIST, id, checked)
                }
            },
        )
    }
}