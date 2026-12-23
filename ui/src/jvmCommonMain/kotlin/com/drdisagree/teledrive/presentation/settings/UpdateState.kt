// Modified for TG-Cloud, a fork of TeleDrive.
package com.drdisagree.teledrive.presentation.settings

import com.drdisagree.teledrive.core.update.AppRelease

sealed interface UpdateState {
    val busy: Boolean get() = this is Checking || this is Downloading

    data object Idle : UpdateState
    data object Checking : UpdateState
    data object Downloading : UpdateState
    data class Available(val release: AppRelease) : UpdateState
}
