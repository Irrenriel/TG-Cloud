// Modified for TG-Cloud, a fork of TeleDrive.
package com.drdisagree.teledrive.core.update

data class AppRelease(
    val version: String,
    val notes: String,
    val pageUrl: String,
    val assets: List<ReleaseAsset> = emptyList(),
    /** The installer is on disk and checked, so the app can update itself. */
    val readyToInstall: Boolean = false
)
