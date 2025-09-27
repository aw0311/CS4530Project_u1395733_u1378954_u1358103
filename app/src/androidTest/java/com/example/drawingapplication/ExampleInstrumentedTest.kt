package com.example.drawingapplication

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

    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.drawingapplication", appContext.packageName)
    }

    @Test
    fun testPenColorTextDisplayed() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = DrawingScreenViewModel())
        }

        composeTestRule.onNodeWithText("Pen color:").assertIsDisplayed()
    }

    @Test
    fun testPenShapeTextDisplayed() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = DrawingScreenViewModel())
        }

        composeTestRule.onNodeWithText("Pen shape:").assertIsDisplayed()
    }

//    @Test
//    fun testRedButtonTextDisplayed() {
//        composeTestRule.setContent {
//            DrawingScreen(viewModel = DrawingScreenViewModel())
//        }
//
//        composeTestRule.onNodeWithText("Red").assertIsDisplayed()
//    }

    @Test
    fun testSplashScreenCreditsTextDisplayed() {
        composeTestRule.setContent {
            SplashScreen(onSplashFinished = {})
        }

        composeTestRule.onNodeWithText("Created by: Rowan Murdock, Jack Umina, and Adam Wheeler").assertIsDisplayed()
    }

    @Test
    fun testSizeDropdownItemDisplayed() {
        composeTestRule.setContent {
            DrawingScreen(viewModel = DrawingScreenViewModel())
        }

        composeTestRule.onNodeWithText("Size").performClick()
        composeTestRule.onNodeWithText("10").assertIsDisplayed()
    }
}


//@RunWith(AndroidJUnit4::class)
//class ExampleInstrumentedTest {
//
//    @get:Rule
//    val composeTestRule = createComposeRule()
//
//    @Test
//    fun testCounter(){
//        composeTestRule.setContent { Counter() }
//        composeTestRule.waitForIdle() //optional
//
////        composeTestRule.onNodeWithText("Count: 0").assertIsDisplayed()
////        composeTestRule.onNodeWithText("Add Count").performClick()
////        composeTestRule.onNodeWithText("Count: 1").assertIsDisplayed()
//
//        //Using the below after adding tags to the UI element
//
//        composeTestRule.onNodeWithTag("CounterLabel")
//            .assertTextEquals("Count: 0")
//
//        composeTestRule.onNodeWithText("Add Count").performClick()
//        composeTestRule.onNodeWithText("Add Count").performClick()
//
//        composeTestRule.onNodeWithTag("CounterLabel")
//            .assertTextEquals("Count: 2")
//    }
//
//    @Test
//    fun testDisappearingSection()
//    {
//        composeTestRule.setContent { DisappearingSection() }
//        composeTestRule.onNodeWithText("Some Animation").assertIsDisplayed()
//        composeTestRule.mainClock.advanceTimeBy(2500)
//        composeTestRule.onNodeWithText("Some Animation").assertDoesNotExist()
//    }
//
//
//}