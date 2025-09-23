package dev.brahmkshatriya.choco.data.tmdb.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Multi(
    @SerialName("media_type")
    val mediaType: String? = null,
    val id: Long,
    val adult: Boolean,

    @SerialName("backdrop_path")
    val backdropPath: String? = null,

    val name: String? = null,
    @SerialName("original_name")
    val originalName: String? = null,

    val overview: String? = null,

    @SerialName("poster_path")
    val posterPath: String? = null,

    @SerialName("original_language")
    val originalLanguage: String? = null,

    @SerialName("genre_ids")
    val genreIDS: List<Long>? = null,

    val popularity: Double? = null,

    @SerialName("first_air_date")
    val firstAirDate: String? = null,

    @SerialName("vote_average")
    val voteAverage: Double? = null,

    @SerialName("vote_count")
    val voteCount: Long? = null,

    @SerialName("origin_country")
    val originCountry: List<String>? = null,

    val title: String? = null,

    @SerialName("original_title")
    val originalTitle: String? = null,

    @SerialName("release_date")
    val releaseDate: String? = null,

    val video: Boolean? = null,
    val gender: Long? = null,

    @SerialName("known_for_department")
    val knownForDepartment: String? = null,

    @SerialName("profile_path")
    val profilePath: String? = null,

    @SerialName("known_for")
    val knownFor: List<Multi>? = null,
    val character: String? = null,

    @SerialName("credit_id")
    val creditID: String? = null,

    val order: Long? = null,
    val department: String? = null,
    val job: String? = null,
) {
    val finalTitle = title ?: name ?: originalTitle ?: originalName ?: "Unknown"
    val subtitle = firstAirDate?.substringBefore("-")
        ?: releaseDate?.substringBefore("-")
        ?: knownForDepartment ?: ""

    fun image(configuration: Configuration?, size: Configuration.Images.Size) =
        configuration?.images?.run {
            posterPath?.let { get(Configuration.Images.Type.POSTER, size, it) }
                ?: profilePath?.let { get(Configuration.Images.Type.PROFILE, size, it) }
                ?: backdropPath?.let { get(Configuration.Images.Type.BACKDROP, size, it) }
        }

    fun backdrop(configuration: Configuration?, size: Configuration.Images.Size) =
        configuration?.images?.run {
            backdropPath?.let { get(Configuration.Images.Type.BACKDROP, size, it) }
                ?: posterPath?.let { get(Configuration.Images.Type.POSTER, size, it) }
                ?: profilePath?.let { get(Configuration.Images.Type.PROFILE, size, it) }
        }
}