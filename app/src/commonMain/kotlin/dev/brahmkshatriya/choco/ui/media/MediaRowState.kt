package dev.brahmkshatriya.choco.ui.media

import dev.brahmkshatriya.choco.data.tmdb.models.Configuration
import dev.brahmkshatriya.choco.data.tmdb.models.Multi

sealed interface MediaRowState {
    data object Initialized : MediaRowState
    data object Loading : MediaRowState
    data class Final(val result: Result<Pair<Configuration, List<Multi>>>) : MediaRowState
}