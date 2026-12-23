package com.drdisagree.teledrive.desktop.update

import java.io.File

fun interface InstallerLauncher {
    fun launch(installer: File, restart: Boolean)
}
