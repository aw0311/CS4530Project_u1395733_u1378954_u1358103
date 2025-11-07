package com.example.drawingapplication.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.toIntSize
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.viewmodel.DrawingScreenViewModel
import com.github.skydoves.colorpicker.compose.ColorEnvelope
import com.github.skydoves.colorpicker.compose.HsvColorPicker
import com.github.skydoves.colorpicker.compose.rememberColorPickerController
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.compose.ui.graphics.asImageBitmap
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import androidx.compose.ui.graphics.asAndroidBitmap

import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.drawingapplication.vision.DetectedObject
import androidx.core.graphics.createBitmap

@Composable
fun DrawingScreen(viewModel: DrawingScreenViewModel, onEditPushed: () -> Unit, drawingName: String? = null) {
    LaunchedEffect(drawingName) {
        if (drawingName != null) {
            viewModel.loadDrawing(drawingName)

        }
    }
    var showColorPicker by remember { mutableStateOf(false) }
    val pen by viewModel.pen.collectAsState()

    val context = LocalContext.current
    var importedImageBitmap by remember { mutableStateOf<ImageBitmap?>(null) }

    val analysisResults by viewModel.analysisResults.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val showAnalysisResults by viewModel.showAnalysisResults.collectAsState()

    val importImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri: Uri? ->
            uri?.let {
                val bitmap = if (Build.VERSION.SDK_INT < 28) {
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source)
                }
                importedImageBitmap = bitmap.asImageBitmap()
            }
        }
    )

    Column {
        DrawingCanvas(
            viewModel = viewModel,
            backgroundImage = importedImageBitmap,
            detectedObjects = if (showAnalysisResults) analysisResults else emptyList())
        Row (
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ){
            Button(
                onClick = { showColorPicker = true },
                modifier = Modifier
                    .padding(end = 8.dp)
                    .testTag("ColorPickerButton")
            ) { Text("Color") }
            if (showColorPicker) {
                ColorPickerDialog(
                    viewModel = viewModel,
                    onDismiss = { showColorPicker = false }
                )
            }

            var expanded by remember { mutableStateOf(false) }
            Box (
                modifier = Modifier.padding(end = 8.dp)
            ){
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

            Button(onClick = {
                viewModel.setColor(Color.White)
                viewModel.setShape(BrushType.CIRCLE)
                viewModel.setSize(50f)
            })
            {
                Text("Eraser")
            }

            Button(
                onClick = {
                    val bitmap = exportDrawingToBitmap(
                        viewModel = viewModel,
                        canvasSize = Size(800f, 800f),
                        backgroundImage = importedImageBitmap
                    )
                    viewModel.analyzeImage(bitmap)
                },
                enabled = !isAnalyzing && importedImageBitmap != null,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                if (isAnalyzing) {
                    Text("Analyzing...")
                } else {
                    Text("Analyze")
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(start = 50.dp, top = 8.dp, end = 50.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally

        ) {
            Text(
                text = "Brush Size: ${pen.size.toInt()}",
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Slider(
                value = pen.size,
                onValueChange = { newSize ->
                    viewModel.setSize(newSize)
                },
                valueRange = 1f..100f,
                steps = 0

            )

            Row (modifier = Modifier
                .fillMaxWidth()
                .padding(top = 15.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                var showSaveDialog by remember { mutableStateOf(false) }

                Button(
                    onClick = { showSaveDialog = true },
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .weight(1f)
                ) {
                    Text("Save Drawing")
                }

                if (showSaveDialog) {
                    SaveDrawingDialog(
                        viewModel = viewModel,
                        onDismiss = { showSaveDialog = false }
                    )
                }

                Button(onClick = { onEditPushed() },
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Text(
                        text = "Edit Drawings"
                    )
                }
            }

            Row (modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val bitmap = exportDrawingToBitmap(
                            viewModel = viewModel,
                            canvasSize = Size(800f, 800f),
                            backgroundImage = importedImageBitmap
                        )

                        // Share the bitmap
                        shareBitmap(context, bitmap)
                    },
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .weight(1f)
                ) {
                    Text("Share")
                }

                Button(
                    onClick = { importImageLauncher.launch("image/*") },
                    modifier = Modifier
                        .weight(1f)
                ) {
                    Text("Import")
                }
            }
        }
    }

    if (showAnalysisResults && analysisResults.isNotEmpty()) {
        AnalysisResultsDialog(
            detectedObjects = analysisResults,
            onDismiss = { viewModel.clearAnalysisResults() }
        )
    }
}

@Composable
fun DrawingCanvas(
    viewModel: DrawingScreenViewModel,
    backgroundImage: ImageBitmap? = null,
    detectedObjects: List<DetectedObject> = emptyList()
) {
    val strokes by viewModel.strokes.collectAsState()
    Text(text = "Loaded strokes: ${strokes.size}")
    Canvas(
        modifier = Modifier
            .aspectRatio(0.7f)
            .padding(top = 85.dp)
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
    ){
    backgroundImage?.let {
        drawImage(
            image = it,
            dstSize = size.toIntSize()
        )
    }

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

        detectedObjects.forEach { obj ->
            val left = obj.boundingBox.left * size.width
            val top = obj.boundingBox.top * size.height
            val right = obj.boundingBox.right * size.width
            val bottom = obj.boundingBox.bottom * size.height

            drawRect(
                color = Color.Red,
                topLeft = Offset(left, top),
                size = Size(right - left, bottom - top),
            )

            drawRect(
                color = Color.Red,
                topLeft = Offset(left, top - 30f),
                size = Size(150f, 25f)
            )

            drawContext.canvas.nativeCanvas.apply {
                drawText(
                    "${obj.name} (${(obj.confidence * 100).toInt()}%",
                    left +5f,
                    top - 10f,
                    android.graphics.Paint().apply {
                        color = android.graphics.Color.WHITE
                        textSize = 20f
                        isFakeBoldText = true
                    }
                )
            }
        }
    }
}

@Composable
fun SaveDrawingDialog(
    viewModel: DrawingScreenViewModel,
    onDismiss: () -> Unit,
) {
    var drawingName by remember { mutableStateOf("") }
    var showOverwriteDialog by remember { mutableStateOf(false) }

    fun trySave(overwrite: Boolean = false) {
        viewModel.saveCurrentDrawing(drawingName, overwrite) { result ->
            when (result) {
                DrawingScreenViewModel.ResultType.SUCCESS -> onDismiss()
                DrawingScreenViewModel.ResultType.EXISTS -> showOverwriteDialog = true
                else -> {}
            }
        }
    }

    if (showOverwriteDialog) {
        AlertDialog(
            onDismissRequest =  { showOverwriteDialog = false },
            title = { Text("Overwrite Drawing?") },
            text = { Text("A drawing named \"$drawingName\" already exists. Replace it?")},
            confirmButton = {
                TextButton(onClick = {
                    trySave(true)
                    showOverwriteDialog = false
                }) { Text("Replace")}
            },
            dismissButton = {
                TextButton(onClick = { showOverwriteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    if (drawingName.isNotBlank()) trySave(false)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        title = { Text("Save Drawing") },
        text = {
            Column {
                Text("Enter a name for your drawing:")
                TextField(
                    value = drawingName,
                    onValueChange = { drawingName = it },
                    singleLine = true
                )
            }
        }
    )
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

fun shareBitmap(context: Context, bitmap: Bitmap) {
    val cachePath = File(context.cacheDir, "shared_images")
    cachePath.mkdirs()
    val file = File(cachePath, "shared_drawing.png")
    FileOutputStream(file).use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }

    val contentUri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, contentUri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(Intent.createChooser(shareIntent, "Share with"))
}

fun exportDrawingToBitmap(
    viewModel: DrawingScreenViewModel,
    canvasSize: Size,
    backgroundImage: ImageBitmap? = null
): Bitmap {
    val strokes = viewModel.strokes.value

    // Create a software bitmap
    val bitmap = createBitmap(canvasSize.width.toInt(), canvasSize.height.toInt())

    val canvas = android.graphics.Canvas(bitmap)

    // Draw white background
    canvas.drawColor(android.graphics.Color.WHITE)

    // Convert and draw background image if present
    backgroundImage?.let { imageBitmap ->
        try {
            // Convert ImageBitmap to a software bitmap
            val backgroundBitmap = imageBitmap.asAndroidBitmap()
            val softwareBitmap = backgroundBitmap.copy(Bitmap.Config.ARGB_8888, false)
            canvas.drawBitmap(softwareBitmap, 0f, 0f, null)
        } catch (e: Exception) {
            println("DEBUG: Error drawing background image: ${e.message}")
        }
    }

    // Draw strokes
    strokes.forEach { stroke ->
        val paint = android.graphics.Paint().apply {
            color = android.graphics.Color.argb(
                (stroke.pen.color.alpha * 255).toInt(),
                (stroke.pen.color.red * 255).toInt(),
                (stroke.pen.color.green * 255).toInt(),
                (stroke.pen.color.blue * 255).toInt()
            )
            strokeWidth = stroke.pen.size
            isAntiAlias = true
        }

        when (stroke.pen.shape) {
            BrushType.LINE -> {
                for (i in 0 until stroke.points.size - 1) {
                    canvas.drawLine(
                        stroke.points[i].x,
                        stroke.points[i].y,
                        stroke.points[i + 1].x,
                        stroke.points[i + 1].y,
                        paint
                    )
                }
            }
            BrushType.CIRCLE -> {
                stroke.points.forEach { point ->
                    canvas.drawCircle(point.x, point.y, stroke.pen.size, paint)
                }
            }
            BrushType.RECTANGLE -> {
                stroke.points.forEach { point ->
                    canvas.drawRect(
                        point.x - 8f,
                        point.y - 8f,
                        point.x - 8f + stroke.pen.size,
                        point.y - 8f + stroke.pen.size,
                        paint
                    )
                }
            }
        }
    }

    return bitmap
}

@Composable
fun AnalysisResultsDialog(
    detectedObjects: List<DetectedObject>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Object Detection Results",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column {
                Text(
                    "Found ${detectedObjects.size} objects:",
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp)
                ) {
                    items(detectedObjects.size) { index ->
                        val obj = detectedObjects[index]
                        DetectedObjectItem(obj)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun DetectedObjectItem(detectedObject: DetectedObject) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = detectedObject.name.replaceFirstChar { it.uppercase() },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Confidence: ${(detectedObject.confidence * 100).toInt()}%",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}
