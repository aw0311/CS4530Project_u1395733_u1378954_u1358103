package com.example.drawingapplication.viewmodel

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drawingapplication.authentication.AuthManager
import com.example.drawingapplication.datamodels.CloudDrawing
import com.example.drawingapplication.model.BrushType
import com.example.drawingapplication.model.Pen
import com.example.drawingapplication.model.Stroke
import com.example.drawingapplication.room.DrawingEntity
import com.example.drawingapplication.room.DrawingRepository
import com.example.drawingapplication.datamodels.DetectedObject
import com.example.drawingapplication.datamodels.DrawingUploadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DrawingScreenViewModel(
    private val repository: DrawingRepository,
    private val authManager: AuthManager = AuthManager()
) : ViewModel() {
    private val _pen = MutableStateFlow(Pen(Color(0xFF000000), 10f, BrushType.LINE))
    val pen: StateFlow<Pen> = _pen.asStateFlow()

    private val _strokes = MutableStateFlow<List<Stroke>>(emptyList())
    val strokes: StateFlow<List<Stroke>> = _strokes.asStateFlow()

    private val _currentStroke = MutableStateFlow(Stroke(emptyList(), pen.value))

    private val _analysisResults = MutableStateFlow<List<DetectedObject>>(emptyList())
    val analysisResults: StateFlow<List<DetectedObject>> = _analysisResults.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _showAnalysisResults = MutableStateFlow(false)
    val showAnalysisResults: StateFlow<Boolean> = _showAnalysisResults.asStateFlow()

    private val _uploadState = MutableStateFlow(DrawingUploadState())
    val uploadState: StateFlow<DrawingUploadState> = _uploadState.asStateFlow()

    private val _cloudDrawings = MutableStateFlow<List<CloudDrawing>>(emptyList())
    val cloudDrawings: StateFlow<List<CloudDrawing>> = _cloudDrawings.asStateFlow()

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
        if (!authManager.isUserLoggedIn) {
            onResult(ResultType.ERROR)
            return
        }

        viewModelScope.launch {
            val existingDrawing = repository.getDrawingByNameForUser(name,
                authManager.currentUserId)
            if (existingDrawing != null && !overwrite) {
                onResult(ResultType.EXISTS)
                return@launch
            }

            if (existingDrawing != null && overwrite) {
                repository.deleteUserDrawing(existingDrawing.id,
                    authManager.currentUserId)
            }

            val drawing = DrawingEntity(
                name = name,
                timestamp = System.currentTimeMillis(),
                userId = authManager.currentUserId,
                userEmail = authManager.currentUserEmail
            )
            repository.saveUserDrawing(drawing, _strokes.value)
            onResult(ResultType.SUCCESS)
        }
    }

    enum class ResultType { SUCCESS, EXISTS, ERROR }

    fun loadDrawing(drawingName: String) {
        if (!authManager.isUserLoggedIn) return

        viewModelScope.launch {
            val drawing = repository.getDrawingByNameForUser(drawingName,
                authManager.currentUserId)
            if (drawing != null) {
                val strokes = repository.getStrokesForDrawing(drawing.id)
                _strokes.value = strokes
            }
        }
    }

    fun analyzeImage(bitmap: Bitmap) {
        _isAnalyzing.value = true
        _analysisResults.value = emptyList()

        viewModelScope.launch {
            val detectedObjects = repository.analyzeImage(bitmap)
            _analysisResults.value = detectedObjects
            _showAnalysisResults.value = true
            _isAnalyzing.value = false
        }
    }

    fun clearAnalysisResults() {
        _analysisResults.value = emptyList()
        _showAnalysisResults.value = false
    }

    fun toggleAnalysisResults() {
        _showAnalysisResults.value = !_showAnalysisResults.value
    }

    // cloud

    init {
        viewModelScope.launch {
            repository.getUploadState().collect { state ->
                _uploadState.value = state
            }
        }

        if (authManager.isUserLoggedIn) {
            loadCloudDrawings()
        }
    }

    fun saveCurrentDrawingToCloud(
        name: String,
        bitmap: Bitmap,
        overwrite: Boolean = false,
        onResult: (ResultType) -> Unit
    ) {
        if (!authManager.isUserLoggedIn) {
            onResult(ResultType.ERROR)
            return
        }

        viewModelScope.launch {
            val existingDrawing = repository.getDrawingByNameForUser(name, authManager.currentUserId)

            if (existingDrawing != null && ! overwrite) {
                onResult(ResultType.EXISTS)
                return@launch
            }

            if (existingDrawing != null && overwrite) {
                repository.deleteUserDrawing(existingDrawing.id, authManager.currentUserId)
            }

            val drawing = DrawingEntity(
                name = name,
                timestamp = System.currentTimeMillis(),
                userId = authManager.currentUserId,
                userEmail = authManager.currentUserEmail
            )

            val result = repository.saveUserDrawingToCloud(drawing, _strokes.value, bitmap)

            when {
                result.isSuccess -> {
                    loadCloudDrawings()
                    onResult(ResultType.SUCCESS)
                }
                else -> onResult(ResultType.ERROR)
            }
        }
    }

    fun loadCloudDrawings() {
        viewModelScope.launch {
            if (authManager.isUserLoggedIn) {
                repository.syncUserDrawingsFromCloud().onSuccess { drawings ->
                    _cloudDrawings.value = drawings
                }
            }
        }
    }

    fun shareDrawingWithUser(drawingName: String, recipientEmail: String, bitmap: Bitmap, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val result = repository.shareDrawing(bitmap, drawingName, recipientEmail)
            if (result.isSuccess) {
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }

}

