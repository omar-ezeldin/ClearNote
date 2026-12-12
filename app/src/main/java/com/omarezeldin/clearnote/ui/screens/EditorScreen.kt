package com.omarezeldin.clearnote.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.omarezeldin.clearnote.R
import com.omarezeldin.clearnote.data.FontSizePreset
import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.data.NoteColor
import com.omarezeldin.clearnote.editor.TextSnapshot
import com.omarezeldin.clearnote.editor.UndoRedoManager
import com.omarezeldin.clearnote.ui.components.NoteColorPickerRow
import com.omarezeldin.clearnote.ui.components.shareNoteText
import com.omarezeldin.clearnote.ui.theme.LocalThemeFlags
import com.omarezeldin.clearnote.ui.theme.noteCardPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    noteId: Long?,
    currentFontSize: FontSizePreset,
    snackbarHostState: SnackbarHostState,
    onLoadOrCreateNote: suspend (Long?) -> Note,
    onSaveNote: suspend (Note) -> Note,
    onSaveNoteAsync: (Note) -> Unit,
    onDiscardEmptyNote: (Long) -> Unit,
    onExportTxt: (Note) -> Unit,
    onMoveToTrash: (Note) -> Unit,
    onSelectFontSize: (FontSizePreset) -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val flags = LocalThemeFlags.current

    var loadedNote by remember { mutableStateOf<Note?>(null) }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(NoteColor.NONE) }
    var isPinned by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showFontSheet by remember { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var exitingToTrash by remember { mutableStateOf(false) }

    val undoRedoManager = remember { UndoRedoManager() }
    var canUndo by remember { mutableStateOf(false) }
    var canRedo by remember { mutableStateOf(false) }
    var suppressUndoRecord by remember { mutableStateOf(false) }

    LaunchedEffect(noteId) {
        val note = onLoadOrCreateNote(noteId)
        loadedNote = note
        title = note.title
        content = note.content
        color = note.color
        isPinned = note.isPinned
        undoRedoManager.reset(TextSnapshot(note.title, note.content))
        canUndo = false
        canRedo = false
    }

    fun buildCurrentNote(): Note? {
        val base = loadedNote ?: return null
        return base.copy(
            title = title,
            content = content,
            color = color,
            isPinned = isPinned
        )
    }

    fun syncUndoFlags() {
        canUndo = undoRedoManager.canUndo
        canRedo = undoRedoManager.canRedo
    }

    // Debounced Undo/Redo grouping so undo steps restore natural phrases rather than single chars
    LaunchedEffect(title, content, loadedNote?.id) {
        if (loadedNote == null) return@LaunchedEffect
        if (suppressUndoRecord) {
            suppressUndoRecord = false
            return@LaunchedEffect
        }
        delay(500)
        undoRedoManager.record(TextSnapshot(title, content))
        syncUndoFlags()
    }

    // Auto-save note edits smoothly in the background
    LaunchedEffect(title, content, color, isPinned, loadedNote?.id) {
        val base = loadedNote ?: return@LaunchedEffect
        if (title == base.title && content == base.content && color == base.color && isPinned == base.isPinned) {
            return@LaunchedEffect
        }
        isSaving = true
        delay(350)
        val updated = onSaveNote(
            base.copy(
                title = title,
                content = content,
                color = color,
                isPinned = isPinned
            )
        )
        loadedNote = updated
        isSaving = false
    }

    fun flushAndExit() {
        val current = buildCurrentNote()
        if (current != null && !exitingToTrash) {
            if (current.isBlankNote) {
                onDiscardEmptyNote(current.id)
            } else {
                onSaveNoteAsync(current)
            }
        }
        onNavigateBack()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        val current = buildCurrentNote()
        if (current != null && !exitingToTrash && !current.isBlankNote) {
            onSaveNoteAsync(current)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val current = buildCurrentNote()
            if (current != null && !exitingToTrash) {
                if (current.isBlankNote) {
                    onDiscardEmptyNote(current.id)
                } else {
                    onSaveNoteAsync(current)
                }
            }
        }
    }

    BackHandler {
        flushAndExit()
    }

    val palette = noteCardPalette(
        color = color,
        isDark = flags.isDark,
        isWarmPaper = flags.isWarmPaper
    )
    val canvasColor = if (color == NoteColor.NONE) {
        MaterialTheme.colorScheme.background
    } else {
        palette.container
    }

    val wordCount = remember(title, content) {
        val combined = "$title $content".trim()
        if (combined.isEmpty()) 0 else combined.split(Regex("\\s+")).size
    }

    Scaffold(
        containerColor = canvasColor,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = canvasColor
                ),
                navigationIcon = {
                    IconButton(onClick = { flushAndExit() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                title = {},
                actions = {
                    IconButton(
                        enabled = canUndo,
                        onClick = {
                            undoRedoManager.record(TextSnapshot(title, content))
                            val previous = undoRedoManager.undo()
                            if (previous != null) {
                                suppressUndoRecord = true
                                title = previous.title
                                content = previous.content
                            }
                            syncUndoFlags()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Undo,
                            contentDescription = stringResource(R.string.action_undo)
                        )
                    }
                    IconButton(
                        enabled = canRedo,
                        onClick = {
                            val next = undoRedoManager.redo()
                            if (next != null) {
                                suppressUndoRecord = true
                                title = next.title
                                content = next.content
                            }
                            syncUndoFlags()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Redo,
                            contentDescription = stringResource(R.string.action_redo)
                        )
                    }
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                            contentDescription = stringResource(
                                if (isPinned) R.string.action_unpin else R.string.action_pin
                            ),
                            tint = if (isPinned) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                    Box {
                        IconButton(onClick = { showMoreMenu = true }) {
                            Icon(
                                imageVector = Icons.Outlined.MoreVert,
                                contentDescription = stringResource(R.string.action_more)
                            )
                        }
                        DropdownMenu(
                            expanded = showMoreMenu,
                            onDismissRequest = { showMoreMenu = false }
                        ) {
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Outlined.Share, contentDescription = null)
                                },
                                text = { Text(stringResource(R.string.action_share)) },
                                onClick = {
                                    showMoreMenu = false
                                    shareNoteText(context, title, content)
                                }
                            )
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(Icons.Outlined.Description, contentDescription = null)
                                },
                                text = { Text(stringResource(R.string.action_export_txt)) },
                                onClick = {
                                    showMoreMenu = false
                                    buildCurrentNote()?.let { note ->
                                        scope.launch {
                                            val saved = onSaveNote(note)
                                            loadedNote = saved
                                            onExportTxt(saved)
                                        }
                                    }
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                text = {
                                    Text(
                                        stringResource(R.string.action_move_to_trash),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    showMoreMenu = false
                                    val current = buildCurrentNote()
                                    if (current != null) {
                                        exitingToTrash = true
                                        onMoveToTrash(current)
                                        onNavigateBack()
                                    }
                                }
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                color = canvasColor,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val wordText = if (wordCount == 1) {
                        stringResource(R.string.editor_words_one, wordCount)
                    } else {
                        stringResource(R.string.editor_words_other, wordCount)
                    }
                    val statusText = if (isSaving) "…" else stringResource(R.string.editor_saved)
                    Text(
                        text = "$statusText · $wordText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showColorSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.Palette,
                                contentDescription = stringResource(R.string.editor_color)
                            )
                        }
                        IconButton(onClick = { showFontSheet = true }) {
                            Icon(
                                imageVector = Icons.Outlined.FormatSize,
                                contentDescription = stringResource(R.string.editor_text_size)
                            )
                        }
                        IconButton(onClick = { shareNoteText(context, title, content) }) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = stringResource(R.string.action_share)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (title.isEmpty()) {
                    Text(
                        text = stringResource(R.string.editor_title_hint),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                BasicTextField(
                    value = title,
                    onValueChange = { title = it },
                    textStyle = MaterialTheme.typography.headlineMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                if (content.isEmpty()) {
                    Text(
                        text = stringResource(R.string.editor_body_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                BasicTextField(
                    value = content,
                    onValueChange = { content = it },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(420.dp)
                )
            }
        }
    }

    if (showColorSheet) {
        ModalBottomSheet(
            onDismissRequest = { showColorSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.note_color_title),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(16.dp))
                NoteColorPickerRow(
                    selectedColor = color,
                    onSelectColor = { chosen ->
                        color = chosen
                        showColorSheet = false
                    }
                )
            }
        }
    }

    if (showFontSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFontSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp)
            ) {
                Text(
                    text = stringResource(R.string.editor_text_size),
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FontSizePreset.entries.forEach { preset ->
                        FilterChip(
                            selected = preset == currentFontSize,
                            onClick = { onSelectFontSize(preset) },
                            shape = RoundedCornerShape(12.dp),
                            label = {
                                Text(
                                    text = when (preset) {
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
            }
        }
    }
}
