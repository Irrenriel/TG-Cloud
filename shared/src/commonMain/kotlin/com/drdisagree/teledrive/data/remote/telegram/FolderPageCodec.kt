package com.drdisagree.teledrive.data.remote.telegram

import com.drdisagree.teledrive.domain.model.FolderPage
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Keeps the page layout in the folder's extra fields, which releases without folder pages carry
 * along untouched.
 */
internal object FolderPageCodec {

    fun read(extra: String?): FolderPage? {
        val page = ExtraFields.fromText(extra)[KEY] as? JsonObject ?: return null
        val blocks = (page[BLOCKS] as? JsonArray).orEmpty()
            .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        return FolderPage(blocks.distinct())
    }

    fun write(extra: String?, page: FolderPage?): String? {
        val fields = ExtraFields.fromText(extra)
        if (page == null) return ExtraFields.toText(fields - KEY)

        val known = (fields[KEY] as? JsonObject).orEmpty()
        val updated = JsonObject(
            mapOf(VERSION to JsonPrimitive(1)) + known +
                    (BLOCKS to JsonArray(page.blocks.distinct().map(::JsonPrimitive)))
        )
        return ExtraFields.toText(fields + (KEY to updated))
    }

    private const val KEY = "page"
    private const val VERSION = "v"
    private const val BLOCKS = "blocks"
}
