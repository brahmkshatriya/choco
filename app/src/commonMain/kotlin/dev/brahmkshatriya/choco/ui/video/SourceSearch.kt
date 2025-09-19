package dev.brahmkshatriya.choco.ui.video

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.brahmkshatriya.choco.ui.utils.ResultVerticalList
import dev.brahmkshatriya.choco.ui.utils.SimpleSearchBar

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SourceSearch(
    viewModel: SourceViewModel,
) {
    val searchResults by viewModel.sources.collectAsStateWithLifecycle()
    SimpleSearchBar(
        onSearch = { viewModel.search(it) }
    ) { close ->
        ResultVerticalList(searchResults) {
            ListItem(
                headlineContent = { Text(it.second) },
                supportingContent = { Text(it.first) },
                modifier = Modifier.clickable {
                    close()
                    viewModel.selectSource(it.first)
                }.fillMaxWidth()
            )
        }
    }
}

