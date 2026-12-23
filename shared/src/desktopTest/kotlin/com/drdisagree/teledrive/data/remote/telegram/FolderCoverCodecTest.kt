package com.drdisagree.teledrive.data.remote.telegram

import com.drdisagree.teledrive.domain.model.FolderPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FolderCoverCodecTest {

    @Test
    fun `cover and page do not disturb each other`() {
        val page = FolderPage(listOf("a"))
        val both = FolderCoverCodec.write(FolderPageCodec.write(null, page), "image")
        assertEquals("image", FolderCoverCodec.read(both))
        assertEquals(page, FolderPageCodec.read(both))

        assertEquals("image", FolderCoverCodec.read(FolderPageCodec.write(both, null)))
        assertEquals(page, FolderPageCodec.read(FolderCoverCodec.write(both, null)))
    }

    @Test
    fun `removing the only field leaves nothing behind`() {
        assertNull(FolderCoverCodec.write(FolderCoverCodec.write(null, "image"), null))
    }

    @Test
    fun `broken values mean no cover`() {
        listOf(null, "not json", """{"cover":{}}""", """{"cover":null}""", """{"cover":5}""", """{"cover":""}""")
            .forEach { assertNull(FolderCoverCodec.read(it)) }
    }
}
