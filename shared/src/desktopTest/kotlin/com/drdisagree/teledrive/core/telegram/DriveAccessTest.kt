package com.drdisagree.teledrive.core.telegram

import it.tdlight.jni.TdApi
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DriveAccessTest {

    @Test
    fun `the owner has an own drive, not a shared one`() {
        val channel = channel(TdApi.ChatMemberStatusCreator())
        assertTrue(DriveAccess.isOwn(channel))
        assertFalse(DriveAccess.isShared(channel))
    }

    @Test
    fun `an admin who can post, edit and delete shares the drive`() {
        val channel = channel(admin())
        assertTrue(DriveAccess.isShared(channel))
        assertFalse(DriveAccess.isOwn(channel))
    }

    @Test
    fun `an admin missing one of those rights does not`() {
        assertFalse(DriveAccess.isShared(channel(admin { canPostMessages = false })))
        assertFalse(DriveAccess.isShared(channel(admin { canEditMessages = false })))
        assertFalse(DriveAccess.isShared(channel(admin { canDeleteMessages = false })))
    }

    @Test
    fun `members and public channels are left out`() {
        assertFalse(DriveAccess.isShared(channel(TdApi.ChatMemberStatusMember())))
        assertFalse(DriveAccess.isShared(channel(admin(), username = "public")))
        assertFalse(DriveAccess.isOwn(channel(TdApi.ChatMemberStatusCreator(), username = "public")))
    }

    private fun admin(change: TdApi.ChatAdministratorRights.() -> Unit = {}) =
        TdApi.ChatMemberStatusAdministrator().apply {
            rights = TdApi.ChatAdministratorRights().apply {
                canPostMessages = true
                canEditMessages = true
                canDeleteMessages = true
                change()
            }
        }

    private fun channel(memberStatus: TdApi.ChatMemberStatus, username: String? = null) =
        TdApi.Supergroup().apply {
            status = memberStatus
            usernames = username?.let { name ->
                TdApi.Usernames().apply { activeUsernames = arrayOf(name) }
            }
        }
}
