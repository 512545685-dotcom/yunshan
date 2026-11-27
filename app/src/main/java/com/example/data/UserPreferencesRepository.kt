package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.swimPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "swim_user_preferences",
)

data class SwimUserPreferences(
    val monthlyGoalMeters: Int = 10000,
    val defaultPoolType: PoolType = PoolType.POOL_25M,
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val MONTHLY_GOAL_METERS = intPreferencesKey("monthly_goal_meters")
        val DEFAULT_POOL_TYPE = stringPreferencesKey("default_pool_type")
    }

    val preferencesFlow: Flow<SwimUserPreferences> = context.swimPreferencesDataStore.data.map { prefs ->
        SwimUserPreferences(
            monthlyGoalMeters = (prefs[Keys.MONTHLY_GOAL_METERS] ?: 10000).coerceIn(500, 500_000),
            defaultPoolType = PoolType.fromKey(prefs[Keys.DEFAULT_POOL_TYPE] ?: PoolType.POOL_25M.name),
        )
    }

    suspend fun setMonthlyGoalMeters(meters: Int) {
        val safeMeters = meters.coerceIn(500, 500_000)
        context.swimPreferencesDataStore.edit { prefs ->
            prefs[Keys.MONTHLY_GOAL_METERS] = safeMeters
        }
    }

    suspend fun setDefaultPoolType(poolType: PoolType) {
        context.swimPreferencesDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_POOL_TYPE] = poolType.name
        }
    }
}
