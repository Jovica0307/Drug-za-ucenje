package com.example.drugzaucenje.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.time.LocalDate

class DayRepository(private val dayDao: DayDao,private val taskDao:TaskDao) {

    val allDays = dayDao.getAllDays()

    suspend fun insertInitialDaysIfEmpty() {
        withContext(Dispatchers.IO) {
            val list = dayDao.getAllDaysOnce()
            if (list.isEmpty()) {
                val dates = generateDateList()
                for (date in dates) {
                    dayDao.insertDay(DayEntity(date = date))
                }
            }
        }
    }




    private fun generateDateList(): List<String> {
        val dates = mutableListOf<String>()
        var current = LocalDate.of(2025, 10, 1)
        val end = LocalDate.of(2026, 9, 30)

        while (current <= end) {
            dates.add(current.toString())
            current = current.plusDays(1)
        }

        return dates
    }

    suspend fun insertTask(task: TaskEntity){
        taskDao.insertTask(task);
        updateDayCompletionStatus(task.dayDate)
    }

    fun getTasksForDay(date:String):Flow<List<TaskEntity>>{
        return taskDao.getTaskForDay(date)
    }
    ///BIRA OBAVEZE ZA NAREDNA TRI MJESECA
    suspend fun getTasksBetweenDates(start: String, end: String): List<TaskEntity> {
        return taskDao.getTasksBetweenDatesOnce(start, end)
    }



    ///VRACA OBAVEZE ZA NAREDNIH SEDAM DANA

    suspend fun getTasksForNextSevenDays(): List<TaskEntity> {
        val today = LocalDate.of(2025,10,1)
        val sevenDaysLater = today.plusDays(7)
        return taskDao.getTasksBetweenDatesOnce(today.toString(), sevenDaysLater.toString())
    }

    /////BRISE TASK/////

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTaskById(task.id)
        updateDayCompletionStatus(task.dayDate)
    }

    ///PROMJENA BOJE AKO SE DODA TASK NA NEKI DAN////
    suspend fun updateDayCompletionStatus(date: String) {
        val tasks = taskDao.getTasksForDateOnce(date)
        val isCompleted = tasks.isNotEmpty()
        dayDao.updateDayCompletion(date, isCompleted)
    }

    ///VRACA DANE IZMEDJU TRENUTNOG DANA I PLUS NEKOLIKO DANA//
    suspend fun getDaysForNextXDays(days: Long): List<String> {
        val today = LocalDate.of(2025,10,1)
        val target = today.plusDays(days)
        return dayDao.getDaysBetween(today.toString(), target.toString()).map { it.date }
    }





    ///DODAVANJA TASKOVA NA POCETKU//////////
    ///////////////////////////////////////////

    suspend fun insertInitialTasksIfEmpty() {
        withContext(Dispatchers.IO) {
            val existingTasks = taskDao.getAllTasksOnce()
            Log.d("TASK_INSERT", "Ukupno taskova: ${taskDao.getAllTasksOnce().size}")

            if (existingTasks.isEmpty()) {
                val tasks = listOf(
                    TaskEntity(
                        dayDate = "2025-10-01",
                        type = "Predavanje",
                        description = "Uvod u Android",
                        timeStart = "10:00",
                        timeEnd = "11:30"
                    ),
                    TaskEntity(
                        dayDate = "2025-10-03",
                        type = "Predavanje",
                        description = "Jetpack Compose 1",
                        timeStart = "12:00",
                        timeEnd = "13:30"
                    ),
                    TaskEntity(
                        dayDate = "2025-10-07",
                        type = "Predavanje",
                        description = "Jetpack Compose 2",
                        timeStart = "08:00",
                        timeEnd = "09:30"
                    ),
                    TaskEntity(
                        dayDate = "2025-10-10",
                        type = "Predavanje",
                        description = "Room Baza",
                        timeStart = "14:00",
                        timeEnd = "15:30"
                    ),
                    TaskEntity(
                        dayDate = "2025-11-05",
                        type = "Predavanje",
                        description = "MVVM i ViewModel",
                        timeStart = "10:00",
                        timeEnd = "11:30"
                    )
                )

                for (task in tasks) {
                    insertTask(task)
                }
            }
        }
    }




}
