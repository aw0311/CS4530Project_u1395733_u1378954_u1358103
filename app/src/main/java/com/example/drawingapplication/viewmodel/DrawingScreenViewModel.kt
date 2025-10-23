package com.example.drawingapplication.viewmodel

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.model.Pen
import com.example.drawingapplication.model.Stroke
import com.example.drawingapplication.room.DrawingEntity
import com.example.drawingapplication.room.DrawingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DrawingScreenViewModel(private val repository: DrawingRepository) : ViewModel() {
    private val _pen = MutableStateFlow(Pen(Color(0xFF000000), 10f, BrushType.LINE))
    val pen: StateFlow<Pen> = _pen.asStateFlow()

    private val _strokes = MutableStateFlow<List<Stroke>>(emptyList())
    val strokes: StateFlow<List<Stroke>> = _strokes.asStateFlow()

    private val _currentStroke = MutableStateFlow(Stroke(emptyList(), pen.value))

    fun setSize(newSize: Float) {
        _pen.value = _pen.value.copy(size = newSize)
    }

    fun setColor(newColor: Color) {
        _pen.value = _pen.value.copy(color = newColor)
    }

    fun setShape(newShape: BrushType) {
        _pen.value = _pen.value.copy(shape = newShape)
    }

    fun startDrag(offset: Offset){
        _currentStroke.value = Stroke(listOf(offset), pen.value.copy())
        _strokes.value += _currentStroke.value
    }

    fun onDrag(change: PointerInputChange){
        _currentStroke.value.let { stroke ->
            val updated = stroke.copy(points = stroke.points + change.position)
            _currentStroke.value = updated
            _strokes.value = _strokes.value.dropLast(1) + updated
        }
    }

    fun endDrag(){
        _currentStroke.value = Stroke(emptyList(), pen.value)
    }

    fun clearCanvas() {
        _strokes.value = emptyList()
    }

    fun saveCurrentDrawing(
        name: String,
        overwrite: Boolean = false,
        onResult: (ResultType) -> Unit
    ) {
        viewModelScope.launch {
            val existingDrawing = repository.getDrawingByName(name)
            if (existingDrawing != null && !overwrite) {
                onResult(ResultType.EXISTS)
                return@launch
            }

            if (existingDrawing != null && overwrite) {
                repository.deleteDrawing(existingDrawing.id)
            }

            val drawing = DrawingEntity(
                name = name,
                timestamp = System.currentTimeMillis()
            )
            repository.saveDrawing(drawing, _strokes.value)
            onResult(ResultType.SUCCESS)
        }
    }

    enum class ResultType { SUCCESS, EXISTS, ERROR }

    fun loadDrawing(drawingName: String) {
        viewModelScope.launch {
            val drawing = repository.getDrawingByName(drawingName)
            if (drawing != null) {
                val strokes = repository.getStrokesForDrawing(drawing.id)
                _strokes.value = strokes
            }
        }
    }

}

