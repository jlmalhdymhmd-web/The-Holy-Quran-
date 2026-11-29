package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "alquran_settings")

data class UserSettings(
    val darkThemeMode: String = "system", // "system", "dark", "light"
    val mushafNightMode: Boolean = false,
    val mushafPageMode: Boolean = true,
    val fontSizeSp: Float = 24f,
    val mushafZoom: Float = 1.0f,
    val selectedReciterId: String = "alafasy",
    val languageCode: String = "ar",
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val lastReadPage: Int = 1,
    val selectedCityId: String = "mecca",
    val customLat: Double = 0.0,
    val customLng: Double = 0.0,
    val useCustomGps: Boolean = false,
    val prayerNotificationsEnabled: Boolean = true,
    val dailyQuranReminderEnabled: Boolean = true,
    val salawatReminderEnabled: Boolean = true,
    val salawatScheduleMode: String = "interval", // "interval" or "custom_time"
    val salawatIntervalMinutes: Int = 60, // 60, 120, 180, or custom
    val salawatCustomHour: Int = 16,
    val salawatCustomMinute: Int = 0
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val DARK_THEME_MODE = stringPreferencesKey("dark_theme_mode")
        val MUSHAF_NIGHT_MODE = booleanPreferencesKey("mushaf_night_mode")
        val MUSHAF_PAGE_MODE = booleanPreferencesKey("mushaf_page_mode")
        val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
        val MUSHAF_ZOOM = floatPreferencesKey("mushaf_zoom")
        val SELECTED_RECITER_ID = stringPreferencesKey("selected_reciter_id")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")
        val SELECTED_CITY_ID = stringPreferencesKey("selected_city_id")
        val CUSTOM_LAT = doublePreferencesKey("custom_lat")
        val CUSTOM_LNG = doublePreferencesKey("custom_lng")
        val USE_CUSTOM_GPS = booleanPreferencesKey("use_custom_gps")
        val PRAYER_NOTIF = booleanPreferencesKey("prayer_notifications_enabled")
        val DAILY_QURAN_REMINDER = booleanPreferencesKey("daily_quran_reminder_enabled")
        val SALAWAT_REMINDER = booleanPreferencesKey("salawat_reminder_enabled")
        val SALAWAT_SCHEDULE_MODE = stringPreferencesKey("salawat_schedule_mode")
        val SALAWAT_INTERVAL_MINUTES = intPreferencesKey("salawat_interval_minutes")
        val SALAWAT_CUSTOM_HOUR = intPreferencesKey("salawat_custom_hour")
        val SALAWAT_CUSTOM_MINUTE = intPreferencesKey("salawat_custom_minute")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            darkThemeMode = prefs[Keys.DARK_THEME_MODE] ?: "system",
            mushafNightMode = prefs[Keys.MUSHAF_NIGHT_MODE] ?: false,
            mushafPageMode = prefs[Keys.MUSHAF_PAGE_MODE] ?: true,
            fontSizeSp = prefs[Keys.FONT_SIZE_SP] ?: 24f,
            mushafZoom = prefs[Keys.MUSHAF_ZOOM] ?: 1.0f,
            selectedReciterId = prefs[Keys.SELECTED_RECITER_ID] ?: "alafasy",
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ar",
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            lastReadPage = prefs[Keys.LAST_READ_PAGE] ?: 1,
            selectedCityId = prefs[Keys.SELECTED_CITY_ID] ?: "mecca",
            customLat = prefs[Keys.CUSTOM_LAT] ?: 0.0,
            customLng = prefs[Keys.CUSTOM_LNG] ?: 0.0,
            useCustomGps = prefs[Keys.USE_CUSTOM_GPS] ?: false,
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIF] ?: true,
            dailyQuranReminderEnabled = prefs[Keys.DAILY_QURAN_REMINDER] ?: true,
            salawatReminderEnabled = prefs[Keys.SALAWAT_REMINDER] ?: true,
            salawatScheduleMode = prefs[Keys.SALAWAT_SCHEDULE_MODE] ?: "interval",
            salawatIntervalMinutes = prefs[Keys.SALAWAT_INTERVAL_MINUTES] ?: 60,
            salawatCustomHour = prefs[Keys.SALAWAT_CUSTOM_HOUR] ?: 16,
            salawatCustomMinute = prefs[Keys.SALAWAT_CUSTOM_MINUTE] ?: 0
        )
    }

    suspend fun setDarkThemeMode(mode: String) {
        context.dataStore.edit { it[Keys.DARK_THEME_MODE] = mode }
    }

    suspend fun setMushafNightMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSHAF_NIGHT_MODE] = enabled }
    }

    suspend fun setMushafPageMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MUSHAF_PAGE_MODE] = enabled }
    }

    suspend fun setFontSize(sizeSp: Float) {
        context.dataStore.edit { it[Keys.FONT_SIZE_SP] = sizeSp.coerceIn(16f, 38f) }
    }

    suspend fun setMushafZoom(zoom: Float) {
        context.dataStore.edit { it[Keys.MUSHAF_ZOOM] = zoom.coerceIn(0.8f, 2.2f) }
    }

    suspend fun setSelectedReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.SELECTED_RECITER_ID] = reciterId }
    }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = code }
    }

    suspend fun updateLastRead(surah: Int, ayah: Int, page: Int) {
        context.dataStore.edit {
            it[Keys.LAST_READ_SURAH] = surah
            it[Keys.LAST_READ_AYAH] = ayah
            it[Keys.LAST_READ_PAGE] = page
        }
    }

    suspend fun setSelectedCity(cityId: String) {
        context.dataStore.edit {
            it[Keys.SELECTED_CITY_ID] = cityId
            it[Keys.USE_CUSTOM_GPS] = false
        }
    }

    suspend fun setCustomGps(lat: Double, lng: Double) {
        context.dataStore.edit {
            it[Keys.CUSTOM_LAT] = lat
            it[Keys.CUSTOM_LNG] = lng
            it[Keys.USE_CUSTOM_GPS] = true
        }
    }

    suspend fun setPrayerNotifications(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PRAYER_NOTIF] = enabled }
    }

    suspend fun setDailyQuranReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DAILY_QURAN_REMINDER] = enabled }
    }

    suspend fun setSalawatReminder(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SALAWAT_REMINDER] = enabled }
    }

    suspend fun setSalawatSchedule(
        mode: String,
        intervalMinutes: Int,
        customHour: Int,
        customMinute: Int
    ) {
        context.dataStore.edit {
            it[Keys.SALAWAT_SCHEDULE_MODE] = if (mode == "custom_time") "custom_time" else "interval"
            it[Keys.SALAWAT_INTERVAL_MINUTES] = intervalMinutes.coerceIn(15, 1440)
            it[Keys.SALAWAT_CUSTOM_HOUR] = customHour.coerceIn(0, 23)
            it[Keys.SALAWAT_CUSTOM_MINUTE] = customMinute.coerceIn(0, 59)
        }
    }
}
