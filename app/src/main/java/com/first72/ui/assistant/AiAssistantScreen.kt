@file:OptIn(PublicPreviewAPI::class)

package com.first72.ui.assistant

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.first72.AssistantAnswerProvenance
import com.first72.AssistantGenerationException
import com.first72.AssistantInferenceMode
import com.first72.AssistantReply
import com.first72.AssistantSafety
import com.first72.OnDeviceReadiness
import com.first72.R
import com.first72.data.EmergencyCountryPreference
import com.first72.data.LanguagePreference
import com.first72.data.UserPreferencesStore
import com.first72.messageForErrorKind
import com.first72.requestAssistantInference
import com.first72.ui.theme.BrandNavy
import com.first72.ui.theme.BrandNavyContainer
import com.first72.ui.theme.BrandOrange
import com.first72.ui.theme.BrandOrangeContainer
import com.first72.ui.theme.BrandSky
import com.first72.ui.theme.BrandSkyContainer
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.First72Dimens
import com.first72.ui.theme.SafetyGreen
import com.google.firebase.ai.InferenceSource
import com.google.firebase.ai.type.PublicPreviewAPI
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private data class ChatMessage(
    val id: Long,
    val role: Role,
    val text: String,
    val sourceLabel: String? = null,
    val isError: Boolean = false,
)

private enum class Role { User, Assistant }

private data class StarterSpec(
    val text: String,
    val icon: ImageVector,
    val tint: Color,
    val background: Color,
)

