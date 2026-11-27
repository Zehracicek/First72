package com.first72.ui.sos

import android.content.ActivityNotFoundException
import android.os.SystemClock
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.first72.R
import com.first72.data.CheckInStore
import com.first72.data.CheckedItemsStore
import com.first72.data.EmergencyCountryPreference
import com.first72.data.EmergencyDialTarget
import com.first72.data.EmergencyNumberResolver
import com.first72.data.EmergencyNumberSource
import com.first72.data.FamilyEmergencyPlan
import com.first72.data.FamilyMember
import com.first72.data.FamilyPlanStore
import com.first72.data.GuidePhase
import com.first72.data.SosQuickGuides
import com.first72.data.UserPreferencesStore
import com.first72.data.emergencyKitItems
import com.first72.data.preparednessChecklist
import com.first72.data.rememberLocalizedGuide
import com.first72.ui.components.StepCheckRow
import com.first72.ui.components.WhiteCard
import com.first72.ui.theme.BrandNavy
import com.first72.ui.theme.BrandNavyContainer
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.EmergencyRed
import com.first72.ui.theme.EmergencyRedContainer
import com.first72.ui.theme.First72Dimens
import com.first72.ui.theme.SafetyGreen
import com.first72.ui.theme.SafetyGreenContainer
import com.first72.ui.theme.SoftBackground
import com.first72.ui.theme.SoftBackgroundBottom
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private data class PendingDial(
    val number: String,
    val label: String,
)

