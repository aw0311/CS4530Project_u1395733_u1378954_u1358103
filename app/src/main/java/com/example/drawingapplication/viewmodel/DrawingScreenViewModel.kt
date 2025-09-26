package com.example.drawingapplication.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.lifecycle.ViewModel
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.model.Pen
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DrawingScreenViewModel : ViewModel() {
    private val _pen = MutableStateFlow(Pen(Color(0xFF000000), 10f, BrushType.LINE))
    val pen: StateFlow<Pen> = _pen.asStateFlow()

    fun setSize(newSize: Float) {
        _pen.value = _pen.value.copy(size = newSize)
    }

    fun setColor(newColor: Color) {
        _pen.value = _pen.value.copy(color = newColor)
    }

    fun setShape(newShape: BrushType) {
        _pen.value = _pen.value.copy(shape = newShape)
    }




}

