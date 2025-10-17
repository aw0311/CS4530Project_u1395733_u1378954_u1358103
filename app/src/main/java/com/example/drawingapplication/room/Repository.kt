package com.example.drawingapplication.room

import com.example.drawingapplication.model.Pen
import com.example.drawingapplication.model.Stroke
import com.example.drawingapplication.room.DrawingDao
import com.example.drawingapplication.room.DrawingEntity
import com.example.drawingapplication.room.StrokeDao
import com.example.drawingapplication.room.StrokeEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.example.drawingapplication.model.BrushType

class DrawingRepository(
    private val scope: CoroutineScope,
    private val drawingDao: DrawingDao,
    private val strokeDao: StrokeDao
) {

    fun getAllDrawings(): Flow<List<DrawingEntity>> = flow {
        emit(drawingDao.getAllDrawings())
    }

    suspend fun getStrokesForDrawing(drawingId: Long): List<Stroke> {
        val strokeEntities = strokeDao.getStrokesForDrawing(drawingId)
        return strokeEntities.map { it.toStroke() }
    }

    fun saveDrawing(drawing: DrawingEntity, strokes: List<Stroke>) {
        scope.launch {
            val drawingId = drawingDao.saveDrawing(drawing)
            val strokeEntities = strokes.map { it.toEntity(drawingId) }
            strokeDao.saveStrokes(strokeEntities)
        }
    }

    // strokeEntity to stroke
    private fun StrokeEntity.toStroke(): Stroke {
        val pointList = Json.decodeFromString<List<List<Float>>>(points).map {
            Offset(it[0], it[1])
        }

        return Stroke(
            points = pointList,
            pen = Pen(
                color = Color(penColor),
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
        return (color.alpha * 255).toLong() shl 24 or
                (color.red * 255).toLong() shl 16 or
                (color.green * 255).toLong() shl 8 or
                (color.blue * 255).toLong()
    }
}
