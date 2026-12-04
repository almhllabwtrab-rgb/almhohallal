package com.almizan.lawfirm.data.local

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppSettings(
    val officeName: String = "مكتب الميزان للمحاماة والاستشارات القانونية",
    val currencyLabel: String = "ر.ي",
    val darkModeEnabled: Boolean = false,
    val biometricLockEnabled: Boolean = true,
    val defaultAlarmHour: Int = 20,
    val defaultAlarmMinute: Int = 0,
    val vibrationEnabled: Boolean = true
)

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("almizan_settings_prefs", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        return AppSettings(
            officeName = prefs.getString("office_name", "مكتب الميزان للمحاماة والاستشارات القانونية")
                ?: "مكتب الميزان للمحاماة والاستشارات القانونية",
            currencyLabel = prefs.getString("currency_label", "ر.ي") ?: "ر.ي",
            darkModeEnabled = prefs.getBoolean("dark_mode", false),
            biometricLockEnabled = prefs.getBoolean("biometric_lock", true),
            defaultAlarmHour = prefs.getInt("default_alarm_hour", 20),
            defaultAlarmMinute = prefs.getInt("default_alarm_minute", 0),
            vibrationEnabled = prefs.getBoolean("vibration_enabled", true)
        )
    }

    fun updateSettings(updater: (AppSettings) -> AppSettings) {
        val updated = updater(_settings.value)
        _settings.value = updated
        prefs.edit {
            putString("office_name", updated.officeName)
            putString("currency_label", updated.currencyLabel)
            putBoolean("dark_mode", updated.darkModeEnabled)
            putBoolean("biometric_lock", updated.biometricLockEnabled)
            putInt("default_alarm_hour", updated.defaultAlarmHour)
            putInt("default_alarm_minute", updated.defaultAlarmMinute)
            putBoolean("vibration_enabled", updated.vibrationEnabled)
        }
    }
}
