package com.drdisagree.teledrive.domain.model

/** A folder shown as a page: its files in reading order. Files missing here follow at the end. */
data class FolderPage(val blocks: List<String> = emptyList()) {

    fun arrange(files: List<DriveFile>): List<DriveFile> {
        val position = blocks.withIndex().associate { (index, id) -> id to index }
        val (placed, rest) = files.partition { it.id in position }
        return placed.sortedBy { position.getValue(it.id) } + rest.sortedWith(defaultOrder)
    }

    companion object {

        private val defaultOrder: Comparator<DriveFile> = compareBy({ rank(it) }, { it.name.lowercase() })

        fun of(files: List<DriveFile>): FolderPage =
            FolderPage(files.sortedWith(defaultOrder).map { it.id })

        private val leadingTypes = listOf("text/markdown", "video/", "image/", "audio/")

        private fun rank(file: DriveFile): Int =
            leadingTypes.indexOfFirst(file.mimeType::startsWith).takeIf { it >= 0 } ?: leadingTypes.size
    }
}
