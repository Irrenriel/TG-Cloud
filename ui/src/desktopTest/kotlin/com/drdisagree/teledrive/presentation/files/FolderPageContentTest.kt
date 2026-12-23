package com.drdisagree.teledrive.presentation.files

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.drdisagree.teledrive.domain.model.BackupState
import com.drdisagree.teledrive.domain.model.DriveFile
import com.drdisagree.teledrive.domain.model.FileCategory
import com.drdisagree.teledrive.domain.model.FolderPage
import com.drdisagree.teledrive.presentation.files.components.FolderPageContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

class FolderPageContentTest {

    @get:Rule
    val rule = createComposeRule()

    private val pdf = file("pdf", "Checklist.pdf", "application/pdf", FileCategory.DOCUMENT)
    private val video = file("video", "Lesson.mp4", "video/mp4", FileCategory.VIDEO, durationMs = 1_090_000)
    private val note = file("note", "Text.md", "text/markdown", FileCategory.DOCUMENT)

    @Test
    fun `a new page puts text first and documents last`() {
        assertEquals(listOf("note", "video", "pdf"), FolderPage.of(listOf(pdf, video, note)).blocks)
    }

    @Test
    fun `files outside the layout follow the arranged ones`() {
        val page = FolderPage(listOf("pdf", "deleted", "note"))
        assertEquals(listOf("pdf", "note", "video"), page.arrange(listOf(video, note, pdf)).map { it.id })
    }

    @Test
    fun `text is shown in place and other files open`() {
        val opened = mutableListOf<String>()
        rule.setContent {
            MaterialTheme {
                Surface(Modifier.size(1000.dp, 740.dp)) {
                    FolderPageContent(
                        title = "Lesson 1",
                        folders = emptyList(),
                        files = FolderPage.of(listOf(pdf, video, note)).arrange(listOf(pdf, video, note)),
                        arranging = false,
                        padding = PaddingValues(),
                        readNote = { NOTE },
                        onOpenFolder = {},
                        onOpenFile = { opened += it },
                        onOpenVideoAt = { id, position -> opened += "$id@$position" },
                        onEditNote = { _, _ -> },
                        onMove = { _, _ -> }
                    )
                }
            }
        }

        rule.waitUntil(LOAD_TIMEOUT_MS) {
            rule.onAllNodesWithText("first point", substring = true).fetchSemanticsNodes().isNotEmpty()
        }
        assertTrue(rule.onAllNodesWithText("Text").fetchSemanticsNodes().isEmpty())

        System.getenv("PAGE_SNAPSHOT")?.let { path ->
            ImageIO.write(rule.onRoot().captureToImage().toAwtImage(), "png", File(path))
        }

        rule.onNodeWithText("Checklist").performScrollTo().performClick()
        rule.waitForIdle()
        assertEquals(listOf("pdf"), opened)

        rule.onNodeWithText("01:07", substring = true).performScrollTo()
            .performTouchInput { click(Offset(TIMECODE_X, centerY)) }
        rule.waitForIdle()
        assertEquals(listOf("pdf", "video@67000"), opened)
    }

    private fun file(id: String, name: String, mime: String, category: FileCategory, durationMs: Long? = null) =
        DriveFile(
            id = id, folderId = "folder", name = name, sizeBytes = 6_900_000, mimeType = mime,
            category = category, localPath = null, contentHash = null, chatId = null, messageId = null,
            remoteFileId = null, remoteUniqueId = null, backupState = BackupState.entries.first(),
            isHidden = false, isArchived = false, isFavorite = false, isEncrypted = false,
            width = null, height = null, durationMs = durationMs, trashedAt = null,
            createdAt = 0, modifiedAt = 0, addedAt = 0
        )

    private companion object {
        const val LOAD_TIMEOUT_MS = 5_000L
        const val TIMECODE_X = 10f
        const val NOTE = """## What you will learn

- first point
- second point

01:07 Plain **bold** text"""
    }
}
