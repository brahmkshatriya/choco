package dev.brahmkshatriya.choco.data.tmdb

import dev.brahmkshatriya.choco.data.Network
import dev.brahmkshatriya.choco.data.Network.Companion.toGetRequest
import dev.brahmkshatriya.choco.data.tmdb.models.Configuration
import dev.brahmkshatriya.choco.data.tmdb.models.DetailsMovie
import dev.brahmkshatriya.choco.data.tmdb.models.DetailsTV
import dev.brahmkshatriya.choco.data.tmdb.models.Images
import dev.brahmkshatriya.choco.data.tmdb.models.Multi
import dev.brahmkshatriya.choco.data.tmdb.models.Page
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json

class TMDB {
    val client = Network()
    val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    suspend fun request(path: String) = client.fetch(
        "$API$path".toGetRequest(
            headers = mapOf("Authorization" to "Bearer $API_KEY")
        )
    ).getOrThrow().bodyAsText().getOrThrow()

    inline fun <reified T> String.toJson() = json.decodeFromString<T>(this)

    companion object {
        const val API = "https://api.themoviedb.org/3"
        const val API_KEY =
            "eyJhbGciOiJIUzI1NiJ9.eyJhdWQiOiJhMjc5MTBkOTNlMzYzNGRiYmE1ODlhMmY0MGZhNzQzNyIsIm5iZiI6MTYzNjg3NzI5OC4xNSwic3ViIjoiNjE5MGMzZjI2NTE3ZDYwMDJjOGM2NjI5Iiwic2NvcGVzIjpbImFwaV9yZWFkIl0sInZlcnNpb24iOjF9.-lY3JVViLEOCpa37Adrh_AMxdJpywssaXFPS8FwGASk"
    }

    val configMutex = Mutex()
    private var _config: Configuration? = null
    suspend fun config() = configMutex.withLock {
        _config = _config ?: request("/configuration").toJson<Configuration>()
        _config!!
    }

    suspend fun trendingToday() = request("/trending/all/day").toJson<Page<Multi>>()
    suspend fun trendingWeek() = request("/trending/all/week").toJson<Page<Multi>>()
    suspend fun tvPopular() = request("/tv/popular").toJson<Page<Multi>>()
    suspend fun moviePopular() = request("/movie/popular").toJson<Page<Multi>>()
    suspend fun tvTopRated() = request("/tv/top_rated").toJson<Page<Multi>>()
    suspend fun movieTopRated() = request("/movie/top_rated").toJson<Page<Multi>>()

    suspend fun detailsTv(id: Long) =
        request("/tv/$id?append_to_response=images,episode_groups,recommendations,similar,external_ids,videos").toJson<DetailsTV>()

    suspend fun detailsMovie(id: Long) =
        request("/movie/$id?append_to_response=images,recommendations,similar,external_ids,videos").toJson<DetailsMovie>()

    suspend fun tvImages(id: Long) = request("/tv/$id/images?language=en").toJson<Images>()
    suspend fun movieImages(id: Long) = request("/movie/$id/images?language=en").toJson<Images>()

    suspend fun searchMulti(query:String) = request("/search/multi?query=$query&include_adult=true").toJson<Page<Multi>>()
}
