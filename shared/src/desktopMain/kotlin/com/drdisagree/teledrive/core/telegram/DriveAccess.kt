package com.drdisagree.teledrive.core.telegram

import it.tdlight.jni.TdApi

/**
 * A drive someone else owns works like an own one once its owner made this account an admin that
 * can do everything syncing needs. The marker is required, as the title alone could be anyone's.
 */
internal object DriveAccess {

    fun isOwn(channel: TdApi.Supergroup): Boolean =
        channel.status is TdApi.ChatMemberStatusCreator && isPrivate(channel)

    fun isShared(channel: TdApi.Supergroup): Boolean {
        val rights = (channel.status as? TdApi.ChatMemberStatusAdministrator)?.rights ?: return false
        return rights.canPostMessages && rights.canEditMessages && rights.canDeleteMessages &&
                isPrivate(channel)
    }

    private fun isPrivate(channel: TdApi.Supergroup) =
        channel.usernames?.activeUsernames.isNullOrEmpty()
}
