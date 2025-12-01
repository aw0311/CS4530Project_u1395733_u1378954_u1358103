package com.example.drawingapplication.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drawings")
data class DrawingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val timestamp: Long,
    val userId: String? = null,
    val userEmail: String? = null,
    val cloudDocumentId: String? = null,
    val cloudImageUrl: String? = null,
    val isSynced: Boolean = false
)

@Entity(tableName = "strokes")
data class StrokeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val drawingId: Long,
    val penColor: Long,
    val penSize: Float,
    val penShape: String,
    val points: String
)