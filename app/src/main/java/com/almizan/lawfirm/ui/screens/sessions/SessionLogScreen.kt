package com.almizan.lawfirm.ui.screens.sessions

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.SessionEntity
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.DateUtils
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionLogScreen(
    caseId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val caseItem by viewModel.getCaseFlow(caseId).collectAsState(initial = null)
    val sessions by viewModel.getSessionsForCase(caseId).collectAsState(initial = emptyList())

    var showAddSheet by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<SessionEntity?>(null) }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "سجل الجلسات التفاعلي",
                subtitle = caseItem?.let { "قضية ${it.caseNumber}/${it.caseYear} - ${it.clientName}" },
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingSession = null
                    showAddSheet = true
                },
                containerColor = GoldAccent,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("جدولة / تدوين جلسة", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "لا توجد جلسات مسجلة لهذه القضية بعد",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = DateUtils.formatArabicFullDate(session.sessionDateEpoch),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                Row {
                                    IconButton(onClick = {
                                        editingSession = session
                                        showAddSheet = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "تعديل", tint = GoldAccent)
                                    }
                                    IconButton(onClick = { viewModel.deleteSession(session) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }

                            Text(
                                text = "موعد الانعقاد: ${session.sessionTimeText}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "ما تم في الجلسة (الوقائع وقرار القاضي):",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = session.whatHappened.ifBlank { "لم يدوّن بعد (جلسة قادمة)" },
                                style = MaterialTheme.typography.bodyLarge
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(GoldAccent.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Text(
                                        text = "المطلوب للجلسة القادمة:",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldDark
                                    )
                                    Text(
                                        text = session.requiredForNext.ifBlank { "لا يوجد متطلبات محددة" },
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(64.dp)) }
            }
        }
    }

    if (showAddSheet) {
        SessionEditorDialog(
            caseId = caseId,
            existing = editingSession,
            onDismiss = { showAddSheet = false },
            onSave = { session ->
                viewModel.saveSession(session) {
                    showAddSheet = false
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SessionEditorDialog(
    caseId: Long,
    existing: SessionEntity?,
    onDismiss: () -> Unit,
    onSave: (SessionEntity) -> Unit
) {
    var selectedDate by remember {
        mutableStateOf(
            existing?.let { DateUtils.epochToLocalDate(it.sessionDateEpoch) } ?: LocalDate.now()
        )
    }
    var timeText by remember { mutableStateOf(existing?.sessionTimeText ?: "09:30 ص") }
    var whatHappened by remember { mutableStateOf(existing?.whatHappened ?: "") }
    var requiredForNext by remember { mutableStateOf(existing?.requiredForNext ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtils.localDateToEpoch(selectedDate)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        selectedDate = DateUtils.epochToLocalDate(it)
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

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (existing == null) "تدوين / جدولة جلسة" else "تعديل بيانات الجلسة",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.CalendarToday, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("تاريخ الجلسة: ${DateUtils.formatArabicFullDate(selectedDate)}")
                }

                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text("وقت الجلسة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = whatHappened,
                    onValueChange = { whatHappened = it },
                    label = { Text("ما تم في الجلسة (الوقائع وقرار القاضي)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = requiredForNext,
                    onValueChange = { requiredForNext = it },
                    label = { Text("المطلوب للجلسة القادمة (مذكرات، شهود، مستندات)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        SessionEntity(
                            id = existing?.id ?: 0L,
                            caseId = caseId,
                            sessionDateEpoch = DateUtils.localDateToEpoch(selectedDate),
                            sessionTimeText = timeText.ifBlank { "09:00 ص" },
                            whatHappened = whatHappened.trim(),
                            requiredForNext = requiredForNext.trim(),
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
            ) {
                Text("حفظ الجلسة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
