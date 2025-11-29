package com.example.drawingapplication.room

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Database(entities = [DrawingEntity::class, StrokeEntity::class], version = 2)
//@TypeConverters(Converters::class)
abstract class DrawingDatabase : RoomDatabase() {
    abstract fun drawingDao(): DrawingDao
    abstract fun strokeDao(): StrokeDao
}


@Dao
interface DrawingDao {
    @Query("SELECT * FROM drawings ORDER BY timestamp DESC")
    fun getAllDrawings(): Flow<List<DrawingEntity>>

    @Query("SELECT * FROM drawings WHERE name = :name AND userId = :userId LIMIT 1")
    suspend fun getDrawingByNameAndUser(name: String, userId: String): DrawingEntity?

    @Insert
    suspend fun saveDrawing(drawing: DrawingEntity): Long

    @Query("SELECT * FROM drawings WHERE name = :name LIMIT 1")
    suspend fun getDrawingByName(name: String): DrawingEntity?

    @Query("SELECT * FROM drawings WHERE id = :id LIMIT 1")
    suspend fun getDrawingById(id: Long): DrawingEntity?

    @Query("DELETE FROM drawings WHERE id = :id")
    suspend fun deleteDrawingById(id: Long)

    @Delete
    suspend fun deleteDrawing(drawing: DrawingEntity)
}

@Dao
interface StrokeDao {
    @Query("SELECT * FROM strokes WHERE drawingId = :drawingId")
    suspend fun getStrokesForDrawing(drawingId: Long): List<StrokeEntity>

    @Insert
    suspend fun saveStrokes(strokes: List<StrokeEntity>)

    @Query("DELETE FROM strokes WHERE drawingId = :drawingId")
    suspend fun deleteStrokesForDrawing(drawingId: Long)
}