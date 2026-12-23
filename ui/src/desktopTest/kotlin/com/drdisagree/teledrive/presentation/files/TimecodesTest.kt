package com.drdisagree.teledrive.presentation.files

import com.drdisagree.teledrive.presentation.files.components.Timecodes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimecodesTest {

    @Test
    fun `links times that open a line`() {
        assertEquals("- [01:07](#t=67) Chat", Timecodes.link("- 01:07 Chat"))
        assertEquals("[0:31](#t=31) — Goal", Timecodes.link("0:31 — Goal"))
        assertEquals("- [01:02:03](#t=3723) End", Timecodes.link("- 01:02:03 End"))
        assertEquals("**Time:**[0:27](#t=27) — Buy", Timecodes.link("**Time:**0:27 — Buy"))
        assertEquals("[0:05](#t=5) a\n[1:00](#t=60) b", Timecodes.link("0:05 a\n1:00 b"))
    }

    @Test
    fun `leaves clock times and links alone`() {
        listOf(
            "**Hours:** Mon: **10:00-19:00**",
            "10:00 - 19:00",
            "10:00-16:00 Saturday",
            "- Post before 11:00",
            "- [0:31](https://example.com)",
            "Ratio 16:9"
        ).forEach { assertEquals(it, Timecodes.link(it)) }
    }

    @Test
    fun `reads only its own links`() {
        assertEquals(ONE_MINUTE_SEVEN_MS, Timecodes.positionMs("#t=67"))
        assertNull(Timecodes.positionMs("https://example.com/#t=67"))
    }

    private companion object {
        const val ONE_MINUTE_SEVEN_MS = 67_000L
    }
}
