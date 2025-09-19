package dev.brahmkshatriya.choco.ui.media

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.HorizontalUncontainedCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import choco.app.generated.resources.Res
import choco.app.generated.resources.ic_chevron_right
import dev.brahmkshatriya.choco.ui.utils.FullWidthLoading
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaRow(
    title: String,
    state: MediaRowState,
) {
    val padding = PaddingValues(horizontal = 24.dp)
    var size by remember { mutableStateOf(IntSize.Zero) }
    Column(
        Modifier.fillMaxWidth().padding(vertical = 12.dp).onSizeChanged { size = it },
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (state) {
            MediaRowState.Initialized -> {}
            MediaRowState.Loading -> FullWidthLoading(Modifier.padding(padding))
            is MediaRowState.Final -> {
                state.result.map { (config, list) ->
                    val carouselState = rememberCarouselState { list.count() }
                    Row(Modifier.padding(padding), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            title,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            style = MaterialTheme.typography.titleLarge
                        )
                        val coroutineScope = rememberCoroutineScope()
                        AnimatedVisibility(carouselState.canScrollBackward) {
                            FilledTonalIconButton({
                                coroutineScope.launch {
                                    carouselState.animateScrollBy(-size.width.toFloat())
                                }
                            }) {
                                Icon(
                                    painterResource(Res.drawable.ic_chevron_right),
                                    null,
                                    Modifier.scale(-1f)
                                )
                            }
                        }
                        AnimatedVisibility(carouselState.canScrollForward) {
                            FilledTonalIconButton({
                                coroutineScope.launch {
                                    carouselState.animateScrollBy(size.width.toFloat())
                                }
                            }) {
                                Icon(painterResource(Res.drawable.ic_chevron_right), null)
                            }
                        }
                    }
                    var height by remember { mutableStateOf(Dp.Hairline) }
                    val density = LocalDensity.current
                    HorizontalUncontainedCarousel(
                        state = carouselState,
                        modifier = Modifier.fillMaxWidth(),
                        itemWidth = 128.dp,
                        itemSpacing = 12.dp,
                        contentPadding = padding,
                    ) { i ->
                        val media = list[i]
                        Column(
                            Modifier.defaultMinSize(minHeight = height).onSizeChanged {
                                val h = with(density) { it.height.toDp() }
                                if (height < h) height = h
                            }
                        ) {
                            MediaCard(config, media)
                            Box(Modifier.fillMaxWidth().weight(1f))
                        }
                    }
                }.getOrElse {
                    Text(
                        "Error: ${it.message}",
                        Modifier.fillMaxWidth().padding(24.dp)
                    )
                }
            }
        }
    }
}
