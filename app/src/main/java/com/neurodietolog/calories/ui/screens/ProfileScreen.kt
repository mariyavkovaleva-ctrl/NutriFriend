package com.neurodietolog.calories.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.data.ActivityLevel
import com.neurodietolog.calories.data.Formula
import com.neurodietolog.calories.data.Gender
import com.neurodietolog.calories.data.Goal
import com.neurodietolog.calories.ui.components.SectionCard
import com.neurodietolog.calories.ui.theme.CarbColor
import com.neurodietolog.calories.ui.theme.FatColor
import com.neurodietolog.calories.ui.theme.ProteinColor
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(vm: AppViewModel, onBack: () -> Unit) {
    val state by vm.state.collectAsState()
    val profile = state.profile
    val targets = vm.targetsFor(profile)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль и цели") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            SectionCard {
                OutlinedTextField(
                    value = profile.name,
                    onValueChange = { name -> vm.updateProfile { it.copy(name = name) } },
                    label = { Text("Имя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                ChipSelector(
                    label = "Пол",
                    options = Gender.entries,
                    selected = profile.gender,
                    optionLabel = { it.title },
                    onSelect = { g -> vm.updateProfile { it.copy(gender = g) } }
                )
                Spacer(Modifier.height(16.dp))
                Stepper("Возраст", profile.age.toString(), "лет",
                    onMinus = { vm.updateProfile { it.copy(age = (it.age - 1).coerceIn(10, 100)) } },
                    onPlus = { vm.updateProfile { it.copy(age = (it.age + 1).coerceIn(10, 100)) } })
                Spacer(Modifier.height(12.dp))
                Stepper("Рост", profile.heightCm.toString(), "см",
                    onMinus = { vm.updateProfile { it.copy(heightCm = (it.heightCm - 1).coerceIn(120, 230)) } },
                    onPlus = { vm.updateProfile { it.copy(heightCm = (it.heightCm + 1).coerceIn(120, 230)) } })
                Spacer(Modifier.height(12.dp))
                Stepper("Вес", String.format("%.1f", profile.weightKg), "кг",
                    onMinus = { vm.updateProfile { it.copy(weightKg = (it.weightKg - 0.5).coerceIn(30.0, 250.0)) } },
                    onPlus = { vm.updateProfile { it.copy(weightKg = (it.weightKg + 0.5).coerceIn(30.0, 250.0)) } })
            }

            Spacer(Modifier.height(16.dp))
            SectionCard {
                OptionList(
                    label = "Уровень активности",
                    options = ActivityLevel.entries,
                    selected = profile.activity,
                    title = { it.title },
                    subtitle = { it.description },
                    onSelect = { a -> vm.updateProfile { it.copy(activity = a) } }
                )
            }

            Spacer(Modifier.height(16.dp))
            SectionCard {
                OptionList(
                    label = "Цель",
                    options = Goal.entries,
                    selected = profile.goal,
                    title = { "${it.emoji}  ${it.title}" },
                    subtitle = { null },
                    onSelect = { g -> vm.updateProfile { it.copy(goal = g) } }
                )
            }

            Spacer(Modifier.height(16.dp))
            SectionCard {
                ChipSelector(
                    label = "Формула расчёта",
                    options = Formula.entries,
                    selected = profile.formula,
                    optionLabel = { it.title },
                    onSelect = { f -> vm.updateProfile { it.copy(formula = f) } }
                )
            }

            Spacer(Modifier.height(16.dp))
            SectionCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Своя норма калорий", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Задать цель вручную вместо авторасчёта",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = profile.customCalorieGoal != null,
                        onCheckedChange = { on ->
                            vm.updateProfile {
                                it.copy(customCalorieGoal = if (on) targets.kcal else null)
                            }
                        }
                    )
                }
                if (profile.customCalorieGoal != null) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = profile.customCalorieGoal.toString(),
                        onValueChange = { text ->
                            val v = text.filter { it.isDigit() }.toIntOrNull()
                            vm.updateProfile { it.copy(customCalorieGoal = v) }
                        },
                        label = { Text("Калории, ккал") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            SectionCard {
                Text("Распределение БЖУ", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Белки ${profile.proteinPercent}% · Жиры ${profile.fatPercent}% · Углеводы ${profile.carbsPercent}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                MacroSlider("Белки", profile.proteinPercent, ProteinColor) { newP ->
                    vm.updateProfile { p ->
                        val protein = newP.coerceIn(10, 60)
                        val rest = 100 - protein
                        val fat = (p.fatPercent).coerceAtMost(rest - 10).coerceAtLeast(10)
                        p.copy(proteinPercent = protein, fatPercent = fat, carbsPercent = 100 - protein - fat)
                    }
                }
                MacroSlider("Жиры", profile.fatPercent, FatColor) { newF ->
                    vm.updateProfile { p ->
                        val fat = newF.coerceIn(10, 60)
                        val protein = p.proteinPercent.coerceAtMost(100 - fat - 10).coerceAtLeast(10)
                        p.copy(fatPercent = fat, proteinPercent = protein, carbsPercent = 100 - protein - fat)
                    }
                }
                MacroSlider("Углеводы", profile.carbsPercent, CarbColor, enabled = false) { }
            }

            Spacer(Modifier.height(16.dp))
            SectionCard {
                Text("Итоговая норма", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                ResultRow("Калории", "${targets.kcal} ккал", bold = true)
                ResultRow("Белки", "${targets.protein} г")
                ResultRow("Жиры", "${targets.fat} г")
                ResultRow("Углеводы", "${targets.carbs} г")
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MacroSlider(label: String, percent: Int, color: Color, enabled: Boolean = true, onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text("$percent%", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = color)
        }
        Slider(
            value = percent.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = 10f..70f,
            enabled = enabled
        )
    }
}

@Composable
private fun ResultRow(label: String, value: String, bold: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Text(
            value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = if (bold) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}
