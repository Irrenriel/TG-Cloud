package com.drdisagree.teledrive.core.update

interface AppUpdater {

    /** Downloads and checks the installer; false when this build cannot install the release. */
    suspend fun prepare(release: AppRelease): Boolean

    fun installAndRestart()
}

object NoAppUpdater : AppUpdater {
    override suspend fun prepare(release: AppRelease): Boolean = false
    override fun installAndRestart() = Unit
}
