package com.first72.ui.settings

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.first72.CLOUD_TEST_MODEL
import com.first72.LocaleManager
import com.first72.OnDeviceReadiness
import com.first72.R
import com.first72.data.EmergencyCountryPreference
import com.first72.data.EmergencyNumberResolver
import com.first72.data.LanguagePreference
import com.first72.data.ThemePreference
import com.first72.data.UserPreferencesStore
import com.first72.onDeviceReadinessDeveloperBlurb
import com.first72.requestCloudInference
import com.first72.runHttpsConnectivityDebug
import com.first72.ui.components.BrandHeader
import com.first72.ui.components.ScreenScrollColumn
import com.first72.ui.components.SectionTitle
import com.first72.ui.components.SettingsNavRow
import com.first72.ui.components.WhiteCard
import com.first72.ui.theme.CardWhite
import com.first72.ui.theme.DeepForest
import com.first72.ui.theme.SafetyGreen
import com.first72.ui.theme.SafetyGreenContainer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private sealed interface CloudTestUiState {
    data object Idle : CloudTestUiState
    data object Loading : CloudTestUiState
    data class Success(val text: String) : CloudTestUiState
    data class Error(val message: String) : CloudTestUiState
}

@Composable
fun SettingsScreen(
    onOpenOfflineCenter: () -> Unit,
    onOpenFamilyPlan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val defaultName = remember(context) {
        LocaleManager.wrap(context).getString(R.string.default_display_name)
    }
    val prefs = remember(context.applicationContext) {
        UserPreferencesStore(context.applicationContext)
    }
    val theme by prefs.theme.collectAsState(initial = ThemePreference.Light)
    val language by prefs.language.collectAsState(initial = LanguagePreference.English)
    val emergencyCountry by prefs.emergencyCountry.collectAsState(
        initial = EmergencyCountryPreference.Turkey,
    )
    val customEmergencyNumber by prefs.customEmergencyNumber.collectAsState(initial = "")
    val displayName by prefs.displayName.collectAsState(initial = defaultName)
    val notifications by prefs.notificationsEnabled.collectAsState(initial = true)
    var editingName by remember { mutableStateOf(false) }
    var nameDraft by remember { mutableStateOf(displayName) }
    var customNumberDraft by remember(customEmergencyNumber) {
        mutableStateOf(customEmergencyNumber)
    }
    var state by remember { mutableStateOf<CloudTestUiState>(CloudTestUiState.Idle) }
    var httpsDebugRunning by remember { mutableStateOf(false) }
    val httpsDebugIdle = stringResource(R.string.settings_dev_https_idle)
    var httpsDebugHint by remember { mutableStateOf(httpsDebugIdle) }
    var developerOpen by remember { mutableStateOf(false) }
    var onDevicePrepRunning by remember { mutableStateOf(false) }
    val readiness by OnDeviceReadiness.snapshot.collectAsState()
    val scope = rememberCoroutineScope()
    val initialsFallback = stringResource(R.string.settings_initials_fallback)
    val initials = displayName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { initialsFallback }
    val cloudTestPrompt = stringResource(R.string.settings_dev_cloud_test_prompt)
    val activity = context as? Activity

    ScreenScrollColumn(modifier = modifier) {
        SectionTitle(
            title = stringResource(R.string.settings_title),
            subtitle = stringResource(R.string.settings_subtitle),
        )

        WhiteCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(SafetyGreen, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = CardWhite,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = DeepForest,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.settings_profile_on_device),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (editingName) {
                OutlinedTextField(
                    value = nameDraft,
                    onValueChange = { nameDraft = it },
                    label = { Text(stringResource(R.string.settings_display_name_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        scope.launch {
                            prefs.setDisplayName(nameDraft)
                            editingName = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.settings_save_name))
                }
            } else {
                Button(
                    onClick = {
                        nameDraft = displayName
                        editingName = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.settings_edit_profile_name))
                }
            }
        }

        WhiteCard {
            SettingsNavRow(
                title = stringResource(R.string.settings_language),
                subtitle = stringResource(language.labelRes),
                icon = Icons.Filled.Settings,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LanguagePreference.entries.forEach { option ->
                    FilterChip(
                        selected = language == option,
                        onClick = {
                            scope.launch {
                                prefs.setLanguage(option)
                                activity?.recreate()
                            }
                        },
                        label = {
                            Text(
                                text = stringResource(option.labelRes),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip,
                            )
                        },
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            SettingsNavRow(
                title = stringResource(R.string.settings_emergency_country),
                subtitle = stringResource(R.string.settings_emergency_country_sub),
                icon = Icons.Filled.Info,
            )
            Text(
                text = stringResource(R.string.settings_emergency_country_note),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EmergencyCountryPreference.entries.forEach { option ->
                    FilterChip(
                        selected = emergencyCountry == option,
                        onClick = {
                            scope.launch { prefs.setEmergencyCountry(option) }
                        },
                        label = {
                            Text(
                                text = stringResource(option.labelRes),
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip,
                            )
                        },
                    )
                }
            }
            OutlinedTextField(
                value = customNumberDraft,
                onValueChange = { customNumberDraft = it },
                label = { Text(stringResource(R.string.settings_custom_emergency_number)) },
                supportingText = {
                    Text(stringResource(R.string.settings_custom_emergency_number_help))
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Button(
                onClick = {
                    scope.launch {
                        prefs.setCustomEmergencyNumber(customNumberDraft)
                        customNumberDraft =
                            EmergencyNumberResolver.sanitizeDialNumber(customNumberDraft)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.settings_save_emergency_number))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            SettingsNavRow(
                title = stringResource(R.string.settings_offline_content),
                subtitle = stringResource(R.string.settings_offline_content_sub),
                icon = Icons.Filled.Info,
                onClick = onOpenOfflineCenter,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            SettingsNavRow(
                title = stringResource(R.string.settings_notifications),
                subtitle = stringResource(R.string.settings_notifications_sub),
                icon = Icons.Filled.Notifications,
                trailing = {
                    Switch(
                        checked = notifications,
                        onCheckedChange = { enabled ->
                            scope.launch { prefs.setNotificationsEnabled(enabled) }
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = SafetyGreen,
                            checkedThumbColor = CardWhite,
                        ),
                    )
                },
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            SettingsNavRow(
                title = stringResource(R.string.settings_family_plan),
                subtitle = stringResource(R.string.settings_family_plan_sub),
                icon = Icons.Filled.Person,
                onClick = onOpenFamilyPlan,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            SettingsNavRow(
                title = stringResource(R.string.settings_theme),
                subtitle = stringResource(theme.labelRes),
                icon = Icons.Filled.Star,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemePreference.entries.forEach { option ->
                    FilterChip(
                        selected = theme == option,
                        onClick = { scope.launch { prefs.setTheme(option) } },
                        label = { Text(stringResource(option.labelRes)) },
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
            BrandHeader()
            SettingsNavRow(
                title = stringResource(R.string.settings_about),
                subtitle = stringResource(R.string.settings_about_sub),
                icon = Icons.Filled.Info,
            )
            Text(
                text = stringResource(R.string.settings_about_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        WhiteCard {
            SettingsNavRow(
                title = stringResource(R.string.settings_developer),
                subtitle = stringResource(R.string.settings_developer_sub),
                icon = Icons.Filled.Build,
                onClick = { developerOpen = !developerOpen },
            )
            if (developerOpen) {
                Text(
                    text = stringResource(R.string.settings_dev_cloud_test_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(text = stringResource(R.string.settings_dev_model_label, CLOUD_TEST_MODEL))
                Text(text = stringResource(R.string.settings_dev_prompt_label, cloudTestPrompt))
                Button(
                    onClick = {
                        state = CloudTestUiState.Loading
                        scope.launch {
                            state = try {
                                CloudTestUiState.Success(requestCloudInference())
                            } catch (error: CancellationException) {
                                throw error
                            } catch (error: Exception) {
                                CloudTestUiState.Error(error.message ?: error.toString())
                            }
                        }
                    },
                    enabled = state !is CloudTestUiState.Loading,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.settings_dev_send_cloud))
                }
                when (val current = state) {
                    CloudTestUiState.Idle -> Text(text = stringResource(R.string.settings_dev_no_request))
                    CloudTestUiState.Loading -> {
                        CircularProgressIndicator()
                        Text(text = stringResource(R.string.settings_dev_waiting_cloud))
                    }
                    is CloudTestUiState.Success -> Text(text = current.text)
                    is CloudTestUiState.Error -> Text(
                        text = current.message,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                Text(
                    text = stringResource(R.string.settings_dev_https_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Button(
                    onClick = {
                        httpsDebugRunning = true
                        val runningMsg = context.getString(R.string.settings_dev_https_running)
                        httpsDebugHint = runningMsg
                        scope.launch {
                            try {
                                runHttpsConnectivityDebug()
                                httpsDebugHint = context.getString(R.string.settings_dev_https_finished)
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                httpsDebugHint = context.getString(R.string.settings_dev_https_error)
                            } finally {
                                httpsDebugRunning = false
                            }
                        }
                    },
                    enabled = !httpsDebugRunning,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.settings_dev_https_run))
                }
                Text(text = httpsDebugHint)

                Text(
                    text = stringResource(R.string.settings_dev_on_device_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.settings_dev_on_device_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = onDeviceReadinessDeveloperBlurb(readiness),
                    style = MaterialTheme.typography.bodySmall,
                )
                Button(
                    onClick = {
                        onDevicePrepRunning = true
                        scope.launch {
                            try {
                                OnDeviceReadiness.refreshAndPrepare(
                                    reason = "settings_developer",
                                    warmUpWhenAvailable = true,
                                    downloadIfNeeded = true,
                                )
                            } catch (error: CancellationException) {
                                throw error
                            } catch (_: Exception) {
                                // Snapshot already holds lastError when possible.
                            } finally {
                                onDevicePrepRunning = false
                            }
                        }
                    },
                    enabled = !onDevicePrepRunning,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (onDevicePrepRunning) {
                            stringResource(R.string.settings_dev_prep_running)
                        } else {
                            stringResource(R.string.settings_dev_prep_button)
                        },
                    )
                }
                Text(
                    text = stringResource(R.string.settings_dev_logcat_tags),
                    style = MaterialTheme.typography.labelMedium,
                )
            }
        }
    }
}