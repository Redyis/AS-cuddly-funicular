package com.redyis.as_cuddly_funicular.data.room

import androidx.room.Database
import androidx.room.RoomDatabase
import com.redyis.as_cuddly_funicular.data.AppDetailsDao
import com.redyis.as_cuddly_funicular.data.AppDetailsEntity

@Database(entities = [AppDetailsEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}