package com.example.alexeduapp.practice

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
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
    fun feedbackSurvivesRestorationAndTheRoundReturnsTheScore() {
        val restoration = StateRestorationTester(compose)
        val result = mutableStateOf<Int?>(null)
        restoration.setContent {
            AlexEduAppTheme {
                PracticeScreen(Difficulty.STARTER) { _, score -> result.value = score }
            }
        }

        repeat(PracticeRound.QUESTION_COUNT) { index ->
            val question = compose.onNode(hasText(" = ?", substring = true))
                .fetchSemanticsNode().config[SemanticsProperties.Text].single().text
            val (left, right) = question.substringBefore(" =").split(" × ").map(String::toInt)
            compose.onNodeWithText((left * right).toString()).performScrollTo().performClick()
            if (index == 0) restoration.emulateSavedInstanceStateRestore()
            compose.onNodeWithText("Correct!").performScrollTo().assertIsDisplayed()
            val action = if (index == PracticeRound.QUESTION_COUNT - 1) "Finish round" else "Next question"
            compose.onNodeWithText(action).performScrollTo().performClick()
        }

        compose.runOnIdle { assertEquals(5, result.value) }
    }
}
