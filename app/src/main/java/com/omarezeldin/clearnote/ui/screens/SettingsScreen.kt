package com.omarezeldin.clearnote.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.omarezeldin.clearnote.BuildConfig
import com.omarezeldin.clearnote.R
import com.omarezeldin.clearnote.data.AppLanguage
import com.omarezeldin.clearnote.data.AppThemeMode
import com.omarezeldin.clearnote.data.FontSizePreset
import com.omarezeldin.clearnote.data.LayoutMode
import com.omarezeldin.clearnote.data.SortOrder
import com.omarezeldin.clearnote.data.UserPreferences
import com.omarezeldin.clearnote.ui.UpdateUiState
import com.omarezeldin.clearnote.ui.components.UpdateStatusCard
import com.omarezeldin.clearnote.updater.ReleaseInfo
import java.io.File

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    currentLanguage: AppLanguage,
    trashedCount: Int,
    updateState: UpdateUiState,
    snackbarHostState: SnackbarHostState,
    onSelectTheme: (AppThemeMode) -> Unit,
    onSelectFontSize: (FontSizePreset) -> Unit,
    onSelectLayout: (LayoutMode) -> Unit,
    onSelectSortOrder: (SortOrder) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenTrash: () -> Unit,
    onBackupNotes: () -> Unit,
    onRestoreNotes: () -> Unit,
    onToggleAutoUpdate: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadAndInstall: (ReleaseInfo) -> Unit,
    onCancelDownload: () -> Unit,
    onInstallApk: (File) -> Unit,
    onOpenUrl: (String) -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            SettingsSection(title = stringResource(R.string.settings_section_reading)) {
                Text(
                    text = stringResource(R.string.settings_theme),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.themeMode == mode,
                            onClick = { onSelectTheme(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        AppThemeMode.WARM_PAPER -> stringResource(R.string.settings_theme_warm_paper)
                                        AppThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
                                        AppThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
                                        AppThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.settings_font_size),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontSizePreset.entries.forEach { preset ->
                        FilterChip(
                            selected = preferences.fontSize == preset,
                            onClick = { onSelectFontSize(preset) },
                            label = {
                                Text(
                                    when (preset) {
                                        FontSizePreset.SMALL -> stringResource(R.string.settings_font_small)
                                        FontSizePreset.NORMAL -> stringResource(R.string.settings_font_normal)
                                        FontSizePreset.LARGE -> stringResource(R.string.settings_font_large)
                                        FontSizePreset.EXTRA_LARGE -> stringResource(R.string.settings_font_extra_large)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = stringResource(R.string.settings_preview_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.settings_preview_body),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.settings_layout),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LayoutMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.layoutMode == mode,
                            onClick = { onSelectLayout(mode) },
                            label = {
                                Text(
                                    when (mode) {
                                        LayoutMode.LIST -> stringResource(R.string.settings_layout_list)
                                        LayoutMode.GRID -> stringResource(R.string.settings_layout_grid)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.settings_sort),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SortOrder.entries.forEach { order ->
                        FilterChip(
                            selected = preferences.sortOrder == order,
                            onClick = { onSelectSortOrder(order) },
                            label = {
                                Text(
                                    when (order) {
                                        SortOrder.UPDATED_DESC -> stringResource(R.string.sort_updated_desc)
                                        SortOrder.CREATED_DESC -> stringResource(R.string.sort_created_desc)
                                        SortOrder.TITLE_ASC -> stringResource(R.string.sort_title_asc)
                                    }
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.settings_language),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { language ->
                        FilterChip(
                            selected = currentLanguage == language,
                            onClick = { onSelectLanguage(language) },
                            label = {
                                Text(
                                    when (language) {
                                        AppLanguage.SYSTEM -> stringResource(R.string.settings_lang_system)
                                        AppLanguage.ENGLISH -> stringResource(R.string.settings_lang_english)
                                        AppLanguage.ARABIC -> stringResource(R.string.settings_lang_arabic)
                                    }
                                )
                            }
                        )
                    }
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_backup)) {
                val trashSummary = when (trashedCount) {
                    0 -> stringResource(R.string.settings_trash_count_zero)
                    1 -> stringResource(R.string.settings_trash_count_one, trashedCount)
                    else -> stringResource(R.string.settings_trash_count_other, trashedCount)
                }
                SettingsRowItem(
                    icon = Icons.Outlined.DeleteOutline,
                    title = stringResource(R.string.settings_trash_row),
                    subtitle = trashSummary,
                    onClick = onOpenTrash
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRowItem(
                    icon = Icons.Outlined.Backup,
                    title = stringResource(R.string.settings_backup_now),
                    subtitle = stringResource(R.string.settings_backup_subtitle),
                    onClick = onBackupNotes
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRowItem(
                    icon = Icons.Outlined.Download,
                    title = stringResource(R.string.settings_restore_now),
                    subtitle = stringResource(R.string.settings_restore_subtitle),
                    onClick = onRestoreNotes
                )
            }

            SettingsSection(title = stringResource(R.string.settings_section_updates)) {
                Text(
                    text = stringResource(R.string.settings_current_version, BuildConfig.VERSION_NAME),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.settings_auto_update),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = stringResource(R.string.settings_auto_update_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = preferences.autoCheckUpdates,
                        onCheckedChange = onToggleAutoUpdate
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onCheckUpdates,
                    enabled = updateState !is UpdateUiState.Checking &&
                        updateState !is UpdateUiState.Downloading,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.settings_check_updates))
                }
                if (updateState !is UpdateUiState.Idle) {
                    Spacer(modifier = Modifier.height(12.dp))
                    UpdateStatusCard(
                        updateState = updateState,
                        onDownloadAndInstall = onDownloadAndInstall,
                        onCancelDownload = onCancelDownload,
                        onInstallApk = onInstallApk,
                        onOpenUrl = onOpenUrl
                    )
                }
            }

            SettingsSection(title = stringResource(R.string.settings_section_about)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.about_ad_free_badge),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.about_ad_free_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SettingsRowItem(
                    icon = Icons.Outlined.OpenInNew,
                    title = stringResource(R.string.about_github_repo),
                    subtitle = BuildConfig.GITHUB_REPO,
                    onClick = { onOpenUrl("https://github.com/${BuildConfig.GITHUB_REPO}") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                content = content
            )
        }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
