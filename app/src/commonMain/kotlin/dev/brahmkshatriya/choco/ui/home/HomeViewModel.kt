package dev.brahmkshatriya.choco.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brahmkshatriya.choco.data.tmdb.TMDB
import dev.brahmkshatriya.choco.ui.media.MediaRowState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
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
    }
    val trendingState = configFlow.transformLatest { result ->
        emit(MediaRowState.Loading)
        result ?: return@transformLatest
        emit(MediaRowState.Final(result.mapCatching {
            it to tmdb.trending().results
        }))
    }.stateIn(viewModelScope, Eagerly, MediaRowState.Initialized)

    init {
        refresh()
    }
}