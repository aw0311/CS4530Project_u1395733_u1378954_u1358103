package com.example.drawingapplication

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.drawingapplication.model.BrushType
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.drawingapplication.screens.DrawingScreen
import com.example.drawingapplication.screens.SplashScreen
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel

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
    val viewModel = DrawingScreenViewModel()

    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.drawingapplication", appContext.packageName)
    }

    @Test
    fun testPenColorShows() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Pen color:").assertIsDisplayed()
    }

    @Test
    fun testPenShapeShows() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Pen shape:").assertIsDisplayed()
    }

    @Test
    fun testSplashScreenOpens() {
        composeTestRule.setContent {
            SplashScreen(onSplashFinished = {})
        }

        composeTestRule.onNodeWithText("Created by: Rowan Murdock, Jack Umina, and Adam Wheeler").assertIsDisplayed()
    }

    @Test
    fun testSizeDropdownOpens() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Size").performClick()
        composeTestRule.onNodeWithText("10").assertIsDisplayed()
    }

    @Test
    fun testColorPickerOpens() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithTag("ColorPickerButton").performClick()
        composeTestRule.onNodeWithText("OK").assertIsDisplayed()
    }

    @Test
    fun testBrushChanges() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Brush").performClick()
        composeTestRule.onNodeWithText("Circle").performClick()
        assertEquals(BrushType.CIRCLE, viewModel.pen.value.shape)
    }

    @Test
    fun testSizeDropdownUpdatesPenSize() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = viewModel)
        }

        composeTestRule.onNodeWithText("Size").performClick()
        composeTestRule.onNodeWithText("25").performClick()
        assertEquals(25f, viewModel.pen.value.size)
    }

    @Test
    fun testStroke1() {
        val initialOffset = Offset(50f, 50f)
        viewModel.startDrag(initialOffset)

        assertEquals(listOf(initialOffset), viewModel.strokes.value.first().points)
    }

    @Test
    fun testStroke2() {
        val initialOffset = Offset(50f, 50f)
        viewModel.startDrag(initialOffset)
        viewModel.endDrag()

        assertEquals(listOf(initialOffset), viewModel.strokes.value.last().points)
    }

    @Test
    fun testPenData() {
        viewModel.setColor(Color.Red)
        assertEquals(Color.Red, viewModel.pen.value.color)

        viewModel.setSize(20f)
        assertEquals(20f, viewModel.pen.value.size)

        viewModel.setShape(BrushType.RECTANGLE)
        assertEquals(BrushType.RECTANGLE, viewModel.pen.value.shape)
    }
}