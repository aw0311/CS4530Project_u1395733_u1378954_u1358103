package com.example.drawingapplication.room

import android.app.Application
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class DrawingApplication : Application() {

    val appScope = CoroutineScope(SupervisorJob())

    val database: DrawingDatabase by lazy {
        Room.databaseBuilder(
            applicationContext,
            DrawingDatabase::class.java,
            "drawing_database"
        ).fallbackToDestructiveMigration().build()
    }

    val repository: DrawingRepository by lazy {
//        DrawingRepository(appScope, database.drawingDao(), database.strokeDao())
        DrawingRepository.getInstance(appScope, database)
    }

}