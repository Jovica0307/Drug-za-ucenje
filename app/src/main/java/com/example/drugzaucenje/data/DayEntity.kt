package com.example.drugzaucenje.data

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName="days")
data class DayEntity(
    @PrimaryKey val date:String,
    val isCompleted:Boolean=false,
    val notes:String=""
)