@Composable
fun SosSafetyScreen(
    onExit: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenFamilyPlan: () -> Unit,
    onOpenGuide: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val checkStore = remember(context.applicationContext) {
        CheckedItemsStore(context.applicationContext)
    }
    val checkInStore = remember(context.applicationContext) {
        CheckInStore(context.applicationContext)
    }
    val prefs = remember(context.applicationContext) {
        UserPreferencesStore(context.applicationContext)
    }
    val familyStore = remember(context.applicationContext) {
        FamilyPlanStore(context.applicationContext)
    }

    val checklistIds by checkStore.checkedIds(CheckedItemsStore.NAMESPACE_CHECKLIST)
        .collectAsState(initial = emptySet())
    val kitIds by checkStore.checkedIds(CheckedItemsStore.NAMESPACE_KIT)
        .collectAsState(initial = emptySet())
    val lastCheckIn by checkInStore.lastCheckInEpochMs.collectAsState(initial = null)
    val country by prefs.emergencyCountry.collectAsState(
        initial = EmergencyCountryPreference.Turkey,
    )
    val customNumber by prefs.customEmergencyNumber.collectAsState(initial = "")
    val plan by familyStore.plan.collectAsState(initial = familyStore.emptyPlan())

    val checklistPct = percentOf(checklistIds, preparednessChecklist.map { it.id })
    val kitPct = percentOf(kitIds, emergencyKitItems.map { it.id })
    val safetyIndex = ((checklistPct + kitPct) / 2).coerceIn(0, 100)

    val dialTarget = remember(country, customNumber) {
        EmergencyNumberResolver.resolve(country, customNumber)
    }

    val checkedInNow = stringResource(R.string.sos_checked_in_now)
    val tapCheckIn = stringResource(R.string.sos_tap_check_in)
    val holdForSosCd = stringResource(R.string.cd_hold_for_sos)
    val emergencyServicesLabel = stringResource(R.string.sos_emergency_services)

    var holdProgress by remember { mutableFloatStateOf(0f) }
    var holding by remember { mutableStateOf(false) }
    var pendingDial by remember { mutableStateOf<PendingDial?>(null) }
    var showNeedsCustom by remember { mutableStateOf(false) }
    var showDialerMissing by remember { mutableStateOf(false) }
    var checkInMessage by remember { mutableStateOf<String?>(null) }

    fun requestEmergencyDial() {
        when (val target = dialTarget) {
            is EmergencyDialTarget.Ready -> {
                pendingDial = PendingDial(target.number, emergencyServicesLabel)
            }
            EmergencyDialTarget.NeedsCustomNumber -> showNeedsCustom = true
        }
    }

    LaunchedEffect(holding) {
        if (!holding) {
            holdProgress = 0f
            return@LaunchedEffect
        }
        val start = SystemClock.elapsedRealtime()
        while (holding) {
            val elapsed = SystemClock.elapsedRealtime() - start
            holdProgress = (elapsed / 1200f).coerceIn(0f, 1f)
            if (holdProgress >= 1f) {
                holding = false
                holdProgress = 0f
                requestEmergencyDial()
                break
            }
            delay(16)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SoftBackground, SoftBackgroundBottom)))
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SlideToExit(onComplete = onExit)

            // Mockup: red warning banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = EmergencyRedContainer,
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = EmergencyRed)
                    Text(
                        text = stringResource(R.string.sos_warning_banner),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EmergencyRed,
                    )
                }
            }

            Text(
                text = stringResource(R.string.sos_call_now_instruction),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = DeepForest,
                textAlign = TextAlign.Center,
            )

            // Mockup: big 112 / emergency CTA — same ACTION_DIAL confirm path
            val dialLabel = when (val target = dialTarget) {
                is EmergencyDialTarget.Ready -> target.number
                EmergencyDialTarget.NeedsCustomNumber ->
                    stringResource(R.string.home_action_112)
            }
            Button(
                onClick = { requestEmergencyDial() },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = First72Dimens.dialCtaHeight)
                    .height(First72Dimens.dialCtaHeight),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmergencyRed,
                    contentColor = CardWhite,
                ),
            ) {
                Icon(Icons.Filled.Phone, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text(
                    text = dialLabel,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            Text(
                text = stringResource(R.string.sos_no_auto_call),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            WhiteCard {
                Text(
                    text = stringResource(R.string.sos_wait_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepForest,
                )
                StepCheckRow(text = stringResource(R.string.sos_wait_1))
                StepCheckRow(text = stringResource(R.string.sos_wait_2))
                StepCheckRow(text = stringResource(R.string.sos_wait_3))
            }

            val relatedGuide = SosQuickGuides.guides().firstOrNull()
            if (relatedGuide != null) {
                val localized = rememberLocalizedGuide(relatedGuide)
                Surface(
                    onClick = { onOpenGuide(relatedGuide.id) },
                    color = BrandNavyContainer,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandNavy)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.sos_related_guide_label),
                                style = MaterialTheme.typography.labelLarge,
                                color = BrandNavy,
                            )
                            Text(
                                text = localized.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DeepForest,
                            )
                        }
                    }
                }
            }

            Text(
                text = stringResource(R.string.sos_safety_index, safetyIndex),
                style = MaterialTheme.typography.titleMedium,
                color = DeepForest.copy(alpha = 0.75f),
            )
            Text(
                text = stringResource(R.string.sos_index_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )

            EmergencyNumberCard(
                country = country,
                dialTarget = dialTarget,
            )

            RadarVisual(
                safetyIndex = safetyIndex,
                holdProgress = holdProgress,
                onMicClick = onOpenAiAssistant,
                modifier = Modifier.size(220.dp),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .semantics { contentDescription = holdForSosCd }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                holding = true
                                try {
                                    awaitRelease()
                                } finally {
                                    holding = false
                                }
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.sos_hold_label),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = DeepForest,
                    textAlign = TextAlign.Center,
                )
            }
            if (holdProgress > 0f) {
                Text(
                    text = stringResource(R.string.sos_keep_holding, (holdProgress * 100).toInt()),
                    style = MaterialTheme.typography.labelLarge,
                    color = EmergencyRed,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectTapGestures {
                            scope.launch {
                                checkInStore.recordCheckIn()
                                checkInMessage = checkedInNow
                            }
                        }
                    }
                    .padding(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.sos_check_in),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = DeepForest,
                )
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = DeepForest,
                )
                val checkInLabel = when {
                    checkInMessage != null -> checkInMessage!!
                    lastCheckIn != null -> {
                        val stamp = DateFormat.getDateTimeInstance(
                            DateFormat.MEDIUM,
                            DateFormat.SHORT,
                            Locale.getDefault(),
                        ).format(Date(lastCheckIn!!))
                        stringResource(R.string.sos_last_check_in, stamp)
                    }
                    else -> tapCheckIn
                }
                Text(
                    text = checkInLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            FamilyPlanSosSection(
                plan = plan,
                onOpenFamilyPlan = onOpenFamilyPlan,
                onDialMember = { member ->
                    val number = EmergencyNumberResolver.sanitizeDialNumber(member.phone)
                    if (EmergencyNumberResolver.isDialable(number)) {
                        pendingDial = PendingDial(
                            number = number,
                            label = member.name.ifBlank {
                                context.getString(R.string.family_member_unnamed)
                            },
                        )
                    }
                },
            )

            QuickGuidesSosSection(onOpenGuide = onOpenGuide)

            Button(
                onClick = onExit,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = First72Dimens.buttonHeight),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BrandNavy,
                    contentColor = CardWhite,
                ),
            ) {
                Text(
                    text = stringResource(R.string.sos_ok_done),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Text(
                text = stringResource(R.string.sos_privacy_footnote),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
    }

    pendingDial?.let { dial ->
        AlertDialog(
            onDismissRequest = { pendingDial = null },
            title = { Text(stringResource(R.string.sos_dialog_call_title)) },
            text = {
                Text(stringResource(R.string.sos_dialog_call_body_numbered, dial.label, dial.number))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        // Always ACTION_DIAL + sanitized tel: — never ACTION_CALL.
                        val intent = EmergencyNumberResolver.dialIntent(dial.number)
                        try {
                            context.startActivity(intent)
                            pendingDial = null
                        } catch (_: ActivityNotFoundException) {
                            pendingDial = null
                            showDialerMissing = true
                        }
                    },
                ) { Text(stringResource(R.string.sos_open_dialer)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDial = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    if (showDialerMissing) {
        AlertDialog(
            onDismissRequest = { showDialerMissing = false },
            title = { Text(stringResource(R.string.sos_dialer_missing_title)) },
            text = { Text(stringResource(R.string.sos_dialer_missing_body)) },
            confirmButton = {
                TextButton(onClick = { showDialerMissing = false }) {
                    Text(stringResource(R.string.sos_not_now))
                }
            },
        )
    }

    if (showNeedsCustom) {
        AlertDialog(
            onDismissRequest = { showNeedsCustom = false },
            title = { Text(stringResource(R.string.sos_needs_custom_title)) },
            text = { Text(stringResource(R.string.sos_needs_custom_body)) },
            confirmButton = {
                TextButton(onClick = { showNeedsCustom = false }) {
                    Text(stringResource(R.string.sos_not_now))
                }
            },
        )
    }
}

@Composable
private fun EmergencyNumberCard(
    country: EmergencyCountryPreference,
    dialTarget: EmergencyDialTarget,
) {
    WhiteCard {
        Text(
            text = stringResource(R.string.sos_number_section_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = DeepForest,
        )
        Text(
            text = stringResource(R.string.sos_country_label, stringResource(country.labelRes)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        when (dialTarget) {
            is EmergencyDialTarget.Ready -> {
                Text(
                    text = stringResource(R.string.sos_number_ready, dialTarget.number),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = SafetyGreen,
                )
                Text(
                    text = when (dialTarget.source) {
                        EmergencyNumberSource.VerifiedTurkey112 ->
                            stringResource(R.string.sos_number_source_verified_tr)
                        EmergencyNumberSource.Custom ->
                            stringResource(R.string.sos_number_source_custom)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            EmergencyDialTarget.NeedsCustomNumber -> {
                Text(
                    text = stringResource(R.string.sos_number_missing),
                    style = MaterialTheme.typography.bodyLarge,
                    color = EmergencyRed,
                )
            }
        }
        Text(
            text = stringResource(R.string.sos_no_auto_call),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun FamilyPlanSosSection(
    plan: FamilyEmergencyPlan,
    onOpenFamilyPlan: () -> Unit,
    onDialMember: (FamilyMember) -> Unit,
) {
    WhiteCard {
        Text(
            text = stringResource(R.string.sos_family_section_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = DeepForest,
        )
        Text(
            text = stringResource(R.string.sos_family_section_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (plan.members.isEmpty() &&
            plan.primaryMeeting.address.isBlank() &&
            !plan.communication.hasOutOfAreaContact
        ) {
            Text(
                text = stringResource(R.string.sos_family_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            plan.members.filter {
                EmergencyNumberResolver.isDialable(it.phone)
            }.forEach { member ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = member.name.ifBlank {
                                stringResource(R.string.family_member_unnamed)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = DeepForest,
                        )
                        Text(
                            text = member.phone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onDialMember(member) }) {
                        Icon(
                            Icons.Filled.Phone,
                            contentDescription = stringResource(R.string.sos_open_dialer),
                            tint = SafetyGreen,
                        )
                    }
                }
            }
            if (plan.primaryMeeting.isAddressFilled) {
                Text(
                    text = stringResource(
                        R.string.sos_meeting_primary,
                        plan.primaryMeeting.address,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepForest,
                )
            }
            if (plan.communication.hasOutOfAreaContact) {
                Text(
                    text = stringResource(
                        R.string.sos_out_of_area,
                        plan.communication.outOfAreaName.ifBlank { "—" },
                        plan.communication.outOfAreaPhone.ifBlank { "—" },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = DeepForest,
                )
            }
        }

        TextButton(onClick = onOpenFamilyPlan) {
            Text(stringResource(R.string.sos_open_family_plan))
        }
    }
}

@Composable
private fun QuickGuidesSosSection(onOpenGuide: (String) -> Unit) {
    WhiteCard {
        Text(
            text = stringResource(R.string.sos_guides_section_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = DeepForest,
        )
        Text(
            text = stringResource(R.string.sos_guides_section_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SosQuickGuides.guides().forEach { guide ->
            val localized = rememberLocalizedGuide(guide)
            val tip = localized.stepsFor(GuidePhase.During).firstOrNull().orEmpty()
            Surface(
                onClick = { onOpenGuide(guide.id) },
                color = SafetyGreenContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = localized.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = DeepForest,
                    )
                    if (tip.isNotBlank()) {
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideToExit(onComplete: () -> Unit) {
    val exitCd = stringResource(R.string.cd_slide_to_exit)
    val density = LocalDensity.current
    val trackWidth = 320.dp
    val thumbSize = 44.dp
    val maxOffsetPx = with(density) { (trackWidth - thumbSize - 12.dp).toPx() }
    var offsetX by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .width(trackWidth)
            .height(52.dp)
            .clip(RoundedCornerShape(50))
            .background(CardWhite.copy(alpha = 0.9f))
            .semantics { contentDescription = exitCd },
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = stringResource(R.string.sos_slide_to_exit),
            style = MaterialTheme.typography.titleMedium,
            color = DeepForest.copy(alpha = 0.55f),
            modifier = Modifier.align(Alignment.Center),
        )
        Box(
            modifier = Modifier
                .padding(start = 4.dp)
                .offset { IntOffset(offsetX.roundToInt(), 0) }
                .size(thumbSize)
                .clip(CircleShape)
                .background(DeepForest)
                .pointerInput(maxOffsetPx) {
                    detectDragGestures(
                        onDragEnd = {
                            if (offsetX >= maxOffsetPx * 0.85f) {
                                onComplete()
                            } else {
                                offsetX = 0f
                            }
                        },
                        onDragCancel = { offsetX = 0f },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount.x).coerceIn(0f, maxOffsetPx)
                        },
                    )
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = CardWhite,
            )
        }
    }
}

@Composable
private fun RadarVisual(
    safetyIndex: Int,
    holdProgress: Float,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sweep = rememberInfiniteTransition(label = "radar")
    val angle by sweep.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "radarAngle",
    )
    val ringColor = SafetyGreen.copy(alpha = 0.35f)
    val sweepColor = SafetyGreen.copy(alpha = 0.28f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            val maxR = size.minDimension / 2f
            drawCircle(color = SafetyGreenContainer.copy(alpha = 0.55f), radius = maxR)
            for (i in 1..4) {
                drawCircle(
                    color = ringColor,
                    radius = maxR * (i / 4f),
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
            val step = maxR / 4f
            for (i in -3..3) {
                val x = cx + i * step
                drawLine(
                    color = DeepForest.copy(alpha = 0.06f),
                    start = Offset(x, cy - maxR),
                    end = Offset(x, cy + maxR),
                    strokeWidth = 1.dp.toPx(),
                )
                val y = cy + i * step
                drawLine(
                    color = DeepForest.copy(alpha = 0.06f),
                    start = Offset(cx - maxR, y),
                    end = Offset(cx + maxR, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }
            rotate(degrees = angle, pivot = Offset(cx, cy)) {
                drawArc(
                    color = sweepColor,
                    startAngle = -90f,
                    sweepAngle = 55f,
                    useCenter = true,
                    topLeft = Offset(cx - maxR, cy - maxR),
                    size = Size(maxR * 2, maxR * 2),
                )
            }
            if (holdProgress > 0f) {
                drawArc(
                    color = EmergencyRed,
                    startAngle = -90f,
                    sweepAngle = 360f * holdProgress,
                    useCenter = false,
                    topLeft = Offset(cx - maxR + 6.dp.toPx(), cy - maxR + 6.dp.toPx()),
                    size = Size((maxR - 6.dp.toPx()) * 2, (maxR - 6.dp.toPx()) * 2),
                    style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        Text(
            text = "$safetyIndex",
            style = MaterialTheme.typography.labelLarge,
            color = SafetyGreen,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(18.dp),
        )
        Surface(
            onClick = onMicClick,
            shape = CircleShape,
            color = CardWhite,
            shadowElevation = 6.dp,
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = stringResource(R.string.cd_open_ai_assistant),
                    tint = DeepForest,
                )
            }
        }
    }
}

private fun percentOf(checked: Set<String>, allIds: List<String>): Int {
    if (allIds.isEmpty()) return 0
    val done = allIds.count { checked.contains(it) }
    return (done * 100) / allIds.size
}
