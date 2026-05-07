package com.example.drugzaucenje.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DayDao{

    @Query("SELECT * from days ORDER BY date")
    fun getAllDays(): Flow<List<DayEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDay(day: DayEntity)

    @Update
    suspend fun updateDay(day: DayEntity)

    @Delete
    suspend fun  deleteDay(day: DayEntity)

    @Query("UPDATE days SET isCompleted = :isCompleted WHERE date = :date")
    suspend fun updateDayCompletion(date: String, isCompleted: Boolean)

    @Query("SELECT * FROM days")
    suspend fun getAllDaysOnce(): List<DayEntity>

    @Query("SELECT * FROM days WHERE date BETWEEN :start AND :end ORDER BY date ASC")
    suspend fun getDaysBetween(start: String, end: String): List<DayEntity>


}