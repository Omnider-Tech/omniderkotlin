package com.omnider.resource

import com.omnider.http.HttpClient

/** @see omniderrest/routes/departmentRoutes.js */
class Departments(private val http: HttpClient) {
    fun list(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val query = linkedMapOf<String, Any?>()
        if (params.containsKey("page") && params["page"] != null) query["page"] = params["page"]
        return http.get("/departments", query)
    }
}