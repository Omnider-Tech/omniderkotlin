package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/callRoutes.js */
class Calls(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "limit", "channel_id", "direction", "status", "from", "to")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/calls", query)
    }

    fun retrieve(id: String): Map<String, Any?> =
        http.get("/calls/${URLEncoder.encode(id, StandardCharsets.UTF_8)}")

    fun dial(body: Map<String, Any?>): Map<String, Any?> =
        http.post("/calls/dial", body)
}
