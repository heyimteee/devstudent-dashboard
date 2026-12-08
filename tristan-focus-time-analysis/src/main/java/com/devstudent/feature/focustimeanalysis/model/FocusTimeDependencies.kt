package com.devstudent.feature.focustimeanalysis.model

import android.content.Context
import com.devstudent.feature.focustimeanalysis.model.database.FocusDatabase

object FocusTimeDependencies {

    @Volatile
    private var repository: SessionRepository? = null

    fun sessions(context: Context): SessionRepository =
        repository ?: synchronized(this) {
            repository ?: SessionRepository(
                FocusDatabase.open(context.applicationContext).sessionDao(),
            ).also { repository = it }
        }
}
