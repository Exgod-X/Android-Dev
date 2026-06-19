package com.example.smartorganizer.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.smartorganizer.data.model.Payment
import com.example.smartorganizer.data.model.Task

@Database(entities = [Task::class, Payment::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun paymentDao(): PaymentDao
}
