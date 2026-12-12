package com.omarezeldin.clearnote.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.omarezeldin.clearnote.R
import com.omarezeldin.clearnote.data.LayoutMode
import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.data.NoteColor
import com.omarezeldin.clearnote.data.SortOrder
import com.omarezeldin.clearnote.ui.NotesUiState
import com.omarezeldin.clearnote.ui.UpdateUiState
import com.omarezeldin.clearnote.ui.components.NoteActionsSheet
import com.omarezeldin.clearnote.ui.components.formatNoteTimestamp
import com.omarezeldin.clearnote.ui.components.shareNoteText
import com.omarezeldin.clearnote.ui.theme.LocalThemeFlags
import com.omarezeldin.clearnote.ui.theme.noteCardPalette

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: NotesUiState,
    updateState: UpdateUiState,
    updateBannerDismissed: Boolean,
    snackbarHostState: SnackbarHostState,
    onSearchQueryChange: (String) -> Unit,
    onCreateNote: () -> Unit,
    onOpenNote: (Long) -> Unit,
    onTogglePin: (Long) -> Unit,
    onUpdateColor: (Long, NoteColor) -> Unit,
    onMoveToTrash: (Note) -> Unit,
    onToggleLayout: () -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onOpenTrash: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismissUpdateBanner: () -> Unit
) {
    val context = LocalContext.current
    var sheetNote by remember { mutableStateOf<Note?>(null) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    val availableTag = when (updateState) {
        is UpdateUiState.Available -> updateState.release.tagName
        is UpdateUiState.ReadyToInstall -> updateState.release.tagName
        else -> null
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                ),
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onOpenTrash) {
                        val trashCount = uiState.trashedNotes.size
                        if (trashCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge { Text(trashCount.toString()) }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = stringResource(R.string.home_trash_title)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.home_trash_title)
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.home_settings_title)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onCreateNote,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(18.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.home_new_note),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (availableTag != null && !updateBannerDismissed) {
                UpdateAvailableBanner(
                    tagName = availableTag,
                    onUpdateClick = onOpenSettings,
                    onDismiss = onDismissUpdateBanner,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            SearchPill(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            val visibleCount = uiState.pinnedNotes.size + uiState.unpinnedNotes.size
            if (uiState.totalActiveCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (visibleCount == 1) {
                            stringResource(R.string.home_note_count_one, visibleCount)
                        } else {
                            stringResource(R.string.home_note_count_other, visibleCount)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box {
                            FilterChip(
                                selected = false,
                                onClick = { sortMenuExpanded = true },
                                label = {
                                    Text(text = sortLabel(uiState.preferences.sortOrder))
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.Sort,
                                        contentDescription = stringResource(R.string.sort_label),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            )
                            DropdownMenu(
                                expanded = sortMenuExpanded,
                                onDismissRequest = { sortMenuExpanded = false }
                            ) {
                                SortOrder.entries.forEach { order ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = sortLabel(order),
                                                fontWeight = if (order == uiState.preferences.sortOrder) {
                                                    FontWeight.Bold
                                                } else {
                                                    FontWeight.Normal
                                                }
                                            )
                                        },
                                        onClick = {
                                            onSortOrderChange(order)
                                            sortMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(onClick = onToggleLayout) {
                            val isGrid = uiState.preferences.layoutMode == LayoutMode.GRID
                            Icon(
                                imageVector = if (isGrid) {
                                    Icons.Outlined.ViewAgenda
                                } else {
                                    Icons.Outlined.GridView
                                },
                                contentDescription = stringResource(
                                    if (isGrid) R.string.home_view_list else R.string.home_view_grid
                                )
                            )
                        }
                    }
                }
            }

            if (visibleCount == 0) {
                EmptyNotesState(
                    isSearching = uiState.searchQuery.isNotBlank(),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp)
                )
            } else if (uiState.preferences.layoutMode == LayoutMode.LIST) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 96.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.pinnedNotes.isNotEmpty()) {
                        item(key = "header_pinned") {
                            SectionLabel(text = stringResource(R.string.home_pinned_section))
                        }
                        items(uiState.pinnedNotes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                isGrid = false,
                                onClick = { onOpenNote(note.id) },
                                onLongClick = { sheetNote = note },
                                onMenuClick = { sheetNote = note }
                            )
                        }
                        if (uiState.unpinnedNotes.isNotEmpty()) {
                            item(key = "header_other") {
                                SectionLabel(
                                    text = stringResource(R.string.home_other_section),
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }

                    items(uiState.unpinnedNotes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            isGrid = false,
                            onClick = { onOpenNote(note.id) },
                            onLongClick = { sheetNote = note },
                            onMenuClick = { sheetNote = note }
                        )
                    }
                }
            } else {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 96.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalItemSpacing = 12.dp
                ) {
                    if (uiState.pinnedNotes.isNotEmpty()) {
                        item(key = "header_pinned", span = StaggeredGridItemSpan.FullLine) {
                            SectionLabel(text = stringResource(R.string.home_pinned_section))
                        }
                        items(uiState.pinnedNotes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                isGrid = true,
                                onClick = { onOpenNote(note.id) },
                                onLongClick = { sheetNote = note },
                                onMenuClick = { sheetNote = note }
                            )
                        }
                        if (uiState.unpinnedNotes.isNotEmpty()) {
                            item(key = "header_other", span = StaggeredGridItemSpan.FullLine) {
                                SectionLabel(
                                    text = stringResource(R.string.home_other_section),
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }
                    }

                    items(uiState.unpinnedNotes, key = { it.id }) { note ->
                        NoteCard(
                            note = note,
                            isGrid = true,
                            onClick = { onOpenNote(note.id) },
                            onLongClick = { sheetNote = note },
                            onMenuClick = { sheetNote = note }
                        )
                    }
                }
            }
        }
    }

    sheetNote?.let { target ->
        NoteActionsSheet(
            note = target,
            onDismiss = { sheetNote = null },
            onTogglePin = { onTogglePin(target.id) },
            onSelectColor = { color -> onUpdateColor(target.id, color) },
            onShare = { shareNoteText(context, target.title, target.content) },
            onMoveToTrash = { onMoveToTrash(target) }
        )
    }
}

