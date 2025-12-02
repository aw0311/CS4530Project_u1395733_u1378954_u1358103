package com.example.drawingapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.drawingapplication.authentication.AuthManager
import com.example.drawingapplication.datamodels.CloudDrawing
import com.example.drawingapplication.room.DrawingRepository
import com.example.drawingapplication.room.DrawingEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainScreenViewModel(
    private val repository: DrawingRepository,
    private val authManager: AuthManager = AuthManager()
) : ViewModel() {

    // Local drawings - filtered by current user
    val userDrawings: StateFlow<List<DrawingEntity>> = authManager.currentUser
        .combine(repository.getAllDrawings()) { user, allDrawings ->
            if (user != null) {
                allDrawings.filter { it.userId == user.uid}
            } else {
                emptyList()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Cloud drawings state
    private val _cloudDrawings = MutableStateFlow<List<CloudDrawing>>(emptyList())
    val cloudDrawings: StateFlow<List<CloudDrawing>> = _cloudDrawings.asStateFlow()

    // Loading state for cloud operations
    private val _isLoadingCloud = MutableStateFlow(false)
    val isLoadingCloud: StateFlow<Boolean> = _isLoadingCloud.asStateFlow()

    // Error state for cloud operations
    private val _cloudError = MutableStateFlow<String?>(null)
    val cloudError: StateFlow<String?> = _cloudError.asStateFlow()

    private val _sharedByMe = MutableStateFlow<List<CloudDrawing>>(emptyList())
    val sharedByMe: StateFlow<List<CloudDrawing>> = _sharedByMe

    private val _sharedWithMe = MutableStateFlow<List<CloudDrawing>>(emptyList())
    val sharedWithMe: StateFlow<List<CloudDrawing>> = _sharedWithMe

    init {
        // Load cloud drawings when ViewModel is created (if user is logged in)
        loadCloudDrawings()

        // Observe user changes to refresh cloud drawings
        viewModelScope.launch {
            authManager.currentUser.collect { user ->
                if (user != null) {
                    loadCloudDrawings()
                } else {
                    // Clear cloud drawings when user signs out
                    _cloudDrawings.value = emptyList()
                }
            }
        }
    }

    fun deleteDrawing(drawing: DrawingEntity) {
        viewModelScope.launch {
            if (drawing.userId == authManager.currentUserId) {
                try {
                    repository.deleteUserDrawing(drawing.id, authManager.currentUserId)
                } catch (e: SecurityException) {
                    _cloudError.value = "Not authorized to delete this drawing"
                } catch (e: Exception) {
                    _cloudError.value = "Failed to delete drawing: ${e.message}"
                }
            } else {
                _cloudError.value = "User not authorized to delete this drawing"
            }
        }
    }

    // Cloud backup functionality

    fun loadCloudDrawings() {
        if (!authManager.isUserLoggedIn) {
            _cloudDrawings.value = emptyList()
            return
        }

        viewModelScope.launch {
            _isLoadingCloud.value = true
            _cloudError.value = null

            try {
                val result = repository.getCloudDrawings()
                _cloudDrawings.value = result
            } catch (e: Exception) {
                _cloudError.value = "Failed to load cloud drawings: ${e.message}"
                _cloudDrawings.value = emptyList()
            } finally {
                _isLoadingCloud.value = false
            }
        }
    }

    fun refreshCloudDrawings() {
        loadCloudDrawings()
    }

    fun deleteCloudDrawing(cloudDrawing: CloudDrawing) {
        viewModelScope.launch {
            _isLoadingCloud.value = true
            _cloudError.value = null

            try {
                val result = repository.deleteCloudDrawing(cloudDrawing.id)
                if (result.isSuccess) {
                    // Remove from local state
                    _cloudDrawings.value = _cloudDrawings.value.filter { it.id != cloudDrawing.id }

                    // Also delete the local drawing if it exists
                    val localDrawing = userDrawings.value.find { it.cloudDocumentId == cloudDrawing.id }
                    localDrawing?.let {
                        deleteDrawing(it)
                    }
                } else {
                    _cloudError.value = "Failed to delete cloud drawing"
                }
            } catch (e: Exception) {
                _cloudError.value = "Failed to delete cloud drawing: ${e.message}"
            } finally {
                _isLoadingCloud.value = false
            }
        }
    }

    fun syncAllDrawings() {
        viewModelScope.launch {
            _isLoadingCloud.value = true
            _cloudError.value = null

            try {
                val result = repository.syncUserDrawingsFromCloud()
                if (result.isSuccess) {
                    _cloudDrawings.value = result.getOrThrow()
                    // The sync operation also updates local database with cloud drawings
                } else {
                    _cloudError.value = "Failed to sync drawings with cloud"
                }
            } catch (e: Exception) {
                _cloudError.value = "Failed to sync drawings: ${e.message}"
            } finally {
                _isLoadingCloud.value = false
            }
        }
    }

    fun clearCloudError() {
        _cloudError.value = null
    }

//    // Check if a local drawing is also available in cloud
//    fun isDrawingInCloud(localDrawing: DrawingEntity): Boolean {
//        return localDrawing.isSynced || _cloudDrawings.value.any { it.localDrawingId == localDrawing.id }
//    }
//
//    // Get cloud drawing info for a local drawing
//    fun getCloudDrawingForLocal(localDrawing: DrawingEntity): CloudDrawing? {
//        return _cloudDrawings.value.find { it.localDrawingId == localDrawing.id }
//    }

    fun loadSharedByMe(userId: String) {
        viewModelScope.launch {
            try {
                _sharedByMe.value = repository.getSharedByMe(userId)
            } catch (e: Exception) {
                _cloudError.value = "Failed to load shared-by-me drawings: ${e.message}"
            }
        }
    }

    fun loadSharedWithMe(userEmail: String) {
        viewModelScope.launch {
            try {
                _sharedWithMe.value = repository.getSharedWithMe(userEmail)
            } catch (e: Exception) {
                _cloudError.value = "Failed to load shared-with-me drawings: ${e.message}"
            }
        }
    }

    fun deleteSharedDrawing(cloudDrawing: CloudDrawing) {
        viewModelScope.launch {
            _isLoadingCloud.value = true
            _cloudError.value = null

            try {
                val result = repository.deleteSharedDrawing(cloudDrawing.id)
                if (result.isSuccess) {
                    // Remove the deleted drawing from the local list
                    _sharedByMe.value = _sharedByMe.value.filter { it.id != cloudDrawing.id }

                    // Optionally, you may want to remove the local drawing as well
                    val localDrawing = userDrawings.value.find { it.cloudDocumentId == cloudDrawing.id }
                    localDrawing?.let {
                        deleteDrawing(it)  // Delete the local copy if required
                    }
                } else {
                    _cloudError.value = "Failed to delete shared drawing"
                }
            } catch (e: Exception) {
                _cloudError.value = "Failed to delete shared drawing: ${e.message}"
            } finally {
                _isLoadingCloud.value = false
            }
        }
    }
}

class MainScreenViewModelFactory(
    private val repository: DrawingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainScreenViewModel::class.java)) {
            return MainScreenViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}