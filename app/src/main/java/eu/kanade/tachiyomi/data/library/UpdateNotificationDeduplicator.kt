package eu.kanade.tachiyomi.data.library

/**
 * Prevents duplicate chapter update notifications across worker retries and repeated runs
 * while keeping memory usage bounded.
 */
internal class UpdateNotificationDeduplicator(
    private val maxEntries: Int = DEFAULT_MAX_ENTRIES,
) {
    private val lock = Any()
    private val notifiedChapterIds = LinkedHashSet<Long>()

    /**
     * Filters [chapterIds] to only IDs that have not yet been marked as notified,
     * and records them as notified.
     */
    fun filterUnnotified(chapterIds: Collection<Long>): Set<Long> = synchronized(lock) {
        val fresh = LinkedHashSet<Long>()
        for (id in chapterIds) {
            if (notifiedChapterIds.add(id)) {
                fresh.add(id)
            }
        }
        trimLocked()
        fresh
    }

    fun clear() = synchronized(lock) {
        notifiedChapterIds.clear()
    }

    private fun trimLocked() {
        val iterator = notifiedChapterIds.iterator()
        while (notifiedChapterIds.size > maxEntries && iterator.hasNext()) {
            val _ = iterator.next()
            iterator.remove()
        }
    }

    companion object {
        const val DEFAULT_MAX_ENTRIES = 2_000
    }
}
