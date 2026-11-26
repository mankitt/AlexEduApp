package com.example.alexeduapp.reading

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.alexeduapp.ui.LearningTopBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.alexeduapp.utils.rememberAssetImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingScreen(model: ReadingViewModel, onBack: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    val uriHandler = LocalUriHandler.current
    val appleGroups = rememberAssetImage("lessons/three-baskets.png")

    Scaffold(topBar = { LearningTopBar("Multiplication reading", onBack) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Think in equal groups", style = MaterialTheme.typography.headlineSmall)
            appleGroups?.let { artwork ->
                Image(
                    bitmap = artwork,
                    contentDescription = "Three baskets with four apples in each",
                    modifier = Modifier.fillMaxWidth().aspectRatio(3f)
                )
            }
            Text("If you have 3 baskets with 4 apples in each, add 4 + 4 + 4. That's 12 apples, or 3 × 4.")
            Text("For extra reading, you can connect to Simple English Wikipedia. The app sends no scores or answers.")
            when (val reading = state) {
                ReadingViewModel.State.Ready -> Button(onClick = model::load) { Text("Load online reading") }
                ReadingViewModel.State.Loading -> Text("Loading…", Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                ReadingViewModel.State.Unavailable -> {
                    Text("Online reading is unavailable. You can still use the example above.",
                        Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    Button(onClick = model::load) { Text("Try again") }
                }
                is ReadingViewModel.State.Loaded -> {
                    Text(reading.extract, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    TextButton(onClick = { uriHandler.openUri(ReadingRepository.ARTICLE_URL) }) {
                        Text("Source: Simple English Wikipedia")
                    }
                    TextButton(onClick = { uriHandler.openUri("https://creativecommons.org/licenses/by-sa/4.0/") }) {
                        Text("CC BY-SA 4.0 licence")
                    }
                }
            }
        }
    }
}
