package com.example.alexeduapp.reading

import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ReadingRepositoryTest {
    @Test
    fun serverErrorIsReportedAsAnIoFailure() {
        val repository = repositoryWith(Response.error(503, "".toResponseBody()))

        val failure = assertThrows(IOException::class.java) {
            runBlocking { repository.fetchIntroduction() }
        }

        assertEquals("Unexpected HTTP status 503", failure.message)
    }

    @Test
    fun successfulResponseWithoutABodyIsReportedAsAnIoFailure() {
        val repository = repositoryWith(Response.success(null))

        val failure = assertThrows(IOException::class.java) {
            runBlocking { repository.fetchIntroduction() }
        }

        assertEquals("Missing article response", failure.message)
    }

    private fun repositoryWith(response: Response<String>): ReadingRepository =
        ReadingRepository(object : ReadingApi {
            override suspend fun fetchIntroduction(): Response<String> = response
        })
}
