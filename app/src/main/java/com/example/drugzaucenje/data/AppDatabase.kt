package com.example.drugzaucenje.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import java.time.chrono.HijrahChronology.INSTANCE

@Database(
    entities = [DayEntity::class,
        TaskEntity::class], //  kaže koje tabele imamo
    version = 5                 // verzija baze
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dayDao(): DayDao //  povezuje dao sa bazom
    abstract fun taskDao(): TaskDao
}

