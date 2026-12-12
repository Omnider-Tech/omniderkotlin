package com.omnider.resource

import com.omnider.http.HttpClient

/** @see omniderrest/routes/agentRoutes.js */
class Agents(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        for (key in listOf("page", "department_id")) {
            if (params.containsKey(key) && params[key] != null) query[key] = params[key]
        }
        return http.get("/agents", query)
    }
}