package com.example.alexeduapp.practice

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.alexeduapp.database.PracticeAttempt
import com.example.alexeduapp.database.PracticeDao
import com.example.alexeduapp.ui.theme.AlexEduAppTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

class ProgressScreenTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun deletingAScoreUpdatesTheRoundResult() {
        val showHistory = mutableStateOf(false)
        val repository = PracticeRepository(FakePracticeDao())
        val resultModel = ProgressViewModel(repository)
        val historyModel = ProgressViewModel(repository)

        compose.setContent {
            AlexEduAppTheme {
                if (showHistory.value) {
                    StatisticsScreen(historyModel, onBack = { showHistory.value = false })
                } else {
                    RoundResultScreen(
                        id = "test-round",
                        difficulty = Difficulty.STARTER,
                        correct = 4,
                        progress = resultModel,
                        onHome = {},
                        onProgress = { showHistory.value = true }
                    )
                }
            }
        }

        pressInContent("Save score")
        compose.onNodeWithText("Saved on this device.").assertIsDisplayed()
        pressInContent("View progress")
        compose.onNodeWithText("Starter · 4 / 5").assertIsDisplayed()

        pressInContent("Delete score")
        compose.onNodeWithText("Delete this score?").assertIsDisplayed()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Starter · 4 / 5").assertIsDisplayed()

        pressInContent("Delete score")
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("No saved rounds").assertIsDisplayed()
        compose.onNodeWithText("Back").performClick()
        compose.onNodeWithText("Saved on this device.").assertDoesNotExist()
        compose.onNodeWithText("Save score").assertIsEnabled()
        pressInContent("Save score")
        compose.onNodeWithText("Saved on this device.").assertIsDisplayed()
    }

    private fun pressInContent(label: String) =
        compose.onNodeWithText(label).performScrollTo().performClick()

    private class FakePracticeDao : PracticeDao {
        private val attempts = MutableStateFlow<List<PracticeAttempt>>(emptyList())

        override fun observeAll() = attempts

        override suspend fun insert(attempt: PracticeAttempt) {
            if (attempts.value.none { it.id == attempt.id }) {
                attempts.value = listOf(attempt) + attempts.value
            }
        }

        override suspend fun delete(id: String) {
            attempts.value = attempts.value.filterNot { it.id == id }
        }

        override suspend fun clear() {
            attempts.value = emptyList()
        }
    }
}
