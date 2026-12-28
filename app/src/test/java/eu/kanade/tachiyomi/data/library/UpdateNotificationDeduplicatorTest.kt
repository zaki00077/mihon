package eu.kanade.tachiyomi.data.library

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class UpdateNotificationDeduplicatorTest {

    @Test
    fun `filters out chapters already notified`() {
        val deduplicator = UpdateNotificationDeduplicator(maxEntries = 10)

        deduplicator.filterUnnotified(listOf(1L, 2L, 3L)) shouldBe setOf(1L, 2L, 3L)
        deduplicator.filterUnnotified(listOf(2L, 3L, 4L)) shouldBe setOf(4L)
        deduplicator.filterUnnotified(listOf(1L, 4L)) shouldBe emptySet()
    }

    @Test
    fun `deduplicates repeated ids within a single batch`() {
        val deduplicator = UpdateNotificationDeduplicator(maxEntries = 10)

        deduplicator.filterUnnotified(listOf(5L, 5L, 6L, 6L)) shouldBe setOf(5L, 6L)
    }

    @Test
    fun `evicts oldest entries when exceeding max capacity`() {
        val deduplicator = UpdateNotificationDeduplicator(maxEntries = 2)

        deduplicator.filterUnnotified(listOf(1L, 2L)) shouldBe setOf(1L, 2L)
        deduplicator.filterUnnotified(listOf(3L)) shouldBe setOf(3L)

        // Entry 1 was evicted, entry 2 and 3 remain tracked
        deduplicator.filterUnnotified(listOf(1L, 2L, 3L)) shouldBe setOf(1L)
    }

    @Test
    fun `clear resets tracked chapters`() {
        val deduplicator = UpdateNotificationDeduplicator(maxEntries = 10)

        deduplicator.filterUnnotified(listOf(10L, 11L)) shouldBe setOf(10L, 11L)
        deduplicator.clear()
        deduplicator.filterUnnotified(listOf(10L)) shouldBe setOf(10L)
    }
}
