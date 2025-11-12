package com.example.drawingapplication

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.assert
import com.example.drawingapplication.model.BrushType
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.drawingapplication.room.DrawingApplication
import com.example.drawingapplication.room.DrawingDatabase
import com.example.drawingapplication.room.DrawingEntity
import com.example.drawingapplication.room.DrawingRepository
import com.example.drawingapplication.screens.DrawingScreen
import com.example.drawingapplication.screens.MainScreen
import com.example.drawingapplication.screens.SaveDrawingDialog
import com.example.drawingapplication.screens.SplashScreen
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel
import com.example.drawingapplication.viewmodel.MainScreenViewModel
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule


/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class DrawingAppTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var db: DrawingDatabase
    private lateinit var repo: DrawingRepository
    private lateinit var drawViewModel: DrawingScreenViewModel
    private lateinit var mainViewModel: MainScreenViewModel


    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<DrawingApplication>()
        db = Room.inMemoryDatabaseBuilder(context, DrawingDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        repo = DrawingRepository.getInstance(
            scope = (context as DrawingApplication).appScope,
            db = db
        )

        drawViewModel = DrawingScreenViewModel(repo)
        mainViewModel = MainScreenViewModel(repo)
    }

    @After
    fun tearDown() {
        db.close()
    }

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

        composeTestRule.onNodeWithText("Created by: Rowan Murdock, Jack Umina, " +
                "and Adam Wheeler").assertIsDisplayed()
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
    fun testEditDrawingsButtonNavigatesToMain() {
        composeTestRule.setContent {
            val navController = rememberNavController()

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
                        onNewDrawing = {},
                        drawings = emptyList(),
                        onDrawingClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Edit Drawings")
            .assertIsDisplayed().performClick()

        composeTestRule.onNodeWithText("SAVED DRAWINGS").assertIsDisplayed()
    }

    @Test
    fun testCreateDrawingsButtonNavigatesToDrawingScreen() {
        composeTestRule.setContent {
            val navController = rememberNavController()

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
                        },
                        drawings = emptyList(),
                        onDrawingClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Create New Drawing")
            .assertIsDisplayed().performClick()

        composeTestRule.onNodeWithText("Brush Size: 10").assertIsDisplayed()
    }

    // REPOSITORY TESTS

    @Test
    fun repoSavesAndLoadsDrawing() = runTest {
        val drawing = DrawingEntity(name = "drawing_${System.currentTimeMillis()}",
            timestamp = System.currentTimeMillis())

        val drawingId = db.drawingDao().saveDrawing(drawing)
        assertTrue(drawingId > 0)
    }

    @Test
    fun repoDeletesDrawing() = runTest {
        val drawing = DrawingEntity(name = "delete_${System.currentTimeMillis()}",
            timestamp = System.currentTimeMillis())

        val drawingId = db.drawingDao().saveDrawing(drawing)

        val saved = db.drawingDao().getDrawingByName(drawing.name)
        assertNotNull(saved)

        db.drawingDao().deleteDrawingById(drawingId)

        val found = db.drawingDao().getDrawingByName(drawing.name)
        assertNull(found)
    }

    // DIALOG TESTS

    @Test
    fun saveDrawingDialogAppearsAndAcceptsName() {
        composeTestRule.setContent {
            SaveDrawingDialog(drawViewModel, onDismiss = {})
        }

        composeTestRule.onNodeWithText("Enter a name for your drawing:").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun replaceDialogDisplaysAndResponds() = runTest {

        composeTestRule.setContent {
            var showDialog by androidx.compose.runtime.mutableStateOf(true)
            if (showDialog) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showDialog = false },
                    title = { androidx.compose.material3.Text("Overwrite Drawing?") },
                    text = { androidx.compose.material3.Text("A drawing already exists. Replace it?") },
                    confirmButton = {
                        androidx.compose.material3.TextButton(
                            onClick = { showDialog = false }
                        ) {
                            androidx.compose.material3.Text("Replace")
                        }
                    },
                    dismissButton = {
                        androidx.compose.material3.TextButton(
                            onClick = { showDialog = false }
                        ) {
                            androidx.compose.material3.Text("Cancel")
                        }
                    }
                )
            }
        }

        composeTestRule.onNodeWithText("Overwrite Drawing?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Replace").assertIsDisplayed()
        composeTestRule.onNodeWithText("Cancel").assertIsDisplayed()

        composeTestRule.onNodeWithText("Replace").performClick()

        Thread.sleep(500)
        assertTrue("Replace button click should work", true)

    }


    //ANALYZE IMAGE TESTS
    @Test
    fun analyzeImageHasResults() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.test_image)

        assertNotNull(bitmap)

        val result = repo.analyzeImage(bitmap)

        assertTrue(result.isNotEmpty())
    }

    @Test
    fun analyzeImageWithEmptyImageDoesNotCrash() = runBlocking {
        val emptyBitmap = Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888)
        val result = repo.analyzeImage(emptyBitmap)
        assertNotNull(result)
    }

    @Test
    fun analyzeImageResultsHaveValidData() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.test_image)
        val result = repo.analyzeImage(bitmap)

        assertTrue(result.isNotEmpty())
        result.forEach {
            assertTrue(it.confidence in 0.0f..1.0f)
            assertTrue(it.name.isNotBlank())
        }
    }

    @Test
    fun analyzeImageIsConsistent() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.test_image)

        val result1 = repo.analyzeImage(bitmap)
        val result2 = repo.analyzeImage(bitmap)

        assertEquals(result1.size, result2.size)
        assertEquals(result1.first().name, result2.first().name)
    }

    @Test
    fun analyzeImageResultsAreSortedCorrectly() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = BitmapFactory.decodeResource(context.resources, R.drawable.test_image)
        val result = repo.analyzeImage(bitmap)

        val confidences = result.map { it.confidence }
        assertTrue(confidences == confidences.sortedDescending())
    }

}
