package com.example.drawingapplication.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap

data class Pen (
    val color: Color,
    val size: Float,
    val shape: StrokeCap
)