package com.example.storagelab

import android.content.Context
import androidx.room.*

@Database(
    entities = [CampusNote::class],
    version = 1,
    exportSchema = false
)
abstract class CampusDb : RoomDatabase() {

    abstract fun notes(): CampusNoteDao

    companion object {

        @Volatile
        private var INSTANCE: CampusDb? = null

        fun get(ctx: Context): CampusDb =
            INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    ctx.applicationContext,
                    CampusDb::class.java,
                    "campus_notes.db"
                ).build().also {
                    INSTANCE = it
                }
            }
    }
}