package com.example.storagelab

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {

    @Insert
    suspend fun insert(s: RoomStudent)

    @Update
    suspend fun update(s: RoomStudent)

    @Delete
    suspend fun delete(s: RoomStudent)

    @Query("SELECT * FROM students ORDER BY id")
    fun all(): Flow<List<RoomStudent>>

    @Query("SELECT * FROM students WHERE name LIKE '%' || :term || '%' ORDER BY name")
    fun search(term: String): Flow<List<RoomStudent>>

    @Query("SELECT COUNT(*) FROM students")
    fun countNow(): Int

    @Query("SELECT COUNT(*) FROM students")
    suspend fun countSafe(): Int
}