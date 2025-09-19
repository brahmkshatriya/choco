package dev.brahmkshatriya.choco.ui.video

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.brahmkshatriya.choco.data.Network
import dev.brahmkshatriya.choco.data.Player4U
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.Eagerly
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch

class SourceViewModel : ViewModel(CoroutineScope(Dispatchers.IO)) {
    val player4U = Player4U()
    val query = MutableStateFlow("")
    fun search(q: String) {
        sourceState.value = SourceState.Initial
        query.value = q
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val sources = query.transformLatest {
        emit(null)
        emit(player4U.search(it))
    }.flowOn(Dispatchers.IO).stateIn(viewModelScope, Eagerly, null)

    interface SourceState {
        data object Initial : SourceState
        data object Loading : SourceState
        data class Loaded(val result: Result<Network.Request>) : SourceState
    }

    val sourceState = MutableStateFlow<SourceState>(SourceState.Initial)
    fun selectSource(id: String) {
        sourceState.value = SourceState.Loading
        viewModelScope.launch {
            sourceState.value = SourceState.Loaded(player4U.sourceStreams(id))
        }
    }

    @Suppress("NewApi")
    fun playVideo(
        request: Network.Request,
        subtitles: List<String> = emptyList(),
    ) {
        val headerArgs = request.headers.map { (key, value) ->
            value.map { "--http-header-fields=$key: $it" }
        }.flatten()

        val subtitleArgs = subtitles.map { "--sub-file=$it" }
        val args = mutableListOf("mpv.exe") + headerArgs + subtitleArgs + request.url
        println("Args: $args")
        ProcessBuilder(args)
            .redirectInput(ProcessBuilder.Redirect.INHERIT)
            .redirectOutput(ProcessBuilder.Redirect.INHERIT)
            .redirectError(ProcessBuilder.Redirect.INHERIT)
            .start()
    }
}