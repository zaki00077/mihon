package eu.kanade.tachiyomi.ui.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesIntoMap
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.binding
import dev.zacsweers.metrox.viewmodel.ViewModelKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.WhileSubscribed
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import tachiyomi.domain.history.interactor.GetHistory
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.interactor.GetLibraryManga
import tachiyomi.domain.updates.interactor.GetUpdates
import tachiyomi.domain.updates.model.UpdatesWithRelations
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

@Inject
@ViewModelKey
@ContributesIntoMap(AppScope::class, binding = binding<ViewModel>())
class HomeDashboardViewModel(
    getLibraryManga: GetLibraryManga,
    getHistory: GetHistory,
    getUpdates: GetUpdates,
) : ViewModel() {

    val state: StateFlow<HomeDashboardState> = combine(
        getLibraryManga.subscribe().distinctUntilChanged(),
        getHistory.subscribe("").distinctUntilChanged(),
        getUpdates.subscribe(
            instant = Instant.fromEpochMilliseconds(0L),
            unread = null,
            started = null,
            bookmarked = null,
            hideExcludedScanlators = true,
            includedCategories = emptyList(),
            excludedCategories = emptyList(),
        ).distinctUntilChanged(),
    ) { library, history, updates ->
        buildHomeDashboardState(
            library = library,
            history = history,
            updates = updates,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5.seconds),
            initialValue = HomeDashboardState(),
        )
}

internal fun buildHomeDashboardState(
    library: List<LibraryManga>,
    history: List<HistoryWithRelations>,
    updates: List<UpdatesWithRelations>,
): HomeDashboardState {
    val libraryById = library.associateBy { it.id }

    val continueReading = history
        .asSequence()
        .filter { it.readAt != null }
        .take(MAX_CONTINUE_READING)
        .map { entry ->
            val lib = libraryById[entry.mangaId]
            ContinueReadingItem(
                mangaId = entry.mangaId,
                chapterId = entry.chapterId,
                title = entry.title,
                chapterNumber = entry.chapterNumber,
                coverData = entry.coverData,
                readCount = lib?.readCount ?: 0L,
                totalChapters = lib?.totalChapters ?: 0L,
                unreadCount = lib?.unreadCount ?: 0L,
            )
        }
        .toList()

    val recentlyUpdated = library
        .asSequence()
        .filter { it.chapterFetchedAt != null }
        .sortedByDescending { it.chapterFetchedAt }
        .take(MAX_CAROUSEL_ITEMS)
        .toList()

    val recentlyAdded = library
        .asSequence()
        .filter { it.manga.favoriteAt != null }
        .sortedByDescending { it.manga.favoriteAt }
        .take(MAX_CAROUSEL_ITEMS)
        .toList()

    val latestChapters = updates
        .take(MAX_LATEST_CHAPTERS)

    val recentlyRead = history
        .asSequence()
        .filter { it.readAt != null }
        .take(MAX_CAROUSEL_ITEMS)
        .toList()

    return HomeDashboardState(
        isLoading = false,
        continueReading = continueReading,
        recentlyUpdated = recentlyUpdated,
        latestChapters = latestChapters,
        recentlyAdded = recentlyAdded,
        recentlyRead = recentlyRead,
    )
}

internal fun calculateReadingProgress(readCount: Long, totalChapters: Long): Float {
    if (totalChapters <= 0L) return 0f
    return (readCount.toFloat() / totalChapters.toFloat()).coerceIn(0f, 1f)
}

@Immutable
data class ContinueReadingItem(
    val mangaId: Long,
    val chapterId: Long,
    val title: String,
    val chapterNumber: Double,
    val coverData: tachiyomi.domain.manga.model.MangaCover,
    val readCount: Long,
    val totalChapters: Long,
    val unreadCount: Long,
) {
    val progress: Float
        get() = calculateReadingProgress(readCount, totalChapters)
}

@Immutable
data class HomeDashboardState(
    val isLoading: Boolean = true,
    val continueReading: List<ContinueReadingItem> = emptyList(),
    val recentlyUpdated: List<LibraryManga> = emptyList(),
    val latestChapters: List<UpdatesWithRelations> = emptyList(),
    val recentlyAdded: List<LibraryManga> = emptyList(),
    val recentlyRead: List<HistoryWithRelations> = emptyList(),
) {
    val isEmpty: Boolean
        get() = continueReading.isEmpty() &&
            recentlyUpdated.isEmpty() &&
            latestChapters.isEmpty() &&
            recentlyAdded.isEmpty() &&
            recentlyRead.isEmpty()
}

private const val MAX_CONTINUE_READING = 8
private const val MAX_CAROUSEL_ITEMS = 12
private const val MAX_LATEST_CHAPTERS = 6
