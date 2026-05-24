package com.example.quanlydanhbacanhan.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.quanlydanhbacanhan.R
import com.example.quanlydanhbacanhan.ui.theme.QuanLyDanhBaCaNhanTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    darkModeEnabled: Boolean,
    selectedLanguage: AppLanguage,
    onDarkModeChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    versionName: String = "1.0"
) {
    var showLanguageDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background

    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().widthIn(max = 920.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp)
            ) {
                // Đưa Title lên làm item đầu tiên
                item {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors =
                            CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.settings_dark_mode_title)) },
                            supportingContent = {
                                Text(stringResource(R.string.settings_dark_mode_description))
                            },
                            leadingContent = {
                                Icon(Icons.Rounded.DarkMode, contentDescription = null)
                            },
                            trailingContent = {
                                Switch(
                                    checked = darkModeEnabled,
                                    onCheckedChange = onDarkModeChange
                                )
                            }
                        )
                        HorizontalDivider()
                        ListItem(
                            modifier = Modifier.clickable { showLanguageDialog = true },
                            headlineContent = { Text(stringResource(R.string.settings_language_title)) },
                            supportingContent = {
                                Text(
                                    stringResource(R.string.settings_language_description) +
                                            " " +
                                            stringResource(selectedLanguage.displayNameRes)
                                )
                            },
                            leadingContent = {
                                Icon(Icons.Rounded.Language, contentDescription = null)
                            }
                        )
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.settings_app_info_title)) },
                            supportingContent = {
                                Text(stringResource(R.string.settings_version_format, versionName))
                            },
                            leadingContent = { Icon(Icons.Rounded.Info, contentDescription = null) }
                        )
                    }
                }
            }
        }
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text(stringResource(R.string.settings_language_dialog_title)) },
            text = {
                androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { language ->
                        ListItem(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onLanguageChange(language)
                                        showLanguageDialog = false
                                    },
                            headlineContent = { Text(stringResource(language.displayNameRes)) },
                            leadingContent = {
                                RadioButton(
                                    selected = language == selectedLanguage,
                                    onClick = {
                                        onLanguageChange(language)
                                        showLanguageDialog = false
                                    }
                                )
                            },
                            colors = ListItemDefaults.colors(
                                containerColor = if (language == selectedLanguage) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                }
                            )
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(stringResource(R.string.settings_close))
                }
            }
        )
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
private fun SettingsScreenPreview() {
    QuanLyDanhBaCaNhanTheme(darkTheme = false, dynamicColor = false) {
        SettingsScreen(
            darkModeEnabled = false,
            selectedLanguage = AppLanguage.VIETNAMESE,
            onDarkModeChange = {},
            onLanguageChange = {},
            versionName = "1.0"
        )
    }
}