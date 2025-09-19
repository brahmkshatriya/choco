package dev.brahmkshatriya.choco

import androidx.compose.foundation.LocalScrollbarStyle
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import dev.brahmkshatriya.choco.ui.utils.googleSansTypography

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun App() {
    val isDark = isSystemInDarkTheme()
    MaterialExpressiveTheme(
        colorScheme = if (isDark) darkColorScheme() else expressiveLightColorScheme(),
        typography = googleSansTypography()
    ) {
        CompositionLocalProvider(
            LocalScrollbarStyle provides LocalScrollbarStyle.current.copy(
                unhoverColor = colorScheme.primary.copy(alpha = 0.33f),
                hoverColor = colorScheme.primary.copy(alpha = 0.66f)
            )
        ) {
            Surface(
                Modifier.fillMaxSize().background(colorScheme.background)
            ) {
                Navigation.Display()
            }
        }
    }
}