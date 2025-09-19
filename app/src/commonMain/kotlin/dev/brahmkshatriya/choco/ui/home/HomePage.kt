package dev.brahmkshatriya.choco.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.VerticalScrollbar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollbarAdapter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import choco.app.generated.resources.Res
import choco.app.generated.resources.ic_choco
import dev.brahmkshatriya.choco.ui.media.MediaRow
import dev.brahmkshatriya.choco.ui.utils.SimpleSearchBar
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)
@Composable
fun HomePage(
    viewModel: HomeViewModel = koinViewModel(),
) {
    val trending by viewModel.trendingState.collectAsStateWithLifecycle()
    val list = listOf(
        "Trending" to trending,
        "Not Trending" to trending
    )

    val listState = rememberLazyListState()
    Box {
        LazyColumn(state = listState, contentPadding = PaddingValues(bottom = 16.dp)) {
            item(key = null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                        .fillMaxWidth()
                ) {
                    Box(
                        Modifier
                            .background(colorScheme.primary, MaterialShapes.Clover8Leaf.toShape(0))
                            .padding(4.dp)
                    ) {
                        Image(
                            painterResource(Res.drawable.ic_choco),
                            null,
                            Modifier.size(32.dp),
                            colorFilter = ColorFilter.tint(colorScheme.onPrimary)
                        )
                    }
                    Text(
                        "Choco",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight(700)
                    )
                }
            }
            list.forEach { (title, state) ->
                item(key = title) { MediaRow(title, state) }
            }
        }
        VerticalScrollbar(
            modifier = Modifier.fillMaxHeight().padding(end = 4.dp).padding(vertical = 4.dp)
                .align(Alignment.CenterEnd),
            adapter = rememberScrollbarAdapter(listState),
        )
        SimpleSearchBar {

        }
    }
}