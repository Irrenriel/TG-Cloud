package com.drdisagree.teledrive.core.update

/** A downloadable file of a release. Files without a published checksum are left out. */
data class ReleaseAsset(
    val name: String,
    val url: String,
    val sizeBytes: Long,
    val sha256: String
)
