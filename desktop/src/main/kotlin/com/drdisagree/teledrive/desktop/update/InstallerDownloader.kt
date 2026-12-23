package com.drdisagree.teledrive.desktop.update

import com.drdisagree.teledrive.core.update.ReleaseAsset
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** Fetches a release file and keeps it only when size and checksum match what GitHub published. */
class InstallerDownloader(
    private val allowedPrefix: String = "https://github.com/",
    private val retryDelayMs: Long = 5_000
) {

    fun download(asset: ReleaseAsset, target: File) {
        ensure(asset.url.startsWith(allowedPrefix)) { "Unexpected download address" }
        if (matches(target, asset)) return

        target.parentFile.mkdirs()
        ensure(target.parentFile.usableSpace > asset.sizeBytes * SPACE_FACTOR) { "Not enough space" }

        val partial = File(target.path + PARTIAL_SUFFIX)
        fetchWithRetries(asset, partial)
        if (!matches(partial, asset)) {
            partial.delete()
            throw IOException("The downloaded update is damaged")
        }
        Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
    }

    /** The unfinished file stays on disk, so the next attempt goes on from where this one broke. */
    private fun fetchWithRetries(asset: ReleaseAsset, partial: File) {
        var failure: IOException? = null
        repeat(ATTEMPTS) { attempt ->
            if (attempt > 0) Thread.sleep(retryDelayMs)
            try {
                fetch(asset, partial)
                return
            } catch (e: IOException) {
                failure = e
            }
        }
        throw IOException("The update could not be downloaded", failure)
    }

    private fun fetch(asset: ReleaseAsset, partial: File) {
        val saved = partial.length()
        if (saved == asset.sizeBytes) return

        val connection = URI(asset.url).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        if (saved in 1 until asset.sizeBytes) connection.setRequestProperty("Range", "bytes=$saved-")

        try {
            val resumed = connection.responseCode == HttpURLConnection.HTTP_PARTIAL
            ensure(resumed || connection.responseCode == HttpURLConnection.HTTP_OK) {
                "HTTP ${connection.responseCode}"
            }
            val expected = if (resumed) asset.sizeBytes - saved else asset.sizeBytes
            ensure(connection.contentLengthLong == expected) { "The file size differs from the published one" }
            connection.inputStream.use { input ->
                FileOutputStream(partial, resumed).use { output -> copy(input, output, expected) }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun copy(input: InputStream, output: OutputStream, expected: Long) {
        val buffer = ByteArray(BUFFER_BYTES)
        var total = 0L
        var read = input.read(buffer)

        while (read >= 0) {
            total += read
            ensure(total <= expected) { "The update is larger than published" }
            output.write(buffer, 0, read)
            read = input.read(buffer)
        }
        ensure(total == expected) { "The connection was cut" }
    }

    private fun matches(file: File, asset: ReleaseAsset): Boolean =
        file.isFile && file.length() == asset.sizeBytes && sha256(file) == asset.sha256

    private inline fun ensure(condition: Boolean, message: () -> String) {
        if (!condition) throw IOException(message())
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(BUFFER_BYTES)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    companion object {
        const val PARTIAL_SUFFIX = ".part"
        private const val ATTEMPTS = 20
        private const val TIMEOUT_MS = 30_000
        private const val BUFFER_BYTES = 64 * 1024

        /** The installer unpacks next to the version it replaces. */
        private const val SPACE_FACTOR = 4
    }
}
