package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SwimSessionEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SwimDatabase : RoomDatabase() {
    abstract fun swimSessionDao(): SwimSessionDao

    companion object {
        @Volatile
        private var INSTANCE: SwimDatabase? = null

        fun getInstance(context: Context): SwimDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SwimDatabase::class.java,
                    "swim_log_database",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
