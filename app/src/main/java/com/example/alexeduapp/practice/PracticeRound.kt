package com.example.alexeduapp.practice

import kotlin.random.Random

enum class Difficulty(val label: String, val factors: IntRange) {
    STARTER("Starter", 2..5),
    CHALLENGE("Challenge", 3..12)
}

data class Question(val left: Int, val right: Int, val options: List<Int>) {
    val answer: Int get() = left * right
}

object PracticeRound {
    const val QUESTION_COUNT = 5

    fun questions(difficulty: Difficulty, seed: Int): List<Question> {
        val random = Random(seed)
        val pairs = difficulty.factors.flatMap { left ->
            difficulty.factors.filter { it >= left }.map { right -> left to right }
        }
        return pairs.shuffled(random).take(QUESTION_COUNT).map { (left, right) ->
            val answer = left * right
            val distractors = listOf(answer - left, answer + left, answer - right, answer + right,
                answer - 1, answer + 1).distinct().shuffled(random).take(3)
            Question(left, right, (distractors + answer).shuffled(random))
        }
    }

    fun score(questions: List<Question>, answers: List<Int>): Int =
        questions.zip(answers).count { (question, answer) -> question.answer == answer }
}
