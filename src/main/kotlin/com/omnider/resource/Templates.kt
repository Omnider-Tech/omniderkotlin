package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/templateRoutes.js */
class Templates(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "search", "message_type", "tag")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        if (params.containsKey("is_active") && params["is_active"] != null) {
            val active = params["is_active"]
            query["is_active"] =
                when (active) {
                    is Boolean -> if (active) "true" else "false"
                    else -> active
                }
        }
        return http.get("/templates", query)
    }

    fun retrieve(id: String): Map<String, Any?> =
        http.get("/templates/${URLEncoder.encode(id, StandardCharsets.UTF_8)}")
}