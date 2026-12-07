package com.example.storagelab

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class CampusNote(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val body: String,
    val createdAt: Long,
    val attachmentPath: String? = null
)