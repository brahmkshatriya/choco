package dev.brahmkshatriya.choco.ui.utils

import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> ResultVerticalList(
    result: Result<List<T>>?,
    itemContent: @Composable (T) -> Unit,
) {
    result?.map {
        Box(Modifier.fillMaxSize().padding(end = 4.dp)) {
            val state = rememberLazyListState()
            LazyColumn(
                Modifier.fillMaxSize().padding(end = 12.dp)
                    .semantics { isTraversalGroup = true }, state
            ) {
                items(it.size) { index ->
                    itemContent(it[index])
                }
            }
            VerticalScrollbar(
                modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp)
                    .align(Alignment.CenterEnd),
                adapter = rememberScrollbarAdapter(state)
            )
        }
    }?.getOrElse {
        Text(
            "Error: ${it.message}",
            Modifier.fillMaxWidth().padding(24.dp)
        )
    } ?: FullWidthLoading()
}