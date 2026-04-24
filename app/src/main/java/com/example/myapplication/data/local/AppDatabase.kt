package com.example.myapplication.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.myapplication.data.model.HeritageSite
import com.example.myapplication.data.model.UserPassport

@Database(entities = [UserPassport::class, HeritageSite::class], version = 2, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun passportDao(): PassportDao
    abstract fun heritageSiteDao(): HeritageSiteDao
}
