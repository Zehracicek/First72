package com.first72.ui.family

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.CommunicationPlanDetail
import com.first72.data.FamilyEmergencyPlan
import com.first72.data.FamilyMember
import com.first72.data.FamilyPlanCompletion
import com.first72.data.FamilyPlanStore
import com.first72.data.FamilyRelationship
import com.first72.data.MeetingPointDetail
import com.first72.ui.components.PhaseChip
import com.first72.ui.components.PrimaryGreenButton
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import com.first72.ui.components.WhiteCard
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.SafetyGreen
import com.first72.ui.theme.SafetyGreenContainer
import kotlinx.coroutines.launch

private enum class FamilyPlanSection {
    Overview,
    Members,
    Meetings,
    Communication,
    Notes,
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FamilyPlanScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val store = remember(context.applicationContext) {
        FamilyPlanStore(context.applicationContext)
    }
    val plan by store.plan.collectAsState(initial = store.emptyPlan())
    val scope = rememberCoroutineScope()
    var section by remember { mutableStateOf(FamilyPlanSection.Overview) }
    var savedHint by remember { mutableStateOf<String?>(null) }
    val savedMsg = stringResource(R.string.family_plan_saved)
    val percent = FamilyPlanCompletion.percent(plan)
    val filled = FamilyPlanCompletion.filledCount(plan)

    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.family_screen_title),
            subtitle = stringResource(R.string.family_screen_subtitle),
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FamilyPlanSection.entries.forEach { tab ->
                PhaseChip(
                    label = stringResource(sectionLabelRes(tab)),
                    selected = section == tab,
                    onClick = { section = tab },
                )
            }
        }

        when (section) {
            FamilyPlanSection.Overview -> OverviewSection(
                plan = plan,
                percent = percent,
                filled = filled,
                onOpen = { section = it },
            )
            FamilyPlanSection.Members -> MembersSection(
                plan = plan,
                onUpsert = { member ->
                    scope.launch {
                        store.upsertMember(member)
                        savedHint = savedMsg
                    }
                },
                onDelete = { id ->
                    scope.launch {
                        store.deleteMember(id)
                        savedHint = savedMsg
                    }
                },
            )
            FamilyPlanSection.Meetings -> MeetingsSection(
                plan = plan,
                onSave = { primary, secondary ->
                    scope.launch {
                        store.updateMeetings(primary, secondary)
                        savedHint = savedMsg
                    }
                },
            )
            FamilyPlanSection.Communication -> CommunicationSection(
                plan = plan,
                onSave = { comms ->
                    scope.launch {
                        store.updateCommunication(comms)
                        savedHint = savedMsg
                    }
                },
            )
            FamilyPlanSection.Notes -> NotesSection(
                plan = plan,
                onSave = { notes ->
                    scope.launch {
                        store.updateNotes(notes)
                        savedHint = savedMsg
                    }
                },
            )
        }

        if (savedHint != null) {
            Text(text = savedHint!!, color = SafetyGreen)
        }
    }
}

