package com.omnider.http

import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.omnider.error.ApiException
import com.omnider.error.OmniderException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.TimeUnit

class HttpClient(
    baseUri: String,
    private val apiKey: String,
    client: OkHttpClient? = null,
) {
    val baseUri = baseUri.trimEnd('/')
    private val client = client ?: OkHttpClient.Builder().callTimeout(30, TimeUnit.SECONDS).build()
    private val gson = Gson()
    private val mapType = object : TypeToken<Map<String, @JvmSuppressWildcards Any>>() {}.type
    private val jsonMedia = "application/json; charset=utf-8".toMediaType()

    fun get(path: String, query: Map<String, Any?>? = null): Map<String, Any?> =
        request("GET", path, query, null, false)

    fun post(path: String, body: Map<String, Any?>? = null): Map<String, Any?> =
        request("POST", path, null, body, false)

    fun postPublic(path: String, body: Map<String, Any?>? = null): Map<String, Any?> =
        request("POST", path, null, body, true)

    fun put(path: String, body: Map<String, Any?>? = null): Map<String, Any?> =
        request("PUT", path, null, body, false)

    fun patch(path: String, body: Map<String, Any?>? = null): Map<String, Any?> =
        request("PATCH", path, null, body, false)

    fun delete(path: String, query: Map<String, Any?>? = null): Map<String, Any?> =
        request("DELETE", path, query, null, false)

    fun request(
        method: String,
        path: String,
        query: Map<String, Any?>?,
        body: Map<String, Any?>?,
        isPublic: Boolean = false,
    ): Map<String, Any?> {
        var uri = "$baseUri/${path.removePrefix("/")}"
        val qs = buildQuery(query)
        if (qs.isNotEmpty()) {
            uri += if (uri.contains("?")) "&$qs" else "?$qs"
        }

        val builder = Request.Builder()
            .url(uri)
            .header("Accept", "application/json")
        if (!isPublic && apiKey.isNotEmpty()) {
            builder.header("Authorization", "Bearer $apiKey")
            builder.header("X-API-Token", apiKey)
        }

        if (body != null) {
            builder.method(method, gson.toJson(body).toRequestBody(jsonMedia))
        } else {
            builder.method(method, null)
        }

        try {
            client.newCall(builder.build()).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                var parsed: Any? = null
                if (raw.isNotEmpty()) {
                    parsed = try {
                        val el = JsonParser.parseString(raw)
                        if (el.isJsonObject) gson.fromJson(el, mapType) else raw
                    } catch (_: RuntimeException) {
                        raw
                    }
                }
                if (!response.isSuccessful) {
                    throw ApiException(messageFromBody(parsed, response.code), response.code, parsed)
                }
                if (parsed == null) return emptyMap()
                if (parsed is String) return mapOf("raw" to parsed)
                @Suppress("UNCHECKED_CAST")
                return parsed as Map<String, Any?>
            }
        } catch (e: ApiException) {
            throw e
        } catch (e: Exception) {
            throw OmniderException(e.message ?: "request failed", e)
        }
    }

    private fun buildQuery(query: Map<String, Any?>?): String {
        if (query.isNullOrEmpty()) return ""
        val parts = mutableListOf<String>()
        for ((key, value) in query) {
            if (value == null) continue
            when (value) {
                is Iterable<*> -> value.forEach { item ->
                    if (item != null) parts += "${enc(key)}=${enc(item.toString())}"
                }
                else -> parts += "${enc(key)}=${enc(value.toString())}"
            }
        }
        return parts.joinToString("&")
    }

    private fun enc(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8)

    private fun messageFromBody(body: Any?, status: Int): String {
        if (body is Map<*, *>) {
            val error = body["error"]
            if (error is String && error.isNotEmpty()) return error
            val message = body["message"]
            if (message is String && message.isNotEmpty()) return message
        }
        if (body is String && body.isNotEmpty()) return body
        return "Omnider API request failed with status $status"
    }
}
