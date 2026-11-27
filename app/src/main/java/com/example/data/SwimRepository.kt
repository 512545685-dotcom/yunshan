package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SwimRepository(
    private val dao: SwimSessionDao,
    private val prefs: UserPreferencesRepository,
) {
    val sessionsFlow: Flow<List<SwimSession>> =
        dao.observeAllSessions().map { list -> list.map { it.toDomain() } }

    val preferencesFlow: Flow<SwimUserPreferences> = prefs.preferencesFlow

    suspend fun addSession(session: SwimSession): Long =
        dao.insertSession(session.toEntity())

    suspend fun updateSession(session: SwimSession) {
        dao.updateSession(session.toEntity())
    }

    suspend fun deleteSession(id: Long) {
        dao.deleteSessionById(id)
    }

    suspend fun updateMonthlyGoal(meters: Int) {
        prefs.setMonthlyGoalMeters(meters)
    }

    suspend fun updateDefaultPoolType(poolType: PoolType) {
        prefs.setDefaultPoolType(poolType)
    }
}
