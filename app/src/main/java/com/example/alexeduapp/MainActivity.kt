package com.example.alexeduapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.alexeduapp.practice.Difficulty
import com.example.alexeduapp.practice.PracticeScreen
import com.example.alexeduapp.practice.PracticeViewModel
import com.example.alexeduapp.practice.RoundResultScreen
import com.example.alexeduapp.practice.StatisticsScreen
import com.example.alexeduapp.reading.ReadingScreen
import com.example.alexeduapp.ui.LandingScreen
import com.example.alexeduapp.ui.SettingScreen
import com.example.alexeduapp.ui.theme.AlexEduAppTheme
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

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
fun AppNav(currentContext: Context) {
    val navController = rememberNavController()
    val preferences = remember(currentContext) {
        currentContext.getSharedPreferences("practice", Context.MODE_PRIVATE)
    }
    var soundEnabled by remember(preferences) { mutableStateOf(preferences.getBoolean("sound", false)) }
    var difficulty by remember(preferences) {
        val savedDifficulty = preferences.getString("difficulty", null)
        mutableStateOf(Difficulty.entries.firstOrNull { it.name == savedDifficulty } ?: Difficulty.STARTER)
    }
    NavHost(navController, startDestination = "landing") {
        composable(route = "landing") {
            LandingScreen(
                difficulty = difficulty,
                onStart = { navController.navigate("practice/${difficulty.name}") { launchSingleTop = true } },
                onSettings = { navController.navigate("setting") { launchSingleTop = true } },
                onProgress = { navController.navigate("progress") { launchSingleTop = true } },
            ) {
                navController.navigate("reading") { launchSingleTop = true }
            }
        }
        composable(route = "setting") {
            SettingScreen(
                difficulty = difficulty,
                soundEnabled = soundEnabled,
                onSoundChanged = { enabled ->
                    soundEnabled = enabled
                    preferences.edit { putBoolean("sound", enabled) }
                },
                onDifficultyChanged = {
                    difficulty = it
                    preferences.edit { putString("difficulty", it.name) }
                },
            ) {
                navController.popBackStack()
            }
        }
        composable(route = "practice/{difficulty}") { entry ->
            val difficulty = Difficulty.valueOf(requireNotNull(entry.arguments?.getString("difficulty")))
            val practice = koinViewModel<PracticeViewModel> { parametersOf(difficulty) }
            PracticeScreen(practice, soundEnabled = soundEnabled, onBack = { navController.popBackStack() }) { id, score ->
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
                progress = koinViewModel(),
                onHome = { navController.popBackStack("landing", inclusive = false) },
            ) {
                navController.navigate("progress") { launchSingleTop = true }
            }
        }
        composable(route = "progress") {
            StatisticsScreen(koinViewModel()) { navController.popBackStack() }
        }
        composable(route = "reading") {
            ReadingScreen(koinViewModel()) { navController.popBackStack() }
        }
    }
}
