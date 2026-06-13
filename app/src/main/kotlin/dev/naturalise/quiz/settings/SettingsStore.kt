package dev.naturalise.quiz.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "naturalise_settings")

data class SettingsSnapshot(
    val hapticsEnabled: Boolean,
    val soundEnabled: Boolean,
    val dailyReminderEnabled: Boolean,
    val dailyReminderHour: Int,
    val dailyReminderMinute: Int,
) {
    companion object {
        val DEFAULT = SettingsSnapshot(
            hapticsEnabled = true,
            soundEnabled = true,
            dailyReminderEnabled = false,
            dailyReminderHour = 19,
            dailyReminderMinute = 0,
        )
    }
}

class SettingsStore(private val context: Context) {

    val flow: Flow<SettingsSnapshot> = context.settingsDataStore.data.map { prefs ->
        SettingsSnapshot(
            hapticsEnabled = prefs[KEY_HAPTICS] ?: true,
            soundEnabled = prefs[KEY_SOUND] ?: true,
            dailyReminderEnabled = prefs[KEY_DAILY_REMINDER] ?: false,
            dailyReminderHour = prefs[KEY_HOUR] ?: 19,
            dailyReminderMinute = prefs[KEY_MINUTE] ?: 0,
        )
    }

    suspend fun setHaptics(enabled: Boolean) =
        context.settingsDataStore.edit { it[KEY_HAPTICS] = enabled }

    suspend fun setSound(enabled: Boolean) =
        context.settingsDataStore.edit { it[KEY_SOUND] = enabled }

    suspend fun setDailyReminder(enabled: Boolean) =
        context.settingsDataStore.edit { it[KEY_DAILY_REMINDER] = enabled }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit {
            it[KEY_HOUR] = hour.coerceIn(0, 23)
            it[KEY_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    private companion object {
        val KEY_HAPTICS = booleanPreferencesKey("haptics")
        val KEY_SOUND = booleanPreferencesKey("sound")
        val KEY_DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val KEY_HOUR = intPreferencesKey("reminder_hour")
        val KEY_MINUTE = intPreferencesKey("reminder_minute")
    }
}
