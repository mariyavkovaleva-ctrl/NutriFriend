package com.neurodietolog.calories.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.data.Calculations
import com.neurodietolog.calories.data.DiaryEntry
import com.neurodietolog.calories.data.MealType
import com.neurodietolog.calories.ui.components.CalorieRing
import com.neurodietolog.calories.ui.components.MacroBar
import com.neurodietolog.calories.ui.components.SectionCard
import com.neurodietolog.calories.ui.theme.CarbColor
import com.neurodietolog.calories.ui.theme.FatColor
import com.neurodietolog.calories.ui.theme.ProteinColor
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun DiaryScreen(vm: AppViewModel) {
    val state by vm.state.collectAsState()
    val targets = vm.targets
    val totals = vm.totalsForDate(state.selectedDate)
    val entries = vm.entriesForSelectedDate()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        DateHeader(
            epochDay = state.selectedDate,
            onPrev = { vm.shiftDate(-1) },
            onNext = { vm.shiftDate(1) },
            onToday = { vm.selectDate(LocalDate.now().toEpochDay()) }
        )
        Spacer(Modifier.height(16.dp))

        SectionCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CalorieRing(consumed = totals.kcal.roundToInt(), goal = targets.kcal)
                if (state.settings.showMacros) {
                    Spacer(Modifier.height(20.dp))
                    MacroBar("Белки", totals.protein.roundToInt(), targets.protein, ProteinColor)
                    Spacer(Modifier.height(12.dp))
                    MacroBar("Жиры", totals.fat.roundToInt(), targets.fat, FatColor)
                    Spacer(Modifier.height(12.dp))
                    MacroBar("Углеводы", totals.carbs.roundToInt(), targets.carbs, CarbColor)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        AdviceCard(Calculations.advice(totals, targets))

        Spacer(Modifier.height(16.dp))
        Text("Приёмы пищи", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        if (entries.isEmpty()) {
            SectionCard {
                Column(
                    Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🍽️", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Пока ничего не добавлено",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "Откройте вкладку «Добавить», чтобы записать блюдо",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            MealType.entries.forEach { meal ->
                val mealEntries = entries.filter { it.meal == meal }
                if (mealEntries.isNotEmpty()) {
                    MealGroup(
                        meal = meal,
                        entries = mealEntries,
                        onDelete = { vm.removeEntry(it) }
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DateHeader(epochDay: Long, onPrev: () -> Unit, onNext: () -> Unit, onToday: () -> Unit) {
    val date = LocalDate.ofEpochDay(epochDay)
    val today = LocalDate.now()
    val label = when (epochDay) {
        today.toEpochDay() -> "Сегодня"
        today.minusDays(1).toEpochDay() -> "Вчера"
        today.plusDays(1).toEpochDay() -> "Завтра"
        else -> "${date.dayOfMonth} ${date.month.getDisplayName(TextStyle.FULL, Locale("ru"))}"
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrev) {
            Icon(Icons.Filled.ChevronLeft, contentDescription = "Предыдущий день")
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.clickableToday(onToday)
        ) {
            Text(label, style = MaterialTheme.typography.titleLarge)
            Text(
                "${date.dayOfWeek.getDisplayName(TextStyle.FULL, Locale("ru"))}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        IconButton(onClick = onNext) {
            Icon(Icons.Filled.ChevronRight, contentDescription = "Следующий день")
        }
    }
}

@Composable
private fun AdviceCard(text: String) {
    SectionCard {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Filled.Lightbulb,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
            Spacer(Modifier.size(12.dp))
            Column {
                Text("Совет НейроДиетолога", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun MealGroup(meal: MealType, entries: List<DiaryEntry>, onDelete: (String) -> Unit) {
    val mealKcal = entries.sumOf { it.kcal }.roundToInt()
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${meal.emoji}  ${meal.title}", style = MaterialTheme.typography.titleMedium)
            Text(
                "$mealKcal ккал",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(8.dp))
        entries.forEach { entry ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(entry.name, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "${entry.grams.roundToInt()} г · Б ${entry.protein.roundToInt()} · " +
                            "Ж ${entry.fat.roundToInt()} · У ${entry.carbs.roundToInt()}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    "${entry.kcal.roundToInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = { onDelete(entry.id) }) {
                    Icon(
                        Icons.Filled.DeleteOutline,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

private fun Modifier.clickableToday(onClick: () -> Unit): Modifier =
    this.clickable { onClick() }
