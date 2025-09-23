package dev.brahmkshatriya.choco

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalPlatformWindowInsets
import androidx.compose.ui.platform.PlatformInsets
import androidx.compose.ui.platform.PlatformWindowInsets
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import choco.app.generated.resources.Res
import choco.app.generated.resources.app_name
import choco.app.generated.resources.ic_choco
import choco.app.generated.resources.ic_close_small
import choco.app.generated.resources.ic_maximize
import choco.app.generated.resources.ic_minimize
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.KoinApplication

@OptIn(
    ExperimentalComposeUiApi::class, ExperimentalMaterial3ExpressiveApi::class,
    InternalComposeUiApi::class
)
fun main() = application {
    KoinApplication(application = {
        modules(DI.appModule)
    }) {
        App { content ->
            val windowState = rememberWindowState(
                position = WindowPosition.Aligned(Alignment.Center),
                size = DpSize(1600.dp, 900.dp)
            )
            val isFullScreen = windowState.placement == WindowPlacement.Maximized
            Window(
                ::exitApplication,
                state = windowState,
                title = stringResource(Res.string.app_name),
                icon = painterResource(Res.drawable.ic_choco),
                undecorated = true,
                transparent = true
            ) {

                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalPlatformWindowInsets provides object : PlatformWindowInsets {
                        override val systemBars = PlatformInsets(top = density.run {
                            36.dp.toPx().toInt()
                        })
                    }
                ) {
                    Surface(
                        if (isFullScreen) Modifier else Modifier.border(
                            Dp.Hairline,
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                            MaterialTheme.shapes.medium
                        ),
                        shape = if (isFullScreen) RectangleShape else MaterialTheme.shapes.medium
                    ) {
                        Box(Modifier.fillMaxSize()) { content() }
                        WindowDraggableArea {
                            Row(
                                Modifier.fillMaxWidth().height(32.dp).padding(top = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy((-4).dp, Alignment.End)
                            ) {
                                IconButton(
                                    {
                                        windowState.isMinimized = true
                                    },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painterResource(Res.drawable.ic_minimize),
                                        null,
                                    )
                                }
                                IconButton(
                                    {
                                        windowState.placement =
                                            if (windowState.placement == WindowPlacement.Maximized) {
                                                WindowPlacement.Floating
                                            } else {
                                                WindowPlacement.Maximized
                                            }
                                    },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painterResource(Res.drawable.ic_maximize),
                                        null,
                                    )
                                }
                                IconButton(
                                    ::exitApplication,
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        painterResource(Res.drawable.ic_close_small),
                                        null,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}