package com.example.rakshakavach

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workers")

data class Worker(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val workerName: String,

    val workerNumber: String,

    val supervisorName: String,

    val supervisorNumber: String
)