package dev.brahmkshatriya.choco.data.tmdb.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Page<T>(
    val page: Long? = null,
    val results: List<T>,
    @SerialName("total_pages")
    val totalPages: Long? = null,
    @SerialName("total_results")
    val totalResults: Long? = null,
)