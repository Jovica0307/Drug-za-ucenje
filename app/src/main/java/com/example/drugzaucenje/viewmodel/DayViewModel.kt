package com.example.drugzaucenje.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.drugzaucenje.data.DayEntity
import com.example.drugzaucenje.data.DayRepository
import com.example.drugzaucenje.data.TaskEntity
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import com.example.drugzaucenje.graph.TaskCountPerDay


class DayViewModel(private val repository: DayRepository) : ViewModel() {

    // UI State: svi dani iz baze
    private val _allDays = MutableStateFlow<List<DayEntity>>(emptyList())
    val allDays: StateFlow<List<DayEntity>> = _allDays.asStateFlow()

    private val _selectedDate= MutableStateFlow<String?>(null)
    val selectedDate: StateFlow<String?> = _selectedDate.asStateFlow()

    private val _tasksForSelectedDay=MutableStateFlow<List<TaskEntity>>(emptyList())
    val tasksForSelectedDay:StateFlow<List<TaskEntity>> = _tasksForSelectedDay.asStateFlow()

    fun selectDay(date: String) {
        _selectedDate.value = date

        viewModelScope.launch {
            repository.getTasksForDay(date).collect { tasks ->
                _tasksForSelectedDay.value = tasks
            }
        }
    }

    ///UCITAVANJE ZA GRAFIKON////

    fun loadTaskCountPerDay(onResult: (List<TaskCountPerDay>) -> Unit) {
        viewModelScope.launch {
            val allDays = repository.getDaysForNextXDays(7)  // nova funkcija
            val tasks = repository.getTasksForNextSevenDays()

            val taskCountMap = tasks.groupingBy { it.dayDate }.eachCount()

            val result = allDays.map { date ->
                TaskCountPerDay(date, taskCountMap[date] ?: 0)
            }

            onResult(result)
        }
    }



    init {
        viewModelScope.launch {
            repository.allDays.collect { days ->
                _allDays.value = days
            }
        }
    }
    //BRISANJE I DODAVANJE TASKA//

    fun insertTask(task: TaskEntity){
        viewModelScope.launch {
            repository.insertTask(task)
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }




    ///UCITAVANJE OBAVEZA ZA NAREDNA 3 MJESECA
    suspend fun getAllTasksForNext3Months(): List<TaskEntity> {
        val today = LocalDate.now()
        val in3Months = today.plusMonths(3)
        return repository.getTasksBetweenDates(today.toString(), in3Months.toString())
    }



    ///UCITAVANJE OBAVEZA ZA NAREDNIH 7 DANA

    fun loadUpcomingTasks(onResult: (List<TaskEntity>) -> Unit) {
        viewModelScope.launch {
            val result = repository.getTasksForNextSevenDays()
            onResult(result)
        }
    }



}
