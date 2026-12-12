package com.omnider.resource

import com.omnider.http.HttpClient

/** @see omniderrest/routes/campaignRoutes.js */
class Campaigns(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "search", "channel_id", "status")) {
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
        return http.get("/campaigns", query)
    }
}
