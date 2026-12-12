package com.omnider

import com.omnider.http.HttpClient
import com.omnider.resource.Agents
import com.omnider.resource.Appointments
import com.omnider.resource.Calls
import com.omnider.resource.Campaigns
import com.omnider.resource.Channels
import com.omnider.resource.Contacts
import com.omnider.resource.Conversations
import com.omnider.resource.Departments
import com.omnider.resource.Emails
import com.omnider.resource.Labels
import com.omnider.resource.Messages
import com.omnider.resource.OAuth
import com.omnider.resource.Templates
import com.omnider.resource.WhatsappTemplates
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
    val labels: Labels
    val departments: Departments
    val agents: Agents
    val templates: Templates
    val whatsappTemplates: WhatsappTemplates
    val campaigns: Campaigns
    val channels: Channels
    val appointments: Appointments
    val calls: Calls
    val messages: Messages
    val emails: Emails
    val conversations: Conversations

    init {
        this.apiKey = apiKey
        this.baseUri = baseUri.trimEnd('/')
        val http = HttpClient(this.baseUri, apiKey, httpClient)
        this.contacts = Contacts(http)
        this.oauth = OAuth(http)
        this.labels = Labels(http)
        this.departments = Departments(http)
        this.agents = Agents(http)
        this.templates = Templates(http)
        this.whatsappTemplates = WhatsappTemplates(http)
        this.campaigns = Campaigns(http)
        this.channels = Channels(http)
        this.appointments = Appointments(http)
        this.calls = Calls(http)
        this.messages = Messages(http)
        this.emails = Emails(http)
        this.conversations = Conversations(http)
    }

    companion object {
        const val DEFAULT_BASE_URI: String = "https://rest.omnider.com"
    }
}
