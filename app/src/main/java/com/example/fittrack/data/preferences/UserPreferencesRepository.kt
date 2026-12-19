package com.example.fittrack.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fitTrackDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fittrack_preferences"
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val useMetricUnits: Boolean = true, // true = kg/km, false = lb/mi
    val themeMode: String = "SYSTEM", // SYSTEM, LIGHT, DARK
    val workoutReminderEnabled: Boolean = false,
    val workoutReminderHour: Int = 18,
    val workoutReminderMinute: Int = 0,
    val mealReminderEnabled: Boolean = false,
    val mealReminderHour: Int = 13,
    val mealReminderMinute: Int = 0,
    val pinLockEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = "",
    val biometricEnabled: Boolean = false,
    val userName: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val USE_METRIC_UNITS = booleanPreferencesKey("use_metric_units")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WORKOUT_REMINDER_ENABLED = booleanPreferencesKey("workout_reminder_enabled")
        val WORKOUT_REMINDER_HOUR = intPreferencesKey("workout_reminder_hour")
        val WORKOUT_REMINDER_MINUTE = intPreferencesKey("workout_reminder_minute")
        val MEAL_REMINDER_ENABLED = booleanPreferencesKey("meal_reminder_enabled")
        val MEAL_REMINDER_HOUR = intPreferencesKey("meal_reminder_hour")
        val MEAL_REMINDER_MINUTE = intPreferencesKey("meal_reminder_minute")
        val PIN_LOCK_ENABLED = booleanPreferencesKey("pin_lock_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val USER_NAME = stringPreferencesKey("user_name")
    }

    val preferencesFlow: Flow<UserPreferences> = context.fitTrackDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            useMetricUnits = prefs[Keys.USE_METRIC_UNITS] ?: true,
            themeMode = prefs[Keys.THEME_MODE] ?: "SYSTEM",
            workoutReminderEnabled = prefs[Keys.WORKOUT_REMINDER_ENABLED] ?: false,
            workoutReminderHour = prefs[Keys.WORKOUT_REMINDER_HOUR] ?: 18,
            workoutReminderMinute = prefs[Keys.WORKOUT_REMINDER_MINUTE] ?: 0,
            mealReminderEnabled = prefs[Keys.MEAL_REMINDER_ENABLED] ?: false,
            mealReminderHour = prefs[Keys.MEAL_REMINDER_HOUR] ?: 13,
            mealReminderMinute = prefs[Keys.MEAL_REMINDER_MINUTE] ?: 0,
            pinLockEnabled = prefs[Keys.PIN_LOCK_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            pinSalt = prefs[Keys.PIN_SALT] ?: "",
            biometricEnabled = prefs[Keys.BIOMETRIC_ENABLED] ?: false,
            userName = prefs[Keys.USER_NAME] ?: ""
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.fitTrackDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setUseMetricUnits(useMetric: Boolean) {
        context.fitTrackDataStore.edit { it[Keys.USE_METRIC_UNITS] = useMetric }
    }

    suspend fun setThemeMode(mode: String) {
        context.fitTrackDataStore.edit { it[Keys.THEME_MODE] = mode }
    }

    suspend fun setUserName(name: String) {
        context.fitTrackDataStore.edit { it[Keys.USER_NAME] = name.trim() }
    }

    suspend fun setWorkoutReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.fitTrackDataStore.edit {
            it[Keys.WORKOUT_REMINDER_ENABLED] = enabled
            it[Keys.WORKOUT_REMINDER_HOUR] = hour
            it[Keys.WORKOUT_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setMealReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.fitTrackDataStore.edit {
            it[Keys.MEAL_REMINDER_ENABLED] = enabled
            it[Keys.MEAL_REMINDER_HOUR] = hour
            it[Keys.MEAL_REMINDER_MINUTE] = minute
        }
    }

    suspend fun setPinLock(enabled: Boolean, hash: String = "", salt: String = "") {
        context.fitTrackDataStore.edit {
            it[Keys.PIN_LOCK_ENABLED] = enabled
            if (enabled) {
                it[Keys.PIN_HASH] = hash
                it[Keys.PIN_SALT] = salt
            } else {
                it[Keys.PIN_HASH] = ""
                it[Keys.PIN_SALT] = ""
                it[Keys.BIOMETRIC_ENABLED] = false
            }
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.fitTrackDataStore.edit { it[Keys.BIOMETRIC_ENABLED] = enabled }
    }
}
