package dev.brahmkshatriya.choco.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import choco.app.generated.resources.Res
import choco.app.generated.resources.app_name
import choco.app.generated.resources.ic_choco
import choco.app.generated.resources.ic_settings
import dev.brahmkshatriya.choco.ui.utils.FullWidthLoading
import dev.brahmkshatriya.choco.ui.utils.SimpleSearchBar
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(
    InternalComposeUiApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)
@Composable
fun HomePage(
    viewModel: HomeViewModel = koinViewModel(),
) {
    val trending by viewModel.trendingState.collectAsStateWithLifecycle()
    val trendingWeek by viewModel.trendingWeekState.collectAsStateWithLifecycle()
    val popularSeries by viewModel.popularTVState.collectAsStateWithLifecycle()
    val popularMovies by viewModel.popularMovieState.collectAsStateWithLifecycle()
    val topRatedSeries by viewModel.topRatedTVState.collectAsStateWithLifecycle()
    val topRatedMovies by viewModel.topRatedMovieState.collectAsStateWithLifecycle()

    val list = listOf(
        "Trending" to trending,
        "Popular Series" to popularSeries,
        "Popular Movies" to popularMovies,
        "Top Rated Series" to topRatedSeries,
        "Top Rated Movies" to topRatedMovies,
    )

    val listState = rememberLazyListState()
    Box {
        val container = WindowInsets.systemBars.asPaddingValues()
        val overlap = 128
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxWidth().verticalGradientMask(
                108.dp, 0.dp, container.calculateTopPadding() + 16.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy((-overlap).dp),
            contentPadding = container
        ) {
            item(key = null) {
                MediaCarousel(viewModel, trendingWeek)
            }
            list.forEachIndexed { i, (title, state) ->
                item(key = i) {
                    Box(Modifier.widthIn(max = 1080.dp)) {
                        MediaRow(title, state)
                    }
                }
                item(key = "spacer_$i") { Box(Modifier.height((overlap * 2).dp)) }
            }
            item(key = "bottom") { Box(Modifier.height(12.dp)) }
        }
        VerticalScrollbar(
            modifier = Modifier.padding(container).padding(end = 4.dp).padding(vertical = 4.dp)
                .fillMaxHeight().align(Alignment.CenterEnd),
            adapter = rememberScrollbarAdapter(listState),
        )
        TitleBar(container)
        val searchState by viewModel.searchState.collectAsStateWithLifecycle()
        SimpleSearchBar(onSearch = {
            viewModel.searchQuery.value = it
        }) {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val state = searchState
                when (state) {
                    MediaRowState.Initialized -> Text("Start typing and hit enter to search!")
                    MediaRowState.Loading -> FullWidthLoading()
                    is MediaRowState.Final -> {
                        state.result.map { (config, list) ->
                            Box(Modifier.widthIn(0.dp, 1080.dp).fillMaxHeight()) {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(128.dp),
                                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(24.dp),
                                    contentPadding = PaddingValues(24.dp)
                                ) {
                                    list.forEachIndexed { index, multi ->
                                        item(index) {
                                            MediaCard(
                                                config,
                                                multi,
                                                Modifier.clip(RoundedCornerShape(16.dp))
                                            )
                                        }
                                    }
                                }
                            }
                        }.getOrElse {
                            Text("Error: ${it.localizedMessage ?: it.message}")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
context(box: BoxScope)
fun TitleBar(
    container: PaddingValues,
) = box.run {
    val snackbarHostState = SnackbarHostState()
    val coroutineScope = rememberCoroutineScope()
    SnackbarHost(
        snackbarHostState,
        Modifier.align(Alignment.BottomCenter)
            .padding(24.dp).consumeWindowInsets(container)
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .align(Alignment.TopCenter)
            .heightIn(72.dp)
            .widthIn(max = 1080.dp)
            .padding(top = container.calculateTopPadding())
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .fillMaxWidth()
    ) {
        Image(
            painterResource(Res.drawable.ic_choco),
            null,
            Modifier.size(32.dp)
        )
        Text(
            stringResource(Res.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight(700)
        )
        Box(Modifier.weight(1f))
        IconButton({
            coroutineScope.launch {
                snackbarHostState.showSnackbar("Settings Clicked")
            }
        }, shapes = IconButtonDefaults.shapes()) {
            Icon(
                painterResource(Res.drawable.ic_settings),
                null
            )
        }
    }
}