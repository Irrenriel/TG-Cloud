package com.drdisagree.teledrive.desktop.update

import java.io.File

/**
 * Hands over to a small script that outlives the app: files of a running app cannot be replaced.
 * Paths travel as environment variables, so none of them is ever read as a command.
 */
class WindowsInstallerLauncher(private val executable: File) : InstallerLauncher {

    override fun launch(installer: File, restart: Boolean) {
        val self = ProcessHandle.current()
        val starter = self.parent().orElse(null)
            ?.takeIf { it.info().command().orElse("").equals(executable.path, ignoreCase = true) }

        ProcessBuilder(
            "powershell.exe", "-NoProfile", "-NonInteractive", "-WindowStyle", "Hidden", "-Command", SCRIPT
        ).apply {
            environment() += mapOf(
                "TD_PIDS" to listOfNotNull(self.pid(), starter?.pid()).joinToString(","),
                "TD_INSTALLER" to installer.path,
                "TD_FOLDER" to executable.parent,
                "TD_APP" to executable.path,
                "TD_LOG" to File(installer.parentFile, "install.log").path,
                "TD_RESTART" to if (restart) "1" else "0"
            )
            directory(installer.parentFile)
            redirectErrorStream(true)
            redirectOutput(ProcessBuilder.Redirect.DISCARD)
        }.start()
    }

    private companion object {
        val SCRIPT = """
            ${'$'}ids = ${'$'}env:TD_PIDS -split ','
            Wait-Process -Id ${'$'}ids -Timeout 120 -ErrorAction SilentlyContinue
            if (Get-Process -Id ${'$'}ids -ErrorAction SilentlyContinue) { exit 1 }
            ${'$'}q = [string][char]34
            ${'$'}list = '/i', (${'$'}q + ${'$'}env:TD_INSTALLER + ${'$'}q), '/passive', '/norestart',
                ('INSTALLDIR=' + ${'$'}q + ${'$'}env:TD_FOLDER + ${'$'}q), '/l*', (${'$'}q + ${'$'}env:TD_LOG + ${'$'}q)
            Start-Process msiexec.exe -ArgumentList ${'$'}list -Wait
            if (${'$'}env:TD_RESTART -eq '1') { Start-Process -FilePath ${'$'}env:TD_APP }
        """.trimIndent()
    }
}
