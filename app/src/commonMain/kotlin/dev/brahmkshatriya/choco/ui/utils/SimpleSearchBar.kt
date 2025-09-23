package dev.brahmkshatriya.choco.ui.utils

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import choco.app.generated.resources.Res
import choco.app.generated.resources.ic_back
import choco.app.generated.resources.ic_close
import choco.app.generated.resources.ic_search
import org.jetbrains.compose.resources.painterResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimpleSearchBar(
    modifier: Modifier = Modifier,
    textFieldState: TextFieldState = rememberTextFieldState(),
    onSearch: (String) -> Unit,
    content: @Composable (close: () -> Unit) -> Unit,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    @Composable
    fun IconVisibility(visible: Boolean, content: @Composable () -> Unit) {
        AnimatedVisibility(
            visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            content()
        }
    }

    var parentWidth by remember { mutableIntStateOf(0) }
    Box(
        modifier
            .fillMaxSize()
            .onSizeChanged { parentWidth = it.width }
            .semantics { isTraversalGroup = true }
    ) {
        SearchBar(
            modifier = Modifier.align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            inputField = {
                SearchBarDefaults.InputField(
                    query = textFieldState.text.toString(),
                    onQueryChange = { textFieldState.edit { replace(0, length, it) } },
                    onSearch = {
                        onSearch(textFieldState.text.toString())
                    },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    leadingIcon = {
                        IconButton(
                            {
                                expanded = !expanded
                            }
                        ) {
                            IconVisibility(!expanded) {
                                Icon(
                                    painterResource(Res.drawable.ic_search),
                                    null
                                )
                            }
                            IconVisibility(expanded) {
                                Icon(
                                    painterResource(Res.drawable.ic_back),
                                    null
                                )
                            }
                        }
                    },
                    trailingIcon = {
                        IconVisibility(expanded) {
                            IconButton(
                                {
                                    textFieldState.edit { replace(0, length, "") }
                                    onSearch("")
                                }
                            ) {
                                Icon(
                                    painterResource(Res.drawable.ic_close),
                                    null
                                )
                            }
                        }
                    },
                    placeholder = { Text("Search") },
                    modifier = if (!expanded) Modifier else Modifier.padding(horizontal = LocalDensity.current.run {
                        val diff = parentWidth - 1080.dp.toPx()
                        ((diff / 2) + 4.dp.toPx()).coerceAtLeast(0f).toDp()
                    })
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            Column(
                Modifier.fillMaxSize().background(colorScheme.background)
            ) {
                content {
                    expanded = false
                }
            }
        }
    }

}

