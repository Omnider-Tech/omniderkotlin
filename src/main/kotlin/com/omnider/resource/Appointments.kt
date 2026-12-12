package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/appointmentRoutes.js */
class Appointments(private val http: HttpClient) {
    fun availability(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        if (params.containsKey("date") && params["date"] != null) {
            query["date"] = params["date"]
        }
        return http.get("/appointments/availability", query)
    }

    fun create(body: Map<String, Any?>): Map<String, Any?> =
        http.post("/appointments", body)

    fun retrieve(id: String): Map<String, Any?> =
        http.get("/appointments/${URLEncoder.encode(id, StandardCharsets.UTF_8)}")

    /** PATCH /appointments/:id — defaults to status=cancelled when body is null. */
    fun cancel(id: String, body: Map<String, Any?>? = null): Map<String, Any?> {
        val payload = body ?: mapOf("status" to "cancelled")
        return http.patch(
            "/appointments/${URLEncoder.encode(id, StandardCharsets.UTF_8)}",
            payload,
        )
    }
}
