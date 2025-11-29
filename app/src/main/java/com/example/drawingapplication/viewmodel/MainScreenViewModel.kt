package com.example.drawingapplication.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.drawingapplication.authentication.AuthManager
import com.example.drawingapplication.room.DrawingRepository
import com.example.drawingapplication.room.DrawingEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainScreenViewModel(
    private val repository: DrawingRepository,
    private val authManager: AuthManager = AuthManager()
) : ViewModel() {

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

    fun deleteDrawing(drawing: DrawingEntity) {
        viewModelScope.launch {
            if (drawing.userId == authManager.currentUserId) {
                repository.deleteUserDrawing(drawing.id, authManager.currentUserId)
            } else {
                throw SecurityException("User not authorized to delete this drawing")
            }
        }
    }
}

class MainScreenViewModelFactory(
    private val repository: DrawingRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainScreenViewModel::class.java)) {
            return MainScreenViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

