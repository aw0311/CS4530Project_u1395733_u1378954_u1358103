package com.example.drawingapplication

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.drawingapplication.model.BrushType
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.drawingapplication.screens.DrawingScreen
import com.example.drawingapplication.screens.MainScreen
import com.example.drawingapplication.screens.SplashScreen
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel
import com.example.drawingapplication.viewmodel.MainScreenViewModel

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Rule

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @get:Rule
    val composeTestRule = createComposeRule()
    val drawViewModel = DrawingScreenViewModel()
    val mainViewModel = MainScreenViewModel()

    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.drawingapplication", appContext.packageName)
    }

    @Test
    fun testSplashScreenOpens() {
        composeTestRule.setContent {
            SplashScreen(onSplashFinished = {})
        }

        composeTestRule.onNodeWithText("Created by: Rowan Murdock, Jack Umina, and Adam Wheeler").assertIsDisplayed()
    }

    @Test
    fun testColorPickerOpens() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = drawViewModel, onEditPushed = {})
        }

        composeTestRule.onNodeWithTag("ColorPickerButton").performClick()
        composeTestRule.onNodeWithText("OK").assertIsDisplayed()
    }

    @Test
    fun testBrushChanges() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = drawViewModel, onEditPushed = {})
        }

        composeTestRule.onNodeWithText("Brush").performClick()
        composeTestRule.onNodeWithText("Circle").performClick()
        assertEquals(BrushType.CIRCLE, drawViewModel.pen.value.shape)
    }

    @Test
    fun testStroke1() {
        val initialOffset = Offset(50f, 50f)
        drawViewModel.startDrag(initialOffset)

        assertEquals(listOf(initialOffset), drawViewModel.strokes.value.first().points)
    }

    @Test
    fun testStroke2() {
        val initialOffset = Offset(50f, 50f)
        drawViewModel.startDrag(initialOffset)
        drawViewModel.endDrag()

        assertEquals(listOf(initialOffset), drawViewModel.strokes.value.last().points)
    }

    @Test
    fun testPenData() {
        drawViewModel.setColor(Color.Red)
        assertEquals(Color.Red, drawViewModel.pen.value.color)

        drawViewModel.setSize(20f)
        assertEquals(20f, drawViewModel.pen.value.size)

        drawViewModel.setShape(BrushType.RECTANGLE)
        assertEquals(BrushType.RECTANGLE, drawViewModel.pen.value.shape)
    }

    @Test
    fun testEraserButton() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = drawViewModel, onEditPushed = {})
        }

        composeTestRule.onNodeWithText("Eraser").performClick()
        assertEquals(Color.White, drawViewModel.pen.value.color)
        assertEquals(BrushType.CIRCLE, drawViewModel.pen.value.shape)
        assertEquals(50f, drawViewModel.pen.value.size)
    }

    @Test
    fun testBrushSizeSlider() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = drawViewModel, onEditPushed = {})
        }

        composeTestRule.onNodeWithText("Brush Size: ${drawViewModel.pen.value.size.toInt()}")
            .assertIsDisplayed()

        composeTestRule.runOnUiThread {
            drawViewModel.setSize(42f)
        }

        composeTestRule.onNodeWithText("Brush Size: 42").assertIsDisplayed()
        assertEquals(42f, drawViewModel.pen.value.size)
    }

    @Test
    fun testEditDrawingsButton() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val drawViewModel = DrawingScreenViewModel()
            val mainViewModel = MainScreenViewModel()

            NavHost(navController = navController, startDestination = "drawing") {
                composable("drawing") {
                    DrawingScreen(
                        viewModel = drawViewModel,
                        onEditPushed = {
                            navController.navigate("main")
                        }
                    )
                }
                composable("main") {
                    MainScreen(
                        viewModel = mainViewModel,
                        onNewDrawing = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Edit Drawings")
            .assertIsDisplayed().performClick()

        composeTestRule.onNodeWithText("SAVED DRAWINGS").assertIsDisplayed()
    }

    @Test
    fun testCreateDrawingsButton() {
        composeTestRule.setContent {
            val navController = rememberNavController()
            val drawViewModel = DrawingScreenViewModel()
            val mainViewModel = MainScreenViewModel()

            NavHost(navController = navController, startDestination = "main") {
                composable("drawing") {
                    DrawingScreen(
                        viewModel = drawViewModel,
                        onEditPushed = {
                            navController.navigate("main")
                        }
                    )
                }
                composable("main") {
                    MainScreen(
                        viewModel = mainViewModel,
                        onNewDrawing = {
                            navController.navigate("drawing")
                        }
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Create New Drawing")
            .assertIsDisplayed().performClick()

        composeTestRule.onNodeWithText("Brush Size: 10").assertIsDisplayed()
    }
}