package com.example.alexeduapp.practice

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeRoundTest {
    @Test
    fun roundsContainFiveDistinctQuestionsAtTheChosenDifficulty() {
        for (difficulty in Difficulty.entries) {
            for (seed in 0..30) {
                val questions = PracticeRound.questions(difficulty, seed)
                assertEquals(PracticeRound.QUESTION_COUNT, questions.size)
                assertEquals(questions.size, questions.map { it.left to it.right }.distinct().size)
                for (question in questions) {
                    assertTrue(question.left in difficulty.factors)
                    assertTrue(question.right in difficulty.factors)
                    assertEquals(4, question.options.distinct().size)
                    assertEquals(1, question.options.count { it == question.answer })
                    assertTrue(question.options.all { it > 0 })
                }
            }
        }
    }

    @Test
    fun sameSeedRestoresTheQuestionsAndAnswerOrder() {
        assertEquals(
            PracticeRound.questions(Difficulty.CHALLENGE, 17),
            PracticeRound.questions(Difficulty.CHALLENGE, 17)
        )
    }

    @Test
    fun scoringCountsOnlyCorrectSubmittedAnswers() {
        val questions = PracticeRound.questions(Difficulty.STARTER, 7)
        val answers = questions.mapIndexed { index, question ->
            if (index % 2 == 0) question.answer else question.options.first { it != question.answer }
        }
        assertEquals(3, PracticeRound.score(questions, answers))
        assertEquals(1, PracticeRound.score(questions, answers.take(2)))
        assertEquals(0, PracticeRound.score(questions, emptyList()))
    }
}
