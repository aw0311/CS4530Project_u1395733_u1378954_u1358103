package com.example.drawingapplication.authentication

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthManager {
    private val auth: FirebaseAuth = Firebase.auth

    private val _currentUser = MutableStateFlow(auth.currentUser)
    val currentUser: StateFlow<FirebaseUser?> =
        _currentUser.asStateFlow()
    val currentUserId get() = auth.currentUser?.uid ?: ""
    val currentUserEmail get() = auth.currentUser?.email ?: ""
    val isUserLoggedIn get() = auth.currentUser != null

    init {
        auth.addAuthStateListener { firebaseAuth ->
            _currentUser.value = firebaseAuth.currentUser
        }
    }

    fun requireUserId(): String {
        return currentUserId.ifEmpty {
            throw IllegalStateException("User must be logged in to perform this action")
        }
    }

    fun signOut() {
        auth.signOut()
    }
}