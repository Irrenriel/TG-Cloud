package com.drdisagree.teledrive.presentation.components

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.compose.setSingletonImageLoaderFactory
import coil3.decode.DataSource
import coil3.fetch.Fetcher
import coil3.fetch.ImageFetchResult
import com.drdisagree.teledrive.core.media.ThumbnailModel
import com.drdisagree.teledrive.domain.model.DriveFolder
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FolderCoverTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun `cover fills the tile and a missing file brings the icon back`() {
        var folder by mutableStateOf(folder(cover = "image"))
        rule.setContent {
            setSingletonImageLoaderFactory(::imageLoader)
            FolderCover(folder = folder, iconSize = 20.dp, modifier = Modifier.size(100.dp))
        }

        rule.waitUntil(LOAD_TIMEOUT_MS) { cornerColor() == RED }

        folder = folder(cover = "gone")
        rule.waitUntil(LOAD_TIMEOUT_MS) { cornerColor() != RED && inkedPixels() > 0 }
        val fallback = inkedPixels()

        folder = folder(cover = null)
        rule.waitForIdle()
        assertEquals(inkedPixels(), fallback)
    }

    private fun imageLoader(context: PlatformContext): ImageLoader = ImageLoader.Builder(context)
        .components {
            add(
                Fetcher.Factory<ThumbnailModel> { data, _, _ ->
                    Fetcher {
                        check(data.fileId == "image") { "no such file" }
                        ImageFetchResult(ColorImage(RED, IMAGE_SIDE, IMAGE_SIDE), false, DataSource.MEMORY)
                    }
                }
            )
        }
        .build()

    private fun snapshot() = rule.onRoot().captureToImage().toAwtImage()

    private fun cornerColor(): Int = snapshot().getRGB(2, 2)

    private fun inkedPixels(): Int = snapshot().let { image ->
        val background = image.getRGB(2, 2)
        (0 until image.width).sumOf { x ->
            (0 until image.height).count { y -> image.getRGB(x, y) != background }
        }
    }

    private fun folder(cover: String?) = DriveFolder(
        id = "folder", parentId = null, name = "Folder", isHidden = false, isArchived = false,
        isFavorite = false, trashedAt = null, createdAt = 0, modifiedAt = 0, cover = cover
    )

    private companion object {
        const val LOAD_TIMEOUT_MS = 5_000L
        const val IMAGE_SIDE = 10
        const val RED = 0xFFFF0000.toInt()
    }
}
