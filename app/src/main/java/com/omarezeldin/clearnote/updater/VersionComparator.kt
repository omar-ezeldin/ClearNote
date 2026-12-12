package com.omarezeldin.clearnote.updater

object VersionComparator {
    fun isNewer(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = parseSegments(remoteTag)
        val currentParts = parseSegments(currentVersion)
        if (remoteParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(remoteParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val remote = remoteParts.getOrElse(i) { 0 }
            val current = currentParts.getOrElse(i) { 0 }
            if (remote > current) return true
            if (remote < current) return false
        }
        return false
    }

    internal fun parseSegments(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
            .trim()
        if (cleaned.isEmpty()) return emptyList()
        return cleaned.split('.').mapNotNull { part ->
            part.trim().toIntOrNull()?.coerceAtLeast(0)
        }
    }
}