@Composable
private fun OverviewSection(
    plan: FamilyEmergencyPlan,
    percent: Int,
    filled: Int,
    onOpen: (FamilyPlanSection) -> Unit,
) {
    WhiteCard {
        Text(
            text = stringResource(R.string.family_overview_title),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = DeepForest,
        )
        Text(
            text = stringResource(
                R.string.family_overview_completion,
                percent,
                filled,
                FamilyPlanCompletion.CHECKPOINT_COUNT,
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = SafetyGreen,
            fontWeight = FontWeight.SemiBold,
        )
        LinearProgressIndicator(
            progress = { percent / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp),
            color = SafetyGreen,
            trackColor = SafetyGreenContainer,
        )
        Text(
            text = stringResource(R.string.family_overview_honesty),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    OverviewRow(
        title = stringResource(R.string.family_section_members),
        detail = stringResource(R.string.family_overview_members_count, plan.members.size),
        icon = Icons.Filled.Person,
        done = plan.members.any { it.name.isNotBlank() },
        onClick = { onOpen(FamilyPlanSection.Members) },
    )
    OverviewRow(
        title = stringResource(R.string.family_section_meetings),
        detail = stringResource(R.string.family_overview_meetings_status),
        icon = Icons.Filled.Home,
        done = plan.primaryMeeting.isAddressFilled && plan.secondaryMeeting.isAddressFilled,
        onClick = { onOpen(FamilyPlanSection.Meetings) },
    )
    OverviewRow(
        title = stringResource(R.string.family_section_communication),
        detail = stringResource(R.string.family_overview_comms_status),
        icon = Icons.Filled.Phone,
        done = plan.communication.hasOutOfAreaContact &&
            plan.communication.hasMethodOrInstructions,
        onClick = { onOpen(FamilyPlanSection.Communication) },
    )
    OverviewRow(
        title = stringResource(R.string.family_section_notes),
        detail = stringResource(R.string.family_overview_notes_status),
        icon = Icons.Filled.Info,
        done = plan.emergencyNotes.isNotBlank(),
        onClick = { onOpen(FamilyPlanSection.Notes) },
    )

    Text(
        text = stringResource(R.string.family_privacy_footnote),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun OverviewRow(
    title: String,
    detail: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    done: Boolean,
    onClick: () -> Unit,
) {
    WhiteCard(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(SafetyGreenContainer, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = SafetyGreen)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = DeepForest,
                )
                Text(
                    text = detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = if (done) {
                    stringResource(R.string.family_status_filled)
                } else {
                    stringResource(R.string.family_status_needed)
                },
                style = MaterialTheme.typography.labelLarge,
                color = if (done) SafetyGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MembersSection(
    plan: FamilyEmergencyPlan,
    onUpsert: (FamilyMember) -> Unit,
    onDelete: (String) -> Unit,
) {
    var editor by remember { mutableStateOf<FamilyMember?>(null) }
    var pendingDelete by remember { mutableStateOf<FamilyMember?>(null) }

    Text(
        text = stringResource(R.string.family_members_help),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    plan.members.forEach { member ->
        WhiteCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = member.name.ifBlank { stringResource(R.string.family_member_unnamed) },
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForest,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(member.relationship.labelRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = SafetyGreen,
                    )
                    Text(
                        text = member.phone.ifBlank { stringResource(R.string.family_no_phone) },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (member.notes.isNotBlank()) {
                        Text(
                            text = member.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = { editor = member }) {
                    Icon(
                        Icons.Filled.Edit,
                        contentDescription = stringResource(R.string.family_edit_member),
                        tint = SafetyGreen,
                    )
                }
                IconButton(onClick = { pendingDelete = member }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = stringResource(R.string.family_delete_member),
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }

    if (plan.members.isEmpty()) {
        WhiteCard {
            Text(
                text = stringResource(R.string.family_members_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    PrimaryGreenButton(
        text = stringResource(R.string.family_add_member),
        leadingIcon = Icons.Filled.Add,
        onClick = { editor = FamilyMember() },
    )

    editor?.let { draft ->
        MemberEditorDialog(
            initial = draft,
            onDismiss = { editor = null },
            onSave = {
                onUpsert(it)
                editor = null
            },
        )
    }

    pendingDelete?.let { member ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.family_delete_member_title)) },
            text = { Text(stringResource(R.string.family_delete_member_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(member.id)
                        pendingDelete = null
                    },
                ) {
                    Text(stringResource(R.string.family_delete_member))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemberEditorDialog(
    initial: FamilyMember,
    onDismiss: () -> Unit,
    onSave: (FamilyMember) -> Unit,
) {
    var name by remember(initial.id) { mutableStateOf(initial.name) }
    var relationship by remember(initial.id) { mutableStateOf(initial.relationship) }
    var phone by remember(initial.id) { mutableStateOf(initial.phone) }
    var notes by remember(initial.id) { mutableStateOf(initial.notes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial.name.isBlank() && initial.phone.isBlank()) {
                    stringResource(R.string.family_add_member)
                } else {
                    stringResource(R.string.family_edit_member)
                },
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.family_member_name)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Text(
                    text = stringResource(R.string.family_member_relationship),
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepForest,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FamilyRelationship.entries.forEach { rel ->
                        FilterChip(
                            selected = relationship == rel,
                            onClick = { relationship = rel },
                            label = {
                                Text(
                                    text = stringResource(rel.labelRes),
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip,
                                )
                            },
                        )
                    }
                }
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.family_member_phone)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.family_member_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                )
                Text(
                    text = stringResource(R.string.family_no_contacts_permission),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name.trim(),
                            relationship = relationship,
                            phone = phone.trim(),
                            notes = notes.trim(),
                        ),
                    )
                },
                enabled = name.isNotBlank(),
            ) {
                Text(stringResource(R.string.family_save_plan))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        },
    )
}

@Composable
private fun MeetingsSection(
    plan: FamilyEmergencyPlan,
    onSave: (MeetingPointDetail, MeetingPointDetail) -> Unit,
) {
    var primary by remember { mutableStateOf(plan.primaryMeeting) }
    var secondary by remember { mutableStateOf(plan.secondaryMeeting) }

    LaunchedEffect(plan.primaryMeeting, plan.secondaryMeeting) {
        primary = plan.primaryMeeting
        secondary = plan.secondaryMeeting
    }

    Text(
        text = stringResource(R.string.family_meetings_help),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    MeetingEditor(
        title = stringResource(R.string.family_meeting_primary),
        value = primary,
        onChange = { primary = it },
    )
    MeetingEditor(
        title = stringResource(R.string.family_meeting_secondary),
        value = secondary,
        onChange = { secondary = it },
    )
    PrimaryGreenButton(
        text = stringResource(R.string.family_save_plan),
        leadingIcon = Icons.Filled.Edit,
        onClick = { onSave(primary, secondary) },
    )
}

@Composable
private fun MeetingEditor(
    title: String,
    value: MeetingPointDetail,
    onChange: (MeetingPointDetail) -> Unit,
) {
    WhiteCard {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = DeepForest,
            fontWeight = FontWeight.SemiBold,
        )
        OutlinedTextField(
            value = value.label,
            onValueChange = { onChange(value.copy(label = it)) },
            label = { Text(stringResource(R.string.family_meeting_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = value.address,
            onValueChange = { onChange(value.copy(address = it)) },
            label = { Text(stringResource(R.string.family_meeting_address)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )
        OutlinedTextField(
            value = value.notes,
            onValueChange = { onChange(value.copy(notes = it)) },
            label = { Text(stringResource(R.string.family_meeting_notes)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )
        OutlinedTextField(
            value = value.latitude,
            onValueChange = { onChange(value.copy(latitude = it)) },
            label = { Text(stringResource(R.string.family_meeting_lat)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = value.longitude,
            onValueChange = { onChange(value.copy(longitude = it)) },
            label = { Text(stringResource(R.string.family_meeting_lng)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Text(
            text = stringResource(R.string.family_meeting_coords_help),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CommunicationSection(
    plan: FamilyEmergencyPlan,
    onSave: (CommunicationPlanDetail) -> Unit,
) {
    var draft by remember { mutableStateOf(plan.communication) }
    LaunchedEffect(plan.communication) { draft = plan.communication }

    Text(
        text = stringResource(R.string.family_comms_help),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    WhiteCard {
        OutlinedTextField(
            value = draft.outOfAreaName,
            onValueChange = { draft = draft.copy(outOfAreaName = it) },
            label = { Text(stringResource(R.string.family_comms_out_name)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = draft.outOfAreaPhone,
            onValueChange = { draft = draft.copy(outOfAreaPhone = it) },
            label = { Text(stringResource(R.string.family_comms_out_phone)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = draft.preferredMethod,
            onValueChange = { draft = draft.copy(preferredMethod = it) },
            label = { Text(stringResource(R.string.family_comms_method)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        OutlinedTextField(
            value = draft.schoolWorkNotes,
            onValueChange = { draft = draft.copy(schoolWorkNotes = it) },
            label = { Text(stringResource(R.string.family_comms_school_work)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )
        OutlinedTextField(
            value = draft.otherInstructions,
            onValueChange = { draft = draft.copy(otherInstructions = it) },
            label = { Text(stringResource(R.string.family_comms_other)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )
        Text(
            text = stringResource(R.string.family_no_auto_dial),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    PrimaryGreenButton(
        text = stringResource(R.string.family_save_plan),
        leadingIcon = Icons.Filled.Edit,
        onClick = { onSave(draft) },
    )
}

@Composable
private fun NotesSection(
    plan: FamilyEmergencyPlan,
    onSave: (String) -> Unit,
) {
    var notes by remember { mutableStateOf(plan.emergencyNotes) }
    LaunchedEffect(plan.emergencyNotes) { notes = plan.emergencyNotes }

    Text(
        text = stringResource(R.string.family_notes_help),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    WhiteCard {
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text(stringResource(R.string.family_notes_label)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 6,
        )
    }
    PrimaryGreenButton(
        text = stringResource(R.string.family_save_plan),
        leadingIcon = Icons.Filled.Edit,
        onClick = { onSave(notes.trim()) },
    )
}

@androidx.annotation.StringRes
private fun sectionLabelRes(section: FamilyPlanSection): Int = when (section) {
    FamilyPlanSection.Overview -> R.string.family_section_overview
    FamilyPlanSection.Members -> R.string.family_section_members
    FamilyPlanSection.Meetings -> R.string.family_section_meetings
    FamilyPlanSection.Communication -> R.string.family_section_communication
    FamilyPlanSection.Notes -> R.string.family_section_notes
}
