package com.drdisagree.teledrive.core.update

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UpdateCheckerTest {

    private val paths = mutableListOf<String>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/") { exchange ->
            paths += exchange.requestURI.path
            val body = RELEASE.toByteArray()
            exchange.sendResponseHeaders(200, body.size.toLong())
            exchange.responseBody.use { it.write(body) }
        }
        start()
    }
    private val api = "http://127.0.0.1:${server.address.port}"

    @After
    fun tearDown() = server.stop(0)

    @Test
    fun `a newer release brings its checked files`() = runBlocking {
        val release = UpdateChecker("1.9.0", "me/app", api).newerRelease().getOrThrow()!!
        assertEquals("1.10.0", release.version)
        assertEquals(listOf(ReleaseAsset("app.msi", "https://github.com/a", SIZE, "ab12")), release.assets)
        assertEquals(listOf("/repos/me/app/releases/latest"), paths)
    }

    @Test
    fun `nothing is offered to the same version or without a repository`() = runBlocking {
        assertNull(UpdateChecker("1.10.0", "me/app", api).newerRelease().getOrThrow())
        paths.clear()
        assertNull(UpdateChecker("1.0.0", "", api).newerRelease().getOrThrow())
        assertEquals(emptyList<String>(), paths)
    }

    private companion object {
        const val SIZE = 5L
        const val RELEASE = """{"tag_name":"v1.10.0","html_url":"https://github.com/r","body":"notes","assets":[
            {"name":"app.msi","browser_download_url":"https://github.com/a","size":5,"digest":"sha256:AB12"},
            {"name":"old.msi","browser_download_url":"https://github.com/b","size":5,"digest":null}]}"""
    }
}
