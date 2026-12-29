package com.revivelabs.caspianbrowser.settings

import android.net.Uri

enum class SearchEngine(
    val displayName: String,
    private val searchEndpoint: String
) {
    GOOGLE("Google", "https://www.google.com/search?q="),
    BING("Bing", "https://www.bing.com/search?q="),
    DUCKDUCKGO("DuckDuckGo", "https://duckduckgo.com/?q="),
    BRAVE("Brave Search", "https://search.brave.com/search?q=");

    fun buildSearchUrl(query: String): String =
        searchEndpoint + Uri.encode(query)
}
