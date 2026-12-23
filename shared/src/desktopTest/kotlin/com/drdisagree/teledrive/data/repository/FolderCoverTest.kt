package com.drdisagree.teledrive.data.repository

import com.drdisagree.teledrive.core.crypto.StreamCrypto
import com.drdisagree.teledrive.data.local.entity.FolderEntity
import com.drdisagree.teledrive.domain.model.FolderPage
import com.drdisagree.teledrive.testing.testDriveKeys
import com.drdisagree.teledrive.testing.unused
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FolderCoverTest {

    private val harness = SyncHarness()
    private val folders = harness.database.folderDao()

    @After
    fun tearDown() = harness.close()

    @Test
    fun `a cover is stored beside the page and waits to be published`() = runBlocking {
        val repository = repository()
        folders.upsert(FolderEntity("lesson", TEST_CHAT, null, "Lesson", createdAt = 1, modifiedAt = 2))
        val page = FolderPage(listOf("video"))
        repository.setFolderPage("lesson", page)

        repository.setFolderCover("lesson", "image")

        val covered = repository.observeFolder("lesson").first()!!
        assertEquals("image", covered.cover)
        assertEquals(page, covered.page)
        val row = folders.byId("lesson")!!
        assertTrue(row.pendingPublish)
        assertTrue(row.changedAt > 2)

        repository.setFolderCover("lesson", null)
        assertEquals(covered.copy(cover = null), repository.observeFolder("lesson").first())
    }

    private fun repository() = FileRepositoryImpl(
        fileDao = harness.database.fileDao(),
        folderDao = folders,
        publishScheduler = harness.scheduler,
        localCopyDeleter = unused(),
        telegramClient = harness.telegram,
        manifestCodec = harness.codec,
        folderPathResolver = harness.folderPaths,
        activeChannel = harness.activeChannel,
        noteStore = harness.noteStore,
        streamCrypto = StreamCrypto(),
        driveKeys = testDriveKeys(),
        settingsRepository = harness.settings,
        fileImporter = unused(),
        mediaMetadataExtractor = unused()
    )
}
