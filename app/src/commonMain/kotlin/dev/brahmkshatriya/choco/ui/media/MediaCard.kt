package dev.brahmkshatriya.choco.ui.media

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import choco.app.generated.resources.Res
import choco.app.generated.resources.ic_monitor
import choco.app.generated.resources.ic_movie
import choco.app.generated.resources.ic_person
import choco.app.generated.resources.ic_question_mark
import coil3.compose.LocalPlatformContext
import coil3.compose.rememberAsyncImagePainter
import coil3.compose.rememberConstraintsSizeResolver
import coil3.request.ImageRequest
import coil3.request.crossfade
import dev.brahmkshatriya.choco.Navigation
import dev.brahmkshatriya.choco.Navigation.Companion.LocalNavigation
import dev.brahmkshatriya.choco.data.tmdb.models.Configuration
import dev.brahmkshatriya.choco.data.tmdb.models.Multi
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun CarouselItemScope.MediaCard(config: Configuration, media: Multi) {
    val navController = LocalNavigation.current
    Box(
        Modifier.maskClip(MaterialTheme.shapes.large)
            .background(colorScheme.surfaceContainer)
            .clickable(
                onClick = {
                    navController.navigate(Navigation.Media(media.mediaType, media.id))
                },
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple()
            )
    ) {
        val sizeResolver = rememberConstraintsSizeResolver()
        val painter = rememberAsyncImagePainter(
            model = ImageRequest.Builder(LocalPlatformContext.current)
                .data(media.image(config, Configuration.Images.Size.MEDIUM))
                .size(sizeResolver)
                .crossfade(true)
                .build()
        )
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .matchParentSize()
                .blur(24.dp)
                .alpha(0.4f),
        )
        Column {
            Box(
                Modifier.maskClip(MaterialTheme.shapes.large)
                    .background(colorScheme.surfaceContainerHighest)
                    .fillMaxWidth()
            ) {
                Image(
                    painter = painter,
                    contentDescription = media.finalTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.defaultMinSize(minHeight = 200.dp).then(sizeResolver)
                )
                val resource = when (media.mediaType) {
                    "movie" -> Res.drawable.ic_movie
                    "tv" -> Res.drawable.ic_monitor
                    "person" -> Res.drawable.ic_person
                    else -> Res.drawable.ic_question_mark
                }
                Icon(
                    painter = painterResource(resource),
                    contentDescription = media.mediaType.replaceFirstChar { it.uppercase() },
                    modifier = Modifier.width(44.dp)
                        .padding(6.dp).background(colorScheme.surface, CircleShape)
                        .padding(8.dp).align(Alignment.BottomEnd)
                )
            }
            Column(Modifier.padding(vertical = 8.dp, horizontal = 12.dp)) {
                Text(
                    media.finalTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (media.subtitle.isNotEmpty()) Text(
                    media.subtitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.alpha(0.66f)
                )
            }
        }
    }
}