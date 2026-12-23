// Modified for TG-Cloud, a fork of TeleDrive.
package com.drdisagree.teledrive.core.update

import com.drdisagree.teledrive.core.common.SafeLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

/**
 * An anonymous read of a public endpoint, so a check reveals no more than visiting the releases
 * page.
 */
class UpdateChecker(
    private val currentVersion: String,
    private val repository: String = AppLinks.UPDATE_REPOSITORY,
    private val api: String = GITHUB_API
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun newerRelease(): Result<AppRelease?> = withContext(Dispatchers.IO) {
        if (repository.isBlank()) return@withContext Result.success(null)

        val release = runCatching {
            json.decodeFromString(GitHubRelease.serializer(), fetchLatest())
        }.getOrElse {
            SafeLog.w(TAG, "Update check failed", it)
            return@withContext Result.failure(it)
        }

        if (release.draft || release.preRelease) return@withContext Result.success(null)
        val latest = release.tag.removePrefix("v").trim()
        if (!AppVersions.isNewer(latest, currentVersion)) return@withContext Result.success(null)

        Result.success(
            AppRelease(
                version = latest,
                notes = release.body.orEmpty().trim(),
                pageUrl = release.pageUrl,
                assets = release.assets.mapNotNull(GitHubAsset::toReleaseAsset)
            )
        )
    }

    private fun fetchLatest(): String {
        val connection = (URL("$api/repos/$repository/releases/latest").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", USER_AGENT)
        }

        return try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                error("HTTP ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TAG = "UpdateChecker"
        const val GITHUB_API = "https://api.github.com"
        const val USER_AGENT = "TG-Cloud"
        const val TIMEOUT_MS = 15_000
    }
}
