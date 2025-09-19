package dev.brahmkshatriya.choco.ui.media

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import dev.brahmkshatriya.choco.Navigation

@Composable
fun MediaPage(media: Navigation.Media) {
    Surface {
        Text("Media Page: ${media.type} with ID: ${media.id}")
    }
}