package com.example.drawingapplication.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.paddingFrom
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController

@Composable
fun DrawingScreen(viewModel: DrawingScreenViewModel) {
    var showColorPicker by remember { mutableStateOf(false) }

    Column {
        DrawingCanvas(viewModel = viewModel)
        Text(
            text = "Pen color:",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        )
        Row {
            Button(
                onClick = { showColorPicker = true },
                modifier = Modifier.testTag("ColorPickerButton")
            ) { Text("Pick Color") }
        }
        if (showColorPicker) {
            ColorPickerDialog(
                viewModel = viewModel,
                onDismiss = { showColorPicker = false }
            )
        }
        Text(
            text = "Pen shape:",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp, top = 8.dp)
        )
        Row{
            var expanded by remember { mutableStateOf(false) }
            Box {
                Button(onClick = { expanded = true }) {
                    Text("Brush")
                }
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Line") },
                        onClick = {
                            viewModel.setShape(BrushType.LINE)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Circle") },
                        onClick = {
                            viewModel.setShape(BrushType.CIRCLE)
                            expanded = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Rect") },
                        onClick = {
                            viewModel.setShape(BrushType.RECTANGLE)
                            expanded = false
                        }
                    )
                }
            }

            var expanded2 by remember { mutableStateOf(false) }
            Box {
                Button(onClick = { expanded2 = true }) {
                    Text("Size")
                }
                DropdownMenu(
                    expanded = expanded2,
                    onDismissRequest = { expanded2 = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("5") },
                        onClick = {
                            viewModel.setSize(5f)
                            expanded2 = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("10") },
                        onClick = {
                            viewModel.setSize(10f)
                            expanded2 = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("25") },
                        onClick = {
                            viewModel.setSize(25f)
                            expanded2 = false
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("50") },
                        onClick = {
                            viewModel.setSize(50f)
                            expanded2 = false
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
            .clipToBounds()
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


@Composable
fun ColorPickerDialog(viewModel: DrawingScreenViewModel, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        },
        text = {
            val controller = rememberColorPickerController()
            HsvColorPicker(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .padding(10.dp),
                controller = controller,
                onColorChanged = { envelope: ColorEnvelope ->
                    viewModel.setColor(envelope.color)
                }
            )
        }
    )
}

