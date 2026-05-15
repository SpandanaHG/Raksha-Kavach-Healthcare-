package com.example.rakshakavach

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Worker::class],
    version = 1
)

abstract class AppDatabase : RoomDatabase() {

    abstract fun workerDao(): WorkerDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "raksha_database"
                ).build()

                INSTANCE = instance

                instance
            }
        }
    }
}