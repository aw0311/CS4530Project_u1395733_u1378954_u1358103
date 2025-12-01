package com.example.drawingapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.drawingapplication.room.DrawingApplication
import com.example.drawingapplication.screens.DrawingScreen
import com.example.drawingapplication.screens.LoginScreen
import com.example.drawingapplication.screens.MainScreen
import com.example.drawingapplication.screens.SplashScreen
import com.example.drawingapplication.ui.theme.DrawingAppTheme
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel
import com.example.drawingapplication.viewmodel.MainScreenViewModel
import com.example.drawingapplication.viewmodel.MainScreenViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var drawViewModel: DrawingScreenViewModel
    private val mainViewModel: MainScreenViewModel by viewModels {
        MainScreenViewModelFactory((application as DrawingApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize ViewModels safely
        try {
            val repository = (application as DrawingApplication).repository
            drawViewModel = DrawingScreenViewModel(repository)
        } catch (e: Exception) {
            Log.e("MainActivity", "Error initializing ViewModels", e)
            // You might want to show an error screen here
            return
        }

        setContent {
            DrawingAppTheme {
                AppNavigation(drawViewModel, mainViewModel)
            }
        }
    }
}

@Composable
fun AppNavigation(drawViewModel: DrawingScreenViewModel, mainViewModel: MainScreenViewModel) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(onSplashFinished = {
                // Use try-catch for navigation
                try {
                    navController.navigate("login") {
                        popUpTo("splash") { inclusive = true }
                    }
                } catch (e: Exception) {
                    Log.e("Navigation", "Error navigating from splash", e)
                }
            })
        }

        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    // Use try-catch for navigation
                    try {
                        navController.navigate("main") {
                            popUpTo("login") { inclusive = true }
                        }
                    } catch (e: Exception) {
                        Log.e("Navigation", "Error navigating from login", e)
                        // Fallback: try simple navigation
                        navController.navigate("main")
                    }
                }
            )
        }

        composable("main") {
            MainScreen(
                viewModel = mainViewModel,
                onNewDrawing = {

                    drawViewModel.clearCanvas()
                    try {
                        navController.navigate("drawing")
                    } catch (e: Exception) {
                        Log.e("Navigation", "Error navigating to drawing", e)
                    }
                },
                onDrawingClick = { drawingName ->
                    try {
                        navController.navigate("drawing/$drawingName")
                    } catch (e: Exception) {
                        Log.e("Navigation", "Error navigating to drawing with name", e)
                    }
                },
                onSignOut = {
                    try {
                        navController.navigate("login") {
                            popUpTo("main") { inclusive = true }
                        }
                    } catch (e: Exception) {
                        Log.e("Navigation", "Error navigating to login", e)
                    }
                }
            )
        }

        composable("drawing") {
            DrawingScreen(
                viewModel = drawViewModel,
                onEditPushed = {
                    try {
                        navController.navigate("main") {
                            popUpTo("drawing") { inclusive = true }
                        }
                    } catch (e: Exception) {
                        Log.e("Navigation", "Error navigating to main", e)
                    }
                }
            )
        }

        composable(
            "drawing/{drawingName}",
            arguments = listOf(navArgument("drawingName") { type = NavType.StringType })
        ) { backStackEntry ->
            val drawingName = backStackEntry.arguments?.getString("drawingName")

            LaunchedEffect(drawingName) {
                if (drawingName != null) {
                    try {
                        drawViewModel.loadDrawing(drawingName)
                    } catch (e: Exception) {
                        Log.e("MainActivity", "Error loading drawing: $drawingName", e)
                    }
                }
            }

            DrawingScreen(
                viewModel = drawViewModel,
                onEditPushed = {
                    try {
                        navController.navigate("main") {
                            popUpTo("drawing") { inclusive = true }
                        }
                    } catch (e: Exception) {
                        Log.e("Navigation", "Error navigating to main", e)
                    }
                },
                drawingName = drawingName
            )
        }
    }
}