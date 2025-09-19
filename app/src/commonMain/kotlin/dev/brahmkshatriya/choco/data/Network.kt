package dev.brahmkshatriya.choco.data

import com.fleeksoft.io.InputStream
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.HttpMethod
import io.ktor.util.appendAll
import io.ktor.util.toMap
import io.ktor.utils.io.jvm.javaio.toInputStream
import kotlin.io.encoding.Base64

class Network {
    data class Request(
        val url: String,
        val headers: Map<String, List<String>> = emptyMap(),
        val method: Method = Method.GET,
        val bodyBase64: String? = null,
    ) {
        constructor(
            url: String,
            headers: Map<String, String>,
        ) : this(
            url,
            headers.mapValues { listOf(it.value) },
            Method.GET,
            null,
        )
    }

    data class Response(
        val statusCode: Int,
        val headers: Map<String, List<String>>,
        val bodyStream: InputStream,
    ) {

        private var _body: Result<String>? = null

        @Suppress("RedundantSuspendModifier")
        suspend fun bodyAsText(): Result<String> {
            _body = _body ?: runCatching { bodyStream.reader().readText() }
            return _body!!
        }

        val isSuccessful: Boolean
            get() = statusCode in 200..299
    }

    @Suppress("unused")
    enum class Method {
        GET, POST, PUT, DELETE, PATCH, HEAD, OPTIONS, TRACE, CONNECT
    }

    val client = HttpClient(CIO)

    suspend fun fetch(request: Request): Result<Response> = runCatching {
        val res = client.request {
            url(request.url)
            method = HttpMethod.parse(request.method.name)
            headers.appendAll(request.headers)
            if (request.bodyBase64 != null) {
                val bodyBytes = Base64.decode(request.bodyBase64)
                setBody(bodyBytes)
            }
        }
        res.run {
            Response(
                statusCode = status.value,
                headers = headers.toMap(),
                bodyStream = bodyAsChannel().toInputStream(),
            )
        }
    }

    companion object {
        fun String.toGetRequest(headers: Map<String, String> = emptyMap()): Request {
            return Request(this, headers)
        }
    }
}