package com.omnider.resource

import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/** @see omniderrest/routes/channelRoutes.js */
class Channels(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "platform")) {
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
        return http.get("/channels", query)
    }

    fun connection(id: String): Map<String, Any?> =
        http.get("/channels/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/connection")

    fun ai(id: String): Map<String, Any?> = http.get(aiPath(id))

    fun updateAi(id: String, body: Map<String, Any?>): Map<String, Any?> = http.patch(aiPath(id), body)

    fun persona(id: String): Map<String, Any?> = http.get(personaPath(id))

    fun updatePersona(id: String, body: Map<String, Any?>): Map<String, Any?> =
        http.patch(personaPath(id), body)

    fun autoLabel(id: String): Map<String, Any?> = http.get(autoLabelPath(id))

    fun updateAutoLabel(id: String, body: Map<String, Any?>): Map<String, Any?> =
        http.patch(autoLabelPath(id), body)

    fun sessionReminder(id: String): Map<String, Any?> = http.get(sessionReminderPath(id))

    fun updateSessionReminder(id: String, body: Map<String, Any?>): Map<String, Any?> =
        http.patch(sessionReminderPath(id), body)

    private fun aiPath(id: String) = "/channels/${URLEncoder.encode(id, StandardCharsets.UTF_8)}/ai"

    private fun personaPath(id: String) = "${aiPath(id)}/persona"

    private fun autoLabelPath(id: String) = "${aiPath(id)}/auto-label"

    private fun sessionReminderPath(id: String) = "${aiPath(id)}/session-reminder"
}
