package dev.brahmkshatriya.choco.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import choco.app.generated.resources.Res
import choco.app.generated.resources.ic_play
import choco.app.generated.resources.ic_star
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.brahmkshatriya.choco.Navigation
import dev.brahmkshatriya.choco.Navigation.Companion.LocalNavigation
import dev.brahmkshatriya.choco.data.tmdb.models.Configuration
import dev.brahmkshatriya.choco.ui.utils.FullWidthLoading
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import org.jetbrains.compose.resources.painterResource
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MediaCarousel(
    viewModel: HomeViewModel,
    state: MediaRowState,
) {
    val padding = PaddingValues(horizontal = 24.dp)
    val container = WindowInsets.systemBars.asPaddingValues()
    Column(
        Modifier.fillMaxWidth().height(560.dp + container.calculateTopPadding()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (state) {
            MediaRowState.Initialized -> {}
            MediaRowState.Loading -> FullWidthLoading(Modifier.padding(padding))
            is MediaRowState.Final -> {
                state.result.map { (config, list) ->
                    val pagerState = rememberPagerState(
                        initialPage = Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2 % list.size)
                    ) { Int.MAX_VALUE }
                    val isDraggedState = pagerState.interactionSource.collectIsDraggedAsState()
                    var size by remember { mutableStateOf(IntSize.Zero) }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxWidth().onSizeChanged { size = it },
                        beyondViewportPageCount = 1,
                    ) { i ->
                        val media = list[i % list.size]
                        val logo by produceState<String?>(null, media) {
                            value = viewModel.getLogo(media).getOrNull()
                        }
                        val imageState = rememberAsyncImagePainter(
                            model = ImageRequest.Builder(LocalPlatformContext.current)
                                .data(logo)
                                .build()
                        ).state.collectAsStateWithLifecycle()
                        Box(
                            modifier = Modifier.graphicsLayer {
                                val pageOffset =
                                    if (pagerState.currentPage == i) pagerState.currentPageOffsetFraction else 0f
                                translationX = pageOffset * size.width * 0.5f
                            }.fillMaxSize()
                        ) {
                            Box(
                                Modifier.verticalGradientMask(0.dp, 256.dp)
                                    .background(colorScheme.surfaceContainerHighest)
                            ) {
                                KenBurnsAsyncImage(
                                    model = ImageRequest.Builder(LocalPlatformContext.current)
                                        .data(
                                            media.backdrop(
                                                config,
                                                Configuration.Images.Size.MEDIUM
                                            )
                                        )
                                        .crossfade(true)
                                        .build(),
                                    Modifier.fillMaxWidth().blur(8.dp)
                                )
                                Box(
                                    Modifier.fillMaxSize().alpha(0.5f)
                                        .background(colorScheme.surfaceContainerHighest)
                                )
                            }
                            Column(
                                Modifier.widthIn(max = 1080.dp)
                                    .align(Alignment.Center)
                                    .padding(container)
                                    .padding(horizontal = 24.dp, vertical = 72.dp)
                                    .padding(bottom = 64.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                val painter = imageState.value.painter
                                if (painter != null) Image(
                                    painter = painter,
                                    contentDescription = media.finalTitle,
                                    modifier = Modifier.heightIn(max = 144.dp)
                                        .widthIn(max = 480.dp),
                                    contentScale = ContentScale.Fit,
                                )
                                else Text(
                                    media.finalTitle,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.displaySmall
                                )
                                Row(
                                    Modifier,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val navController = LocalNavigation.current
                                    Button({
                                        navController.navigate(Navigation.Media(media.mediaType, media.id))
                                    }, shapes = ButtonDefaults.shapes()) {
                                        Icon(
                                            painterResource(Res.drawable.ic_play),
                                            null,
                                            Modifier.offset((-6).dp)
                                        )
                                        Text("Play", fontWeight = FontWeight.Black)
                                    }

                                    val voteVisible =
                                        media.voteAverage != null && media.voteAverage > 0
                                    if (voteVisible) {
                                        Icon(
                                            painter = painterResource(Res.drawable.ic_star),
                                            contentDescription = media.mediaType?.replaceFirstChar { it.uppercase() },
                                            modifier = Modifier.height(20.dp).offset((-2).dp)
                                        )
                                        Text(
                                            "%.1f".format(media.voteAverage),
                                            modifier = Modifier.offset((-4).dp),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                    val resource = getIcon(media.mediaType)
                                    Icon(
                                        painter = painterResource(resource),
                                        contentDescription = media.mediaType?.replaceFirstChar { it.uppercase() },
                                        modifier = Modifier.width(20.dp)
                                    )
                                    Text(
                                        media.subtitle,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                }
                                Text(
                                    media.overview ?: "???",
                                    Modifier.fillMaxWidth(),
                                    fontSize = 16.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                    LaunchedEffect(isDraggedState) {
                        snapshotFlow { isDraggedState.value }.collectLatest { isDragged ->
                            if (isDragged) return@collectLatest
                            while (true) {
                                delay(8.seconds)
                                runCatching {
                                    pagerState.animateScrollToPage(pagerState.currentPage.inc() % pagerState.pageCount)
                                }
                            }
                        }
                    }
                }.getOrElse {
                    Text(
                        "Error: ${it.message}",
                        Modifier.fillMaxWidth().padding(padding)
                    )
                }
            }
        }
    }
}

@Composable
fun Modifier.verticalGradientMask(
    topFade: Dp,
    bottomFade: Dp,
    topPadding: Dp = 0.dp,
    bottomPadding: Dp = 0.dp,
): Modifier = run {
    val density = LocalDensity.current
    graphicsLayer(alpha = 0.99f).drawWithContent {
        drawContent()
        val topPadding = with(density) { topPadding.toPx() }
        val topFadePx = with(density) { topFade.toPx() } + topPadding
        val bottomPadding = with(density) { bottomPadding.toPx() }
        val bottomFadePx = with(density) { bottomFade.toPx() } + bottomPadding
        drawRect(
            brush = Brush.verticalGradient(
                0f to Color.Transparent,
                topPadding / size.height to Color.Transparent,
                topFadePx / size.height to Color.Black,
                1f - (bottomFadePx / size.height) to Color.Black,
                1f - (bottomPadding / size.height) to Color.Transparent,
                1f to Color.Transparent
            ),
            blendMode = BlendMode.DstIn
        )
    }
}

@Composable
fun KenBurnsAsyncImage(
    model: Any,
    modifier: Modifier = Modifier,
    durationMillis: Int = 20000,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "kenburns")

    val scale by infiniteTransition.animateFloat(
        initialValue = 1.1f,
        targetValue = 1.1f + (0.3f / (1..4).random()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val x by infiniteTransition.animateFloat(
        initialValue = (-30..0).random().toFloat(),
        targetValue = (0..30).random().toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tx"
    )
    val y by infiniteTransition.animateFloat(
        initialValue = (-15..0).random().toFloat(),
        targetValue = (0..15).random().toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ty"
    )

    AsyncImage(
        model = model,
        contentDescription = null,
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            translationX = x
            translationY = y
        },
        contentScale = ContentScale.Crop
    )
}