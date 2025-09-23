package dev.brahmkshatriya.choco

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import dev.brahmkshatriya.choco.ui.home.HomePage
import dev.brahmkshatriya.choco.ui.media.MediaPage
import kotlinx.serialization.Serializable

@Serializable
sealed interface Navigation {

    @Serializable
    data object Home : Navigation

    @Serializable
    data class Media(val type: String?, val id: Long) : Navigation

    companion object {
        val LocalNavigation = compositionLocalOf {
            NavController()
        }

        @Composable
        fun Display() {
            val navController = rememberNavController()
            CompositionLocalProvider(LocalNavigation provides navController) {
                NavHost(navController, startDestination = Home) {
                    composable<Home> { HomePage() }
                    composable<Media> { MediaPage(it.toRoute()) }
                }
            }
        }
    }
}