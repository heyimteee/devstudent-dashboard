package com.devstudent.feature.focustimeanalysis.model.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [SessionEntity::class], version = 2, exportSchema = false)
abstract class FocusDatabase : RoomDatabase() {

    abstract fun sessionDao(): SessionDao

    companion object {

        private const val NAME = "focus_time.db"

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE sessions ADD COLUMN pickups INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun open(context: Context): FocusDatabase =
            Room.databaseBuilder(context, FocusDatabase::class.java, NAME)
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
