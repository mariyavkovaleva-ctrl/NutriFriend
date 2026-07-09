package com.neurodietolog.calories.data

import kotlinx.serialization.Serializable

enum class Gender(val title: String) {
    MALE("Мужской"),
    FEMALE("Женский")
}

enum class ActivityLevel(val title: String, val factor: Double, val description: String) {
    SEDENTARY("Минимальная", 1.2, "Сидячий образ жизни, нет тренировок"),
    LIGHT("Лёгкая", 1.375, "Лёгкие тренировки 1–3 раза в неделю"),
    MODERATE("Средняя", 1.55, "Тренировки 3–5 раз в неделю"),
    HIGH("Высокая", 1.725, "Интенсивные тренировки 6–7 раз в неделю"),
    EXTREME("Экстремальная", 1.9, "Тяжёлый физический труд или спорт 2 раза в день")
}

enum class Goal(val title: String, val calorieDelta: Double, val emoji: String) {
    LOSE("Похудение", -0.20, "🔻"),
    MAINTAIN("Поддержание", 0.0, "⚖️"),
    GAIN("Набор массы", 0.15, "🔺")
}

enum class Formula(val title: String) {
    MIFFLIN("Mifflin–St Jeor"),
    HARRIS("Harris–Benedict")
}

enum class ThemeMode(val title: String) {
    SYSTEM("Как в системе"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

enum class MealType(val title: String, val emoji: String) {
    BREAKFAST("Завтрак", "🌅"),
    LUNCH("Обед", "🍽️"),
    DINNER("Ужин", "🌙"),
    SNACK("Перекус", "🍎")
}

/** Пищевая ценность на 100 г продукта. */
@Serializable
data class FoodItem(
    val id: String,
    val name: String,
    val category: String,
    val kcal: Double,
    val protein: Double,
    val fat: Double,
    val carbs: Double
)

/** Запись в дневнике питания. */
@Serializable
data class DiaryEntry(
    val id: String,
    val name: String,
    val meal: MealType,
    val grams: Double,
    val kcalPer100: Double,
    val proteinPer100: Double,
    val fatPer100: Double,
    val carbsPer100: Double,
    val dateEpochDay: Long,
    val timestamp: Long
) {
    val kcal: Double get() = kcalPer100 * grams / 100.0
    val protein: Double get() = proteinPer100 * grams / 100.0
    val fat: Double get() = fatPer100 * grams / 100.0
    val carbs: Double get() = carbsPer100 * grams / 100.0
}

@Serializable
data class Profile(
    val name: String = "",
    val gender: Gender = Gender.FEMALE,
    val age: Int = 30,
    val heightCm: Int = 170,
    val weightKg: Double = 70.0,
    val activity: ActivityLevel = ActivityLevel.MODERATE,
    val goal: Goal = Goal.MAINTAIN,
    val formula: Formula = Formula.MIFFLIN,
    /** Пользовательская норма калорий; null — считать автоматически. */
    val customCalorieGoal: Int? = null,
    /** Распределение БЖУ в процентах (белки/жиры/углеводы). */
    val proteinPercent: Int = 30,
    val fatPercent: Int = 30,
    val carbsPercent: Int = 40
)

@Serializable
data class Settings(
    val agreementAccepted: Boolean = false,
    val onboardingDone: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val waterReminder: Boolean = false,
    val dailyWaterGoalMl: Int = 2000,
    val showMacros: Boolean = true
)

/** Итоги дня. */
data class DayTotals(
    val kcal: Double = 0.0,
    val protein: Double = 0.0,
    val fat: Double = 0.0,
    val carbs: Double = 0.0
)

/** Рассчитанные нормы пользователя. */
data class Targets(
    val kcal: Int,
    val protein: Int,
    val fat: Int,
    val carbs: Int,
    val bmr: Int,
    val tdee: Int
)
