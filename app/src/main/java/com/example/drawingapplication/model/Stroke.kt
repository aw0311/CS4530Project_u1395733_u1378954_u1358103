package com.example.drawingapplication.model

import androidx.compose.ui.geometry.Offset

data class Stroke(
    val points: List<Offset>,
    val pen: Pen
)