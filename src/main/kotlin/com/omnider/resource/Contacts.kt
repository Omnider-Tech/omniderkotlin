package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** Contacts resource — mirrors omniderrest /contacts routes. */
class Contacts(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "search", "channel_id", "platform")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/contacts", query)
    }

    fun find(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("phone", "whatsapp", "email")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/contacts/find", query)
    }

    fun retrieve(id: String): Map<String, Any?> =
        http.get("/contacts/${URLEncoder.encode(id, StandardCharsets.UTF_8)}")

    fun create(body: Map<String, Any?>): Map<String, Any?> = http.post("/contacts", body)

    fun capture(body: Map<String, Any?>): Map<String, Any?> = http.post("/contacts/capture", body)

    fun update(id: String, body: Map<String, Any?>): Map<String, Any?> =
        http.put("/contacts/${URLEncoder.encode(id, StandardCharsets.UTF_8)}", body)

    fun upsert(body: Map<String, Any?>): Map<String, Any?> = http.put("/contacts/update", body)
}
