package com.drdisagree.teledrive.presentation.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import coil3.compose.AsyncImage
import com.drdisagree.teledrive.core.media.ThumbnailModel
import com.drdisagree.teledrive.domain.model.DriveFolder

/** The folder's cover, or its icon when there is none or the cover file is gone. */
@Composable
fun FolderCover(folder: DriveFolder, iconSize: Dp, modifier: Modifier = Modifier) {
    var failed by remember(folder.cover) { mutableStateOf(false) }
    val cover = folder.cover?.takeUnless { failed }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (cover == null) {
            FolderGlyph(icon = folder.icon, modifier = Modifier.size(iconSize))
        } else {
            AsyncImage(
                model = ThumbnailModel(cover),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { failed = true }
            )
        }
    }
}
