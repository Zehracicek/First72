package com.first72.ui.first72

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.first72Needs
import com.first72.data.localizedFirst72Need
import com.first72.ui.components.HeroClockBadge
import com.first72.ui.components.PrimaryGreenButton
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.SafetyGreen
import com.first72.ui.theme.SafetyGreenContainer

private fun needIcon(id: String): ImageVector = when (id) {
    "water" -> Icons.Filled.Info
    "food" -> Icons.Filled.Star
    "shelter" -> Icons.Filled.Home
    "health" -> Icons.Filled.Favorite
    else -> Icons.Filled.Phone
}

@Composable
fun First72HoursScreen(
    onOpenGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.title_first_72_hours),
            subtitle = stringResource(R.string.first72_screen_subtitle),
        )
        HeroClockBadge()
        first72Needs.forEach { need ->
            val localized = localizedFirst72Need(need)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = CardWhite,
                shadowElevation = 2.dp,
                tonalElevation = 0.dp,
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(SafetyGreenContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(needIcon(need.id), contentDescription = null, tint = SafetyGreen)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = localized.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = DeepForest,
                        )
                        Text(
                            text = localized.detail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        PrimaryGreenButton(
            text = stringResource(R.string.first72_open_guide_button),
            onClick = onOpenGuide,
        )
    }
}