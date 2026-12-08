package com.devstudent.feature.focustimeanalysis.model.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SessionEntity::class], version = 1, exportSchema = false)
abstract class FocusDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao

    companion object {

        private const val NAME = "focus_time.db"

        fun open(context: Context): FocusDatabase =
            Room.databaseBuilder(context, FocusDatabase::class.java, NAME).build()
    }
}
