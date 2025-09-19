package dev.brahmkshatriya.choco

import dev.brahmkshatriya.choco.data.tmdb.TMDB
import dev.brahmkshatriya.choco.ui.home.HomeViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

object DI {
    val appModule = module {
        single { TMDB() }

        viewModelOf(::HomeViewModel)
    }
}