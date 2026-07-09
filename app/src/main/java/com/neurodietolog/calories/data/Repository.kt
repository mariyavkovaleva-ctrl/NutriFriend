package com.neurodietolog.calories.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Простое надёжное хранилище на SharedPreferences + kotlinx.serialization.
 * Хранит настройки, профиль, дневник и пользовательские продукты.
 */
class Repository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("neurodietolog_prefs", Context.MODE_PRIVATE)

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    fun loadSettings(): Settings =
        prefs.getString(KEY_SETTINGS, null)?.let {
            runCatching { json.decodeFromString<Settings>(it) }.getOrNull()
        } ?: Settings()

    fun saveSettings(settings: Settings) {
        prefs.edit().putString(KEY_SETTINGS, json.encodeToString(settings)).apply()
    }

    fun loadProfile(): Profile =
        prefs.getString(KEY_PROFILE, null)?.let {
            runCatching { json.decodeFromString<Profile>(it) }.getOrNull()
        } ?: Profile()

    fun saveProfile(profile: Profile) {
        prefs.edit().putString(KEY_PROFILE, json.encodeToString(profile)).apply()
    }

    fun loadEntries(): List<DiaryEntry> =
        prefs.getString(KEY_ENTRIES, null)?.let {
            runCatching { json.decodeFromString<List<DiaryEntry>>(it) }.getOrNull()
        } ?: emptyList()

    fun saveEntries(entries: List<DiaryEntry>) {
        prefs.edit().putString(KEY_ENTRIES, json.encodeToString(entries)).apply()
    }

    fun loadCustomFoods(): List<FoodItem> =
        prefs.getString(KEY_CUSTOM_FOODS, null)?.let {
            runCatching { json.decodeFromString<List<FoodItem>>(it) }.getOrNull()
        } ?: emptyList()

    fun saveCustomFoods(foods: List<FoodItem>) {
        prefs.edit().putString(KEY_CUSTOM_FOODS, json.encodeToString(foods)).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_SETTINGS = "settings"
        private const val KEY_PROFILE = "profile"
        private const val KEY_ENTRIES = "entries"
        private const val KEY_CUSTOM_FOODS = "custom_foods"
    }
}
