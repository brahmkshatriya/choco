package dev.brahmkshatriya.choco.data.tmdb.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DetailsTV(
    val adult: Boolean? = null,

    @SerialName("backdrop_path")
    val backdropPath: String? = null,

    @SerialName("created_by")
    val createdBy: List<CreatedBy>? = null,
    val credits: Credits? = null,

    @SerialName("episode_run_time")
    val episodeRunTime: List<Long>? = null,

    @SerialName("first_air_date")
    val firstAirDate: String? = null,

    val genres: List<Genre>? = null,
    val homepage: String? = null,
    val id: Long,

    @SerialName("in_production")
    val inProduction: Boolean? = null,

    val languages: List<String>? = null,

    @SerialName("last_air_date")
    val lastAirDate: String? = null,

    @SerialName("last_episode_to_air")
    val lastEpisodeToAir: Episode? = null,

    val name: String? = null,

    @SerialName("next_episode_to_air")
    val nextEpisodeToAir: Episode? = null,

    val networks: List<Network>? = null,

    @SerialName("number_of_episodes")
    val numberOfEpisodes: Long? = null,

    @SerialName("number_of_seasons")
    val numberOfSeasons: Long? = null,

    @SerialName("origin_country")
    val originCountry: List<String>? = null,

    @SerialName("original_language")
    val originalLanguage: String? = null,

    @SerialName("original_name")
    val originalName: String,

    val overview: String? = null,
    val popularity: Double? = null,

    @SerialName("poster_path")
    val posterPath: String? = null,

    @SerialName("production_companies")
    val productionCompanies: List<Network>? = null,

    @SerialName("production_countries")
    val productionCountries: List<ProductionCountry>? = null,

    val seasons: List<Season>? = null,

    @SerialName("spoken_languages")
    val spokenLanguages: List<SpokenLanguage>? = null,

    val status: String? = null,
    val tagline: String? = null,
    val type: String? = null,

    @SerialName("vote_average")
    val voteAverage: Double? = null,

    @SerialName("vote_count")
    val voteCount: Long? = null,

    val images: Images? = null,

    @SerialName("episode_groups")
    val episodeGroups: Page<EpisodeGroup>? = null,

    val recommendations: Page<Multi>? = null,
    val similar: Page<Multi>? = null,

    @SerialName("external_ids")
    val externalIDS: ExternalIDS? = null,

    val videos: Page<Video>? = null,
)


@Serializable
data class Credits (
    val cast: List<Multi>? = null,
    val crew: List<Multi>? = null
)

@Serializable
data class EpisodeGroup(
    val description: String? = null,

    @SerialName("episode_count")
    val episodeCount: Long? = null,

    @SerialName("group_count")
    val groupCount: Long? = null,

    val id: String? = null,
    val name: String? = null,
    val network: Network? = null,
    val type: Long? = null,
)

@Serializable
data class ExternalIDS(
    @SerialName("imdb_id")
    val imdbID: String? = null,
)

@Serializable
data class Episode(
    val id: Long? = null,
    val name: String? = null,
    val overview: String? = null,

    @SerialName("vote_average")
    val voteAverage: Double? = null,

    @SerialName("vote_count")
    val voteCount: Long? = null,

    @SerialName("air_date")
    val airDate: String? = null,

    @SerialName("episode_number")
    val episodeNumber: Long? = null,

    @SerialName("episode_type")
    val episodeType: String? = null,

    @SerialName("production_code")
    val productionCode: String? = null,

    val runtime: Long? = null,

    @SerialName("season_number")
    val seasonNumber: Long? = null,

    @SerialName("show_id")
    val showID: Long? = null,

    @SerialName("still_path")
    val stillPath: String? = null,
)

@Serializable
data class Network(
    val id: Long? = null,

    @SerialName("logo_path")
    val logoPath: String? = null,

    val name: String? = null,

    @SerialName("origin_country")
    val originCountry: String? = null,
)

@Serializable
data class ProductionCountry(
    @SerialName("iso_3166_1")
    val iso3166_1: String? = null,

    val name: String? = null,
)

@Serializable
data class Season(
    @SerialName("air_date")
    val airDate: String? = null,

    @SerialName("episode_count")
    val episodeCount: Long? = null,

    val id: Long? = null,
    val name: String? = null,
    val overview: String? = null,

    @SerialName("poster_path")
    val posterPath: String? = null,

    @SerialName("season_number")
    val seasonNumber: Long? = null,

    @SerialName("vote_average")
    val voteAverage: Double? = null,
)

@Serializable
data class Video(
    @SerialName("iso_639_1")
    val iso639_1: String? = null,

    @SerialName("iso_3166_1")
    val iso3166_1: String? = null,

    val name: String? = null,
    val key: String? = null,
    val site: String? = null,
    val size: Long? = null,
    val type: String? = null,
    val official: Boolean? = null,

    @SerialName("published_at")
    val publishedAt: String? = null,

    val id: String? = null,
)

@Serializable
data class CreatedBy(
    val id: Long? = null,
    @SerialName("credit_id")
    val creditID: String? = null,
    val name: String? = null,
    @SerialName("original_name")
    val originalName: String? = null,

    val gender: Long? = null,

    @SerialName("profile_path")
    val profilePath: String? = null,
)
