package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/messageRoutes.js */
class Messages(private val http: HttpClient) {
    fun status(id: String): Map<String, Any?> =
        http.get("/messages/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/status")
}
