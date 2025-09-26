package com.example.drawingapplication.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel


@Composable
fun DrawingScreen(viewModel: DrawingScreenViewModel) {
    Column {
        DrawingCanvas(viewModel = viewModel)
        Row {
            Button(onClick = { viewModel.setColor(Color.Red) }) { Text("Red") }
            Button(onClick = { viewModel.setColor(Color.Blue) }) { Text("Blue") }
            Button(onClick = { viewModel.setShape(BrushType.LINE) }) { Text("Line") }
            Button(onClick = { viewModel.setShape(BrushType.CIRCLE) }) { Text("Circle") }
            Button(onClick = { viewModel.setShape(BrushType.RECTANGLE) }) { Text("Rect") }
        }
    }
}

@Composable
fun DrawingCanvas(viewModel: DrawingScreenViewModel) {
    var strokes by remember { mutableStateOf(listOf<List<Offset>>()) }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    val pen by viewModel.pen.collectAsState()
    val brushType = pen.shape

    Canvas(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(5.dp)
            .border(2.dp, Color.Black)
            .background(Color.White)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentStroke = listOf(offset)
                        strokes = strokes + listOf(currentStroke)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        currentStroke = currentStroke + change.position
                        strokes = strokes.dropLast(1) + listOf(currentStroke)
                    },
                    onDragEnd = { currentStroke = emptyList() }
                )
            }
    ) {
        strokes.forEach { stroke ->
            when (brushType) {
                BrushType.LINE -> {
                    for (i in 0 until stroke.size - 1) {
                        drawLine(pen.color, stroke[i], stroke[i + 1], strokeWidth = pen.size)
                    }
                }
                BrushType.CIRCLE -> {
                    stroke.forEach { point ->
                        drawCircle(pen.color, radius = pen.size, center = point)
                    }
                }
                BrushType.RECTANGLE -> {
                    stroke.forEach { point ->
                        drawRect(
                            pen.color,
                            topLeft = Offset(point.x - 8f, point.y - 8f),
                            size = Size(pen.size, pen.size)
                        )
                    }
                }
            }
        }
    }
}

