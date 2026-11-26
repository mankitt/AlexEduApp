package com.example.alexeduapp.practice

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import com.example.alexeduapp.ui.LearningTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.util.UUID
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeScreen(difficulty: Difficulty, onBack: (() -> Unit)? = null, onFinish: (String, Int) -> Unit) {
    val roundId = rememberSaveable { UUID.randomUUID().toString() }
    val seed = rememberSaveable { Random.nextInt() }
    val questions = remember(difficulty, seed) { PracticeRound.questions(difficulty, seed) }
    var answers by rememberSaveable { mutableStateOf(intArrayOf()) }
    var selection by rememberSaveable { mutableStateOf<Int?>(null) }
    val question = questions[answers.size]
    var firstAnswer by rememberSaveable { mutableStateOf<Int?>(null) }
    var checkedAnswer by rememberSaveable { mutableStateOf<Int?>(null) }
    var retried by rememberSaveable { mutableStateOf(false) }
    val checked = checkedAnswer

    Scaffold(topBar = { LearningTopBar("Times Tables", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("${difficulty.label} · Question ${answers.size + 1} of ${questions.size}")
            Text("${question.left} × ${question.right} = ?", style = MaterialTheme.typography.headlineLarge)
            if (checked == null) {
                Text(if (retried) "Try once more." else "Select an answer, then check it.")
                question.options.forEach { option ->
                    FilterChip(
                        selected = selection == option,
                        onClick = { selection = option },
                        label = { Text(option.toString(), style = MaterialTheme.typography.titleLarge) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    )
                }
                Button(
                    enabled = selection != null,
                    onClick = {
                        checkedAnswer = selection
                        if (firstAnswer == null) firstAnswer = selection
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) { Text("Check answer") }
            } else {
                val canRetry = checked != question.answer && !retried
                Card(Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite }) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(if (checked == question.answer) "Correct!" else "You chose $checked.")
                        if (canRetry) {
                            Text("Count the dots in each row, then count all the rows.")
                        } else {
                            Text("${question.left} groups of ${question.right} make ${question.answer}.")
                        }
                        MultiplicationArray(question, hideTotal = canRetry)
                    }
                }
                if (canRetry) {
                    OutlinedButton(
                        onClick = {
                            retried = true
                            checkedAnswer = null
                            selection = null
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                    ) { Text("Try again") }
                }
                val last = answers.size == questions.lastIndex
                Button(
                    onClick = {
                        val updated = answers + requireNotNull(firstAnswer)
                        if (last) onFinish(roundId, PracticeRound.score(questions, updated.toList()))
                        else {
                            answers = updated
                            selection = null
                            firstAnswer = null
                            checkedAnswer = null
                            retried = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                ) { Text(if (last) "Finish round" else "Next question") }
            }
        }
    }
}

@Composable
private fun MultiplicationArray(question: Question, hideTotal: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val diagram = Modifier.fillMaxWidth().height((question.left * 12).dp)
    val accessibleDiagram = if (hideTotal) diagram.semantics {
        contentDescription = "${question.left} rows with ${question.right} dots in each row"
    } else diagram
    Canvas(accessibleDiagram) {
        val rowHeight = size.height / question.left
        val columnWidth = minOf(size.width / question.right, rowHeight * 1.5f)
        val radius = minOf(rowHeight, columnWidth) * 0.3f
        repeat(question.left) { row ->
            repeat(question.right) { column ->
                drawCircle(
                    color = if (row % 2 == 0) accent else secondary,
                    radius = radius,
                    center = Offset((column + 0.5f) * columnWidth, (row + 0.5f) * rowHeight)
                )
            }
        }
    }
}
