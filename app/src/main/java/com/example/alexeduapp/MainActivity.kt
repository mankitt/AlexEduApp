@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.alexeduapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.alexeduapp.database.AppDatabase
import com.example.alexeduapp.practice.Difficulty
import com.example.alexeduapp.practice.PracticeScreen
import com.example.alexeduapp.ui.theme.AlexEduAppTheme
import com.example.alexeduapp.utils.rememberAssetImage
import com.example.alexeduapp.viewModel.AppViewModel
import com.example.alexeduapp.viewModel.AppViewModelFactory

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
    //set NavHost and routes
    NavHost(navController, startDestination = "landing") {
        //define the home route(landing)
        composable(route = "landing") { LandingScreen(navController) }
        //define the setting route
        composable(route = "setting") { SettingScreen(navController) }
        //define the game route
        composable(route = "game") { GameScreen(currentContext, navController) }
        composable(route = "practice/{difficulty}") { entry ->
            val difficulty = Difficulty.valueOf(requireNotNull(entry.arguments?.getString("difficulty")))
            PracticeScreen(difficulty, onFinish = { score -> navController.navigate("result/$score") })
        }
        composable(route = "result/{score}") { entry ->
            RoundResultScreen(requireNotNull(entry.arguments?.getString("score")), navController)
        }
        //define the score route
        composable(route = "score") { ScoreScreen(navController) }
        //define the TestDB route
        composable(route = "testDB") { TestDBScreen(currentContext) }
    }
}

@Composable
fun LandingScreen(navController: NavHostController, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Times Tables") }) }
    ) { innerPadding ->
        Column(
            modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Practise multiplication in five-question rounds.", style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("setting") }) {
                Text("Choose difficulty")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = { navController.navigate("testDB") }) {
                Text("Go to Test DB")
            }
        }
    }
}

@Composable
fun SettingScreen(navController: NavController, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Difficulty") }) }
    ) { innerPadding ->
        Column(
            modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text("Choose a difficulty for this round.")
            Difficulty.entries.forEach { difficulty ->
                Button(onClick = { navController.navigate("practice/${difficulty.name}") }) {
                    Text("${difficulty.label} (${difficulty.factors.first}–${difficulty.factors.last})")
                }
            }
        }
    }
}

@Composable
fun GameScreen(currentContext: Context, navController: NavHostController, imagePath: String = "1/level01_pic01_0.png", modifier: Modifier = Modifier) {
    val imageBitmap = rememberAssetImage(imagePath)
    Scaffold(
        topBar = { TopAppBar(title = { Text("Game Screen") }) }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Displaying Asset Image",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "Asset Image: $imagePath",
                    modifier = Modifier.size(300.dp)
                )
            } else {
                Text(
                    text = "Error: Could not load image at $imagePath",
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Path: assets/$imagePath",
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { navController.navigate("score") }) {
                Text("Go to Score")
            }
        }
    }
}

@Composable
fun RoundResultScreen(score: String, navController: NavController) {
    Scaffold(topBar = { TopAppBar(title = { Text("Round complete") }) }) { padding ->
        Column(Modifier.padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("$score out of ${com.example.alexeduapp.practice.PracticeRound.QUESTION_COUNT} correct",
                style = MaterialTheme.typography.headlineMedium)
            Button(onClick = { navController.popBackStack("landing", inclusive = false) }) { Text("Back to home") }
        }
    }
}

@Composable
fun ScoreScreen(navController: NavController, modifier: Modifier = Modifier) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Score Screen") }) }
    ) { innerPadding ->
        Column(
            modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Button(onClick = { navController.navigate("landing") }) {
                Text("Go to Landing")
            }
        }
    }
}

@Composable
fun TestDBScreen(currentContext: Context, modifier: Modifier = Modifier) {
    val factory = remember(currentContext) {
        AppViewModelFactory(AppDatabase.getInstance(currentContext).appDao())
    }
    val viewModel: AppViewModel = viewModel(factory = factory)
    val users by viewModel.users.collectAsStateWithLifecycle(initialValue = emptyList())

    var name by rememberSaveable { mutableStateOf("") }
    Scaffold(
        modifier = modifier,
        topBar = { TopAppBar(title = { Text("Test DB") }) }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = name.isNotBlank(),
                    onClick = {
                        viewModel.addUser(name.trim())
                        name = ""
                    }
                ) {
                    Text("Add User")
                }
                Button(onClick = viewModel::clearUsers) {
                    Text("Clear")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            if (users.isEmpty()) {
                Text("No saved users")
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(users, key = { it.id }) { user ->
                    Text("ID: ${user.id}, ${user.username}, score=${user.score}, level=${user.level}")
                }
            }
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
