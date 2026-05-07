package com.example.drugzaucenje.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {

    @Query("SELECT * FROM tasks")
    suspend fun getAllTasksOnce(): List<TaskEntity>

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTaskById(id: Int)

    @Insert
    suspend fun insertTask(task: TaskEntity)

    @Query("SELECT * FROM tasks WHERE dayDate = :date")
    fun getTaskForDay(date:String):Flow<List<TaskEntity>>

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE dayDate = :date")
    suspend fun deleteAllTasksForDay(date:String)

    @Query("SELECT * FROM tasks WHERE dayDate BETWEEN :start AND :end ORDER BY dayDate, timeStart")
    suspend fun getTasksBetweenDatesOnce(start: String, end: String): List<TaskEntity>

    @Query("SELECT * FROM tasks WHERE dayDate = :date")
    suspend fun getTasksForDateOnce(date: String): List<TaskEntity>



}