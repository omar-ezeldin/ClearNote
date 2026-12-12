package com.omarezeldin.clearnote.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.omarezeldin.clearnote.BuildConfig
import com.omarezeldin.clearnote.backup.BackupSerializer
import com.omarezeldin.clearnote.data.AppThemeMode
import com.omarezeldin.clearnote.data.FontSizePreset
import com.omarezeldin.clearnote.data.LayoutMode
import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.data.NoteColor
import com.omarezeldin.clearnote.data.NoteRepository
import com.omarezeldin.clearnote.data.PreferencesStore
import com.omarezeldin.clearnote.data.SortOrder
import com.omarezeldin.clearnote.data.UserPreferences
import com.omarezeldin.clearnote.updater.AppUpdater
import com.omarezeldin.clearnote.updater.ReleaseInfo
import com.omarezeldin.clearnote.updater.UpdateCheckResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

data class NotesUiState(
    val pinnedNotes: List<Note> = emptyList(),
    val unpinnedNotes: List<Note> = emptyList(),
    val totalActiveCount: Int = 0,
    val trashedNotes: List<Note> = emptyList(),
    val searchQuery: String = "",
    val preferences: UserPreferences = UserPreferences()
)

sealed interface UpdateUiState {
    data object Idle : UpdateUiState
    data object Checking : UpdateUiState
    data object UpToDate : UpdateUiState
    data class Available(val release: ReleaseInfo) : UpdateUiState
    data class Downloading(
        val release: ReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long
    ) : UpdateUiState {
        val progressFraction: Float?
            get() = if (totalBytes > 0L) {
                (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
            } else {
                null
            }
    }

    data class ReadyToInstall(val apkFile: File, val release: ReleaseInfo) : UpdateUiState
    data class Error(val message: String) : UpdateUiState
}

class ClearNoteViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = NoteRepository(application)
    private val preferencesStore = PreferencesStore(application)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val preferences: StateFlow<UserPreferences> = preferencesStore.preferences

