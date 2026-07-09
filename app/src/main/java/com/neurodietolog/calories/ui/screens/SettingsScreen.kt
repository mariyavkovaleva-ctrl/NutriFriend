package com.neurodietolog.calories.ui.screens

import android.os.Build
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.AppViewModel
import com.neurodietolog.calories.data.ThemeMode
import com.neurodietolog.calories.ui.components.SectionCard

@Composable
fun SettingsScreen(vm: AppViewModel, onOpenProfile: () -> Unit) {
    val state by vm.state.collectAsState()
    val settings = state.settings
    val profile = state.profile
    var showAgreement by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmClearDiary by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Настройки", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        // Профиль
        SectionCard(modifier = Modifier.clickable { onOpenProfile() }) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Person, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        profile.name.ifBlank { "Профиль и цели" },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        "${profile.gender.title}, ${profile.age} лет · ${profile.goal.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Внешний вид", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        SectionCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(12.dp))
                Text("Тема оформления", style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.height(12.dp))
            ChipSelector(
                label = "",
                options = ThemeMode.entries,
                selected = settings.themeMode,
                optionLabel = { it.title },
                onSelect = { mode -> vm.updateSettings { it.copy(themeMode = mode) } }
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Spacer(Modifier.height(8.dp))
                SwitchRow(
                    icon = Icons.Filled.Palette,
                    title = "Динамические цвета",
                    subtitle = "Использовать палитру системы (Android 12+)",
                    checked = settings.dynamicColor,
                    onCheckedChange = { v -> vm.updateSettings { it.copy(dynamicColor = v) } }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("Дневник", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        SectionCard {
            SwitchRow(
                icon = Icons.Filled.Tune,
                title = "Показывать БЖУ",
                subtitle = "Отображать белки, жиры и углеводы на главном экране",
                checked = settings.showMacros,
                onCheckedChange = { v -> vm.updateSettings { it.copy(showMacros = v) } }
            )
            Spacer(Modifier.height(8.dp))
            SwitchRow(
                icon = Icons.Filled.WaterDrop,
                title = "Напоминание о воде",
                subtitle = "Цель: ${settings.dailyWaterGoalMl} мл в день",
                checked = settings.waterReminder,
                onCheckedChange = { v -> vm.updateSettings { it.copy(waterReminder = v) } }
            )
            if (settings.waterReminder) {
                Spacer(Modifier.height(12.dp))
                Stepper(
                    label = "Норма воды",
                    value = "${settings.dailyWaterGoalMl}",
                    unit = "мл",
                    onMinus = { vm.updateSettings { it.copy(dailyWaterGoalMl = (it.dailyWaterGoalMl - 250).coerceAtLeast(500)) } },
                    onPlus = { vm.updateSettings { it.copy(dailyWaterGoalMl = (it.dailyWaterGoalMl + 250).coerceAtMost(5000)) } }
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Text("О приложении", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        SectionCard {
            ClickRow(Icons.Filled.Info, "Пользовательское соглашение") { showAgreement = true }
            Spacer(Modifier.height(4.dp))
            ClickRow(Icons.Filled.Info, "О приложении") { showAbout = true }
        }

        Spacer(Modifier.height(16.dp))
        Text("Данные", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp))
        SectionCard {
            ClickRow(Icons.Filled.DeleteSweep, "Очистить дневник питания", danger = true) { confirmClearDiary = true }
            Spacer(Modifier.height(4.dp))
            ClickRow(Icons.Filled.RestartAlt, "Сбросить все данные", danger = true) { confirmReset = true }
        }

        Spacer(Modifier.height(16.dp))
        Text(
            "НейроДиетолог · версия 1.0",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        )
    }

    if (showAgreement) {
        InfoDialog(
            title = "Пользовательское соглашение",
            body = AGREEMENT_TEXT,
            onDismiss = { showAgreement = false }
        )
    }
    if (showAbout) {
        InfoDialog(
            title = "О приложении",
            body = ABOUT_TEXT,
            onDismiss = { showAbout = false }
        )
    }
    if (confirmClearDiary) {
        ConfirmDialog(
            title = "Очистить дневник?",
            body = "Все записи о приёмах пищи будут удалены. Профиль и настройки сохранятся.",
            onConfirm = { vm.clearDiary(); confirmClearDiary = false },
            onDismiss = { confirmClearDiary = false }
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            title = "Сбросить все данные?",
            body = "Профиль, дневник и настройки будут удалены. Действие необратимо.",
            onConfirm = { vm.resetAll(); confirmReset = false },
            onDismiss = { confirmReset = false }
        )
    }
}

@Composable
private fun SwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ClickRow(icon: ImageVector, title: String, danger: Boolean = false, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary)
        Spacer(Modifier.size(12.dp))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = color, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun InfoDialog(title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(body, style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Понятно") } }
    )
}

@Composable
private fun ConfirmDialog(title: String, body: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Подтвердить", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } }
    )
}

private const val AGREEMENT_TEXT =
    "1. Приложение «НейроДиетолог» предназначено для расчёта нормы калорий и БЖУ и ведения " +
        "дневника питания.\n\n" +
        "2. Приложение носит справочно-информационный характер и не является медицинским изделием. " +
        "Оно не ставит диагнозы и не заменяет консультацию врача.\n\n" +
        "3. Значения калорийности и БЖУ приблизительны (погрешность ±15–20%).\n\n" +
        "4. Все данные хранятся локально на устройстве и не передаются третьим лицам.\n\n" +
        "5. Разработчик не несёт ответственности за решения, принятые на основе данных приложения."

private const val ABOUT_TEXT =
    "НейроДиетолог — ваш карманный помощник по питанию.\n\n" +
        "Рассчитывает персональную суточную норму калорий и БЖУ по формулам Mifflin–St Jeor и " +
        "Harris–Benedict с учётом пола, возраста, роста, веса, активности и цели.\n\n" +
        "Ведите дневник питания, отслеживайте баланс дня и получайте простые советы.\n\n" +
        "Версия 1.0"
