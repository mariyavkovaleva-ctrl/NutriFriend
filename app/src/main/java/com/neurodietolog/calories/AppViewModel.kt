package com.neurodietolog.calories

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.neurodietolog.calories.data.Calculations
import com.neurodietolog.calories.data.DayTotals
import com.neurodietolog.calories.data.DiaryEntry
import com.neurodietolog.calories.data.FoodDatabase
import com.neurodietolog.calories.data.FoodItem
import com.neurodietolog.calories.data.MealType
import com.neurodietolog.calories.data.Profile
import com.neurodietolog.calories.data.Settings
import com.neurodietolog.calories.data.Targets
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.UUID

data class AppState(
    val settings: Settings = Settings(),
    val profile: Profile = Profile(),
    val entries: List<DiaryEntry> = emptyList(),
    val customFoods: List<FoodItem> = emptyList(),
    val selectedDate: Long = LocalDate.now().toEpochDay()
)

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = com.neurodietolog.calories.data.Repository(app)

    private val _state = MutableStateFlow(
        AppState(
            settings = repo.loadSettings(),
            profile = repo.loadProfile(),
            entries = repo.loadEntries(),
            customFoods = repo.loadCustomFoods()
        )
    )
    val state: StateFlow<AppState> = _state.asStateFlow()

    // ---- Производные значения ----

    val targets: Targets get() = Calculations.targets(_state.value.profile)

    fun targetsFor(profile: Profile): Targets = Calculations.targets(profile)

    fun entriesForSelectedDate(): List<DiaryEntry> =
        _state.value.entries
            .filter { it.dateEpochDay == _state.value.selectedDate }
            .sortedByDescending { it.timestamp }

    fun totalsForDate(epochDay: Long): DayTotals {
        val list = _state.value.entries.filter { it.dateEpochDay == epochDay }
        return DayTotals(
            kcal = list.sumOf { it.kcal },
            protein = list.sumOf { it.protein },
            fat = list.sumOf { it.fat },
            carbs = list.sumOf { it.carbs }
        )
    }

    val allFoods: List<FoodItem>
        get() = (_state.value.customFoods + FoodDatabase.items).sortedBy { it.name }

    // ---- Настройки ----

    fun acceptAgreement() = updateSettings { it.copy(agreementAccepted = true) }

    fun completeOnboarding() = updateSettings { it.copy(onboardingDone = true) }

    fun updateSettings(transform: (Settings) -> Settings) {
        _state.update { it.copy(settings = transform(it.settings)) }
        repo.saveSettings(_state.value.settings)
    }

    // ---- Профиль ----

    fun updateProfile(transform: (Profile) -> Profile) {
        _state.update { it.copy(profile = transform(it.profile)) }
        repo.saveProfile(_state.value.profile)
    }

    fun saveProfile(profile: Profile) {
        _state.update { it.copy(profile = profile) }
        repo.saveProfile(profile)
    }

    // ---- Дата ----

    fun selectDate(epochDay: Long) = _state.update { it.copy(selectedDate = epochDay) }

    fun shiftDate(days: Long) =
        _state.update { it.copy(selectedDate = it.selectedDate + days) }

    // ---- Дневник ----

    fun addEntry(food: FoodItem, meal: MealType, grams: Double) {
        val entry = DiaryEntry(
            id = UUID.randomUUID().toString(),
            name = food.name,
            meal = meal,
            grams = grams,
            kcalPer100 = food.kcal,
            proteinPer100 = food.protein,
            fatPer100 = food.fat,
            carbsPer100 = food.carbs,
            dateEpochDay = _state.value.selectedDate,
            timestamp = System.currentTimeMillis()
        )
        _state.update { it.copy(entries = it.entries + entry) }
        repo.saveEntries(_state.value.entries)
    }

    fun removeEntry(id: String) {
        _state.update { it.copy(entries = it.entries.filterNot { e -> e.id == id }) }
        repo.saveEntries(_state.value.entries)
    }

    fun addCustomFood(food: FoodItem) {
        _state.update { it.copy(customFoods = it.customFoods + food) }
        repo.saveCustomFoods(_state.value.customFoods)
    }

    fun deleteCustomFood(id: String) {
        _state.update { it.copy(customFoods = it.customFoods.filterNot { f -> f.id == id }) }
        repo.saveCustomFoods(_state.value.customFoods)
    }

    // ---- Сброс ----

    fun resetAll() {
        repo.clearAll()
        _state.value = AppState()
    }

    fun clearDiary() {
        _state.update { it.copy(entries = emptyList()) }
        repo.saveEntries(emptyList())
    }
}
