package com.drdisagree.teledrive.desktop.update

import com.drdisagree.teledrive.core.update.AppRelease
import com.drdisagree.teledrive.core.update.ReleaseAsset
import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.security.MessageDigest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DesktopAppUpdaterTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val body = ByteArray(200_000) { (it % 251).toByte() }
    private var requests = 0
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/app.msi") { exchange ->
            requests++
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        start()
    }
    private val base = "http://127.0.0.1:${server.address.port}/"
    private val launches = mutableListOf<Pair<String, Boolean>>()

    @After
    fun tearDown() = server.stop(0)

    @Test
    fun `a checked installer runs once and asks the app to close`() = runBlocking {
        val updater = updater()
        assertTrue(updater.prepare(release()))
        assertTrue(updater.prepare(release()))
        assertEquals(1, requests)

        updater.installAndRestart()
        updater.installOnExit()

        assertTrue(updater.exitRequested.value)
        assertEquals(listOf("2.0.0.msi" to true), launches)
    }

    @Test
    fun `later installs on exit, but a failed installer is not repeated`() = runBlocking {
        updater().apply { prepare(release()) }.installOnExit()
        assertEquals(listOf("2.0.0.msi" to false), launches)

        updater().apply { prepare(release()) }.installOnExit()
        assertEquals(1, launches.size)

        updater().apply { prepare(release(version = "2.0.1")) }.installOnExit()
        assertEquals("2.0.1.msi" to false, launches.last())
    }

    @Test
    fun `anything that does not match the release is refused`() = runBlocking {
        val good = release().assets.single()
        listOf(
            good.copy(sha256 = "0".repeat(64)),
            good.copy(sizeBytes = good.sizeBytes - 1),
            good.copy(url = "http://example.invalid/app.msi"),
            good.copy(name = "app.zip")
        ).forEach { assertFalse(updater().prepare(release(asset = it))) }
        assertFalse(updater().prepare(release(version = "../2.0.0")))

        updater().installAndRestart()
        assertTrue(launches.isEmpty())
        assertTrue(folder.root.listFiles().orEmpty().isEmpty())
    }

    @Test
    fun `a copy that cannot replace itself downloads nothing`() = runBlocking {
        assertFalse(DesktopAppUpdater(folder.root, "1.0.0", null, InstallerDownloader(base)).prepare(release()))
        assertEquals(0, requests)
    }

    @Test
    fun `installers of installed versions are removed`() {
        listOf("0.9.0.msi", "1.0.0.msi", "1.10.0.msi").forEach { File(folder.root, it).createNewFile() }
        updater().removeInstalled()
        assertEquals(listOf("1.10.0.msi"), folder.root.list()?.toList())
    }

    private fun updater() = DesktopAppUpdater(
        directory = folder.root,
        currentVersion = "1.0.0",
        launcher = { file, restart -> launches += file.name to restart },
        downloader = InstallerDownloader(base)
    )

    private fun release(
        version: String = "2.0.0",
        asset: ReleaseAsset = ReleaseAsset("app.msi", base + "app.msi", body.size.toLong(), sha256(body))
    ) = AppRelease(version, "", "", listOf(asset))

    private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
        .joinToString("") { "%02x".format(it) }
}
