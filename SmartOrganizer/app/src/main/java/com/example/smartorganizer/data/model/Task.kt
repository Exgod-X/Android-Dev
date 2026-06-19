package com.example.smartorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String?,
    val dueDateMillis: Long?,
    val isCompleted: Boolean = false,
    val source: Source = Source.MANUAL
)
