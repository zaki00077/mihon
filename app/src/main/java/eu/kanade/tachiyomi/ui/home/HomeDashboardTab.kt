package eu.kanade.tachiyomi.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.result.LocalResultEventBus
import dev.zacsweers.metrox.viewmodel.metroViewModel
import eu.kanade.presentation.home.HomeDashboardScreen
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import mihon.core.navigation.GlobalSearchRoute
import mihon.core.navigation.LocalNavigator
import mihon.core.navigation.MangaRoute

@Composable
fun HomeDashboardTab() {
    val context = LocalContext.current
    val navigator = LocalNavigator.current
    val resultEventBus = LocalResultEventBus.current
    val viewModel = metroViewModel<HomeDashboardViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()

    HomeDashboardScreen(
        state = state,
        onClickSearch = { navigator.push(GlobalSearchRoute()) },
        onClickExplore = { resultEventBus.sendResult<TabEvent>(TabEvent.Browse()) },
        onClickUpdates = { resultEventBus.sendResult<TabEvent>(TabEvent.Updates) },
        onClickHistory = { resultEventBus.sendResult<TabEvent>(TabEvent.History) },
        onClickLibrary = { resultEventBus.sendResult<TabEvent>(TabEvent.Library()) },
        onClickManga = { mangaId -> navigator.push(MangaRoute(mangaId)) },
        onClickResumeChapter = { mangaId, chapterId ->
            context.startActivity(ReaderActivity.newIntent(context, mangaId, chapterId))
        },
    )

    LaunchedEffect(state.isLoading) {
        if (!state.isLoading) {
            (context as? MainActivity)?.ready = true
        }
    }
}
