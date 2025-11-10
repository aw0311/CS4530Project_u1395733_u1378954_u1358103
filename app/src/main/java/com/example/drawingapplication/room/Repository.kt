package com.example.drawingapplication.room

import android.graphics.Bitmap
import android.util.Base64
import android.util.Log
import com.example.drawingapplication.model.Pen
import com.example.drawingapplication.model.Stroke
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.vision.VisionApiResponse
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import io.ktor.client.engine.android.Android
import com.example.drawingapplication.BuildConfig
import com.example.drawingapplication.vision.BoundingBox
import com.example.drawingapplication.vision.DetectedObject
import com.example.drawingapplication.vision.Feature
import com.example.drawingapplication.vision.VisionApiRequest
import com.example.drawingapplication.vision.VisionImage
import com.example.drawingapplication.vision.VisionRequest
import com.example.drawingapplication.vision.NormalizedVertex
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.io.ByteArrayOutputStream
import androidx.core.graphics.scale
import androidx.privacysandbox.tools.core.model.Type
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.decodeFromString

class DrawingRepository(
    private val scope: CoroutineScope,
    private val drawingDao: DrawingDao,
    private val strokeDao: StrokeDao
) {
    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                prettyPrint = true
            })
        }
    }

    companion object {
        @Volatile private var INSTANCE: DrawingRepository? = null

        fun getInstance(scope: CoroutineScope, db: DrawingDatabase): DrawingRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: DrawingRepository(scope, db.drawingDao(), db.strokeDao()).also {
                    INSTANCE = it
                }
            }
        }
    }

    fun getAllDrawings(): Flow<List<DrawingEntity>> = drawingDao.getAllDrawings()


    suspend fun getStrokesForDrawing(drawingId: Long): List<Stroke> {
        val strokeEntities = strokeDao.getStrokesForDrawing(drawingId)
        return strokeEntities.map { it.toStroke() }
    }

    suspend fun getDrawingByName(name: String): DrawingEntity? = withContext(Dispatchers.IO) {
        drawingDao.getDrawingByName(name)
    }

    suspend fun saveDrawing(drawing: DrawingEntity, strokes: List<Stroke>) = withContext(Dispatchers.IO) {
        val drawingId = drawingDao.saveDrawing(drawing)
        val strokeEntities = strokes.map { it.toEntity(drawingId) }
        strokeDao.saveStrokes(strokeEntities)
    }

    suspend fun deleteDrawing(drawingId: Long) = withContext(Dispatchers.IO) {
        strokeDao.deleteStrokesForDrawing(drawingId)
        drawingDao.deleteDrawingById(drawingId)
    }

    suspend fun saveDrawingAndWait(drawing: DrawingEntity, strokes: List<Stroke>) {
        saveDrawing(drawing, strokes)
    }

    suspend fun deleteDrawingAndWait(drawingId: Long) {
        deleteDrawing(drawingId)
    }

    suspend fun analyzeImage(bitmap: Bitmap): List<DetectedObject> {
        val resized = bitmap.scale(640, 480)
        val base64Image = bitmapToBase64(resized)

        println("DEBUG: Testing Object Localization with base64 length: ${base64Image.length}")

        val request1 = VisionApiRequest(
            requests = listOf(
                VisionRequest(
                    image = VisionImage(content = base64Image),
                    features = listOf(
                        Feature(type = "OBJECT_LOCALIZATION", maxResults = 10)
                    )
                )
            )
        )

        // 1️⃣ Convert your request to a JSON string
        val jsonRequestString = Json.encodeToString(request1)

        // 2️⃣ Log the request in chunks
        jsonRequestString.chunked(1000).forEachIndexed { index, chunk ->
            Log.d("DEBUG_REQUEST_JSON", "Chunk $index:\n$chunk")
        }

        try {
            val response1 = client.post(
                "https://vision.googleapis.com/v1/images:annotate?key=${BuildConfig.VISION_API_KEY}") {
                contentType(ContentType.Application.Json)
                setBody(request1)
            }.bodyAsText()

            // Split long strings into chunks
            response1.chunked(1000).forEach { chunk ->
                Log.d("DEBUG", chunk)
            }

//            println("DEBUG: Object Localization Response: $response1")

            val json = Json { ignoreUnknownKeys = true }
            val visionResponse = json.decodeFromString<VisionApiResponse>(response1)

            val objects = processVisionResponse(visionResponse)

            if (objects.isNotEmpty()) {
                println("DEBUG: Success! Found ${objects.size} objects with Object Localization")
                return objects
            } else {
                println("DEBUG: No objects found with Object Localization, trying Label Detection...")

                val request2 = VisionApiRequest(
                    requests = listOf(
                        VisionRequest(
                            image = VisionImage(content = base64Image),
                            features = listOf(
                                Feature(type = "LABEL_DETECTION", maxResults = 10)
                            )
                        )
                    )
                )

                val response2 = client.post(
                    "https://vision.googleapis.com/v1/images:annotate?key=${BuildConfig.VISION_API_KEY}") {
                    contentType(ContentType.Application.Json)
                    setBody(request2)
                }.bodyAsText()

                println("DEBUG: Label Detection Response: $response2")

                val labelResponse = json.decodeFromString<VisionApiResponse>(response2)
                return processVisionResponse(labelResponse)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return emptyList()
        }
    }

    private fun processVisionResponse(response: VisionApiResponse): List<DetectedObject> {
        val detectedObjects = mutableListOf<DetectedObject>()

//        response.responses?.forEach { visionResponse ->
//            visionResponse.localizedObjectAnnotations?.forEach { annotation ->
        response.responses?.forEach { visionResponse ->
            visionResponse.localizedObjectAnnotations?.forEach { annotation ->
                // 🧭 Add your debug logs right here:
                println("DEBUG: Detected object: ${annotation.name}, score=${annotation.score}")
                annotation.boundingPoly.normalizedVertices.forEachIndexed { index, vertex ->
                    println("DEBUG: Vertex $index: (x=${vertex.x}, y=${vertex.y})")
                }
                val boundingBox = calculateBoundingBox(annotation.boundingPoly.normalizedVertices)

                detectedObjects.add(
                    DetectedObject(
                        name = annotation.name ?: "",
                        confidence = annotation.score ?: 0f,
                        boundingBox = boundingBox
                    )
                )
            }

            visionResponse.labelAnnotations?.forEach { label ->
                detectedObjects.add(
                    DetectedObject(
                        name = label.description ?: "",
                        confidence = label.score ?: 0f,
                        boundingBox = BoundingBox(0f, 0f, 1f, 1f)
                    )
                )
            }
        }

        return detectedObjects.sortedByDescending { it.confidence }
    }

    private fun calculateBoundingBox(vertices: List<NormalizedVertex>): BoundingBox {
        if (vertices.size < 4) return BoundingBox(0f, 0f ,1f, 1f)

        val left = vertices.minOf { it.x }
        val top = vertices.minOf { it.y }
        val right = vertices.maxOf { it.x }
        val bottom = vertices.maxOf { it.y }

        return BoundingBox(left, top, right, bottom)
    }

//    fun BoundingBox.toCanvasRect(canvasWidth: Float, canvasHeight: Float): androidx.compose.ui.geometry.Rect {
//        return androidx.compose.ui.geometry.Rect(
//            left = left * canvasWidth,
//            top = top * canvasHeight,
//            right = right * canvasWidth,
//            bottom = bottom * canvasHeight
//        )
//    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, output)
        val byteArray = output.toByteArray()
        return Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    // strokeEntity to stroke
    private fun StrokeEntity.toStroke(): Stroke {
        val pointList = Json.decodeFromString<List<List<Float>>>(points).map {
            Offset(it[0], it[1])
        }

        return Stroke(
            points = pointList,
            pen = Pen(
                color = longToColor(penColor),
                size = penSize,
                shape = BrushType.valueOf(penShape)
            )
        )
    }

    // stroke to strokeEntity
    private fun Stroke.toEntity(drawingId: Long): StrokeEntity {
        val pointList = points.map { listOf(it.x, it.y) }
        val jsonPoints = Json.encodeToString(pointList)

        return StrokeEntity(
            drawingId = drawingId,
            penColor = colorToLong(pen.color),
            penSize = pen.size,
            penShape = pen.shape.name,
            points = jsonPoints
        )
    }

    // color to long
    private fun colorToLong(color: Color): Long {
        val a = (color.alpha * 255).toLong() and 0xFF
        val r = (color.red * 255).toLong() and 0xFF
        val g = (color.green * 255).toLong() and 0xFF
        val b = (color.blue * 255).toLong() and 0xFF
        return (a shl 24) or (r shl 16) or (g shl 8) or b
    }

    // long to color
    private fun longToColor(value: Long): Color {
        val a = ((value shr 24) and 0xFF) / 255f
        val r = ((value shr 16) and 0xFF) / 255f
        val g = ((value shr 8) and 0xFF) / 255f
        val b = (value and 0xFF) / 255f
        return Color(r, g, b, a)
    }
}
