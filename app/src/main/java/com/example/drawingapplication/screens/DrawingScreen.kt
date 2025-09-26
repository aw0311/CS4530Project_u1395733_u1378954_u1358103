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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
            Button(onClick = { viewModel.setColor(Color.Black) }) { Text("Black") }
        }
        Row{
            Button(onClick = { viewModel.setShape(BrushType.LINE) }) { Text("Line") }
            Button(onClick = { viewModel.setShape(BrushType.CIRCLE) }) { Text("Circle") }
            Button(onClick = { viewModel.setShape(BrushType.RECTANGLE) }) { Text("Rect") }

            var expanded by remember { mutableStateOf(false) }
            Box {
                Button(onClick = { expanded = true }) {
                    Text("Size")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("5") },
                        onClick = {
                            viewModel.setSize(5f)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("10") },
                        onClick = {
                            viewModel.setSize(10f)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("25") },
                        onClick = {
                            viewModel.setSize(25f)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("50") },
                        onClick = {
                            viewModel.setSize(50f)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DrawingCanvas(viewModel: DrawingScreenViewModel) {
    val strokes by viewModel.strokes.collectAsState()

    Canvas(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(5.dp)
            .border(2.dp, Color.Black)
            .background(Color.White)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        viewModel.startDrag(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        viewModel.onDrag(change)
                    },
                    onDragEnd = { viewModel.endDrag() }
                )
            }
    ) {
        strokes.forEach { stroke ->
            when (stroke.pen.shape) {
                BrushType.LINE -> {
                    for (i in 0 until stroke.points.size - 1) {
                        drawLine(stroke.pen.color, stroke.points[i], stroke.points[i + 1], strokeWidth = stroke.pen.size)
                    }
                }
                BrushType.CIRCLE -> {
                    stroke.points.forEach { point ->
                        drawCircle(stroke.pen.color, radius = stroke.pen.size, center = point)
                    }
                }
                BrushType.RECTANGLE -> {
                    stroke.points.forEach { point ->
                        drawRect(
                            stroke.pen.color,
                            topLeft = Offset(point.x - 8f, point.y - 8f),
                            size = Size(stroke.pen.size, stroke.pen.size)
                        )
                    }
                }
            }
        }
    }
}

