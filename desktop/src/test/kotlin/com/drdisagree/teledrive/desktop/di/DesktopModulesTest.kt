// Modified for TG-Cloud, a fork of TeleDrive.
package com.drdisagree.teledrive.desktop.di

import androidx.lifecycle.SavedStateHandle
import com.drdisagree.teledrive.desktop.update.InstallerDownloader
import com.drdisagree.teledrive.desktop.update.InstallerLauncher
import java.io.File
import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify

class DesktopModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun everyConstructorDependencyResolves() {
        desktopModule.verify(
            extraTypes = listOf(
                SavedStateHandle::class,
                File::class,
                InstallerLauncher::class,
                InstallerDownloader::class
            )
        )
    }
}
