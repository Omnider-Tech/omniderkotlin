package com.omnider.resource

import com.omnider.error.OmniderException
import com.omnider.http.HttpClient
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/** OAuth 2.1 Authorization Code + PKCE (S256). */
class OAuth(private val http: HttpClient) {
    fun createAuthorizationUrl(params: Map<String, Any?> = emptyMap()): Map<String, Any?> {
        val clientId = params["client_id"]?.toString()?.trim().orEmpty()
        val redirectUri = params["redirect_uri"]?.toString()?.trim().orEmpty()
        if (clientId.isEmpty()) throw OmniderException("client_id is required.")
        if (redirectUri.isEmpty()) throw OmniderException("redirect_uri is required.")

        val state = params["state"]?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
            ?: randomUrlSafe(32)
        val verifier = params["code_verifier"]?.toString()?.trim().takeUnless { it.isNullOrEmpty() }
            ?: randomUrlSafe(64)
        assertValidCodeVerifier(verifier)
        val challenge = codeChallengeS256(verifier)

        val query = linkedMapOf(
            "response_type" to "code",
            "client_id" to clientId,
            "redirect_uri" to redirectUri,
            "state" to state,
            "code_challenge" to challenge,
            "code_challenge_method" to "S256",
        )
        if (params.containsKey("scope") && params["scope"] != null && params["scope"] != "") {
            query["scope"] = normalizeScope(params["scope"]!!)
        }

        val url = "${http.baseUri}/oauth/authorize?${buildQuery(query)}"
        return mapOf(
            "url" to url,
            "state" to state,
            "code_verifier" to verifier,
            "code_challenge" to challenge,
        )
    }

    fun exchangeCode(params: Map<String, Any?>): Map<String, Any?> {
        val code = params["code"]?.toString()?.trim().orEmpty()
        val redirectUri = params["redirect_uri"]?.toString()?.trim().orEmpty()
        val clientId = params["client_id"]?.toString()?.trim().orEmpty()
        val verifier = params["code_verifier"]?.toString().orEmpty()
        if (code.isEmpty() || redirectUri.isEmpty() || clientId.isEmpty() || verifier.isEmpty()) {
            throw OmniderException(
                "code, redirect_uri, client_id, and code_verifier are required.",
            )
        }
        return http.postPublic(
            "/oauth/token",
            mapOf(
                "grant_type" to "authorization_code",
                "code" to code,
                "redirect_uri" to redirectUri,
                "client_id" to clientId,
                "code_verifier" to verifier,
            ),
        )
    }

    fun refresh(params: Map<String, Any?>): Map<String, Any?> {
        val refreshToken = params["refresh_token"]?.toString()?.trim().orEmpty()
        val clientId = params["client_id"]?.toString()?.trim().orEmpty()
        if (refreshToken.isEmpty() || clientId.isEmpty()) {
            throw OmniderException("refresh_token and client_id are required.")
        }
        return http.postPublic(
            "/oauth/token",
            mapOf(
                "grant_type" to "refresh_token",
                "refresh_token" to refreshToken,
                "client_id" to clientId,
            ),
        )
    }

    private fun normalizeScope(scope: Any): String =
        when (scope) {
            is Iterable<*> -> scope.mapNotNull { it?.toString()?.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" ")
            else -> scope.toString().trim()
        }

    private fun assertValidCodeVerifier(verifier: String) {
        if (verifier.length !in 43..128 ||
            !verifier.all { it in VERIFIER_ALPHABET }
        ) {
            throw OmniderException(
                "code_verifier must be 43–128 characters from [A-Za-z0-9-._~].",
            )
        }
    }

    private fun codeChallengeS256(verifier: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(verifier.toByteArray(StandardCharsets.US_ASCII))
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hash)
    }

    private fun randomUrlSafe(length: Int): String {
        val random = SecureRandom()
        return buildString(length) {
            repeat(length) {
                append(VERIFIER_ALPHABET[random.nextInt(VERIFIER_ALPHABET.length)])
            }
        }
    }

    private fun buildQuery(query: Map<String, String>): String =
        query.entries.joinToString("&") { (key, value) ->
            "${rawUrlEncode(key)}=${rawUrlEncode(value)}"
        }

    private fun rawUrlEncode(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8)
            .replace("+", "%20")
            .replace("*", "%2A")
            .replace("%7E", "~")

    companion object {
        private const val VERIFIER_ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~"
    }
}