package com.neurodietolog.calories.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.data.FoodItem
import com.neurodietolog.calories.data.MealType
import com.neurodietolog.calories.ui.components.SectionCard
import java.util.UUID
import kotlin.math.roundToInt

@Composable
fun AddFoodScreen(vm: AppViewModel, onDone: () -> Unit) {
    val state by vm.state.collectAsState()
    var query by remember { mutableStateOf("") }
    var meal by remember { mutableStateOf(MealType.BREAKFAST) }
    var selectedFood by remember { mutableStateOf<FoodItem?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    val foods = remember(query, state.customFoods) {
        val all = (state.customFoods + com.neurodietolog.calories.data.FoodDatabase.items)
        if (query.isBlank()) all.sortedBy { it.name }
        else all.filter { it.name.contains(query, ignoreCase = true) }.sortedBy { it.name }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Добавить приём пищи", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(12.dp))

        ChipSelector(
            label = "Приём пищи",
            options = MealType.entries,
            selected = meal,
            optionLabel = { "${it.emoji} ${it.title}" },
            onSelect = { meal = it }
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Поиск продукта") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { showCreate = true }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.AddCircleOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.size(8.dp))
            Text(
                "Создать свой продукт",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(foods, key = { it.id }) { food ->
                FoodRow(food = food, onClick = { selectedFood = food })
            }
        }
    }

    selectedFood?.let { food ->
        AddPortionDialog(
            food = food,
            onDismiss = { selectedFood = null },
            onConfirm = { grams ->
                vm.addEntry(food, meal, grams)
                selectedFood = null
                onDone()
            }
        )
    }

    if (showCreate) {
        CreateFoodDialog(
            onDismiss = { showCreate = false },
            onCreate = { food ->
                vm.addCustomFood(food)
                showCreate = false
            }
        )
    }
}

@Composable
private fun FoodRow(food: FoodItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(food.name, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "${food.category} · Б ${food.protein.roundToInt()} · Ж ${food.fat.roundToInt()} · У ${food.carbs.roundToInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${food.kcal.roundToInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text("ккал/100г", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AddPortionDialog(
    food: FoodItem,
    onDismiss: () -> Unit,
    onConfirm: (Double) -> Unit
) {
    var gramsText by remember { mutableStateOf("100") }
    val grams = gramsText.toDoubleOrNull() ?: 0.0
    val kcal = (food.kcal * grams / 100.0).roundToInt()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(food.name) },
        text = {
            Column {
                OutlinedTextField(
                    value = gramsText,
                    onValueChange = { gramsText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Вес порции, г") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Итого: $kcal ккал",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Б ${(food.protein * grams / 100).roundToInt()} · " +
                        "Ж ${(food.fat * grams / 100).roundToInt()} · " +
                        "У ${(food.carbs * grams / 100).roundToInt()}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (grams > 0) onConfirm(grams) },
                enabled = grams > 0
            ) { Text("Добавить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun CreateFoodDialog(
    onDismiss: () -> Unit,
    onCreate: (FoodItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var kcal by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }

    val valid = name.isNotBlank() && (kcal.toDoubleOrNull() ?: -1.0) >= 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый продукт") },
        text = {
            Column {
                Text(
                    "Укажите ценность на 100 г",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Название") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                NumberField("Калории, ккал", kcal) { kcal = it }
                Spacer(Modifier.height(8.dp))
                NumberField("Белки, г", protein) { protein = it }
                Spacer(Modifier.height(8.dp))
                NumberField("Жиры, г", fat) { fat = it }
                Spacer(Modifier.height(8.dp))
                NumberField("Углеводы, г", carbs) { carbs = it }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    onCreate(
                        FoodItem(
                            id = "custom_" + UUID.randomUUID().toString(),
                            name = name.trim(),
                            category = "Мои продукты",
                            kcal = kcal.toDoubleOrNull() ?: 0.0,
                            protein = protein.toDoubleOrNull() ?: 0.0,
                            fat = fat.toDoubleOrNull() ?: 0.0,
                            carbs = carbs.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

@Composable
private fun NumberField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { onChange(it.filter { c -> c.isDigit() || c == '.' }) },
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}
