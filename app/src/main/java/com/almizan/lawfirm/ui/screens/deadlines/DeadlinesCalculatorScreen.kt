package com.almizan.lawfirm.ui.screens.deadlines

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.domain.deadlines.DeadlineType
import com.almizan.lawfirm.domain.deadlines.ProceduralDeadlineCalculator
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.screens.cases.DropdownSelectorField
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.DateUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeadlinesCalculatorScreen(
    onBack: () -> Unit
) {
    var selectedType by remember { mutableStateOf(DeadlineType.APPEAL_CIVIL) }
    var judgmentDate by remember { mutableStateOf(LocalDate.now()) }
    var customDaysText by remember { mutableStateOf("30") }
    var showDatePicker by remember { mutableStateOf(false) }

    val daysToUse = if (selectedType == DeadlineType.CUSTOM) {
        customDaysText.toIntOrNull()?.coerceAtLeast(1) ?: 15
    } else {
        selectedType.defaultDays
    }

    val calculation = remember(judgmentDate, daysToUse) {
        ProceduralDeadlineCalculator.calculate(judgmentDate, daysToUse)
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localDateToEpoch(judgmentDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        judgmentDate = DateUtils.epochToLocalDate(it)
                    }
                    showDatePicker = false
                }) { Text("تأكيد") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("إلغاء") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "حاسبة المدد القانونية",
                subtitle = "مواعيد الاستئناف والطعن بالنقض والاعتراض",
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DropdownSelectorField(
                        label = "نوع الإجراء / الطعن القانوني",
                        selectedOption = selectedType.titleAr,
                        options = DeadlineType.entries.map { it.titleAr },
                        onSelect = { chosen ->
                            selectedType = DeadlineType.entries.first { it.titleAr == chosen }
                            customDaysText = selectedType.defaultDays.toString()
                        }
                    )

                    Text(
                        text = selectedType.descriptionAr,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedButton(
                        onClick = { showDatePicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Event, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تاريخ صدور الحكم / الإعلان: ${DateUtils.formatArabicFullDate(judgmentDate)}")
                    }

                    if (selectedType == DeadlineType.CUSTOM) {
                        OutlinedTextField(
                            value = customDaysText,
                            onValueChange = { customDaysText = it },
                            label = { Text("عدد أيام المدة القانونية") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, GoldAccent),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "نتيجة احتساب الميعاد الإجرائي",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("المدة المضافة: +$daysToUse يوماً")
                    Text("نهاية المدة الحسابية: ${DateUtils.formatArabicFullDate(calculation.rawEndDate)}")
                    HorizontalDivider()
                    Text(
                        text = "آخر موعد قانوني لتقديم الطعن:",
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldDark
                    )
                    Text(
                        text = DateUtils.formatArabicFullDate(calculation.finalDeadlineDate),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (calculation.remainingDays < 0) MaterialTheme.colorScheme.error else SuccessGreen
                    )
                    if (calculation.extendedForWeekend) {
                        Text(
                            text = "* تم تمديد الميعاد تلقائياً لمصادفة نهايته عطلة أسبوعية (الجمعة/السبت) وفقاً لقانون المرافعات.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = calculation.statusText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (calculation.remainingDays <= 3) WarningAmber else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
