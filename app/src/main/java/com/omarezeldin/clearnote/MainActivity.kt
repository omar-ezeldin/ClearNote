package com.omarezeldin.clearnote

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.animation.Crossfade
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.omarezeldin.clearnote.data.AppLanguage
import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.ui.ClearNoteViewModel
import com.omarezeldin.clearnote.ui.components.UnknownSourcesPermissionDialog
import com.omarezeldin.clearnote.ui.components.buildShareableNoteText
import com.omarezeldin.clearnote.ui.screens.EditorScreen
import com.omarezeldin.clearnote.ui.screens.HomeScreen
import com.omarezeldin.clearnote.ui.screens.SettingsScreen
import com.omarezeldin.clearnote.ui.screens.TrashScreen
import com.omarezeldin.clearnote.ui.theme.ClearNoteTheme
import com.omarezeldin.clearnote.updater.AppUpdater
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private sealed interface Screen {
    data object Home : Screen
    data class Editor(val noteId: Long?) : Screen
    data object Trash : Screen
    data object Settings : Screen
}

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClearNoteApp()
        }
    }
}

@Composable
private fun ClearNoteApp(
    viewModel: ClearNoteViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val uiState by viewModel.notesUiState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val updateBannerDismissed by viewModel.updateBannerDismissed.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }
    var pendingExportNote by remember { mutableStateOf<Note?>(null) }
    var pendingInstallApk by remember { mutableStateOf<File?>(null) }
    var showInstallPermissionDialog by remember { mutableStateOf(false) }

    val activeLocales = AppCompatDelegate.getApplicationLocales()
    val currentLanguage = remember(activeLocales) {
        AppLanguage.fromTag(activeLocales.toLanguageTags())
    }

    val backupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val result = runCatching {
                val (json, count) = viewModel.exportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open destination file")
                }
                count
            }
            val msg = result.fold(
                onSuccess = { count -> context.getString(R.string.backup_saved_count, count) },
                onFailure = { context.getString(R.string.backup_failed) }
            )
            snackbarHostState.showSnackbar(msg)
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val importedResult = runCatching {
                val json = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Unable to read selected file")
                }
                viewModel.importBackupJson(json).getOrThrow()
            }
            val msg = importedResult.fold(
                onSuccess = { count ->
                    if (count > 0) {
                        context.getString(R.string.restore_success_count, count)
                    } else {
                        context.getString(R.string.restore_none_new)
                    }
                },
                onFailure = { context.getString(R.string.restore_failed) }
            )
            snackbarHostState.showSnackbar(msg)
        }
    }

    val exportTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        val note = pendingExportNote
        pendingExportNote = null
        if (uri == null || note == null) return@rememberLauncherForActivityResult
        scope.launch {
            val ok = runCatching {
                val text = buildShareableNoteText(note.title, note.content)
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(text.toByteArray(Charsets.UTF_8))
                    } ?: error("Unable to open file")
                }
            }.isSuccess
            snackbarHostState.showSnackbar(
                context.getString(
                    if (ok) R.string.editor_export_success else R.string.editor_export_failed
                )
            )
        }
    }

    val unknownSourcesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val apk = pendingInstallApk
        if (apk != null && apk.exists() && AppUpdater.canInstallPackages(context)) {
            pendingInstallApk = null
            context.startActivity(AppUpdater.buildInstallIntent(context, apk))
        }
    }

    fun triggerApkInstall(apkFile: File) {
        if (AppUpdater.canInstallPackages(context)) {
            context.startActivity(AppUpdater.buildInstallIntent(context, apkFile))
        } else {
            pendingInstallApk = apkFile
            showInstallPermissionDialog = true
        }
    }

    fun moveNoteToTrashWithUndo(note: Note) {
        viewModel.moveToTrash(note.id)
        scope.launch {
            val res = snackbarHostState.showSnackbar(
                message = context.getString(R.string.home_moved_to_trash),
                actionLabel = context.getString(R.string.action_undo),
                duration = SnackbarDuration.Short
            )
            if (res == SnackbarResult.ActionPerformed) {
                viewModel.restoreFromTrash(note.id)
            }
        }
    }

    if (currentScreen != Screen.Home && currentScreen !is Screen.Editor) {
        BackHandler {
            currentScreen = Screen.Home
        }
    }

    ClearNoteTheme(
        themeMode = uiState.preferences.themeMode,
        fontSizePreset = uiState.preferences.fontSize
    ) {
        Crossfade(targetState = currentScreen, label = "screen_crossfade") { screen ->
            when (screen) {
                Screen.Home -> {
                    HomeScreen(
                        uiState = uiState,
                        updateState = updateState,
                        updateBannerDismissed = updateBannerDismissed,
                        snackbarHostState = snackbarHostState,
                        onSearchQueryChange = viewModel::setSearchQuery,
                        onCreateNote = { currentScreen = Screen.Editor(noteId = null) },
                        onOpenNote = { id -> currentScreen = Screen.Editor(noteId = id) },
                        onTogglePin = viewModel::togglePin,
                        onUpdateColor = viewModel::updateColor,
                        onMoveToTrash = ::moveNoteToTrashWithUndo,
                        onToggleLayout = viewModel::toggleLayoutMode,
                        onSortOrderChange = viewModel::setSortOrder,
                        onOpenTrash = { currentScreen = Screen.Trash },
                        onOpenSettings = { currentScreen = Screen.Settings },
                        onDismissUpdateBanner = viewModel::dismissUpdateBanner
                    )
                }

                is Screen.Editor -> {
                    EditorScreen(
                        noteId = screen.noteId,
                        currentFontSize = uiState.preferences.fontSize,
                        snackbarHostState = snackbarHostState,
                        onLoadOrCreateNote = viewModel::openOrCreateNote,
                        onSaveNote = viewModel::saveNote,
                        onSaveNoteAsync = viewModel::saveNoteAsync,
                        onDiscardEmptyNote = viewModel::discardEmptyNote,
                        onExportTxt = { note ->
                            pendingExportNote = note
                            val safeName = note.title
                                .trim()
                                .replace(Regex("[^\\p{L}\\p{N}_ -]"), "")
                                .take(32)
                                .ifBlank { "ClearNote" }
                            exportTxtLauncher.launch("$safeName.txt")
                        },
                        onMoveToTrash = { note -> moveNoteToTrashWithUndo(note) },
                        onSelectFontSize = viewModel::setFontSize,
                        onNavigateBack = { currentScreen = Screen.Home }
                    )
                }

                Screen.Trash -> {
                    TrashScreen(
                        trashedNotes = uiState.trashedNotes,
                        snackbarHostState = snackbarHostState,
                        onRestore = { id ->
                            viewModel.restoreFromTrash(id)
                            scope.launch {
                                snackbarHostState.showSnackbar(context.getString(R.string.trash_restored))
                            }
                        },
                        onDeleteForever = viewModel::deletePermanently,
                        onEmptyTrash = viewModel::emptyTrash,
                        onNavigateBack = { currentScreen = Screen.Home }
                    )
                }

                Screen.Settings -> {
                    SettingsScreen(
                        preferences = uiState.preferences,
                        currentLanguage = currentLanguage,
                        trashedCount = uiState.trashedNotes.size,
                        updateState = updateState,
                        snackbarHostState = snackbarHostState,
                        onSelectTheme = viewModel::setThemeMode,
                        onSelectFontSize = viewModel::setFontSize,
                        onSelectLayout = viewModel::setLayoutMode,
                        onSelectSortOrder = viewModel::setSortOrder,
                        onSelectLanguage = { lang ->
                            val locales = if (lang == AppLanguage.SYSTEM) {
                                LocaleListCompat.getEmptyLocaleList()
                            } else {
                                LocaleListCompat.forLanguageTags(lang.tag)
                            }
                            AppCompatDelegate.setApplicationLocales(locales)
                        },
                        onOpenTrash = { currentScreen = Screen.Trash },
                        onBackupNotes = {
                            val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
                            backupLauncher.launch("ClearNote-Backup-$dateStamp.json")
                        },
                        onRestoreNotes = {
                            restoreLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        onToggleAutoUpdate = viewModel::setAutoCheckUpdates,
                        onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                        onDownloadAndInstall = { release ->
                            viewModel.startUpdateDownload(release) { apkFile ->
                                triggerApkInstall(apkFile)
                            }
                        },
                        onCancelDownload = viewModel::cancelDownload,
                        onInstallApk = ::triggerApkInstall,
                        onOpenUrl = { url ->
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                            }
                        },
                        onNavigateBack = { currentScreen = Screen.Home }
                    )
                }
            }
        }

        if (showInstallPermissionDialog) {
            UnknownSourcesPermissionDialog(
                onOpenSettings = {
                    showInstallPermissionDialog = false
                    unknownSourcesLauncher.launch(
                        AppUpdater.buildUnknownSourcesSettingsIntent(context)
                    )
                },
                onDismiss = {
                    showInstallPermissionDialog = false
                }
            )
        }
    }
}
