package com.first72.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.CheckItem
import com.first72.data.localizedCheckItem
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.EmergencyRed
import com.first72.ui.theme.First72Dimens
import com.first72.ui.theme.SafetyGreen

@Composable
fun ScreenScrollColumn(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(First72Dimens.screenPadding),
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(contentPadding),
        verticalArrangement = Arrangement.spacedBy(First72Dimens.sectionGap),
        content = content,
    )
}

@Composable
fun SectionTitle(
    title: String,
    subtitle: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun HomeNavCard(
    title: String,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    emergencyAccent: Boolean = false,
    leadingIcon: ImageVector? = null,
) {
    val accent = if (emergencyAccent) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = First72Dimens.minTouch)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = First72Dimens.cardElevation,
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = First72Dimens.cardPadding,
                vertical = First72Dimens.cardPadding,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(First72Dimens.accentBarWidth)
                    .height(48.dp)
                    .background(accent, MaterialTheme.shapes.extraSmall),
            )
            if (leadingIcon != null) {
                Box(
                    modifier = Modifier
                        .size(First72Dimens.iconWell)
                        .background(accent.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = accent,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun ProgressSummary(
    completed: Int,
    total: Int,
    label: String,
) {
    val percent = if (total == 0) 0 else (completed * 100) / total
    // Only use emergency red for critically low readiness; mid-range stays neutral.
    val tone = when {
        percent >= 70 -> SafetyGreen
        percent >= 35 -> MaterialTheme.colorScheme.onSurface
        percent > 0 -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> EmergencyRed
    }
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = First72Dimens.cardElevationSubtle,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = First72Dimens.cardPadding, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.progress_summary, completed, total, label, percent),
                style = MaterialTheme.typography.titleMedium,
                color = tone,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (percent < 100) {
                    stringResource(R.string.progress_keep_going)
                } else {
                    stringResource(R.string.progress_all_set)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun GroupHeader(
    text: String,
    warning: Boolean = false,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        color = if (warning) EmergencyRed else SafetyGreen,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun PersistedCheckList(
    items: List<CheckItem>,
    checkedIds: Set<String>,
    onToggle: (String, Boolean) -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = First72Dimens.cardElevationSubtle,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            items.forEachIndexed { index, item ->
                val localized = localizedCheckItem(item)
                val checked = checkedIds.contains(item.id)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = First72Dimens.minTouch)
                        .clickable { onToggle(item.id, !checked) }
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { onToggle(item.id, it) },
                        colors = CheckboxDefaults.colors(
                            checkedColor = SafetyGreen,
                            uncheckedColor = MaterialTheme.colorScheme.outline,
                            checkmarkColor = CardWhite,
                        ),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localized.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (checked) {
                                SafetyGreen
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = localized.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (index < items.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                    )
                }
            }
        }
    }
}
