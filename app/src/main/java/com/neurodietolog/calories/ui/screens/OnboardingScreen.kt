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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.data.ActivityLevel
import com.neurodietolog.calories.data.Gender
import com.neurodietolog.calories.data.Goal
import com.neurodietolog.calories.ui.components.SectionCard

@Composable
fun OnboardingScreen(vm: AppViewModel) {
    val state by vm.state.collectAsState()
    val profile = state.profile
    val targets = vm.targetsFor(profile)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(Modifier.height(16.dp))
        Text("Давайте познакомимся 👋", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "Эти данные нужны, чтобы рассчитать вашу персональную норму калорий и БЖУ.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(20.dp))

        SectionCard {
            OutlinedTextField(
                value = profile.name,
                onValueChange = { name -> vm.updateProfile { it.copy(name = name) } },
                label = { Text("Имя (необязательно)") },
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
            Stepper(
                label = "Возраст",
                value = profile.age.toString(),
                unit = "лет",
                onMinus = { vm.updateProfile { it.copy(age = (it.age - 1).coerceIn(10, 100)) } },
                onPlus = { vm.updateProfile { it.copy(age = (it.age + 1).coerceIn(10, 100)) } }
            )
            Spacer(Modifier.height(12.dp))
            Stepper(
                label = "Рост",
                value = profile.heightCm.toString(),
                unit = "см",
                onMinus = { vm.updateProfile { it.copy(heightCm = (it.heightCm - 1).coerceIn(120, 230)) } },
                onPlus = { vm.updateProfile { it.copy(heightCm = (it.heightCm + 1).coerceIn(120, 230)) } }
            )
            Spacer(Modifier.height(12.dp))
            Stepper(
                label = "Вес",
                value = String.format("%.1f", profile.weightKg),
                unit = "кг",
                onMinus = { vm.updateProfile { it.copy(weightKg = (it.weightKg - 0.5).coerceIn(30.0, 250.0)) } },
                onPlus = { vm.updateProfile { it.copy(weightKg = (it.weightKg + 0.5).coerceIn(30.0, 250.0)) } }
            )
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
                subtitle = {
                    when (it) {
                        Goal.LOSE -> "Дефицит калорий ~20%"
                        Goal.MAINTAIN -> "Сохранение текущего веса"
                        Goal.GAIN -> "Профицит калорий ~15%"
                    }
                },
                onSelect = { g -> vm.updateProfile { it.copy(goal = g) } }
            )
        }

        Spacer(Modifier.height(16.dp))
        SectionCard {
            Text("Ваша расчётная норма", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    "${targets.kcal}",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.size(6.dp))
                Text("ккал / день", style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MacroPreview("Белки", targets.protein)
                MacroPreview("Жиры", targets.fat)
                MacroPreview("Углеводы", targets.carbs)
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = vm::completeOnboarding,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Начать пользоваться", fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MacroPreview(label: String, grams: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$grams г", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
