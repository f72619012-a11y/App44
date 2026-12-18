package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.LookCategory
import com.example.data.preferences.StudioSettings
import com.example.ui.theme.appString
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StudioSyncSettingsScreen(
    settings: StudioSettings,
    isSyncing: Boolean,
    onStudioNameChange: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onLinkFolderClick: () -> Unit,
    onUnlinkFolderClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onAutoSyncOnOpenChange: (Boolean) -> Unit,
    onDefaultCategorySelected: (LookCategory) -> Unit,
    onRequirePinChange: (Boolean) -> Unit,
    onShowcasePinChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var studioNameInput by remember { mutableStateOf(settings.studioName) }
    var pinInput by remember { mutableStateOf(settings.showcasePin) }

    LaunchedEffect(settings.studioName) {
        if (settings.studioName != studioNameInput) {
            studioNameInput = settings.studioName
        }
    }
    LaunchedEffect(settings.showcasePin) {
        if (settings.showcasePin != pinInput) {
            pinInput = settings.showcasePin
        }
    }

    val hasFolder = !settings.linkedFolderUri.isNullOrBlank()
    val defaultCategory = LookCategory.fromKey(settings.defaultCategoryKey)
    val lastSyncText = if (settings.lastSyncedMillis > 0L) {
        val formatted = SimpleDateFormat("MMM d, h:mm a", Locale.getDefault())
            .format(Date(settings.lastSyncedMillis))
        appString(R.string.settings_last_synced, formatted)
    } else {
        appString(R.string.settings_never_synced)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .padding(bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = appString(R.string.settings_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )

            // Studio Profile & Language
            SettingsSectionCard(
                icon = Icons.Filled.Storefront,
                title = appString(R.string.settings_studio_section),
            ) {
                OutlinedTextField(
                    value = studioNameInput,
                    onValueChange = {
                        studioNameInput = it
                        onStudioNameChange(it)
                    },
                    label = { Text(appString(R.string.settings_studio_name_label)) },
                    placeholder = { Text(appString(R.string.default_studio_name)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_studio_name_input"),
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = appString(R.string.settings_language_label),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilterChip(
                            selected = settings.languageCode == "en",
                            onClick = { onLanguageSelected("en") },
                            label = { Text(appString(R.string.settings_language_en)) },
                            modifier = Modifier.testTag("lang_en_chip"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                        FilterChip(
                            selected = settings.languageCode == "bn",
                            onClick = { onLanguageSelected("bn") },
                            label = { Text(appString(R.string.settings_language_bn)) },
                            modifier = Modifier.testTag("lang_bn_chip"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        )
                    }
                }
            }

            // Automatic Folder Sync
            SettingsSectionCard(
                icon = if (hasFolder) Icons.Filled.CloudDone else Icons.Filled.FolderOpen,
                title = appString(R.string.settings_sync_section),
            ) {
                Text(
                    text = if (hasFolder) {
                        appString(R.string.settings_folder_connected, settings.linkedFolderLabel.orEmpty())
                    } else {
                        appString(R.string.settings_folder_none)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (hasFolder) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = lastSyncText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = onLinkFolderClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("settings_link_folder_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (hasFolder) {
                                appString(R.string.action_change_folder)
                            } else {
                                appString(R.string.action_connect_folder)
                            },
                            maxLines = 1,
                        )
                    }

                    if (hasFolder) {
                        OutlinedButton(
                            onClick = onSyncNowClick,
                            enabled = !isSyncing,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("settings_sync_now_button"),
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp),
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(appString(R.string.action_sync_now))
                        }
                    }
                }

                if (hasFolder) {
                    TextButton(
                        onClick = onUnlinkFolderClick,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("settings_unlink_folder_button"),
                    ) {
                        Text(appString(R.string.action_disconnect_folder))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = appString(R.string.settings_auto_sync_toggle),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = appString(R.string.settings_auto_sync_toggle_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = settings.autoSyncOnOpen,
                        onCheckedChange = onAutoSyncOnOpenChange,
                        modifier = Modifier.testTag("settings_auto_sync_switch"),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = appString(R.string.settings_default_category),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        LookCategory.entries.forEach { category ->
                            FilterChip(
                                selected = defaultCategory == category,
                                onClick = { onDefaultCategorySelected(category) },
                                label = { Text(appString(category.labelRes)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                            )
                        }
                    }
                }
            }

            // Client Showcase Protection
            SettingsSectionCard(
                icon = Icons.Filled.Lock,
                title = appString(R.string.settings_showcase_section),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = appString(R.string.settings_pin_toggle),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = appString(R.string.settings_pin_toggle_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = settings.requireShowcasePin,
                        onCheckedChange = onRequirePinChange,
                        modifier = Modifier.testTag("settings_pin_switch"),
                    )
                }

                if (settings.requireShowcasePin) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }.take(4)
                            pinInput = clean
                            if (clean.length == 4) {
                                onShowcasePinChange(clean)
                            }
                        },
                        label = { Text(appString(R.string.settings_pin_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_pin_input"),
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}
