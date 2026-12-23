package com.drdisagree.teledrive.presentation.files.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.presentation.common.Formatters
import com.drdisagree.teledrive.core.files.MimeTypes
import com.drdisagree.teledrive.domain.model.DriveFile
import com.drdisagree.teledrive.presentation.common.MarkdownText
import com.drdisagree.teledrive.presentation.components.FileThumbnail
import com.drdisagree.teledrive.presentation.components.IconTooltip
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.page_edit_text
import com.drdisagree.teledrive.resources.page_move_down
import com.drdisagree.teledrive.resources.page_move_up
import com.drdisagree.teledrive.resources.page_text_failed
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PageBlock(
    file: DriveFile,
    arranging: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    readNote: suspend (String) -> String?,
    onOpen: () -> Unit,
    onOpenAt: ((Long) -> Unit)?,
    onEditNote: () -> Unit,
    onMove: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isNote = MimeTypes.isMarkdown(file.mimeType)

    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(Modifier.weight(1f)) {
            when {
                isNote -> NoteBlock(file, readNote, onOpenAt)
                file.mimeType.startsWith("video/") || file.mimeType.startsWith("image/") ->
                    MediaBlock(file, onOpen)

                else -> FileBlock(file, onOpen)
            }
        }

        if (arranging) {
            Column {
                BlockAction(Icons.Filled.ArrowUpward, Res.string.page_move_up, canMoveUp) { onMove(-1) }
                BlockAction(Icons.Filled.ArrowDownward, Res.string.page_move_down, canMoveDown) { onMove(1) }
                if (isNote) BlockAction(Icons.Filled.Edit, Res.string.page_edit_text, true, onEditNote)
            }
        }
    }
}

@Composable
private fun NoteBlock(
    file: DriveFile,
    readNote: suspend (String) -> String?,
    onOpenAt: ((Long) -> Unit)?
) {
    val uriHandler = LocalUriHandler.current
    val note by produceState<Result<String?>?>(null, file.id, file.modifiedAt, file.sizeBytes) {
        value = Result.success(readNote(file.id))
    }
    val loaded = note

    when {
        loaded == null -> CircularProgressIndicator(Modifier.padding(8.dp).size(24.dp))

        loaded.getOrNull() == null -> Text(
            text = stringResource(Res.string.page_text_failed),
            color = MaterialTheme.colorScheme.error
        )

        else -> MarkdownText(
            text = loaded.getOrNull().orEmpty().let { if (onOpenAt == null) it else Timecodes.link(it) },
            onOpenUrl = { url ->
                val position = Timecodes.positionMs(url)
                if (position != null && onOpenAt != null) {
                    onOpenAt(position)
                } else {
                    runCatching { uriHandler.openUri(url) }
                }
            },
            compactHeadings = true
        )
    }
}

@Composable
private fun MediaBlock(file: DriveFile, onOpen: () -> Unit) {
    val width = file.width ?: 0
    val height = file.height ?: 0
    val ratio = if (width > 0 && height > 0) width.toFloat() / height else VIDEO_RATIO

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ratio.coerceIn(MIN_RATIO, MAX_RATIO))
                .clip(MaterialTheme.shapes.large)
                .clickable(onClick = onOpen)
        ) {
            FileThumbnail(file, Modifier.matchParentSize(), ContentScale.Fit)
        }

        Caption(file)
    }
}

@Composable
private fun FileBlock(file: DriveFile, onOpen: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FileThumbnail(file, Modifier.size(52.dp).clip(MaterialTheme.shapes.medium))
            Caption(file)
        }
    }
}

@Composable
private fun Caption(file: DriveFile) {
    val duration = file.durationMs?.takeIf { it > 0 }?.let { "${Formatters.duration(it)} · " }.orEmpty()

    Column {
        Text(
            text = file.name.substringBeforeLast('.'),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = duration + Formatters.bytes(file.sizeBytes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BlockAction(icon: ImageVector, label: StringResource, enabled: Boolean, onClick: () -> Unit) {
    val text = stringResource(label)
    IconTooltip(label = text) {
        IconButton(onClick = onClick, enabled = enabled) { Icon(icon, contentDescription = text) }
    }
}

private const val VIDEO_RATIO = 16f / 9f
private const val MIN_RATIO = 0.75f
private const val MAX_RATIO = 3f
