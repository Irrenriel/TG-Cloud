package com.drdisagree.teledrive.data.remote.telegram

import com.drdisagree.teledrive.domain.model.FolderPage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FolderPageCodecTest {

    @Test
    fun `layout survives a round trip`() {
        val extra = FolderPageCodec.write(null, FolderPage(listOf("b", "a", "b")))
        assertEquals(FolderPage(listOf("b", "a")), FolderPageCodec.read(extra))
    }

    @Test
    fun `fields of other versions are kept`() {
        val extra = """{"other":1,"page":{"v":2,"theme":"x","blocks":["a"]}}"""
        val written = FolderPageCodec.write(extra, FolderPage(listOf("c")))
        assertEquals("""{"other":1,"page":{"v":2,"theme":"x","blocks":["c"]}}""", written)
        assertEquals("""{"other":1}""", FolderPageCodec.write(written, null))
    }

    @Test
    fun `plain and broken folders are not pages`() {
        assertNull(FolderPageCodec.read(null))
        assertNull(FolderPageCodec.read("not json"))
        assertNull(FolderPageCodec.read("""{"page":"x"}"""))
        assertNull(FolderPageCodec.write("""{"page":{}}""", null))
    }
}
