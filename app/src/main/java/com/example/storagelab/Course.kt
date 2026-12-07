package com.example.storagelab

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey
    val code: String,
    val title: String,
    val credit: Int,
    val lecturer: String? = null
)