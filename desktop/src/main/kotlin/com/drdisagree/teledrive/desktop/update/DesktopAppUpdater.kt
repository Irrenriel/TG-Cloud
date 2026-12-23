package com.drdisagree.teledrive.desktop.update

import com.drdisagree.teledrive.core.common.SafeLog
import com.drdisagree.teledrive.core.update.AppRelease
import com.drdisagree.teledrive.core.update.AppUpdater
import com.drdisagree.teledrive.core.update.AppVersions
import com.drdisagree.teledrive.core.update.ReleaseAsset
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Null [launcher] means this copy cannot replace itself, so releases only open in the browser. */
class DesktopAppUpdater(
    private val directory: File,
    private val currentVersion: String,
    private val launcher: InstallerLauncher?,
    private val downloader: InstallerDownloader = InstallerDownloader()
) : AppUpdater {

    private val mutex = Mutex()
    private val attempted = File(directory, "attempted.txt")

    @Volatile
    private var ready: File? = null

    private val _exitRequested = MutableStateFlow(false)
    val exitRequested: StateFlow<Boolean> = _exitRequested.asStateFlow()

    override suspend fun prepare(release: AppRelease): Boolean = withContext(Dispatchers.IO) {
        val asset = installerOf(release) ?: return@withContext false

        mutex.withLock {
            val target = File(directory, "${release.version}.msi")
            try {
                removeInstallers(except = target)
                downloader.download(asset, target)
                ready = target
                true
            } catch (e: IOException) {
                SafeLog.w(TAG, "Could not prepare the update", e)
                false
            }
        }
    }

    override fun installAndRestart() {
        if (install(restart = true)) _exitRequested.value = true
    }

    /** An installer that already failed once waits for the user instead of running on every exit. */
    fun installOnExit() {
        val installer = ready ?: return
        val failedBefore = runCatching { attempted.readText() }.getOrNull() == installer.name
        if (!failedBefore) install(restart = false)
    }

    fun removeInstalled() {
        directory.listFiles { file -> file.extension == "msi" }.orEmpty()
            .filterNot { AppVersions.isNewer(it.nameWithoutExtension, currentVersion) }
            .forEach(File::delete)
    }

    private fun install(restart: Boolean): Boolean {
        val installer = ready ?: return false

        return runCatching {
            attempted.writeText(installer.name)
            requireNotNull(launcher).launch(installer, restart)
            ready = null
        }.onFailure { SafeLog.w(TAG, "Could not start the installer", it) }.isSuccess
    }

    private fun installerOf(release: AppRelease): ReleaseAsset? = release.assets
        .takeIf { launcher != null && VERSION.matches(release.version) }
        ?.firstOrNull { it.name.endsWith(".msi", ignoreCase = true) }

    private fun removeInstallers(except: File) {
        directory.listFiles { file -> file.extension in setOf("msi", "part") }.orEmpty()
            .filterNot { it.name.removeSuffix(InstallerDownloader.PARTIAL_SUFFIX) == except.name }
            .forEach(File::delete)
    }

    private companion object {
        const val TAG = "DesktopAppUpdater"
        val VERSION = Regex("[0-9]+(\\.[0-9]+)*")
    }
}
