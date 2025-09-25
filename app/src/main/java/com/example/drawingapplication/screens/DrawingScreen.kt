package com.example.drawingapplication.screens

import androidx.compose.ui.graphics.Path
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color



import com.example.drawingapplication.viewmodel.DrawingScreenViewModel

@Composable

fun DrawingScreen(
                  viewModel: DrawingScreenViewModel,
                  modifier: Modifier = Modifier
) {
    val pen by viewModel.pen.collectAsState()

    var path by remember { mutableStateOf(Path()) }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(18.dp)
            .border(5.dp, Color(0xFF000000))


            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        path = Path().apply {
                            moveTo(offset.x, offset.y)
                        }
                    },
                    onDrag = { _, offsetChange ->
                        path = Path().apply {
                            addPath(path)
                            relativeLineTo(offsetChange.x, offsetChange.y)
                        }
                    }
                )
            }

    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPath(
                path = path,
                color = pen.color,
                style = Stroke(
                    width = pen.size,
                    cap = pen.shape,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}


