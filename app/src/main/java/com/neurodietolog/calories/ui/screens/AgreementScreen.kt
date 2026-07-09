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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.neurodietolog.calories.ui.components.SectionCard

@Composable
fun AgreementScreen(onAccept: () -> Unit) {
    var accepted by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))
        Icon(
            Icons.Filled.HealthAndSafety,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(64.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text("Пользовательское соглашение", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(4.dp))
        Text(
            "НейроДиетолог — калькулятор калорий и БЖУ",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))

        SectionCard(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Section("1. Общие положения",
                    "Приложение «НейроДиетолог» предназначено для расчёта суточной нормы калорий и БЖУ, " +
                        "ведения дневника питания и формирования рекомендаций по питанию. " +
                        "Используя приложение, вы принимаете условия настоящего соглашения.")
                Section("2. Не является медицинской услугой",
                    "Приложение носит справочно-информационный характер и НЕ является медицинским " +
                        "изделием. Оно не ставит диагнозы, не назначает лечение и не заменяет " +
                        "консультацию врача, диетолога или нутрициолога. При наличии заболеваний, " +
                        "беременности, а также перед изменением рациона проконсультируйтесь со специалистом.")
                Section("3. Точность расчётов",
                    "Значения калорийности и БЖУ являются приблизительными (погрешность может " +
                        "составлять ±15–20%). Формулы Mifflin–St Jeor и Harris–Benedict дают " +
                        "усреднённую оценку и могут не учитывать индивидуальные особенности организма.")
                Section("4. Данные пользователя",
                    "Все введённые данные (профиль, дневник питания, настройки) хранятся локально " +
                        "на вашем устройстве и не передаются третьим лицам.")
                Section("5. Ответственность",
                    "Разработчик не несёт ответственности за решения, принятые на основе " +
                        "информации из приложения. Вы используете приложение на свой риск.")
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = accepted, onCheckedChange = { accepted = it })
            Spacer(Modifier.size(4.dp))
            Text(
                "Я прочитал(а) и принимаю условия соглашения",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onAccept,
            enabled = accepted,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text("Принять и продолжить")
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Section(title: String, body: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(4.dp))
    Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(16.dp))
}
