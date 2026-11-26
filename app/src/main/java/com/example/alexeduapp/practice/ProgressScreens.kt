package com.example.alexeduapp.practice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alexeduapp.database.PracticeAttempt
import com.example.alexeduapp.ui.LearningTopBar
import java.text.DateFormat
import java.util.Date

@Composable
fun RoundResultScreen(
    id: String,
    difficulty: Difficulty,
    correct: Int,
    progress: ProgressViewModel,
    onHome: () -> Unit,
    onProgress: () -> Unit
) {
    val attempts by progress.attempts.collectAsStateWithLifecycle(initialValue = null)
    val status by progress.status.collectAsStateWithLifecycle()
    // Room owns the saved state, including changes made from the progress screen.
    val isSaved = attempts?.any { it.id == id } == true
    val isSaving = status == ProgressViewModel.Operation.WORKING

    Scaffold(topBar = { LearningTopBar("Round complete", onHome) }) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("${difficulty.label} round", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$correct out of ${PracticeRound.QUESTION_COUNT} correct",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text("Your score counts answers you got right on the first try.")
                    }
                }

                val saveMessage = when {
                    isSaving -> "Saving score…"
                    isSaved -> "Saved on this device."
                    status == ProgressViewModel.Operation.FAILED -> "Could not save. Please try again."
                    attempts == null -> "Checking saved scores…"
                    else -> "You can save this score on this device."
                }
                Text(
                    saveMessage,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                if (!isSaved) {
                    Button(
                        enabled = attempts != null && !isSaving,
                        onClick = { progress.save(id, difficulty, correct) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) { Text("Save score") }
                }
                OutlinedButton(
                    onClick = onProgress,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) { Text("View progress") }
                TextButton(
                    onClick = onHome,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) { Text("Back to home") }
            }
        }
    }
}

@Composable
fun StatisticsScreen(progress: ProgressViewModel, onBack: () -> Unit) {
    val attempts by progress.attempts.collectAsStateWithLifecycle(initialValue = null)
    val status by progress.status.collectAsStateWithLifecycle()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    var scoreToDelete by rememberSaveable { mutableStateOf<String?>(null) }
    val scores = attempts.orEmpty()
    val selectedAttempt = scores.firstOrNull { it.id == scoreToDelete }
    val canDelete = status != ProgressViewModel.Operation.WORKING

    Scaffold(topBar = { LearningTopBar("Your progress", onBack) }) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                contentPadding = PaddingValues(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    when {
                        attempts == null -> Text("Loading saved scores…")
                        scores.isEmpty() -> OutlinedCard(Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("No saved rounds", style = MaterialTheme.typography.headlineSmall)
                                Text("Finish a round and choose Save score to see it here.")
                            }
                        }
                        else -> ProgressSummary(scores)
                    }
                }
                if (status == ProgressViewModel.Operation.FAILED) {
                    item {
                        Text(
                            "Could not delete scores. Please try again.",
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                        )
                    }
                }
                items(scores, key = { it.id }) { attempt ->
                    SavedScoreCard(
                        attempt = attempt,
                        canDelete = canDelete,
                        onDelete = { scoreToDelete = attempt.id }
                    )
                }
                if (scores.isNotEmpty()) item {
                    OutlinedButton(
                        enabled = canDelete,
                        onClick = { confirmClear = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) { Text("Clear saved scores") }
                }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear saved scores?") },
            text = { Text("This deletes every saved practice score on this device.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmClear = false
                    progress.clear()
                }) { Text("Clear scores", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    } else if (selectedAttempt != null) {
        val level = Difficulty.valueOf(selectedAttempt.difficulty).label
        AlertDialog(
            onDismissRequest = { scoreToDelete = null },
            title = { Text("Delete this score?") },
            text = {
                Text(
                    "$level · ${selectedAttempt.correct} out of ${selectedAttempt.total}\n" +
                        scoreDate(selectedAttempt.completedAt)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scoreToDelete = null
                    progress.delete(selectedAttempt.id)
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { scoreToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun ProgressSummary(scores: List<PracticeAttempt>) {
    val correct = scores.sumOf { it.correct }
    val total = scores.sumOf { it.total }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Saved on this device", style = MaterialTheme.typography.headlineSmall)
            Text("Saved rounds: ${scores.size}")
            Text("First-try answers: $correct out of $total correct")
            if (total > 0) {
                LinearProgressIndicator(
                    progress = { correct.toFloat() / total },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SavedScoreCard(attempt: PracticeAttempt, canDelete: Boolean, onDelete: () -> Unit) {
    val level = Difficulty.valueOf(attempt.difficulty).label
    val date = remember(attempt.completedAt) { scoreDate(attempt.completedAt) }
    OutlinedCard(Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 20.dp, top = 16.dp, end = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("$level · ${attempt.correct} / ${attempt.total}", style = MaterialTheme.typography.titleLarge)
            Text(date, style = MaterialTheme.typography.bodyMedium)
            TextButton(
                enabled = canDelete,
                onClick = onDelete,
                modifier = Modifier.align(Alignment.End).heightIn(min = 48.dp).semantics {
                    contentDescription = "Delete $level score of ${attempt.correct} out of ${attempt.total}, saved $date"
                }
            ) { Text("Delete score") }
        }
    }
}

private fun scoreDate(completedAt: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(completedAt))
