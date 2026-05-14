package com.example.kreeda_prerana_scout

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kreeda_prerana_scout.ui.*
import com.example.kreeda_prerana_scout.ui.theme.Kreeda_Prerana_ScoutTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Kreeda_Prerana_ScoutTheme {
                // Request notification permission for Android 13+
                val launcher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { isGranted -> }

                LaunchedEffect(Unit) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: AppViewModel = viewModel()
    val startDestination = if (viewModel.isLoggedIn()) "dashboard" else "login"

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") { LoginScreen(navController, viewModel) }
        composable("registration") { RegistrationScreen(navController, viewModel) }
        composable("dashboard") { DashboardScreen(navController, viewModel) }
        composable("athlete_list") { AthleteListScreen(viewModel, navController) }
        composable("add_athlete") { AddAthleteScreen(viewModel, navController) }
        composable(
            "edit_athlete/{athleteId}",
            arguments = listOf(navArgument("athleteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: 0
            AddAthleteScreen(viewModel, navController, athleteId)
        }
        composable("trial_logger") { TrialLoggerScreen(viewModel, navController) }
        composable("batch_entry") { BatchEntryScreen(viewModel, navController) }
        composable("leaderboard") { LeaderboardScreen(viewModel, navController) }
        composable(
            "athlete_detail/{athleteId}",
            arguments = listOf(navArgument("athleteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val athleteId = backStackEntry.arguments?.getInt("athleteId") ?: 0
            AthleteDetailScreen(athleteId, viewModel, navController)
        }
    }
}
