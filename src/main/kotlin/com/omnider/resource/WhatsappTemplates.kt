package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/whatsappTemplateRoutes.js */
class WhatsappTemplates(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("channel_id", "page", "search", "language", "meta_status", "local_status")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/whatsapp-templates", query)
    }

    fun retrieve(id: String): Map<String, Any?> =
        http.get("/whatsapp-templates/${URLEncoder.encode(id, StandardCharsets.UTF_8)}")
}