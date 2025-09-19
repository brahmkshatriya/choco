package dev.brahmkshatriya.choco.data

import com.fleeksoft.ksoup.Ksoup
import dev.brahmkshatriya.choco.data.Network.Companion.toGetRequest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.net.URLEncoder

class Player4U {
    val client = Network()

    private val mainUrl = "https://player4u.xyz"
    private var _iframeUrl: Result<String>? = null
    suspend fun iframeUrl(): Result<String> {
        _iframeUrl = _iframeUrl ?: runCatching {
            val req = "$mainUrl/swp/jqueryjs.js".toGetRequest()
            val res = client.fetch(req).getOrThrow().bodyAsText().getOrThrow()
            Regex("\"([^\"]+)\"\\s*\\+\\s*myUrl").find(res)!!.groupValues[1]
        }
        return _iframeUrl!!
    }

    suspend fun search(query: String) = runCatching {
        val req = "$mainUrl/embed?key=${
            URLEncoder.encode(query, "UTF-8")
        }".toGetRequest()
        val res = client.fetch(req).getOrThrow().bodyAsText().getOrThrow()
        Ksoup.parse(res).select(".box-inner li a.playbtnx").map {
            val id =
                it.attr("onclick").substringAfter("id=").substringBefore("&").substringBefore("')")
            id to it.text()
        }
    }

    suspend fun sourceStreams(id: String) = runCatching {
        val req = "$mainUrl/swp/?id=$id".toGetRequest()
        val res = client.fetch(req).getOrThrow().bodyAsText().getOrThrow()
        val src = Ksoup.parse(res, iframeUrl().getOrThrow())
            .select("#framesrc").attr("src")
        val srcUrl = "${iframeUrl().getOrThrow()}$src"
        val srcRes = client.fetch(
            srcUrl.toGetRequest(mapOf("referer" to "$mainUrl/"))
        ).getOrThrow().bodyAsText().getOrThrow()
        val links = extractAllLinks(srcRes).sortedBy { it.label != "hls3" }
        val working = findWorkingLink(links)
        working.url.toGetRequest(mapOf("referer" to "$mainUrl/"))
    }

    suspend fun findWorkingLink(list: List<LinkResult>): LinkResult {
        for (link in list) {
            val res = client.fetch(
                Network.Request(
                    link.url,
                    mapOf("referer" to listOf("$mainUrl/")),
                    Network.Method.HEAD
                )
            )
            if (res.getOrNull()?.isSuccessful == true) return link
        }
        throw Exception("No working link found")
    }

    data class LinkResult(val url: String, val label: String?)

    fun extractAllLinks(obf: String): List<LinkResult> {
        fun unpackPacker(text: String): String? {
            val packerPattern = Regex(
                """eval\(function\(p,\s*a,\s*c,\s*k,\s*e,\s*d\)\s*\{[\s\S]+?}\s*\(\s*'([\s\S]*?)'\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*'([\s\S]*?)'\.split\('\|'\)\s*\)"""
            )
            val match = packerPattern.find(text) ?: return null

            var unpacked = match.groupValues[1]
            val radix = match.groupValues[2].toInt()
            val count = match.groupValues[3].toInt()
            val dictionary = match.groupValues[4].split("|")

            for (i in count - 1 downTo 0) {
                if (i < dictionary.size && dictionary[i].isNotEmpty()) {
                    val replacement = Regex("\\b" + i.toString(radix) + "\\b")
                    unpacked = replacement.replace(unpacked, dictionary[i])
                }
            }
            return unpacked
        }

        fun extractBalanced(str: String, startIdx: Int): String? {
            var depth = 0
            var inString = false
            var stringChar = ' '
            var escaped = false

            for (i in startIdx until str.length) {
                val ch = str[i]
                if (inString) {
                    when {
                        escaped -> escaped = false
                        ch == '\\' -> escaped = true
                        ch == stringChar -> inString = false
                    }
                } else {
                    when (ch) {
                        '"', '\'' -> {
                            inString = true; stringChar = ch
                        }

                        '{', '[' -> depth++
                        '}', ']' -> {
                            depth--
                            if (depth == 0) return str.substring(startIdx, i + 1)
                        }
                    }
                }
            }
            return null
        }

        fun toJSON(text: String): String = text
            .replace(Regex("([,{\\[])\\s*([A-Za-z0-9_$-]+)\\s*:"), "$1\"$2\":")
            .replace(Regex("'([^'\\\\]*(?:\\\\.[^'\\\\]*)*)'"), "\"$1\"")
            .replace(Regex(",(\\s*[}\\]])"), "$1")

        val results = mutableListOf<LinkResult>()
        val seen = mutableSetOf<String>()

        fun pushResult(url: String?, label: String?) {
            if (url.isNullOrBlank()) return
            val key = "$url||${label.orEmpty()}"
            if (seen.add(key)) {
                results.add(LinkResult(url, label))
            }
        }

        val urlPattern = Regex("(https?://|q://|\\.m3u8)", RegexOption.IGNORE_CASE)
        val deobfuscated = unpackPacker(obf) ?: obf
        val found = mutableMapOf<String, JsonElement>()

        Regex("""([A-Za-z_$][\w$]*)\s*=\s*\{""")
            .findAll(deobfuscated)
            .forEach { match ->
                val startIdx = deobfuscated.indexOf('{', match.range.first)
                val extracted = extractBalanced(deobfuscated, startIdx) ?: return@forEach

                if (urlPattern.containsMatchIn(extracted)) {
                    val key = match.groupValues[1]
                    val parsed = runCatching { Json.parseToJsonElement(toJSON(extracted)) }
                        .getOrElse { JsonPrimitive(extracted) }
                    found[key] = parsed
                }
            }

        fun walkJson(element: JsonElement, path: List<String>) {
            when (element) {
                is JsonPrimitive -> {
                    val value = element.contentOrNull ?: return
                    if (urlPattern.containsMatchIn(value)) {
                        pushResult(value, path.lastOrNull() ?: "asset")
                    }
                }

                is JsonArray -> element.forEachIndexed { i, child ->
                    walkJson(
                        child,
                        path + i.toString()
                    )
                }

                is JsonObject -> element.forEach { (k, v) -> walkJson(v, path + k) }
            }
        }

        for (info in found.values) {
            when (info) {
                is JsonObject, is JsonArray -> walkJson(info, emptyList())
                is JsonPrimitive -> {
                    Regex("""https?://[^"]+""")
                        .findAll(info.content)
                        .forEach { pushResult(it.value, "raw") }
                }
            }
        }

        return results
    }

}