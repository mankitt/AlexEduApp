package com.example.alexeduapp.ui

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.alexeduapp.R
import com.example.alexeduapp.practice.Difficulty
import com.example.alexeduapp.ui.theme.AlexEduAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(
    difficulty: Difficulty,
    onStart: () -> Unit,
    onSettings: () -> Unit,
    onProgress: () -> Unit,
    onReading: () -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Times Tables") }) }) { padding ->
        BoxWithConstraints(
            Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            val wide = maxWidth >= 720.dp
            val content = Modifier
                .widthIn(max = if (wide) 960.dp else 560.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
            if (wide) {
                Row(content, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    LessonIntro(Modifier.weight(1f))
                    HomeActions(difficulty, onStart, onSettings, onProgress, onReading, Modifier.weight(1f))
                }
            } else {
                Column(content, verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    LessonIntro(Modifier.fillMaxWidth())
                    HomeActions(difficulty, onStart, onSettings, onProgress, onReading, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun LessonIntro(modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                "Practise multiplication",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text("Try five questions and use equal groups to work out each answer.")
            Image(
                painter = painterResource(R.drawable.equal_groups_illustration),
                contentDescription = "Three groups of four dots, twelve dots altogether",
                modifier = Modifier.fillMaxWidth().height(116.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun HomeActions(
    difficulty: Difficulty,
    onStart: () -> Unit,
    onSettings: () -> Unit,
    onProgress: () -> Unit,
    onReading: () -> Unit,
    modifier: Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            "${difficulty.label} · Factors ${difficulty.factors.first}–${difficulty.factors.last}",
            style = MaterialTheme.typography.titleMedium
        )
        Button(onClick = onStart, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
            Text("Start practice")
        }
        OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Settings")
        }
        OutlinedButton(onClick = onProgress, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("View saved progress")
        }
        OutlinedButton(onClick = onReading, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Learn about multiplication")
        }
    }
}

@Composable
fun SettingScreen(
    difficulty: Difficulty,
    soundEnabled: Boolean,
    onSoundChanged: (Boolean) -> Unit,
    onDifficultyChanged: (Difficulty) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(topBar = { LearningTopBar("Settings", onBack) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 560.dp).fillMaxWidth()
                    .verticalScroll(rememberScrollState()).padding(24.dp).selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Practice difficulty",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.semantics { heading() }
                )
                Text("Changes apply to your next round.")
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Answer sounds")
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onSoundChanged,
                        modifier = Modifier.semantics { contentDescription = "Answer sounds" }
                    )
                }
                Difficulty.entries.forEach { option ->
                    val selected = option == difficulty
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 72.dp)
                                .selectable(selected, role = Role.RadioButton) { onDifficultyChanged(option) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = selected, onClick = null)
                            Column {
                                Text(option.label, style = MaterialTheme.typography.titleMedium)
                                Text("Factors ${option.factors.first}–${option.factors.last}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(name = "Phone", showBackground = true, widthDp = 380)
@Preview(name = "Wide", showBackground = true, widthDp = 840, heightDp = 480)
@Composable
private fun LandingPreview() {
    AlexEduAppTheme {
        LandingScreen(Difficulty.STARTER, {}, {}, {}, {})
    }
}
