package com.example.alexeduapp.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alexeduapp.ui.LearningTopBar
import com.example.alexeduapp.utils.rememberAssetImage

@Composable
fun ReadingScreen(model: ReadingViewModel, onBack: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()

    Scaffold(topBar = { LearningTopBar("Multiplication reading", onBack) }) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                EqualGroupsExample()
                OnlineReadingCard(state, onLoad = model::load)
            }
        }
    }
}

@Composable
private fun EqualGroupsExample() {
    val appleGroups = rememberAssetImage("lessons/three-baskets.png")
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Think in equal groups",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            appleGroups?.let { image ->
                Image(
                    bitmap = image,
                    contentDescription = "Three baskets with four apples in each",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f)
                        .clip(MaterialTheme.shapes.medium)
                )
            }
            Text(
                text = "There are 3 baskets with 4 apples in each. Add 4 + 4 + 4 to find the total.",
                style = MaterialTheme.typography.bodyLarge
            )
            Text("3 × 4 = 12", style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun OnlineReadingCard(state: ReadingViewModel.State, onLoad: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    OutlinedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Online reading",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = "Connect to Simple English Wikipedia for more reading. The app sends no scores or answers.",
                style = MaterialTheme.typography.bodyLarge
            )
            when (state) {
                ReadingViewModel.State.Ready -> {
                    Button(onClick = onLoad, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                        Text("Load online reading")
                    }
                }

                ReadingViewModel.State.Loading -> {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    Text(
                        text = "Loading…",
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                }

                ReadingViewModel.State.Unavailable -> {
                    Text(
                        text = "Online reading is unavailable. You can still use the example above.",
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        color = MaterialTheme.colorScheme.error
                    )
                    Button(onClick = onLoad, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                        Text("Try again")
                    }
                }

                is ReadingViewModel.State.Loaded -> {
                    Text(
                        text = state.extract,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )
                    TextButton(
                        onClick = { uriHandler.openUri(ReadingRepository.ARTICLE_URL) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Source: Simple English Wikipedia")
                    }
                    TextButton(
                        onClick = { uriHandler.openUri("https://creativecommons.org/licenses/by-sa/4.0/") },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("CC BY-SA 4.0 licence")
                    }
                }
            }
        }
    }
}