@Composable
fun AiAssistantScreen(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val prefs = remember(appContext) { UserPreferencesStore(appContext) }
    val language by prefs.language.collectAsState(initial = LanguagePreference.English)
    val emergencyCountry by prefs.emergencyCountry.collectAsState(
        initial = EmergencyCountryPreference.Turkey,
    )
    val messages = remember { mutableStateListOf<ChatMessage>() }
    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var preferredMode by remember { mutableStateOf(AssistantInferenceMode.PreferOnDevice) }
    var nextId by remember { mutableStateOf(1L) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val readiness by OnDeviceReadiness.snapshot.collectAsState()
    val starterCards = listOf(
        StarterSpec(
            text = stringResource(R.string.ai_starter_earthquake),
            icon = Icons.Filled.Home,
            tint = BrandNavy,
            background = BrandNavyContainer,
        ),
        StarterSpec(
            text = stringResource(R.string.ai_starter_fire),
            icon = Icons.Filled.Warning,
            tint = BrandOrange,
            background = BrandOrangeContainer,
        ),
        StarterSpec(
            text = stringResource(R.string.ai_starter_flood),
            icon = Icons.Filled.Info,
            tint = BrandSky,
            background = BrandSkyContainer,
        ),
        StarterSpec(
            text = stringResource(R.string.ai_starter_first72),
            icon = Icons.Filled.Info,
            tint = SafetyGreen,
            background = BrandNavyContainer,
        ),
    )
    val sendCd = stringResource(R.string.cd_send)

    LaunchedEffect(Unit) {
        OnDeviceReadiness.refreshAndPrepare(reason = "ai_assistant_open")
    }

    LaunchedEffect(messages.size, sending) {
        if (messages.isNotEmpty() || sending) {
            val target = if (sending) messages.size else messages.lastIndex
            if (target >= 0) {
                listState.animateScrollToItem(target)
            }
        }
    }

    fun allocateId(): Long {
        val id = nextId
        nextId += 1
        return id
    }

    fun sendPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isEmpty() || sending) return
        messages.add(ChatMessage(id = allocateId(), role = Role.User, text = trimmed))
        draft = ""
        sending = true
        val replyLanguageName = appContext.getString(language.aiLanguageNameRes)
        scope.launch {
            try {
                // Privacy: Family Plan is never passed into AI requests.
                val reply: AssistantReply = requestAssistantInference(
                    prompt = trimmed,
                    preferredMode = preferredMode,
                    replyLanguageName = replyLanguageName,
                    emergencyCountry = emergencyCountry,
                )
                val modeLabel = provenanceLabel(appContext, reply)
                LogModeUsed(modeLabel)
                messages.add(
                    ChatMessage(
                        id = allocateId(),
                        role = Role.Assistant,
                        text = formatAssistantBody(reply.text),
                        sourceLabel = modeLabel,
                    ),
                )
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                messages.add(
                    ChatMessage(
                        id = allocateId(),
                        role = Role.Assistant,
                        text = userFacingErrorMessage(appContext, error, preferredMode),
                        isError = true,
                    ),
                )
            } finally {
                sending = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(bottom = 10.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_ai_mascot),
                contentDescription = stringResource(R.string.cd_ai_mascot),
                modifier = Modifier.size(72.dp),
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = BrandNavyContainer,
                shadowElevation = 0.dp,
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = stringResource(R.string.ai_greeting_bubble),
                    style = MaterialTheme.typography.bodyLarge,
                    color = DeepForest,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(
            text = stringResource(R.string.ai_subtitle),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        ModeSelector(
            selected = preferredMode,
            enabled = !sending,
            onSelect = { preferredMode = it },
        )
        Text(
            text = readiness.userLabel,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
        )
        readiness.detail?.let { detail ->
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }
        readiness.bytesHint?.let { bytes ->
            Text(
                text = bytes,
                style = MaterialTheme.typography.labelMedium,
                color = SafetyGreen,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (messages.isEmpty() && !sending) {
                item {
                    Text(
                        text = stringResource(R.string.ai_starter_heading),
                        style = MaterialTheme.typography.titleMedium,
                        color = DeepForest,
                    )
                }
                items(starterCards) { card ->
                    StarterCard(
                        text = card.text,
                        icon = card.icon,
                        tint = card.tint,
                        background = card.background,
                        enabled = !sending,
                        onClick = { sendPrompt(card.text) },
                    )
                }
            }
            items(messages, key = { it.id }) { message ->
                ChatBubble(message = message)
            }
            if (sending) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp),
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                        )
                        Text(
                            text = stringResource(R.string.ai_waiting_reply),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp, top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                enabled = !sending,
                shape = RoundedCornerShape(28.dp),
                placeholder = { Text(stringResource(R.string.ai_input_placeholder)) },
                maxLines = 4,
            )
            Surface(
                onClick = { sendPrompt(draft) },
                enabled = !sending && draft.isNotBlank(),
                shape = CircleShape,
                color = if (!sending && draft.isNotBlank()) BrandNavy else MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.size(First72Dimens.minTouch),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = sendCd,
                        tint = CardWhite,
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSelector(
    selected: AssistantInferenceMode,
    enabled: Boolean,
    onSelect: (AssistantInferenceMode) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.ai_inference_preference),
            style = MaterialTheme.typography.titleMedium,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ModeChip(
                stringResource(R.string.ai_mode_auto_on_device),
                selected == AssistantInferenceMode.PreferOnDevice,
                enabled,
            ) {
                onSelect(AssistantInferenceMode.PreferOnDevice)
            }
            ModeChip(
                stringResource(R.string.ai_mode_prefer_cloud),
                selected == AssistantInferenceMode.PreferCloud,
                enabled,
            ) {
                onSelect(AssistantInferenceMode.PreferCloud)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ModeChip(
                stringResource(R.string.ai_mode_on_device_only),
                selected == AssistantInferenceMode.OnDeviceOnly,
                enabled,
            ) {
                onSelect(AssistantInferenceMode.OnDeviceOnly)
            }
            ModeChip(
                stringResource(R.string.ai_mode_cloud_only),
                selected == AssistantInferenceMode.CloudOnly,
                enabled,
            ) {
                onSelect(AssistantInferenceMode.CloudOnly)
            }
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = { Text(label) },
    )
}

@Composable
private fun StarterCard(
    text: String,
    icon: ImageVector,
    tint: Color,
    background: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = CardWhite,
        shadowElevation = First72Dimens.cardElevationSubtle,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = DeepForest,
                modifier = Modifier.weight(1f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.role == Role.User
    val bubbleColor = when {
        message.isError -> MaterialTheme.colorScheme.errorContainer
        isUser -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.primaryContainer
    }
    val accent = when {
        message.isError -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }
    val alignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart
    val roleLabel = when {
        message.isError -> stringResource(R.string.ai_role_notice)
        isUser -> stringResource(R.string.ai_role_you)
        else -> stringResource(R.string.ai_role_assistant)
    }
    val modeUsedPrefix = message.sourceLabel?.let {
        stringResource(R.string.ai_mode_used, it)
    }
    val semanticsText = stringResource(
        R.string.ai_semantics_message,
        roleLabel,
        modeUsedPrefix?.let { "$it " } ?: "",
        message.text,
    )
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Column(
            modifier = Modifier
                .fillMaxWidth(if (isUser) 0.92f else 1f)
                .widthIn(max = if (isUser) 340.dp else 520.dp)
                .background(bubbleColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics {
                    contentDescription = semanticsText
                },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (message.isError) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        accent
                    },
                    modifier = Modifier.weight(1f),
                )
                if (modeUsedPrefix != null) {
                    Text(
                        text = modeUsedPrefix,
                        style = MaterialTheme.typography.labelLarge,
                        color = accent,
                    )
                }
            }
            Text(
                text = message.text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (message.isError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )
        }
    }
}

private fun onDeviceSourceLabel(
    context: android.content.Context,
    modelName: String?,
): String {
    val name = modelName?.trim()?.takeIf { it.isNotEmpty() }
    return if (name != null) {
        context.getString(R.string.inference_source_on_device_named, name)
    } else {
        context.getString(R.string.inference_source_on_device)
    }
}

private fun provenanceLabel(
    context: android.content.Context,
    reply: AssistantReply,
): String = when (reply.provenance) {
    AssistantAnswerProvenance.TrustedOfflineGuide ->
        context.getString(R.string.ai_provenance_offline_guide)
    AssistantAnswerProvenance.SafetyRedirect ->
        context.getString(R.string.ai_provenance_safety)
    AssistantAnswerProvenance.ModelInference -> {
        val source = reply.source
        when {
            source == null -> context.getString(R.string.inference_source_cloud)
            source == InferenceSource.ON_DEVICE ->
                onDeviceSourceLabel(context, reply.onDeviceModelName)
            source == InferenceSource.IN_CLOUD ->
                context.getString(R.string.inference_source_cloud)
            source.toString().contains("device", ignoreCase = true) ->
                onDeviceSourceLabel(context, reply.onDeviceModelName)
            source.toString().contains("cloud", ignoreCase = true) ->
                context.getString(R.string.inference_source_cloud)
            else -> source.toString()
        }
    }
}

/**
 * Maps failures to calm, distinct copy. Never echoes tokens or full user prompts.
 */
private fun userFacingErrorMessage(
    context: android.content.Context,
    error: Exception,
    preferredMode: AssistantInferenceMode,
): String {
    if (error is AssistantGenerationException) {
        return error.message?.takeIf { it.isNotBlank() }
            ?: messageForErrorKind(error.kind)
    }
    val kind = AssistantSafety.classifyThrowable(error, preferredMode)
    return messageForErrorKind(kind).ifBlank {
        context.getString(R.string.ai_error_generic)
    }
}

/** Light cleanup so chat reads cleanly without claiming markdown rendering. */
private fun formatAssistantBody(raw: String): String {
    return raw
        .replace("\r\n", "\n")
        .replace(Regex("\\*\\*([^*]+)\\*\\*"), "$1")
        .replace(Regex("(?m)^\\s*[-•]\\s+"), "• ")
        .trim()
}

private fun LogModeUsed(modeLabel: String) {
    android.util.Log.i("AssistantInference", "ui mode badge=$modeLabel")
}