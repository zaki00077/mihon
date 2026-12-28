package eu.kanade.tachiyomi.ui.home

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.Manga
import tachiyomi.domain.manga.model.MangaCover
import tachiyomi.domain.updates.model.UpdatesWithRelations
import kotlin.time.Instant

class HomeDashboardStateTest {

    @Test
    fun `empty inputs produce empty dashboard state`() {
        val state = buildHomeDashboardState(
            library = emptyList(),
            history = emptyList(),
            updates = emptyList(),
        )

        state.isLoading shouldBe false
        state.isEmpty shouldBe true
    }

    @Test
    fun `reading progress clamps and handles zero total safely`() {
        calculateReadingProgress(readCount = 0L, totalChapters = 0L) shouldBe 0f
        calculateReadingProgress(readCount = 5L, totalChapters = 10L) shouldBe 0.5f
        calculateReadingProgress(readCount = 15L, totalChapters = 10L) shouldBe 1f
    }

    @Test
    fun `orders recently updated and recently added descending and computes progress`() {
        val m1 =
            sampleLibraryManga(id = 1L, title = "Alpha", favoriteAt = 100L, fetchedAt = 300L, read = 3L, total = 10L)
        val m2 = sampleLibraryManga(id = 2L, title = "Beta", favoriteAt = 400L, fetchedAt = 200L, read = 8L, total = 8L)
        val history = listOf(
            HistoryWithRelations(
                id = 10L,
                chapterId = 100L,
                mangaId = 1L,
                title = "Alpha",
                chapterNumber = 3.0,
                readAt = Instant.fromEpochMilliseconds(500L),
                readDuration = 1200L,
                coverData = MangaCover(1L, 1L, true, null, null),
            ),
        )
        val updates = listOf(
            UpdatesWithRelations(
                mangaId = 2L,
                mangaTitle = "Beta",
                chapterId = 200L,
                chapterName = "Chapter 9",
                scanlator = null,
                chapterUrl = "/ch-9",
                read = false,
                bookmark = false,
                lastPageRead = 0,
                sourceId = 1L,
                dateFetch = Instant.fromEpochMilliseconds(600L),
                coverData = MangaCover(2L, 1L, true, null, null),
            ),
        )

        val state = buildHomeDashboardState(
            library = listOf(m1, m2),
            history = history,
            updates = updates,
        )

        state.isEmpty shouldBe false
        state.recentlyUpdated.map { it.id } shouldBe listOf(1L, 2L)
        state.recentlyAdded.map { it.id } shouldBe listOf(2L, 1L)
        state.continueReading.size shouldBe 1
        state.continueReading.first().progress shouldBe 0.3f
        state.latestChapters.size shouldBe 1
        state.recentlyRead.size shouldBe 1
    }

    private fun sampleLibraryManga(
        id: Long,
        title: String,
        favoriteAt: Long,
        fetchedAt: Long,
        read: Long,
        total: Long,
    ): LibraryManga {
        val manga = Manga.create().copy(
            id = id,
            title = title,
            favoriteAt = Instant.fromEpochMilliseconds(favoriteAt),
        )
        return LibraryManga(
            manga = manga,
            categories = listOf(0L),
            totalChapters = total,
            readCount = read,
            bookmarkCount = 0L,
            latestUpload = Instant.fromEpochMilliseconds(fetchedAt),
            chapterFetchedAt = Instant.fromEpochMilliseconds(fetchedAt),
            lastRead = null,
        )
    }
}
