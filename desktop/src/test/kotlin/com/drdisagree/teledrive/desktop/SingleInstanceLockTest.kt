package com.drdisagree.teledrive.desktop

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SingleInstanceLockTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun `another process stays out even after the garbage collector ran`() {
        assertEquals("true", acquireInAnotherProcess())
        assertTrue(SingleInstanceLock(folder.root).acquire())

        repeat(GC_ROUNDS) {
            System.gc()
            Thread.sleep(GC_PAUSE_MS)
        }

        assertEquals("false", acquireInAnotherProcess())
    }

    private fun acquireInAnotherProcess(): String {
        val java = File(System.getProperty("java.home"), "bin/java").path
        val process = ProcessBuilder(
            java, "-cp", System.getProperty("java.class.path"), LockProbe::class.java.name, folder.root.path
        ).start()
        return process.inputStream.bufferedReader().readText().trim()
    }

    private companion object {
        const val GC_ROUNDS = 5
        const val GC_PAUSE_MS = 100L
    }
}
