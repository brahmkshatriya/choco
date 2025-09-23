package dev.brahmkshatriya.choco.ui.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Text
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
import choco.app.generated.resources.ic_star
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
fun MediaCard(
    config: Configuration,
    media: Multi,
    modifier: Modifier = Modifier,
    blurPercent: Float = 1f,
) {
    val navController = LocalNavigation.current
    Box(
        modifier
            .alpha(blurPercent)
            .blur((4 * (1 - blurPercent)).dp)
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
        Column {
            Box(
                modifier.background(colorScheme.surfaceContainerHighest).fillMaxWidth()
            ) {
                Image(
                    painter = painter,
                    contentDescription = media.finalTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.defaultMinSize(minHeight = 200.dp).then(sizeResolver)
                )
            }
            Column(
                Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
            ) {
                Text(
                    media.finalTitle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    Modifier.alpha(0.66f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val voteVisible = media.voteAverage != null && media.voteAverage > 0
                    if (voteVisible) {
                        Icon(
                            painter = painterResource(Res.drawable.ic_star),
                            contentDescription = media.mediaType?.replaceFirstChar { it.uppercase() },
                            modifier = Modifier.height(16.dp).offset((-2).dp)
                        )
                        Text(
                            "%.1f".format(media.voteAverage),
                            modifier = Modifier.offset((-4).dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    val resource = getIcon(media.mediaType)
                    Icon(
                        painter = painterResource(resource),
                        contentDescription = media.mediaType?.replaceFirstChar { it.uppercase() },
                        modifier = Modifier.width(16.dp)
                    )
                    Text(
                        media.subtitle,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}

fun getIcon(type: String?) = when (type) {
    "movie" -> Res.drawable.ic_movie
    "tv" -> Res.drawable.ic_monitor
    "person" -> Res.drawable.ic_person
    else -> Res.drawable.ic_question_mark
}