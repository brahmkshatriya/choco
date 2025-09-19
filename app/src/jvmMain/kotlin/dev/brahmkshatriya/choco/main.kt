package dev.brahmkshatriya.choco

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import org.koin.compose.KoinApplication

fun main() = application {
    KoinApplication(application = {
        modules(DI.appModule)
    }) {
        Window(
            onCloseRequest = ::exitApplication,
            title = "Choco",
        ) {
            App()
        }
    }
}