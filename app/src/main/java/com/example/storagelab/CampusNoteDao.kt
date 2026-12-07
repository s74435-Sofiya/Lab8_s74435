package com.example.storagelab

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CampusNoteDao {

    @Insert
    suspend fun insert(note: CampusNote)

    @Update
    suspend fun update(note: CampusNote)

    @Delete
    suspend fun delete(note: CampusNote)

    @Query("SELECT * FROM notes ORDER BY createdAt DESC")
    fun all(): Flow<List<CampusNote>>

    @Query("SELECT * FROM notes WHERE title LIKE '%' || :term || '%' ORDER BY createdAt DESC")
    fun search(term: String): Flow<List<CampusNote>>

    @Query("SELECT * FROM notes WHERE id = :id")
    suspend fun getById(id: Int): CampusNote?
}