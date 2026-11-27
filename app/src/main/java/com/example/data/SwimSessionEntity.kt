package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "swim_sessions")
data class SwimSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val dateKey: Int,
    val distanceMeters: Int,
    val durationMinutes: Int,
    val stroke: String,
    val poolType: String,
    val mood: String,
    val note: String,
    val createdAtMillis: Long,
)

fun SwimSessionEntity.toDomain(): SwimSession = SwimSession(
    id = id,
    dateKey = dateKey,
    distanceMeters = distanceMeters,
    durationMinutes = durationMinutes,
    stroke = SwimStroke.fromKey(stroke),
    poolType = PoolType.fromKey(poolType),
    mood = SwimMood.fromKey(mood),
    note = note,
    createdAtMillis = createdAtMillis,
)

fun SwimSession.toEntity(): SwimSessionEntity = SwimSessionEntity(
    id = id,
    dateKey = dateKey,
    distanceMeters = distanceMeters,
    durationMinutes = durationMinutes,
    stroke = stroke.name,
    poolType = poolType.name,
    mood = mood.name,
    note = note.trim(),
    createdAtMillis = createdAtMillis,
)
