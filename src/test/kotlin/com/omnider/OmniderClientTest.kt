package com.omnider

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class OmniderClientTest {
    @Test
    fun constructsWithApiKey() {
        val client = OmniderClient("od_test_key")
        assertEquals("od_test_key", client.apiKey)
        assertEquals(OmniderClient.DEFAULT_BASE_URI, client.baseUri)
        assertNotNull(client.contacts)
    }

    @Test
    fun allowsEmptyApiKeyForOAuthBootstrap() {
        val client = OmniderClient("")
        assertEquals("", client.apiKey)
        assertNotNull(client.oauth)
    }
}
