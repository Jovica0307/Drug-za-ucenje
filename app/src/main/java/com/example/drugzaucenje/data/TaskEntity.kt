package com.example.drugzaucenje.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
@Entity(
    tableName = "tasks",
    foreignKeys = [ForeignKey(
        entity = DayEntity::class,
        parentColumns = ["date"],
        childColumns = ["dayDate"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class TaskEntity (
    @PrimaryKey(autoGenerate = true) val id:Int = 0,
    val dayDate:String,
    val type: String,
    val description: String,
    val timeStart:String,
    val timeEnd:String
)

