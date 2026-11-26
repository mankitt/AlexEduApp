package com.example.alexeduapp.practice

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.alexeduapp.ui.theme.AlexEduAppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PracticeScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun selectionCanChangeAndSurvivesRestorationBeforeChecking() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            AlexEduAppTheme { PracticeScreen(Difficulty.STARTER) { _, _ -> } }
        }
        val (left, right) = factors()
        compose.onNodeWithText("Check answer").assertIsNotEnabled()
        chooseWrong(left * right)
        choose(left * right)
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText((left * right).toString()).assertIsSelected()
        compose.onNodeWithText("Correct!").assertDoesNotExist()
        press("Check answer")
        compose.onNodeWithText("Correct!").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun retryGivesFeedbackAndKeepsTheFirstAttemptScore() {
        var result: Int? = null
        compose.setContent {
            AlexEduAppTheme { PracticeScreen(Difficulty.STARTER) { _, score -> result = score } }
        }
        repeat(PracticeRound.QUESTION_COUNT) { index ->
            val (left, right) = factors()
            if (index == 0) {
                chooseWrong(left * right)
                press("Check answer")
                press("Try again")
            }

            choose(left * right)
            press("Check answer")
            compose.onNodeWithText("Correct!").performScrollTo().assertIsDisplayed()
            press(if (index == PracticeRound.QUESTION_COUNT - 1) "Finish round" else "Next question")
        }
        compose.runOnIdle { assertEquals(4, result) }
    }

    private fun chooseWrong(correct: Int) {
        compose.onAllNodes(!hasText(correct.toString()) and optionMatcher())[0]
            .performScrollTo().performClick()
    }

    private fun optionMatcher() = androidx.compose.ui.test.SemanticsMatcher("numeric selectable answer") { node ->
        node.config.contains(SemanticsProperties.Selected) &&
            node.config.getOrElse(SemanticsProperties.Text) { emptyList() }.any { it.text.toIntOrNull() != null }
    }

    private fun factors(): List<Int> {
        val question = compose.onNode(hasText(" = ?", substring = true))
            .fetchSemanticsNode().config[SemanticsProperties.Text].single().text
        return question.substringBefore(" =").split(" × ").map(String::toInt)
    }

    private fun choose(answer: Int) = press(answer.toString())

    private fun press(label: String) = compose.onNodeWithText(label).performScrollTo().performClick()
}
