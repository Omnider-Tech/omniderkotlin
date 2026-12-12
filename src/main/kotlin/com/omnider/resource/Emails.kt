package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/emailRoutes.js */
class Emails(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "channel_id", "contact_id", "status", "search", "platform")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        if (params.containsKey("unread") && params["unread"] != null) {
            val unread = params["unread"]
            query["unread"] =
                when (unread) {
                    is Boolean -> if (unread) "true" else "false"
                    else -> unread
                }
        }
        return http.get("/emails", query)
    }

    fun find(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("contact_id", "email", "channel_id")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/emails/find", query)
    }

    fun messages(id: String, params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        if (params.containsKey("page") && params["page"] != null) query["page"] = params["page"]
        return http.get(
            "/emails/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/messages",
            query,
        )
    }

    fun send(body: Map<String, Any?>): Map<String, Any?> =
        http.post("/emails/send", body)

    fun reply(conversationId: String, body: Map<String, Any?>): Map<String, Any?> =
        http.post(
            "/emails/${URLEncoder.encode(conversationId, StandardCharsets.UTF_8)}/reply",
            body,
        )

    fun status(id: String): Map<String, Any?> =
        http.get("/emails/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/status")
}
