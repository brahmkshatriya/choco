package dev.brahmkshatriya.choco.ui.video

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SourceView(
    viewModel: SourceViewModel,
) {
    val sourceState by viewModel.sourceState.collectAsStateWithLifecycle()
    val state = sourceState
    Surface {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (state) {
                SourceViewModel.SourceState.Initial -> {
                    Text("Search and select a source")
                }

                SourceViewModel.SourceState.Loading -> {
                    LoadingIndicator(
                        Modifier.height(156.dp).width(156.dp).padding(24.dp)
                    )
                }

                is SourceViewModel.SourceState.Loaded -> {
                    state.result.map {
                        Button({
                            viewModel.playVideo(it)
                        }) {
                            Text("Play")
                        }
                    }.getOrElse {
                        Text(
                            it.message ?: "Unknown Error",
                        )
                    }
                }
            }
        }
    }
}