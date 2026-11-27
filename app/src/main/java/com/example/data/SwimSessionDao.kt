package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SwimSessionDao {

    @Query("SELECT * FROM swim_sessions ORDER BY dateKey DESC, createdAtMillis DESC")
    fun observeAllSessions(): Flow<List<SwimSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(entity: SwimSessionEntity): Long

    @Update
    suspend fun updateSession(entity: SwimSessionEntity)

    @Query("DELETE FROM swim_sessions WHERE id = :id")
    suspend fun deleteSessionById(id: Long)
}
