package com.example.alexeduapp.practice

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alexeduapp.ui.LearningTopBar

@Composable
fun PracticeScreen(
    model: PracticeViewModel,
    soundEnabled: Boolean = false,
    onBack: () -> Unit,
    onFinish: (String, Int) -> Unit,
) {
    val state by model.state.collectAsStateWithLifecycle()
    val question = model.questionAt(state.questionIndex)
    val questionNumber = state.questionIndex + 1
    val checked = state.checkedAnswer
    val sound = remember(soundEnabled) {
        if (soundEnabled) runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 45) }.getOrNull()
        else null
    }
    DisposableEffect(sound) {
        onDispose { sound?.release() }
    }

    Scaffold(topBar = { LearningTopBar("Practice", onBack) }) { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val wide = maxWidth >= 600.dp
            val prompt: @Composable (Modifier) -> Unit = { modifier ->
                QuestionCard(question, model.difficulty, questionNumber, modifier)
            }
            val controls: @Composable (Modifier) -> Unit = { modifier ->
                if (checked == null) {
                    AnswerChoices(
                        question = question,
                        state = state,
                        columns = if (wide) 2 else 1,
                        onSelect = model::select,
                        onCheck = {
                            model.checkAnswer()
                            val tone = if (state.selection == question.answer) ToneGenerator.TONE_PROP_ACK
                            else ToneGenerator.TONE_PROP_NACK
                            sound?.startTone(tone, 180)
                        },
                        modifier = modifier,
                    )
                } else {
                    AnswerFeedback(
                        question = question,
                        checked = checked,
                        canRetry = model.canRetry(state),
                        isLastQuestion = questionNumber == PracticeRound.QUESTION_COUNT,
                        onRetry = model::retry,
                        onContinue = { model.advance()?.let { onFinish(model.roundId, it) } },
                        modifier = modifier,
                    )
                }
            }

            // Each new question starts at the top. The current scroll position survives rotation.
            key(questionNumber) {
                val content = Modifier
                    .widthIn(max = 800.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
                if (wide) {
                    Row(content, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        prompt(Modifier.weight(1f))
                        controls(Modifier.weight(1f))
                    }
                } else {
                    Column(content, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        prompt(Modifier.fillMaxWidth())
                        controls(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionCard(
    question: Question,
    difficulty: Difficulty,
    questionNumber: Int,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                "${difficulty.label} · Question $questionNumber of ${PracticeRound.QUESTION_COUNT}",
                style = MaterialTheme.typography.labelLarge,
            )
            LinearProgressIndicator(
                progress = { questionNumber.toFloat() / PracticeRound.QUESTION_COUNT },
                modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
            Text(
                "${question.left} × ${question.right} = ?",
                modifier = Modifier.semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
        }
    }
}

@Composable
private fun AnswerChoices(
    question: Question,
    state: PracticeState,
    columns: Int,
    onSelect: (Int) -> Unit,
    onCheck: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(if (state.retried) "Try once more." else "Select an answer, then check it.")
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            question.options.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { option ->
                        FilterChip(
                            selected = state.selection == option,
                            onClick = { onSelect(option) },
                            label = {
                                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                    Text(option.toString(), style = MaterialTheme.typography.titleLarge)
                                }
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                        )
                    }
                }
            }
        }
        Button(
            onClick = onCheck,
            enabled = state.selection != null,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) { Text("Check answer") }
    }
}

@Composable
private fun AnswerFeedback(
    question: Question,
    checked: Int,
    canRetry: Boolean,
    isLastQuestion: Boolean,
    onRetry: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
            colors = CardDefaults.cardColors(
                containerColor = if (checked == question.answer) {
                    MaterialTheme.colorScheme.secondaryContainer
                } else {
                    MaterialTheme.colorScheme.tertiaryContainer
                },
            ),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (checked == question.answer) "Correct!" else "You chose $checked.",
                    style = MaterialTheme.typography.titleLarge,
                )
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
                onClick = onRetry,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) { Text("Try again") }
        }
        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
        ) { Text(if (isLastQuestion) "Finish round" else "Next question") }
    }
}

@Composable
private fun MultiplicationArray(question: Question, hideTotal: Boolean) {
    val dotColor = MaterialTheme.colorScheme.primary
    val alternateDotColor = MaterialTheme.colorScheme.secondary
    val diagram = Modifier.fillMaxWidth().height((question.left * 12).dp)
    val accessibleDiagram = if (hideTotal) diagram.semantics {
        contentDescription = "${question.left} rows with ${question.right} dots in each row"
    } else diagram
    Canvas(accessibleDiagram) {
        val rowHeight = size.height / question.left
        val columnWidth = minOf(size.width / question.right, rowHeight * 1.5f)
        val radius = minOf(rowHeight, columnWidth) * 0.3f
        val columnsWidth = columnWidth * question.right
        val left = (size.width - columnsWidth) / 2f
        repeat(question.left) { row ->
            val rowColor = if ((row % 2) == 0) dotColor else alternateDotColor
            repeat(question.right) { column ->
                val offsetX = (column + 0.5f) * columnWidth
                drawCircle(
                    color = rowColor,
                    radius = radius,
                    center = Offset(left + offsetX, (row + 0.5f) * rowHeight),
                )
            }
        }
    }
}
