package com.omnider

import com.omnider.error.OmniderException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class OAuthTest {
    private val rfcVerifier = "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"
    private val rfcChallenge = "E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM"

    private fun client(server: MockWebServer): OmniderClient {
        val baseUri = server.url("/").toString().trimEnd('/')
        return OmniderClient("", baseUri)
    }

    @Test
    fun createAuthorizationUrlBuildsPkceS256Link() {
        val server = MockWebServer()
        server.start()
        try {
            val client = client(server)
            val result = client.oauth.createAuthorizationUrl(
                mapOf(
                    "client_id" to "omnider-mcp",
                    "redirect_uri" to "https://app.example.com/oauth/callback",
                    "scope" to listOf("contacts:list", "messages:send"),
                    "state" to "demo-state",
                    "code_verifier" to rfcVerifier,
                ),
            )
            assertEquals(rfcVerifier, result["code_verifier"])
            assertEquals(rfcChallenge, result["code_challenge"])
            assertEquals("demo-state", result["state"])

            val uri = URI(result["url"].toString())
            assertEquals("/oauth/authorize", uri.path)
            val query = parseQuery(uri.rawQuery)
            assertEquals("code", query["response_type"])
            assertEquals("omnider-mcp", query["client_id"])
            assertEquals("https://app.example.com/oauth/callback", query["redirect_uri"])
            assertEquals("contacts:list messages:send", query["scope"])
            assertEquals(rfcChallenge, query["code_challenge"])
            assertEquals("S256", query["code_challenge_method"])
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun createAuthorizationUrlRequiresClientId() {
        val server = MockWebServer()
        server.start()
        try {
            val client = client(server)
            assertFailsWith<OmniderException> {
                client.oauth.createAuthorizationUrl(
                    mapOf(
                        "client_id" to "",
                        "redirect_uri" to "https://app.example.com/cb",
                    ),
                )
            }
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun exchangeCodePostsWithoutAuthHeaders() {
        val server = MockWebServer()
        server.enqueue(
            MockResponse()
                .setBody("""{"access_token":"access-1"}""")
                .addHeader("Content-Type", "application/json"),
        )
        server.start()
        try {
            val client = client(server)
            val res = client.oauth.exchangeCode(
                mapOf(
                    "code" to "auth-code",
                    "redirect_uri" to "https://app.example.com/oauth/callback",
                    "client_id" to "omnider-mcp",
                    "code_verifier" to rfcVerifier,
                ),
            )
            assertEquals("access-1", res["access_token"])
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/oauth/token", request.path)
            assertEquals(null, request.getHeader("Authorization"))
            assertEquals(null, request.getHeader("X-API-Token"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun allowsEmptyApiKeyForOAuthBootstrap() {
        val client = OmniderClient("")
        assertEquals("", client.apiKey)
        assertNotNull(client.oauth)
    }

    private fun parseQuery(rawQuery: String?): Map<String, String> {
        if (rawQuery.isNullOrEmpty()) return emptyMap()
        return rawQuery.split("&").mapNotNull { part ->
            val eq = part.indexOf('=')
            if (eq < 0) return@mapNotNull null
            val key = URLDecoder.decode(part.substring(0, eq), StandardCharsets.UTF_8)
            val value = URLDecoder.decode(part.substring(eq + 1), StandardCharsets.UTF_8)
            key to value
        }.toMap()
    }
}