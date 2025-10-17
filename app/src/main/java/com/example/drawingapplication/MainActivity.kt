package com.example.drawingapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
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

class MainActivity : ComponentActivity() {
//    private val repository = (application as DrawingApplication).repository
//    private val drawViewModel = DrawingScreenViewModel(repository)
    private val drawViewModel: DrawingScreenViewModel by viewModels()
    private val mainViewModel: MainScreenViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
            MainScreen(mainViewModel, onNewDrawing = {
                navController.navigate("drawing") {
                    popUpTo("main") { inclusive = true }
                }
            })
        }
        composable("drawing") {
            DrawingScreen(drawViewModel, onEditPushed = {
                drawViewModel.clearCanvas()
                navController.navigate("main") {
                    popUpTo("drawing") { inclusive = true }
                }
            })
        }
    }
}