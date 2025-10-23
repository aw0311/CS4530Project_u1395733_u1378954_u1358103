package com.example.drawingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.drawingapplication.room.DrawingApplication
import com.example.drawingapplication.screens.SplashScreen
import com.example.drawingapplication.ui.theme.DrawingAppTheme
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel
import com.example.drawingapplication.screens.DrawingScreen
import com.example.drawingapplication.screens.MainScreen
import com.example.drawingapplication.viewmodel.MainScreenViewModel
import com.example.drawingapplication.viewmodel.MainScreenViewModelFactory

class MainActivity : ComponentActivity() {
    private lateinit var drawViewModel: DrawingScreenViewModel
    private val mainViewModel: MainScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = (application as DrawingApplication).repository
        drawViewModel = DrawingScreenViewModel(repository)
        val factory = MainScreenViewModelFactory(repository)
        val mainViewModel: MainScreenViewModel by viewModels { factory }

        setContent {
            DrawingAppTheme() {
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
                navController.navigate("main") {
                    popUpTo("splash") { inclusive = true }
                }
            })
        }
        composable("main") {
            val drawings by mainViewModel.allDrawings.collectAsState()

            MainScreen(
                mainViewModel, onNewDrawing = {
                    navController.navigate("drawing") {
                        popUpTo("main") { inclusive = true }
                    }
                },
                drawings = drawings,
                onDrawingClick = { drawingName ->
                    navController.navigate("drawing/${drawingName}")
                }
            )
        }
        composable("drawing") {
            DrawingScreen(drawViewModel, onEditPushed = {
                drawViewModel.clearCanvas()
                navController.navigate("main") {
                    popUpTo("drawing") { inclusive = true }
                }
            })
        }

        composable("drawing/{drawingName}") { backStackEntry ->
            val drawingName = backStackEntry.arguments?.getString("drawingName")

            DrawingScreen(
                drawViewModel,
                onEditPushed = {
                    drawViewModel.clearCanvas()
                    navController.navigate("main") {
                        popUpTo("drawing") { inclusive = true }
                    }
                },
                drawingName = drawingName
            )
        }
    }
}