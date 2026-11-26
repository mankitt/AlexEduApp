package com.example.alexeduapp.practice

import com.example.alexeduapp.database.PracticeAttempt
import com.example.alexeduapp.database.PracticeDao

class PracticeRepository(private val dao: PracticeDao) {
    val attempts = dao.observeAll()

    suspend fun record(id: String, difficulty: Difficulty, correct: Int) {
        require(correct in 0..PracticeRound.QUESTION_COUNT)
        dao.insert(PracticeAttempt(id, difficulty.name, correct, PracticeRound.QUESTION_COUNT, System.currentTimeMillis()))
    }

    suspend fun delete(id: String) = dao.delete(id)

    suspend fun clear() = dao.clear()
}
