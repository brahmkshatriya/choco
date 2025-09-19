package dev.brahmkshatriya.choco.data.tmdb.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Configuration(
    @SerialName("change_keys")
    val changeKeys: List<String>? = null,
    val images: Images,
) {

    @Serializable
    data class Images(
        @SerialName("base_url")
        val baseURL: String,
        @SerialName("backdrop_sizes")
        val backdropSizes: List<String>,
        @SerialName("logo_sizes")
        val logoSizes: List<String>,
        @SerialName("poster_sizes")
        val posterSizes: List<String>,
        @SerialName("profile_sizes")
        val profileSizes: List<String>,
        @SerialName("still_sizes")
        val stillSizes: List<String>,
    ) {
        enum class Type {
            BACKDROP, LOGO, POSTER, PROFILE, STILL
        }

        enum class Size {
            SMALL, MEDIUM, LARGE, ORIGINAL
        }

        fun get(type: Type, size: Size, id: String): String {
            val sizes = when (type) {
                Type.BACKDROP -> backdropSizes
                Type.LOGO -> logoSizes
                Type.POSTER -> posterSizes
                Type.PROFILE -> profileSizes
                Type.STILL -> stillSizes
            }
            val size = when (size) {
                Size.SMALL -> sizes.getOrNull(0)
                Size.MEDIUM -> sizes.getOrNull((sizes.size - 1) / 2)
                Size.LARGE -> sizes.getOrNull(sizes.size - 2)
                Size.ORIGINAL -> null
            } ?: sizes.lastOrNull() ?: "original"
            return "$baseURL$size$id"
        }
    }
}
