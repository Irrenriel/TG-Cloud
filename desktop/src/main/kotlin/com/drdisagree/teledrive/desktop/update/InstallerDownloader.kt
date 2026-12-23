package com.drdisagree.teledrive.desktop.update

import com.drdisagree.teledrive.core.update.ReleaseAsset
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest

/** Fetches a release file and keeps it only when size and checksum match what GitHub published. */
class InstallerDownloader(private val allowedPrefix: String = "https://github.com/") {

    fun download(asset: ReleaseAsset, target: File) {
        ensure(asset.url.startsWith(allowedPrefix)) { "Unexpected download address" }
        if (matches(target, asset)) return

        target.parentFile.mkdirs()
        ensure(target.parentFile.usableSpace > asset.sizeBytes * SPACE_FACTOR) { "Not enough space" }

        val partial = File(target.path + ".part")
        try {
            fetch(asset, partial)
            ensure(matches(partial, asset)) { "The downloaded update is damaged" }
            Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        } finally {
            partial.delete()
        }
    }

    private fun fetch(asset: ReleaseAsset, partial: File) {
        val connection = URI(asset.url).toURL().openConnection() as HttpURLConnection
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS

        try {
            ensure(connection.responseCode == HttpURLConnection.HTTP_OK) { "HTTP ${connection.responseCode}" }
            connection.inputStream.use { input ->
                partial.outputStream().use { output -> copy(input, output, limit = asset.sizeBytes) }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun copy(input: InputStream, output: OutputStream, limit: Long) {
        val buffer = ByteArray(BUFFER_BYTES)
        var total = 0L
        var read = input.read(buffer)

        while (read >= 0) {
            total += read
            ensure(total <= limit) { "The update is larger than published" }
            output.write(buffer, 0, read)
            read = input.read(buffer)
        }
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

    private companion object {
        const val TIMEOUT_MS = 30_000
        const val BUFFER_BYTES = 64 * 1024

        /** The installer unpacks next to the version it replaces. */
        const val SPACE_FACTOR = 4
    }
}
