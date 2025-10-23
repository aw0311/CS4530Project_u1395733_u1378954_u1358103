package com.example.drawingapplication.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drawings")
data class DrawingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val timestamp: Long,
//    val filePath: String? = null
)

@Entity(tableName = "strokes")
data class StrokeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val drawingId: Long,
    val penColor: Long,    // Store Color as Long (ARGB)
    val penSize: Float,
    val penShape: String,
    val points: String   // Serialize points list as JSON string (list of [x,y])?
)