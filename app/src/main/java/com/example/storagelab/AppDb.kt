package com.example.storagelab

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [RoomStudent::class, Course::class],
    version = 2,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {

    abstract fun students(): StudentDao
    abstract fun courses(): CourseDao

    companion object {

        @Volatile
        private var INSTANCE: AppDb? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE students ADD COLUMN phone TEXT"
                )

                db.execSQL(
                    "ALTER TABLE courses ADD COLUMN lecturer TEXT"
                )
            }
        }

        fun get(ctx: Context): AppDb =
            INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    ctx.applicationContext,
                    AppDb::class.java,
                    "room_school.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also {
                        INSTANCE = it
                    }
            }
    }
}