package eu.kanade.presentation.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.library.components.UnreadBadge
import eu.kanade.presentation.manga.components.MangaCover
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.presentation.util.relativeTimeSpanString
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.ui.home.ContinueReadingItem
import eu.kanade.tachiyomi.ui.home.HomeDashboardState
import mihon.icons.materialsymbols.MaterialSymbols
import mihon.icons.materialsymbols.rounded.Explore
import mihon.icons.materialsymbols.rounded.Search
import mihon.icons.materialsymbols.roundedfilled.PlayArrow
import tachiyomi.domain.history.model.HistoryWithRelations
import tachiyomi.domain.library.model.LibraryManga
import tachiyomi.domain.manga.model.asMangaCover
import tachiyomi.domain.updates.model.UpdatesWithRelations
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.components.BadgeGroup
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource
import tachiyomi.presentation.core.screens.LoadingScreen

@Composable
fun HomeDashboardScreen(
    state: HomeDashboardState,
    onClickSearch: () -> Unit,
    onClickExplore: () -> Unit,
    onClickUpdates: () -> Unit,
    onClickHistory: () -> Unit,
    onClickLibrary: () -> Unit,
    onClickManga: (Long) -> Unit,
    onClickResumeChapter: (mangaId: Long, chapterId: Long) -> Unit,
) {
    Scaffold(
        topBar = {
            HomeTopBar(
                onClickSearch = onClickSearch,
                onClickHistory = onClickHistory,
            )
        },
    ) { contentPadding ->
        when {
            state.isLoading -> LoadingScreen(Modifier.padding(contentPadding))
            state.isEmpty -> HomeEmptyState(
                onClickExplore = onClickExplore,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = contentPadding.calculateTopPadding() + 8.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                if (state.continueReading.isNotEmpty()) {
                    item(key = "section_continue_reading") {
                        ContinueReadingSection(
                            items = state.continueReading,
                            onClickManga = onClickManga,
                            onClickResume = onClickResumeChapter,
                        )
                    }
                }

                if (state.recentlyUpdated.isNotEmpty()) {
                    item(key = "section_recently_updated") {
                        LibraryCarouselSection(
                            title = stringResource(MR.strings.home_recently_updated),
                            items = state.recentlyUpdated,
                            onClickSeeAll = onClickLibrary,
                            onClickManga = onClickManga,
                        )
                    }
                }

                if (state.latestChapters.isNotEmpty()) {
                    item(key = "section_latest_chapters") {
                        LatestChaptersSection(
                            items = state.latestChapters,
                            onClickSeeAll = onClickUpdates,
                            onClickManga = onClickManga,
                            onClickChapter = onClickResumeChapter,
                        )
                    }
                }

                if (state.recentlyAdded.isNotEmpty()) {
                    item(key = "section_recently_added") {
                        LibraryCarouselSection(
                            title = stringResource(MR.strings.home_recently_added),
                            items = state.recentlyAdded,
                            onClickSeeAll = onClickLibrary,
                            onClickManga = onClickManga,
                        )
                    }
                }

                if (state.recentlyRead.isNotEmpty()) {
                    item(key = "section_recently_read") {
                        RecentlyReadSection(
                            items = state.recentlyRead,
                            onClickSeeAll = onClickHistory,
                            onClickManga = onClickManga,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeTopBar(
    onClickSearch: () -> Unit,
    onClickHistory: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(
                    WindowInsets.statusBars.union(
                        WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_maktabati),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(MR.strings.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(MR.strings.maktabati_tagline),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onClickSearch) {
                Icon(
                    imageVector = MaterialSymbols.Rounded.Search,
                    contentDescription = stringResource(MR.strings.action_global_search),
                )
            }
            TextButton(onClick = onClickHistory) {
                Text(
                    text = stringResource(MR.strings.history),
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun ContinueReadingSection(
    items: List<ContinueReadingItem>,
    onClickManga: (Long) -> Unit,
    onClickResume: (mangaId: Long, chapterId: Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = stringResource(MR.strings.home_continue_reading))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = items,
                key = { "continue-${it.mangaId}" },
            ) { item ->
                ContinueReadingCard(
                    item = item,
                    onClickCard = { onClickManga(item.mangaId) },
                    onClickResume = { onClickResume(item.mangaId, item.chapterId) },
                )
            }
        }
    }
}

@Composable
private fun ContinueReadingCard(
    item: ContinueReadingItem,
    onClickCard: () -> Unit,
    onClickResume: () -> Unit,
) {
    ElevatedCard(
        modifier = Modifier
            .width(292.dp)
            .clickable(onClick = onClickCard),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MangaCover.Book(
                data = item.coverData,
                modifier = Modifier
                    .width(72.dp)
                    .clip(RoundedCornerShape(10.dp)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.chapterNumber >= 0) {
                    Text(
                        text = stringResource(
                            MR.strings.display_mode_chapter,
                            formatChapterNumber(item.chapterNumber),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (item.totalChapters > 0L) {
                    LinearProgressIndicator(
                        progress = { item.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    )
                    Text(
                        text = stringResource(
                            MR.strings.home_chapter_progress,
                            item.readCount,
                            item.totalChapters,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                FilledTonalButton(
                    onClick = onClickResume,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp),
                ) {
                    Icon(
                        imageVector = MaterialSymbols.RoundedFilled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(MR.strings.home_resume_reading),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun LibraryCarouselSection(
    title: String,
    items: List<LibraryManga>,
    onClickSeeAll: () -> Unit,
    onClickManga: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = title,
            actionLabel = stringResource(MR.strings.home_see_all),
            onAction = onClickSeeAll,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(
                items = items,
                key = { "$title-${it.id}" },
            ) { libraryManga ->
                Column(
                    modifier = Modifier
                        .width(116.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onClickManga(libraryManga.id) },
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box {
                        MangaCover.Book(
                            data = libraryManga.manga.asMangaCover(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp)),
                        )
                        if (libraryManga.unreadCount > 0L) {
                            BadgeGroup(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .align(Alignment.TopStart),
                            ) {
                                UnreadBadge(count = libraryManga.unreadCount)
                            }
                        }
                    }
                    Text(
                        text = libraryManga.manga.title,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun LatestChaptersSection(
    items: List<UpdatesWithRelations>,
    onClickSeeAll: () -> Unit,
    onClickManga: (Long) -> Unit,
    onClickChapter: (mangaId: Long, chapterId: Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = stringResource(MR.strings.home_latest_chapters),
            actionLabel = stringResource(MR.strings.home_see_all),
            onAction = onClickSeeAll,
        )
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { update ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onClickChapter(update.mangaId, update.chapterId) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MangaCover.Square(
                            data = update.coverData,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onClickManga(update.mangaId) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = update.mangaTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (update.read) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = update.chapterName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = relativeTimeSpanString(update.dateFetch.toEpochMilliseconds()),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RecentlyReadSection(
    items: List<HistoryWithRelations>,
    onClickSeeAll: () -> Unit,
    onClickManga: (Long) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionHeader(
            title = stringResource(MR.strings.home_recently_read),
            actionLabel = stringResource(MR.strings.home_see_all),
            onAction = onClickSeeAll,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(
                items = items,
                key = { "read-${it.mangaId}" },
            ) { entry ->
                Column(
                    modifier = Modifier
                        .width(104.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onClickManga(entry.mangaId) },
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    MangaCover.Book(
                        data = entry.coverData,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp)),
                    )
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        minLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeEmptyState(
    onClickExplore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_maktabati),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp),
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = stringResource(MR.strings.home_empty_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(MR.strings.home_empty_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onClickExplore) {
            Icon(
                imageVector = MaterialSymbols.Rounded.Explore,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(MR.strings.home_explore_action))
        }
    }
}
