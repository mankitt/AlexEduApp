package com.example.alexeduapp.reading

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.URI
import javax.net.ssl.HttpsURLConnection

private val extractWhitespace = Regex("""[\s\p{Z}]+""")
private val timesMarkup = Regex("""(?:× *)?\{\\displaystyle +\\times *\}""")
private val dotMarkup = Regex("""(?:[·⋅] *)?\{\\displaystyle +\\cdot *\}""")
private val spaceBeforePunctuation = Regex(""" +([.,;:!?])""")

// TextExtracts can include both a rendered operator and its TeX source.
internal fun formatReadingExtract(extract: String): String = extract
    .replace(extractWhitespace, " ")
    .replace(timesMarkup, "×")
    .replace(dotMarkup, "·")
    .replace(spaceBeforePunctuation) { it.groupValues[1] }
    .trim()

class ReadingRepository {
    suspend fun fetchIntroduction(): String = withContext(Dispatchers.IO) {
        val endpoint = "$ORIGIN/w/api.php?action=query&prop=extracts&exintro=1&explaintext=1" +
            "&exsentences=2&redirects=1&titles=Multiplication&format=json&formatversion=2"
        val connection = URI.create(endpoint).toURL().openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("User-Agent", "AlexEduApp/1.0 (https://github.com/mankitt/AlexEduApp)")
            connection.setRequestProperty("Accept", "application/json")
            if (connection.responseCode != HttpsURLConnection.HTTP_OK) {
                throw IOException("Unexpected HTTP status ${connection.responseCode}")
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val extract = JSONObject(body).getJSONObject("query").getJSONArray("pages")
                .getJSONObject(0).getString("extract")
            formatReadingExtract(extract).ifBlank { throw IOException("Empty article extract") }
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val ORIGIN = "https://simple.wikipedia.org"
        const val ARTICLE_URL = "$ORIGIN/wiki/Multiplication"
    }
}
