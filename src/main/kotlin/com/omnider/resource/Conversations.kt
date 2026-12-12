package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/conversationRoutes.js */
class Conversations(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "channel_id", "contact_id", "platform", "status", "search")) {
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
        return http.get("/conversations", query)
    }

    fun find(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("contact_id", "phone", "channel_id")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/conversations/find", query)
    }

    fun messages(id: String, params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        if (params.containsKey("page") && params["page"] != null) query["page"] = params["page"]
        return http.get(
            "/conversations/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/messages",
            query,
        )
    }

    fun send(body: Map<String, Any?>): Map<String, Any?> =
        http.post("/conversations/send", body)

    fun assign(id: String, body: Map<String, Any?>): Map<String, Any?> =
        http.patch("/conversations/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/assign", body)

    fun close(id: String): Map<String, Any?> =
        http.patch("/conversations/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/close")

    fun reopen(id: String): Map<String, Any?> =
        http.patch("/conversations/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/reopen")

    fun addLabel(id: String, labelId: String): Map<String, Any?> =
        http.put(
            "/conversations/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/labels/${URLEncoder.encode(labelId, StandardCharsets.UTF_8)}",
        )

    fun removeLabel(id: String, labelId: String): Map<String, Any?> =
        http.delete(
            "/conversations/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/labels/${URLEncoder.encode(labelId, StandardCharsets.UTF_8)}",
        )
}
