package com.devstudent.feature.focustimeanalysis.model

import android.content.Context
import com.devstudent.feature.focustimeanalysis.model.database.FocusDatabase

object FocusTimeDependencies {

    @Volatile
    private var repository: SessionRepository? = null

    fun sessions(context: Context): SessionRepository =
        repository ?: synchronized(this) {
            repository ?: RoomSessionRepository(
                FocusDatabase.open(context.applicationContext),
            ).also { repository = it }
        }
}