    val notesUiState: StateFlow<NotesUiState> = combine(
        repository.activeNotes,
        repository.trashedNotes,
        preferencesStore.preferences,
        _searchQuery
    ) { active, trashed, prefs, query ->
        val trimmedQuery = query.trim()
        val filtered = if (trimmedQuery.isEmpty()) {
            active
        } else {
            active.filter { note ->
                note.title.contains(trimmedQuery, ignoreCase = true) ||
                    note.content.contains(trimmedQuery, ignoreCase = true)
            }
        }

        val comparator = when (prefs.sortOrder) {
            SortOrder.UPDATED_DESC -> compareByDescending<Note> { it.updatedAt }
            SortOrder.CREATED_DESC -> compareByDescending<Note> { it.createdAt }
            SortOrder.TITLE_ASC -> compareBy<Note, String>(String.CASE_INSENSITIVE_ORDER) {
                it.title.ifBlank { it.content.lineSequence().firstOrNull().orEmpty() }
            }.thenByDescending { it.updatedAt }
        }

        val sorted = filtered.sortedWith(comparator)
        NotesUiState(
            pinnedNotes = sorted.filter { it.isPinned },
            unpinnedNotes = sorted.filterNot { it.isPinned },
            totalActiveCount = active.size,
            trashedNotes = trashed,
            searchQuery = query,
            preferences = prefs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesUiState(preferences = preferencesStore.preferences.value)
    )

    private val _updateState = MutableStateFlow<UpdateUiState>(UpdateUiState.Idle)
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _updateBannerDismissed = MutableStateFlow(false)
    val updateBannerDismissed: StateFlow<Boolean> = _updateBannerDismissed.asStateFlow()

    private var downloadJob: Job? = null

    init {
        viewModelScope.launch {
            repository.purgeExpiredTrash(TRASH_RETENTION_DAYS)
            repository.refresh()

            val prefs = preferencesStore.preferences.value
            val now = System.currentTimeMillis()
            if (prefs.autoCheckUpdates && now - prefs.lastUpdateCheckMs >= AUTO_CHECK_INTERVAL_MS) {
                checkForUpdates(manual = false)
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setThemeMode(mode: AppThemeMode) {
        preferencesStore.setThemeMode(mode)
    }

    fun setFontSize(preset: FontSizePreset) {
        preferencesStore.setFontSize(preset)
    }

    fun toggleLayoutMode() {
        val next = if (preferences.value.layoutMode == LayoutMode.LIST) {
            LayoutMode.GRID
        } else {
            LayoutMode.LIST
        }
        preferencesStore.setLayoutMode(next)
    }

    fun setLayoutMode(mode: LayoutMode) {
        preferencesStore.setLayoutMode(mode)
    }

    fun setSortOrder(order: SortOrder) {
        preferencesStore.setSortOrder(order)
    }

    fun setAutoCheckUpdates(enabled: Boolean) {
        preferencesStore.setAutoCheckUpdates(enabled)
    }

    suspend fun openOrCreateNote(noteId: Long?): Note {
        if (noteId != null && noteId > 0L) {
            repository.getNoteById(noteId)?.let { return it }
        }
        return repository.createNote()
    }

    suspend fun saveNote(note: Note): Note {
        return repository.saveNote(note)
    }

    fun saveNoteAsync(note: Note) {
        viewModelScope.launch {
            repository.saveNote(note)
        }
    }

    fun discardEmptyNote(noteId: Long) {
        if (noteId <= 0L) return
        viewModelScope.launch {
            val existing = repository.getNoteById(noteId)
            if (existing != null && existing.isBlankNote) {
                repository.deletePermanently(noteId)
            }
        }
    }

    fun togglePin(noteId: Long) {
        viewModelScope.launch {
            repository.togglePin(noteId)
        }
    }

    fun updateColor(noteId: Long, color: NoteColor) {
        viewModelScope.launch {
            repository.updateColor(noteId, color)
        }
    }

    fun moveToTrash(noteId: Long) {
        viewModelScope.launch {
            repository.moveToTrash(noteId)
        }
    }

    fun restoreFromTrash(noteId: Long) {
        viewModelScope.launch {
            repository.restoreFromTrash(noteId)
        }
    }

    fun deletePermanently(noteId: Long) {
        viewModelScope.launch {
            repository.deletePermanently(noteId)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    suspend fun exportBackupJson(): Pair<String, Int> {
        val notes = repository.getAllForBackup()
        return BackupSerializer.exportToJson(notes) to notes.size
    }

    suspend fun importBackupJson(json: String): Result<Int> {
        val parsed = BackupSerializer.parseFromJson(json)
        return parsed.mapCatching { notes ->
            repository.importNotes(notes)
        }
    }

    fun checkForUpdates(manual: Boolean) {
        if (_updateState.value is UpdateUiState.Checking ||
            _updateState.value is UpdateUiState.Downloading
        ) {
            return
        }
        viewModelScope.launch {
            if (manual) {
                _updateState.value = UpdateUiState.Checking
            }
            val result = AppUpdater.checkForUpdate(
                currentVersion = BuildConfig.VERSION_NAME,
                githubRepo = BuildConfig.GITHUB_REPO
            )
            preferencesStore.setLastUpdateCheckMs(System.currentTimeMillis())

            _updateState.value = when (result) {
                is UpdateCheckResult.UpToDate -> {
                    if (manual) UpdateUiState.UpToDate else UpdateUiState.Idle
                }
                is UpdateCheckResult.UpdateAvailable -> {
                    _updateBannerDismissed.value = false
                    UpdateUiState.Available(result.release)
                }
                is UpdateCheckResult.Error -> {
                    if (manual) UpdateUiState.Error(result.message) else UpdateUiState.Idle
                }
            }
        }
    }

    fun startUpdateDownload(
        release: ReleaseInfo,
        onReadyToInstall: (File) -> Unit
    ) {
        val asset = release.apkAsset ?: return
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            _updateState.value = UpdateUiState.Downloading(
                release = release,
                downloadedBytes = 0L,
                totalBytes = asset.sizeBytes
            )
            try {
                val apkFile = AppUpdater.downloadApk(
                    context = getApplication(),
                    downloadUrl = asset.downloadUrl,
                    expectedSizeBytes = asset.sizeBytes
                ) { downloaded, total ->
                    _updateState.value = UpdateUiState.Downloading(
                        release = release,
                        downloadedBytes = downloaded,
                        totalBytes = total
                    )
                }
                _updateState.value = UpdateUiState.ReadyToInstall(apkFile, release)
                onReadyToInstall(apkFile)
            } catch (_: CancellationException) {
                _updateState.value = UpdateUiState.Available(release)
            } catch (e: Exception) {
                _updateState.value = UpdateUiState.Error(e.localizedMessage ?: "Download failed")
            }
        }
    }

    fun cancelDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    fun dismissUpdateBanner() {
        _updateBannerDismissed.value = true
    }

    companion object {
        private const val TRASH_RETENTION_DAYS = 30L
        private const val AUTO_CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L
    }
}
