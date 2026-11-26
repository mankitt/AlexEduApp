package com.example.alexeduapp.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.alexeduapp.ui.LearningTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoundResultScreen(
    id: String,
    difficulty: Difficulty,
    correct: Int,
    progress: ProgressViewModel,
    onHome: () -> Unit,
    onProgress: () -> Unit
) {
    val status by progress.status.collectAsStateWithLifecycle()
    Scaffold(topBar = { LearningTopBar("Round complete", onHome) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("$correct out of ${PracticeRound.QUESTION_COUNT} correct", style = MaterialTheme.typography.headlineMedium)
            Text("This score counts correct answers on the first try. You can save it on this device.")
            when (status) {
                ProgressViewModel.Operation.WORKING -> Text("Saving…")
                ProgressViewModel.Operation.DONE -> Text("Saved on this device.")
                ProgressViewModel.Operation.FAILED -> Text("Could not save. Please try again.")
                ProgressViewModel.Operation.IDLE -> Unit
            }
            Button(
                enabled = status != ProgressViewModel.Operation.WORKING && status != ProgressViewModel.Operation.DONE,
                onClick = { progress.save(id, difficulty, correct) }
            ) { Text("Save score") }
            OutlinedButton(onClick = onProgress) { Text("View progress") }
            TextButton(onClick = onHome) { Text("Back to home") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(progress: ProgressViewModel, onBack: () -> Unit) {
    val attempts by progress.attempts.collectAsStateWithLifecycle(initialValue = emptyList())
    val status by progress.status.collectAsStateWithLifecycle()
    var confirm by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { LearningTopBar("Your progress", onBack) }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Saved on this device", style = MaterialTheme.typography.headlineSmall)
                Text("Saved rounds: ${attempts.size}")
                Text("Correct answers: ${attempts.sumOf { it.correct }} / ${attempts.sumOf { it.total }}")
                if (attempts.isEmpty()) Text("Save a score after a round to see it here.")
                if (status == ProgressViewModel.Operation.FAILED) Text("Could not clear scores. Please try again.")
            }
            items(attempts, key = { it.id }) { attempt ->
                val difficulty = Difficulty.valueOf(attempt.difficulty)
                Text(
                    "${difficulty.label} · ${attempt.correct} / ${attempt.total}\n" +
                        DateFormat.getDateTimeInstance().format(Date(attempt.completedAt)),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (attempts.isNotEmpty()) item {
                OutlinedButton(
                    enabled = status != ProgressViewModel.Operation.WORKING,
                    onClick = { confirm = true }
                ) { Text("Clear saved scores") }
            }
        }
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Clear saved scores?") },
            text = { Text("This deletes every saved practice score on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    confirm = false
                    progress.clear()
                }) { Text("Clear scores") }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text("Cancel") } }
        )
    }
}
