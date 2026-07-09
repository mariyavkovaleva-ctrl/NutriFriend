package com.neurodietolog.calories.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.ui.components.SectionCard
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun StatsScreen(vm: AppViewModel) {
    val state by vm.state.collectAsState()
    val targets = vm.targets
    val today = LocalDate.now()

    val days = (6 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        val kcal = vm.totalsForDate(date.toEpochDay()).kcal
        date to kcal
    }
    val maxKcal = (days.maxOfOrNull { it.second } ?: 0.0).coerceAtLeast(targets.kcal.toDouble())
    val loggedDays = days.filter { it.second > 0 }
    val avg = if (loggedDays.isNotEmpty()) loggedDays.sumOf { it.second } / loggedDays.size else 0.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Статистика", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "За последние 7 дней",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        SectionCard {
            Text("Калории по дням", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEach { (date, kcal) ->
                    val fraction = if (maxKcal > 0) (kcal / maxKcal).toFloat().coerceIn(0.02f, 1f) else 0.02f
                    val over = kcal > targets.kcal
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (kcal > 0) "${kcal.roundToInt()}" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .fillMaxHeight(fraction)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    if (over) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.primary
                                )
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale("ru")),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatBox("Среднее/день", "${avg.roundToInt()}", "ккал", Modifier.weight(1f))
            StatBox("Норма", "${targets.kcal}", "ккал", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatBox("Дней с записями", "${loggedDays.size}", "из 7", Modifier.weight(1f))
            StatBox("BMR", "${targets.bmr}", "ккал", Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))
        SectionCard {
            Text("Ваши нормы", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))
            InfoRow("Базовый метаболизм (BMR)", "${targets.bmr} ккал")
            InfoRow("Суточный расход (TDEE)", "${targets.tdee} ккал")
            InfoRow("Цель по калориям", "${targets.kcal} ккал")
            InfoRow("Белки", "${targets.protein} г")
            InfoRow("Жиры", "${targets.fat} г")
            InfoRow("Углеводы", "${targets.carbs} г")
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatBox(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    SectionCard(modifier = modifier) {
        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(4.dp))
            Text(unit, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}
