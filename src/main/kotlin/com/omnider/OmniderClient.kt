package com.omnider

import com.omnider.http.HttpClient
import com.omnider.resource.Contacts
import com.omnider.resource.OAuth
import okhttp3.OkHttpClient

/** Omnider REST API client. */
class OmniderClient(
    apiKey: String,
    baseUri: String = DEFAULT_BASE_URI,
    httpClient: OkHttpClient? = null,
) {
    val apiKey: String
    val baseUri: String
    val contacts: Contacts
    val oauth: OAuth

    init {
        this.apiKey = apiKey
        this.baseUri = baseUri.trimEnd('/')
        val http = HttpClient(this.baseUri, apiKey, httpClient)
        this.contacts = Contacts(http)
        this.oauth = OAuth(http)
    }

    companion object {
        const val DEFAULT_BASE_URI: String = "https://rest.omnider.com"
    }
}
