package com.drdisagree.teledrive.presentation.files.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.drdisagree.teledrive.presentation.components.IconTooltip
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.page_arrange
import com.drdisagree.teledrive.resources.page_arrange_done
import com.drdisagree.teledrive.resources.page_create
import com.drdisagree.teledrive.resources.page_show
import com.drdisagree.teledrive.resources.page_show_files
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun PageActions(
    isPage: Boolean,
    showPage: Boolean,
    arranging: Boolean,
    onCreate: () -> Unit,
    onShowPage: (Boolean) -> Unit,
    onArrange: (Boolean) -> Unit
) {
    if (!isPage) {
        PageAction(Icons.AutoMirrored.Filled.Article, Res.string.page_create, onCreate)
        return
    }

    if (showPage) {
        PageAction(
            icon = if (arranging) Icons.Filled.Check else Icons.Filled.SwapVert,
            label = if (arranging) Res.string.page_arrange_done else Res.string.page_arrange
        ) { onArrange(!arranging) }
        PageAction(Icons.Filled.GridView, Res.string.page_show_files) { onShowPage(false) }
    } else {
        PageAction(Icons.AutoMirrored.Filled.Article, Res.string.page_show) { onShowPage(true) }
    }
}

@Composable
private fun PageAction(icon: ImageVector, label: StringResource, onClick: () -> Unit) {
    val text = stringResource(label)
    IconTooltip(label = text) {
        IconButton(onClick = onClick) { Icon(icon, contentDescription = text) }
    }
}
