package com.example.rakshakavach

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface WorkerDao {

    @Insert
    suspend fun insertWorker(worker: Worker)

    @Query("SELECT * FROM workers")
    suspend fun getAllWorkers(): List<Worker>
}