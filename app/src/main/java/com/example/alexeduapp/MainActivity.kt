@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.alexeduapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.alexeduapp.database.AppDatabase
import com.example.alexeduapp.practice.Difficulty
import com.example.alexeduapp.practice.PracticeScreen
import com.example.alexeduapp.practice.PracticeRepository
import com.example.alexeduapp.practice.ProgressViewModel
import com.example.alexeduapp.practice.RoundResultScreen
import com.example.alexeduapp.practice.StatisticsScreen
import com.example.alexeduapp.reading.ReadingRepository
import com.example.alexeduapp.reading.ReadingScreen
import com.example.alexeduapp.reading.ReadingViewModel
import com.example.alexeduapp.ui.LearningTopBar
import com.example.alexeduapp.ui.theme.AlexEduAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val currentContext = applicationContext
        setContent {
            AlexEduAppTheme {
                AppNav(currentContext)
            }
        }
    }
}

@Composable
fun AppNav(currentContext: Context, modifier: Modifier = Modifier) {
    //obtain navController
    val navController = rememberNavController()
    val progressFactory = remember(currentContext) {
        viewModelFactory {
            initializer {
                ProgressViewModel(PracticeRepository(AppDatabase.getInstance(currentContext).practiceDao()))
            }
        }
    }
    val preferences = remember(currentContext) { currentContext.getSharedPreferences("practice", Context.MODE_PRIVATE) }
    var difficulty by remember(preferences) {
        mutableStateOf(if (preferences.getString("difficulty", null) == Difficulty.CHALLENGE.name) {
            Difficulty.CHALLENGE
        } else {
            Difficulty.STARTER
        })
    }
    NavHost(navController, startDestination = "landing") {
        //define the home route(landing)
        composable(route = "landing") { LandingScreen(navController, difficulty) }
        //define the setting route
        composable(route = "setting") {
            SettingScreen(
                difficulty = difficulty,
                onDifficultyChanged = {
                    difficulty = it
                    preferences.edit().putString("difficulty", it.name).apply()
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(route = "practice/{difficulty}") { entry ->
            val difficulty = Difficulty.valueOf(requireNotNull(entry.arguments?.getString("difficulty")))
            PracticeScreen(difficulty, onBack = { navController.popBackStack() }) { id, score ->
                navController.navigate("result/$id/${difficulty.name}/$score") {
                    popUpTo("practice/{difficulty}") { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
        composable(route = "result/{id}/{difficulty}/{score}") { entry ->
            val args = requireNotNull(entry.arguments)
            RoundResultScreen(
                id = requireNotNull(args.getString("id")),
                difficulty = Difficulty.valueOf(requireNotNull(args.getString("difficulty"))),
                correct = requireNotNull(args.getString("score")).toInt(),
                progress = viewModel(factory = progressFactory),
                onHome = { navController.popBackStack("landing", inclusive = false) },
                onProgress = { navController.navigate("progress") { launchSingleTop = true } }
            )
        }
        composable(route = "progress") {
            StatisticsScreen(viewModel(factory = progressFactory)) { navController.popBackStack() }
        }
        composable(route = "reading") {
            val readingFactory = remember {
                viewModelFactory { initializer { ReadingViewModel(ReadingRepository()) } }
            }
            ReadingScreen(viewModel(factory = readingFactory)) { navController.popBackStack() }
        }
    }
}

@Composable
fun LandingScreen(navController: NavHostController, difficulty: Difficulty, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Times Tables") }) }
    ) { innerPadding ->
        Column(
            modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Practise multiplication in five-question rounds.", style = MaterialTheme.typography.headlineSmall)
            Image(
                painter = painterResource(R.drawable.equal_groups_illustration),
                contentDescription = "Three groups of four dots, twelve dots altogether",
                modifier = Modifier.fillMaxWidth().height(120.dp),
                contentScale = ContentScale.Fit
            )
            Text("Current difficulty: ${difficulty.label}")
            Button(onClick = { navController.navigate("practice/${difficulty.name}") }) {
                Text("Start practice")
            }
            OutlinedButton(onClick = { navController.navigate("setting") }) {
                Text("Settings")
            }
            OutlinedButton(onClick = { navController.navigate("progress") }) {
                Text("View saved progress")
            }
            OutlinedButton(onClick = { navController.navigate("reading") }) {
                Text("Learn about multiplication")
            }
            Text("Practice works offline. Saving a score is optional.")
        }
    }
}

@Composable
fun SettingScreen(
    difficulty: Difficulty,
    onDifficultyChanged: (Difficulty) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { LearningTopBar("Settings", onBack) }
    ) { innerPadding ->
        Column(
            Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Practice difficulty", style = MaterialTheme.typography.headlineSmall)
            Difficulty.entries.forEach { option ->
                FilterChip(
                    selected = option == difficulty,
                    onClick = { onDifficultyChanged(option) },
                    label = { Text("${option.label} (${option.factors.first}–${option.factors.last})") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
            }
            Text("Changes apply to your next round.")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppNavPreview() {
    AlexEduAppTheme {
        AppNav(android.app.Application())
    }
}
