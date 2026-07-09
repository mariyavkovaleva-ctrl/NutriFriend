package com.neurodietolog.calories.data

import kotlin.math.roundToInt

/**
 * Расчёт норм калорий и БЖУ.
 *
 * BMR (базовый метаболизм):
 *  - Mifflin–St Jeor: 10*вес + 6.25*рост − 5*возраст + s (s: +5 муж / −161 жен)
 *  - Harris–Benedict (пересмотр. 1984)
 * TDEE = BMR * коэффициент активности.
 * Итоговая норма = TDEE с поправкой на цель.
 */
object Calculations {

    fun bmr(profile: Profile): Double {
        val w = profile.weightKg
        val h = profile.heightCm.toDouble()
        val a = profile.age.toDouble()
        return when (profile.formula) {
            Formula.MIFFLIN -> {
                val s = if (profile.gender == Gender.MALE) 5.0 else -161.0
                10 * w + 6.25 * h - 5 * a + s
            }
            Formula.HARRIS -> {
                if (profile.gender == Gender.MALE) {
                    88.362 + 13.397 * w + 4.799 * h - 5.677 * a
                } else {
                    447.593 + 9.247 * w + 3.098 * h - 4.330 * a
                }
            }
        }
    }

    fun tdee(profile: Profile): Double = bmr(profile) * profile.activity.factor

    fun targets(profile: Profile): Targets {
        val bmrValue = bmr(profile)
        val tdeeValue = tdee(profile)
        val autoGoal = tdeeValue * (1 + profile.goal.calorieDelta)
        val kcal = (profile.customCalorieGoal ?: autoGoal.roundToInt())
            .coerceAtLeast(1000)

        // 1 г белка = 4 ккал, жира = 9 ккал, углеводов = 4 ккал
        val protein = (kcal * profile.proteinPercent / 100.0) / 4.0
        val fat = (kcal * profile.fatPercent / 100.0) / 9.0
        val carbs = (kcal * profile.carbsPercent / 100.0) / 4.0

        return Targets(
            kcal = kcal,
            protein = protein.roundToInt(),
            fat = fat.roundToInt(),
            carbs = carbs.roundToInt(),
            bmr = bmrValue.roundToInt(),
            tdee = tdeeValue.roundToInt()
        )
    }

    /** Совет пользователю на основе съеденного за день. */
    fun advice(totals: DayTotals, targets: Targets): String {
        val left = targets.kcal - totals.kcal
        val proteinLeft = targets.protein - totals.protein
        return when {
            left < -100 ->
                "Вы превысили дневную норму на ${(-left).roundToInt()} ккал. " +
                    "Завтра лучше выбрать более лёгкие блюда, а сегодня — прогулка не помешает 🙂"
            left in -100.0..150.0 ->
                "Отличный баланс! Вы почти в цели по калориям на сегодня. Так держать!"
            proteinLeft > 25 ->
                "Осталось ${left.roundToInt()} ккал. Вы недобрали белка (~${proteinLeft.roundToInt()} г) — " +
                    "хороший вариант на вечер: творог, курица или рыба."
            else ->
                "Осталось ${left.roundToInt()} ккал до нормы. Есть место для полноценного приёма пищи."
        }
    }
}
