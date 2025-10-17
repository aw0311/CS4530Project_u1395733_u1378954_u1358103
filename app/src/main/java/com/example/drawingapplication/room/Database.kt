package com.example.drawingapplication.room

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [DrawingEntity::class, StrokeEntity::class], version = 1)
//@TypeConverters(Converters::class)
abstract class DrawingDatabase : RoomDatabase() {
    abstract fun drawingDao(): DrawingDao
    abstract fun strokeDao(): StrokeDao
}


@Dao
interface DrawingDao {
    @Query("SELECT * FROM drawings ORDER BY timestamp DESC")
    fun getAllDrawings(): List<DrawingEntity>

    @Insert
    suspend fun insertDrawing(drawing: DrawingEntity): Long
}

@Dao
interface StrokeDao {
    @Query("SELECT * FROM strokes WHERE drawingId = :drawingId")
    suspend fun getStrokesForDrawing(drawingId: Long): List<StrokeEntity>

    @Insert
    suspend fun insertStrokes(strokes: List<StrokeEntity>)
}