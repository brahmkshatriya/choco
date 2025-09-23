package dev.brahmkshatriya.choco.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brahmkshatriya.choco.data.tmdb.TMDB
import dev.brahmkshatriya.choco.data.tmdb.models.Configuration
import dev.brahmkshatriya.choco.data.tmdb.models.Multi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val tmdb: TMDB,
) : ViewModel(CoroutineScope(Dispatchers.IO)) {

    val refreshFlow = MutableSharedFlow<Unit>(1)
    fun refresh() = viewModelScope.launch { refreshFlow.emit(Unit) }
    val configFlow = refreshFlow.transformLatest {
        emit(null)
        emit(runCatching { tmdb.config() })
    }.stateIn(viewModelScope, Eagerly, null)

    fun stateFlowOf(type: String? = null, fetcher: suspend TMDB.() -> List<Multi>) =
        configFlow.transformLatest { result ->
            emit(MediaRowState.Loading)
            result ?: return@transformLatest
            emit(MediaRowState.Final(result.mapCatching { config ->
                val data = fetcher(tmdb)
                config to if (type != null) data.map { it.copy(mediaType = type) } else data
            }))
        }.stateIn(viewModelScope, Eagerly, MediaRowState.Initialized)

    val trendingState = stateFlowOf { trendingToday().results }
    val trendingWeekState = stateFlowOf { trendingWeek().results }
    val popularTVState = stateFlowOf("tv") { tvPopular().results }
    val popularMovieState = stateFlowOf("movie") { moviePopular().results }
    val topRatedTVState = stateFlowOf("tv") { tvTopRated().results }
    val topRatedMovieState = stateFlowOf("movie") { movieTopRated().results }

    val logoMap = mutableMapOf<Multi, Deferred<Result<String>>>()
    suspend fun getLogo(multi: Multi): Result<String> {
        return logoMap.getOrPut(multi) {
            viewModelScope.async {
                runCatching {
                    val config = configFlow.value!!.getOrThrow()
                    val images = when (multi.mediaType) {
                        "tv" -> tmdb.tvImages(multi.id)
                        "movie" -> tmdb.movieImages(multi.id)
                        else -> throw IllegalArgumentException("Unsupported media type: ${multi.mediaType}")
                    }
                    val file = images.logos?.firstOrNull()?.filePath!!
                    config.images.get(
                        Configuration.Images.Type.LOGO,
                        Configuration.Images.Size.LARGE,
                        file
                    )
                }
            }
        }.await()
    }

    val searchQuery = MutableStateFlow("")
    val searchState = searchQuery.transformLatest { query ->
        if (query.isBlank()) {
            emit(MediaRowState.Initialized)
            return@transformLatest
        }
        emit(MediaRowState.Loading)
        val result = runCatching {
            val config = tmdb.config()
            val data = tmdb.searchMulti(query).results
            config to data
        }
        emit(MediaRowState.Final(result))
    }.stateIn(viewModelScope, Eagerly, MediaRowState.Initialized)

    init {
        refresh()
    }
}