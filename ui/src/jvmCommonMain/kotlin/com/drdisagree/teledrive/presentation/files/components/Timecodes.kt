package com.drdisagree.teledrive.presentation.files.components

import com.drdisagree.teledrive.domain.model.DriveFile

/** Times that open a line of a note, such as "- 01:07 Intro", become links into the page's video. */
internal object Timecodes {

    private const val LINK_PREFIX = "#t="
    private const val SECONDS_IN_MINUTE = 60L
    private const val MS_IN_SECOND = 1_000L

    /** A bold label may come first; a range such as 10:00-19:00 is opening hours, not a position. */
    private val lineStart = Regex(
        """^(\s*(?:(?:[-*+]|\d+[.)])\s+)?(?:\*\*[^*\n]*:\*\*\s*)?(?:\*\*)?)""" +
                """((?:\d{1,2}:)?\d{1,2}:[0-5]\d)(?![\d:]|\s*[-–—]\s*\d{1,2}:\d{2})""",
        RegexOption.MULTILINE
    )

    fun link(markdown: String): String = lineStart.replace(markdown) { match ->
        val (lead, time) = match.destructured
        "$lead[$time]($LINK_PREFIX${secondsOf(time)})"
    }

    /** Null when [url] is an ordinary link. */
    fun positionMs(url: String): Long? =
        url.takeIf { it.startsWith(LINK_PREFIX) }
            ?.removePrefix(LINK_PREFIX)
            ?.toLongOrNull()
            ?.let { it * MS_IN_SECOND }

    /** The note's times belong to the video that follows it, or to the page's first one. */
    fun videoFor(note: DriveFile, blocks: List<DriveFile>): DriveFile? {
        val after = blocks.dropWhile { it.id != note.id }
        return after.firstOrNull(::isVideo) ?: blocks.firstOrNull(::isVideo)
    }

    private fun isVideo(file: DriveFile) = file.mimeType.startsWith("video/")

    private fun secondsOf(time: String): Long =
        time.split(':').fold(0L) { total, part -> total * SECONDS_IN_MINUTE + part.toLong() }
}
