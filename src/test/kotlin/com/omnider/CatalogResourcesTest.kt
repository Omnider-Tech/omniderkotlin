package com.omnider

import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import kotlin.test.Test
import kotlin.test.assertEquals
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer

class CatalogResourcesTest {
    private fun client(server: MockWebServer): OmniderClient {
        val baseUri = server.url("/").toString().trimEnd('/')
        return OmniderClient("od_test", baseUri)
    }

    private fun okList() = MockResponse()
        .setResponseCode(200)
        .addHeader("Content-Type", "application/json")
        .setBody(
            """{"success":true,"data":[{"id":"x1","name":"A"}],"meta":{"total":1,"page":1,"limit":500,"pages":1}}""",
        )

    private fun parseQuery(query: String?): Map<String, String> {
        if (query.isNullOrEmpty()) return emptyMap()
        return query.split("&").mapNotNull { part ->
            val eq = part.indexOf('=')
            if (eq < 0) return@mapNotNull null
            val key = URLDecoder.decode(part.substring(0, eq), StandardCharsets.UTF_8)
            val value = URLDecoder.decode(part.substring(eq + 1), StandardCharsets.UTF_8)
            key to value
        }.toMap()
    }

    @Test
    fun labelsList() {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(okList())
            val res = client(server).labels.list(mapOf("page" to 2))
            val req = server.takeRequest()
            assertEquals("GET", req.method)
            assertEquals("/labels", req.path!!.substringBefore('?'))
            assertEquals("2", parseQuery(req.requestUrl?.query)["page"])
            @Suppress("UNCHECKED_CAST")
            val data = res["data"] as List<Map<String, Any?>>
            assertEquals("x1", data[0]["id"])
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun templatesListAndRetrieve() {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(okList())
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .addHeader("Content-Type", "application/json")
                    .setBody("""{"success":true,"data":{"id":"t1","title":"Hi"}}"""),
            )
            val client = client(server)
            client.templates.list(
                mapOf(
                    "page" to 1,
                    "search" to "siparis",
                    "message_type" to "text",
                    "is_active" to true,
                    "tag" to "order",
                ),
            )
            val req = server.takeRequest()
            assertEquals("/templates", req.path!!.substringBefore('?'))
            val q = parseQuery(req.requestUrl?.query)
            assertEquals("true", q["is_active"])
            assertEquals("order", q["tag"])

            val detail = client.templates.retrieve("t1")
            val req2 = server.takeRequest()
            assertEquals("/templates/t1", req2.path)
            @Suppress("UNCHECKED_CAST")
            val data = detail["data"] as Map<String, Any?>
            assertEquals("t1", data["id"])
        } finally {
            server.shutdown()
        }
    }
}