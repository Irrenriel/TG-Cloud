package com.drdisagree.teledrive.core.update

object AppVersions {

    /** Compares dotted numbers so 1.10 counts as newer than 1.9. */
    fun isNewer(candidate: String, current: String): Boolean {
        val left = candidate.numbers()
        val right = current.removePrefix("v").numbers()
        val difference = (0 until maxOf(left.size, right.size))
            .map { index -> left.getOrElse(index) { 0 }.compareTo(right.getOrElse(index) { 0 }) }
            .firstOrNull { it != 0 }

        return left.isNotEmpty() && difference == 1
    }

    private fun String.numbers(): List<Int> = split('.', '-', '_')
        .mapNotNull { part -> part.takeWhile(Char::isDigit).toIntOrNull() }
}
