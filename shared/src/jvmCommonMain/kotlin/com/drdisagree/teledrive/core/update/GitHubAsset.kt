package com.drdisagree.teledrive.core.update

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class GitHubAsset(
    val name: String,
    @SerialName("browser_download_url") val url: String,
    val size: Long = 0,
    val digest: String? = null
) {
    fun toReleaseAsset(): ReleaseAsset? {
        val sha256 = digest?.takeIf { it.startsWith(SHA256) }?.removePrefix(SHA256) ?: return null
        return ReleaseAsset(name, url, size, sha256.lowercase())
    }

    private companion object {
        const val SHA256 = "sha256:"
    }
}