@Composable
private fun UpdateAvailableBanner(
    tagName: String,
    onUpdateClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.update_banner_title, tagName),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onUpdateClick) {
                Text(stringResource(R.string.update_banner_action))
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_search_hint),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.home_clear_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NoteCard(
    note: Note,
    isGrid: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onMenuClick: () -> Unit
) {
    val context = LocalContext.current
    val flags = LocalThemeFlags.current
    val palette = noteCardPalette(
        color = note.color,
        isDark = flags.isDark,
        isWarmPaper = flags.isWarmPaper
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        color = palette.container,
        border = BorderStroke(1.dp, palette.border)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp)
                ) {
                    val displayTitle = note.title.trim()
                    if (displayTitle.isNotEmpty()) {
                        Text(
                            text = displayTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = if (isGrid) 2 else 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (note.content.isNotBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    } else if (note.content.isBlank()) {
                        Text(
                            text = stringResource(R.string.home_untitled),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val bodyPreview = note.content.trim()
                    if (bodyPreview.isNotEmpty()) {
                        Text(
                            text = bodyPreview,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            maxLines = if (isGrid) 6 else 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (note.isPinned) {
                        Icon(
                            imageVector = Icons.Rounded.PushPin,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(18.dp)
                                .padding(top = 2.dp)
                        )
                    }
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.action_more),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = formatNoteTimestamp(context, note.updatedAt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmptyNotesState(
    isSearching: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(
                if (isSearching) R.string.home_search_empty_title else R.string.home_empty_title
            ),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(
                if (isSearching) R.string.home_search_empty_subtitle else R.string.home_empty_subtitle
            ),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun sortLabel(order: SortOrder): String {
    return when (order) {
        SortOrder.UPDATED_DESC -> stringResource(R.string.sort_updated_desc)
        SortOrder.CREATED_DESC -> stringResource(R.string.sort_created_desc)
        SortOrder.TITLE_ASC -> stringResource(R.string.sort_title_asc)
    }
}
