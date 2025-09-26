package com.example.drawingapplication.model

import androidx.compose.ui.graphics.Color

enum class BrushType {
    LINE, CIRCLE, RECTANGLE
}

data class Pen (
    val color: Color,
    val size: Float,
    val shape: BrushType
)