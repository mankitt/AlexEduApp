package com.example.alexeduapp.practice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import kotlin.random.Random

class PracticeViewModel(
    val difficulty: Difficulty,
    private val savedState: SavedStateHandle
) : ViewModel() {
    val roundId = savedState.get<String>("roundId") ?: UUID.randomUUID().toString().also {
        savedState["roundId"] = it
    }
    // Restore the seed so a recreated round shows the same questions and answer order.
    private val seed = savedState.get<Int>("seed") ?: Random.nextInt().also {
        savedState["seed"] = it
    }
    private val questions = PracticeRound.questions(difficulty, seed)
    private var answers = savedState.get<IntArray>("answers") ?: intArrayOf()
    private val round = MutableStateFlow(
        PracticeState(
            questionIndex = answers.size,
            selection = savedState["selection"],
            firstAnswer = savedState["firstAnswer"],
            checkedAnswer = savedState["checkedAnswer"],
            retried = savedState["retried"] ?: false
        )
    )
    val state = round.asStateFlow()
    private var finished = false

    fun questionAt(index: Int): Question = questions[index]

    fun select(answer: Int) {
        val current = round.value
        if (current.checkedAnswer == null && answer in questionAt(current.questionIndex).options) {
            update(current.copy(selection = answer))
        }
    }

    fun checkAnswer() {
        val current = round.value
        val selected = current.selection ?: return
        if (current.checkedAnswer == null) {
            update(current.copy(firstAnswer = current.firstAnswer ?: selected, checkedAnswer = selected))
        }
    }

    fun canRetry(current: PracticeState): Boolean =
        current.checkedAnswer != null && current.checkedAnswer != questionAt(current.questionIndex).answer &&
            !current.retried

    fun retry() {
        val current = round.value
        if (canRetry(current)) {
            update(current.copy(selection = null, checkedAnswer = null, retried = true))
        }
    }

    // A retry changes the feedback. The first confirmed answer determines the score.
    fun advance(): Int? {
        val current = round.value
        if (finished || current.checkedAnswer == null) return null
        val submitted = answers + requireNotNull(current.firstAnswer)
        if (current.questionIndex == questions.lastIndex) {
            finished = true
            return PracticeRound.score(questions, submitted.toList())
        }
        answers = submitted
        savedState["answers"] = answers
        update(PracticeState(questionIndex = answers.size))
        return null
    }

    private fun update(next: PracticeState) {
        savedState["selection"] = next.selection
        savedState["firstAnswer"] = next.firstAnswer
        savedState["checkedAnswer"] = next.checkedAnswer
        savedState["retried"] = next.retried
        round.value = next
    }
}

data class PracticeState(
    val questionIndex: Int = 0,
    val selection: Int? = null,
    val firstAnswer: Int? = null,
    val checkedAnswer: Int? = null,
    val retried: Boolean = false
)
