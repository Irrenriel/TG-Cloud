package com.drdisagree.teledrive.presentation.files.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.domain.model.DriveFile
import com.drdisagree.teledrive.domain.model.DriveFolder
import com.drdisagree.teledrive.presentation.components.FolderRow
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.page_empty
import org.jetbrains.compose.resources.stringResource

/** The folder read top to bottom: text and pictures in place, everything else as a card. */
@Composable
internal fun FolderPageContent(
    title: String,
    folders: List<DriveFolder>,
    files: List<DriveFile>?,
    arranging: Boolean,
    padding: PaddingValues,
    readNote: suspend (String) -> String?,
    onOpenFolder: (String) -> Unit,
    onOpenFile: (String) -> Unit,
    onOpenVideoAt: (String, Long) -> Unit,
    onEditNote: (String, String) -> Unit,
    onMove: (String, Int) -> Unit
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier.widthIn(max = PageWidth).fillMaxSize(),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = padding.calculateTopPadding() + 20.dp,
                bottom = padding.calculateBottomPadding() + 100.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "title") {
                Text(text = title, style = MaterialTheme.typography.headlineLarge)
            }

            items(folders, key = { "folder-${it.id}" }) { folder ->
                FolderRow(folder = folder, onClick = { onOpenFolder(folder.id) })
            }

            if (files != null && files.isEmpty() && folders.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(Res.string.page_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp)
                    )
                }
            }

            val blocks = files.orEmpty()
            itemsIndexed(blocks, key = { _, file -> "file-${file.id}" }) { index, file ->
                PageBlock(
                    file = file,
                    arranging = arranging,
                    canMoveUp = index > 0,
                    canMoveDown = index < blocks.lastIndex,
                    readNote = readNote,
                    onOpen = { onOpenFile(file.id) },
                    onOpenAt = Timecodes.videoFor(file, blocks)?.let { video ->
                        { position -> onOpenVideoAt(video.id, position) }
                    },
                    onEditNote = { onEditNote(file.id, file.name.removeSuffix(".md")) },
                    onMove = { by -> onMove(file.id, by) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

private val PageWidth = 860.dp
