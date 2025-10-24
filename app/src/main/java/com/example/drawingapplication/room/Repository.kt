package com.example.drawingapplication.room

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

class DrawingRepository(
    private val scope: CoroutineScope,
    private val drawingDao: DrawingDao,
    private val strokeDao: StrokeDao
) {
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
