package com.example.alexeduapp.practice

import com.example.alexeduapp.database.PracticeAttempt
import com.example.alexeduapp.database.PracticeDao
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class PracticeRepositoryTest {
    @Test
    fun recordsRoundMetadataAndClearsSavedResults() = runBlocking {
        val dao = FakePracticeDao()
        val repository = PracticeRepository(dao)

        repository.record("round-1", Difficulty.CHALLENGE, 4)
        val attempt = dao.rows.value.single()
        assertEquals("round-1", attempt.id)
        assertEquals("CHALLENGE", attempt.difficulty)
        assertEquals(4, attempt.correct)
        assertEquals(5, attempt.total)
        assertTrue(attempt.completedAt > 0)

        repository.clear()
        assertTrue(dao.rows.value.isEmpty())
    }

    @Test
    fun rejectsInvalidScoresBeforeWriting() = runBlocking {
        val dao = FakePracticeDao()
        val repository = PracticeRepository(dao)
        for (invalid in listOf(-1, 6)) {
            try {
                repository.record("round-1", Difficulty.STARTER, invalid)
                fail("Expected score validation to reject $invalid")
            } catch (_: IllegalArgumentException) {
                assertTrue(dao.rows.value.isEmpty())
            }
        }
    }

    @Test
    fun deletesOnlyTheRequestedRound() = runBlocking {
        val dao = FakePracticeDao()
        val repository = PracticeRepository(dao)
        repository.record("round-1", Difficulty.STARTER, 3)
        repository.record("round-2", Difficulty.CHALLENGE, 4)

        repository.delete("round-1")

        assertEquals(listOf("round-2"), dao.rows.value.map { it.id })
    }

    private class FakePracticeDao : PracticeDao {
        val rows = MutableStateFlow(emptyList<PracticeAttempt>())

        override suspend fun insert(attempt: PracticeAttempt) {
            rows.value = rows.value + attempt
        }

        override fun observeAll() = rows

        override suspend fun delete(id: String) {
            rows.value = rows.value.filterNot { it.id == id }
        }

        override suspend fun clear() {
            rows.value = emptyList()
        }
    }
}
