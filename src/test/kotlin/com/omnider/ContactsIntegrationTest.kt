package com.omnider

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.jupiter.api.Assumptions.assumeTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.TestInstance

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ContactsIntegrationTest {
    @BeforeAll
    fun loadEnv() {
        val env = Path.of(".env")
        if (!Files.isRegularFile(env)) return
        Files.readAllLines(env).forEach { raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#") || !line.contains("=")) return@forEach
            val i = line.indexOf('=')
            val key = line.substring(0, i).trim()
            var value = line.substring(i + 1).trim()
            if ((value.startsWith("\"") && value.endsWith("\"")) ||
                (value.startsWith("'") && value.endsWith("'"))
            ) {
                value = value.substring(1, value.length - 1)
            }
            if (key.isNotEmpty() && System.getenv(key) == null) {
                System.setProperty(key, value)
            }
        }
    }

    private fun env(key: String): String =
        System.getenv(key)?.takeIf { it.isNotEmpty() } ?: System.getProperty(key, "")

    @Test
    fun listContactsLive() {
        val token = env("OMNIDER_API_TOKEN")
        val base = env("OMNIDER_BASE_URI")
        assumeTrue(
            token.isNotEmpty() && base.isNotEmpty(),
            "Set OMNIDER_BASE_URI and OMNIDER_API_TOKEN in .env (see .env.example).",
        )

        val client = OmniderClient(token, base)
        val response = client.contacts.list(mapOf("page" to 1))
        assertTrue(response["success"] == true)
        assertTrue(response["data"] is List<*>)
    }
}
