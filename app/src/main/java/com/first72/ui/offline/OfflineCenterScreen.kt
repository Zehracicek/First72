package com.first72.ui.offline

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.emergencyGuides
import com.first72.data.emergencyKitItems
import com.first72.data.preparednessChecklist
import com.first72.ui.components.PrimaryGreenButton
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import com.first72.ui.components.WhiteCard
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.SafetyGreen
import com.first72.ui.theme.SafetyGreenContainer
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OfflineCenterScreen(
    modifier: Modifier = Modifier,
) {
    var lastCheckedAt by remember {
        mutableStateOf(System.currentTimeMillis())
    }
    val stamp = remember(lastCheckedAt) {
        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
            .format(Date(lastCheckedAt))
    }

    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.offline_screen_title),
            subtitle = stringResource(R.string.offline_screen_subtitle),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(SafetyGreenContainer, MaterialTheme.shapes.large),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = SafetyGreen,
                    modifier = Modifier.size(40.dp),
                )
                Text(
                    text = stringResource(R.string.offline_ready),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = SafetyGreen,
                )
            }
        }

        WhiteCard {
            StatusRow(
                title = stringResource(R.string.offline_bundled_guides),
                detail = stringResource(R.string.offline_guides_count, emergencyGuides.size),
            )
            StatusRow(
                title = stringResource(R.string.offline_checklist_title),
                detail = stringResource(R.string.offline_checklist_count, preparednessChecklist.size),
            )
            StatusRow(
                title = stringResource(R.string.offline_kit_title),
                detail = stringResource(R.string.offline_checklist_count, emergencyKitItems.size),
            )
            StatusRow(
                title = stringResource(R.string.offline_last_check),
                detail = stamp,
                showCheck = false,
            )
        }

        Text(
            text = stringResource(R.string.offline_footnote),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        PrimaryGreenButton(
            text = stringResource(R.string.offline_refresh_button),
            onClick = { lastCheckedAt = System.currentTimeMillis() },
        )
    }
}

@Composable
private fun StatusRow(
    title: String,
    detail: String,
    showCheck: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(SafetyGreenContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (showCheck) Icons.Filled.CheckCircle else Icons.Filled.Info,
                contentDescription = null,
                tint = SafetyGreen,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = DeepForest,
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}