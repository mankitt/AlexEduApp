package com.example.alexeduapp.practice

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PracticeViewModelTest {
    @Test
    fun rejectsOutOfRangeAnswersAndRequiresConfirmation() {
        val model = PracticeViewModel(Difficulty.STARTER, SavedStateHandle(mapOf("seed" to 42)))
        val question = model.questionAt(0)

        model.select(-1)
        model.checkAnswer()
        assertNull(model.state.value.selection)
        assertNull(model.state.value.checkedAnswer)

        model.select(question.answer)
        assertNull(model.advance())
        assertEquals(0, model.state.value.questionIndex)
        model.checkAnswer()
        assertEquals(question.answer, model.state.value.checkedAnswer)
        assertFalse(model.canRetry(model.state.value))
    }

    @Test
    fun restoredRoundKeepsRetryStateAndScoresOnlyFirstAnswer() {
        val savedState = SavedStateHandle(mapOf("seed" to 42))
        val initial = PracticeViewModel(Difficulty.CHALLENGE, savedState)
        val question = initial.questionAt(0)
        initial.select(question.options.first { it != question.answer })
        initial.checkAnswer()
        assertTrue(initial.canRetry(initial.state.value))
        initial.retry()

        val restored = PracticeViewModel(Difficulty.CHALLENGE, savedState)
        assertEquals(initial.roundId, restored.roundId)
        assertEquals(question, restored.questionAt(0))
        assertTrue(restored.state.value.retried)
        assertNull(restored.state.value.selection)

        repeat(PracticeRound.QUESTION_COUNT) { index ->
            assertEquals(index, restored.state.value.questionIndex)
            restored.select(restored.questionAt(index).answer)
            restored.checkAnswer()
            val score = restored.advance()
            if (index == PracticeRound.QUESTION_COUNT - 1) assertEquals(4, score)
            else assertNull(score)
        }
        assertNull(restored.advance())
    }
}
