package com.omarezeldin.clearnote.ui.components

import android.content.Context
import android.content.Intent
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.omarezeldin.clearnote.R
import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.data.NoteColor
import com.omarezeldin.clearnote.ui.theme.LocalThemeFlags
import com.omarezeldin.clearnote.ui.theme.noteCardPalette

@Composable
fun NoteColor.displayLabel(): String {
    return when (this) {
        NoteColor.NONE -> stringResource(R.string.color_none)
        NoteColor.SAND -> stringResource(R.string.color_sand)
        NoteColor.SAGE -> stringResource(R.string.color_sage)
        NoteColor.SKY -> stringResource(R.string.color_sky)
        NoteColor.BLUSH -> stringResource(R.string.color_blush)
        NoteColor.LAVENDER -> stringResource(R.string.color_lavender)
    }
}

@Composable
fun NoteColorPickerRow(
    selectedColor: NoteColor,
    onSelectColor: (NoteColor) -> Unit,
    modifier: Modifier = Modifier
) {
    val flags = LocalThemeFlags.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        NoteColor.entries.forEach { color ->
            val palette = noteCardPalette(
                color = color,
                isDark = flags.isDark,
                isWarmPaper = flags.isWarmPaper
            )
            val isSelected = color == selectedColor
            val label = color.displayLabel()
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(palette.swatch)
                    .border(
                        width = if (isSelected) 2.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape
                    )
                    .clickable(
                        role = Role.RadioButton,
                        onClickLabel = label
                    ) { onSelectColor(color) },
                contentAlignment = Alignment.Center
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteActionsSheet(
    note: Note,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onSelectColor: (NoteColor) -> Unit,
    onShare: () -> Unit,
    onMoveToTrash: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.note_color_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            NoteColorPickerRow(
                selectedColor = note.color,
                onSelectColor = { color ->
                    onSelectColor(color)
                    onDismiss()
                }
            )
            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(8.dp))

            SheetActionItem(
                icon = if (note.isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                label = stringResource(
                    if (note.isPinned) R.string.action_unpin else R.string.action_pin
                ),
                onClick = {
                    onTogglePin()
                    onDismiss()
                }
            )
            SheetActionItem(
                icon = Icons.Outlined.Share,
                label = stringResource(R.string.action_share),
                onClick = {
                    onShare()
                    onDismiss()
                }
            )
            SheetActionItem(
                icon = Icons.Outlined.DeleteOutline,
                label = stringResource(R.string.action_move_to_trash),
                isDestructive = true,
                onClick = {
                    onMoveToTrash()
                    onDismiss()
                }
            )
        }
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    label: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val tint = if (isDestructive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint
        )
    }
}

fun formatNoteTimestamp(context: Context, timestampMs: Long): String {
    return DateUtils.getRelativeDateTimeString(
        context,
        timestampMs,
        DateUtils.MINUTE_IN_MILLIS,
        DateUtils.WEEK_IN_MILLIS,
        DateUtils.FORMAT_ABBREV_ALL
    ).toString()
}

fun buildShareableNoteText(title: String, content: String): String {
    val cleanTitle = title.trim()
    val cleanContent = content.trim()
    return when {
        cleanTitle.isNotEmpty() && cleanContent.isNotEmpty() -> "$cleanTitle\n\n$cleanContent"
        cleanTitle.isNotEmpty() -> cleanTitle
        else -> cleanContent
    }
}

fun shareNoteText(context: Context, title: String, content: String) {
    val text = buildShareableNoteText(title, content)
    if (text.isBlank()) return
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        if (title.isNotBlank()) {
            putExtra(Intent.EXTRA_SUBJECT, title.trim())
        }
        putExtra(Intent.EXTRA_TEXT, text)
    }
    val chooser = Intent.createChooser(
        sendIntent,
        context.getString(R.string.editor_share_chooser)
    )
    context.startActivity(chooser)
}
