package com.drdisagree.teledrive.desktop

import java.io.File

object LockProbe {

    @JvmStatic
    fun main(args: Array<String>) = println(SingleInstanceLock(File(args.single())).acquire())
}
