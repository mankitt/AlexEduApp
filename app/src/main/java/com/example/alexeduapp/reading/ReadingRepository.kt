package com.example.alexeduapp.reading

import okhttp3.OkHttpClient
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.scalars.ScalarsConverterFactory
import retrofit2.http.GET
import retrofit2.http.Headers
import java.io.IOException
import java.util.concurrent.TimeUnit

private const val WIKIPEDIA_BASE_URL = "https://simple.wikipedia.org/"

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

internal interface ReadingApi {
    @Headers(
        "Accept: application/json",
        "User-Agent: AlexEduApp/1.0 (https://github.com/mankitt/AlexEduApp)"
    )
    @GET(
        "w/api.php?action=query&prop=extracts&exintro=1&explaintext=1" +
            "&exsentences=2&redirects=1&titles=Multiplication&format=json&formatversion=2"
    )
    suspend fun fetchIntroduction(): Response<String>
}

internal fun createReadingApi(): ReadingApi {
    val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(5, TimeUnit.SECONDS)
        .followRedirects(false)
        .build()

    return Retrofit.Builder()
        .baseUrl(WIKIPEDIA_BASE_URL)
        .client(client)
        .addConverterFactory(ScalarsConverterFactory.create())
        .build()
        .create(ReadingApi::class.java)
}

class ReadingRepository internal constructor(private val api: ReadingApi = createReadingApi()) {
    suspend fun fetchIntroduction(): String {
        val response = api.fetchIntroduction()
        if (!response.isSuccessful) {
            response.errorBody()?.close()
            throw IOException("Unexpected HTTP status ${response.code()}")
        }

        val body = response.body() ?: throw IOException("Missing article response")
        val extract = JSONObject(body).getJSONObject("query").getJSONArray("pages")
            .getJSONObject(0).getString("extract")

        return formatReadingExtract(extract).ifBlank { throw IOException("Empty article extract") }
    }

    companion object {
        const val ARTICLE_URL = "${WIKIPEDIA_BASE_URL}wiki/Multiplication"
    }
}
