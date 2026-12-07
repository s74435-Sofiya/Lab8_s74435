package com.example.storagelab

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CourseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add(course: Course)

    @Query("DELETE FROM courses WHERE code = :code")
    suspend fun delete(code: String)

    @Query("SELECT * FROM courses ORDER BY code")
    fun all(): Flow<List<Course>>

    @Query("SELECT * FROM courses WHERE credit = :credit")
    fun filter(credit: Int): Flow<List<Course>>
}