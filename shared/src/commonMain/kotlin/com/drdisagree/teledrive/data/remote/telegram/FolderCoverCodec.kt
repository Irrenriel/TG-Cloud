package com.drdisagree.teledrive.data.remote.telegram

import kotlinx.serialization.json.JsonPrimitive

/** Keeps the id of the file shown as the folder's cover next to its page layout. */
internal object FolderCoverCodec {

    fun read(extra: String?): String? =
        (ExtraFields.fromText(extra)[KEY] as? JsonPrimitive)
            ?.takeIf { it.isString }
            ?.content
            ?.takeIf { it.isNotBlank() }

    fun write(extra: String?, fileId: String?): String? {
        val fields = ExtraFields.fromText(extra)
        return ExtraFields.toText(
            if (fileId == null) fields - KEY else fields + (KEY to JsonPrimitive(fileId))
        )
    }

    private const val KEY = "cover"
}
