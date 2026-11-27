package com.first72.ui.guides

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.first72.R
import com.first72.data.Guide
import com.first72.data.GuidePhase
import com.first72.data.rememberLocalizedGuide
import com.first72.ui.components.PhaseTabRow
import com.first72.ui.components.PrimaryGreenButton
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import com.first72.ui.components.StepCheckRow
import com.first72.ui.components.WarningCallout
import com.first72.ui.components.WhiteCard
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.SafetyGreen

@Composable
fun GuideDetailScreen(
    guide: Guide,
    modifier: Modifier = Modifier,
) {
    val localized = rememberLocalizedGuide(guide)
    var selectedPhase by remember { mutableIntStateOf(0) }
    val phases = GuidePhase.entries
    val phase = phases[selectedPhase.coerceIn(0, phases.lastIndex)]
    val steps = localized.stepsFor(phase)

    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(title = localized.title, subtitle = localized.summary)

        WhiteCard {
            Text(
                text = stringResource(R.string.guide_detail_calm_steps),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = SafetyGreen,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(phases[selectedPhase].labelRes),
                style = MaterialTheme.typography.bodyMedium,
                color = DeepForest,
            )
        }

        PhaseTabRow(
            labels = phases.map { stringResource(it.labelRes) },
            selectedIndex = selectedPhase,
            onSelect = { selectedPhase = it },
            warningIndex = GuidePhase.During.ordinal,
        )

        WhiteCard {
            if (steps.isEmpty()) {
                Text(
                    text = stringResource(R.string.guides_screen_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                steps.forEach { step ->
                    StepCheckRow(
                        text = step,
                        checkedLook = phase != GuidePhase.During,
                    )
                }
            }
        }

        if (phase == GuidePhase.During) {
            WarningCallout(
                title = stringResource(R.string.guide_watch_out_title),
                body = stringResource(R.string.guide_watch_out_body),
            )
        } else {
            WarningCallout(
                title = stringResource(R.string.guide_stay_prepared_title),
                body = stringResource(R.string.guide_stay_prepared_body),
            )
        }

        val nextLabel = when (phase) {
            GuidePhase.Before -> stringResource(R.string.guide_nav_during)
            GuidePhase.During -> stringResource(R.string.guide_nav_after)
            GuidePhase.After -> stringResource(R.string.guide_nav_before)
        }
        PrimaryGreenButton(
            text = nextLabel,
            onClick = {
                selectedPhase = (selectedPhase + 1) % phases.size
            },
        )
    }
}
