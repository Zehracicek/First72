package com.first72.ui.guides

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.GuidePhase
import com.first72.data.emergencyGuides
import com.first72.data.rememberLocalizedGuide
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.EmergencyRed
import com.first72.ui.theme.EmergencyRedContainer
import com.first72.ui.theme.First72Dimens
import com.first72.ui.theme.SafetyGreen
import com.first72.ui.theme.SafetyGreenContainer

private fun guideIcon(id: String): ImageVector = when (id) {
    "earthquake" -> Icons.Filled.Home
    "fire" -> Icons.Filled.Warning
    "flood" -> Icons.Filled.Info
    "power_outage" -> Icons.Filled.Star
    else -> Icons.Filled.Info
}

@Composable
fun GuidesScreen(
    onOpenGuide: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.guides_screen_title),
            subtitle = stringResource(R.string.guides_screen_subtitle),
        )
        emergencyGuides.forEach { guide ->
            val localized = rememberLocalizedGuide(guide)
            val isFirst72 = guide.id == "first_72_hours"
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenGuide(guide.id) },
                shape = MaterialTheme.shapes.medium,
                color = CardWhite,
                shadowElevation = First72Dimens.cardElevation,
                tonalElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = First72Dimens.cardPadding,
                        vertical = 14.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                if (isFirst72) SafetyGreen else SafetyGreenContainer,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = guideIcon(guide.id),
                            contentDescription = null,
                            tint = if (isFirst72) CardWhite else SafetyGreen,
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = localized.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepForest,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = localized.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GuidePhase.entries.forEach { phase ->
                                val warning = phase == GuidePhase.During
                                MiniPhaseChip(
                                    label = stringResource(phase.labelRes),
                                    warning = warning,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPhaseChip(label: String, warning: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (warning) EmergencyRedContainer else SafetyGreenContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (warning) EmergencyRed else SafetyGreen,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}