package com.almizan.lawfirm.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.LegalDeadlineEntity
import com.almizan.lawfirm.ui.theme.MutedGold
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.theme.NavyPrimary
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel
import com.almizan.lawfirm.util.BackupManager
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalCalculatorScreen(
    viewModel: LawFirmViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val deadlines by viewModel.allDeadlines.collectAsState()
    val sdf = remember { SimpleDateFormat("EEEE dd/MM/yyyy", Locale("ar")) }

    var title by remember { mutableStateOf("") }
    var caseNumber by remember { mutableStateOf("") }
    var judgmentCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    var selectedDays by remember { mutableIntStateOf(30) }

    val calculatedDeadline = remember(judgmentCalendar, selectedDays) {
        (judgmentCalendar.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, selectedDays)
        }
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        uri?.let {
            val res = BackupManager.exportEncryptedBackup(context, it)
            Toast.makeText(
                context,
                if (res.isSuccess) "تم تصدير النسخة الاحتياطية المشفرة بنجاح" else "فشل التصدير",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    val restoreBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val res = BackupManager.restoreEncryptedBackup(context, it)
            Toast.makeText(
                context,
                if (res.isSuccess) "تم استعادة قاعدة البيانات المشفرة بنجاح" else "ملف غير صالح أو تالف",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("حاسبة المدد القانونية والنسخ الاحتياطي") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("حاسبة مواعيد الطعن والاستئناف والنقض", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)

                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("بيان الموعد (مثال: استئناف حكم مدني)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = caseNumber,
                            onValueChange = { caseNumber = it },
                            label = { Text("رقم القضية المرتبطة") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedButton(
                            onClick = {
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        judgmentCalendar = (judgmentCalendar.clone() as Calendar).apply {
                                            set(Calendar.YEAR, y)
                                            set(Calendar.MONTH, m)
                                            set(Calendar.DAY_OF_MONTH, d)
                                        }
                                    },
                                    judgmentCalendar.get(Calendar.YEAR),
                                    judgmentCalendar.get(Calendar.MONTH),
                                    judgmentCalendar.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Event, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("تاريخ صدور الحكم: ${sdf.format(judgmentCalendar.time)}")
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(15 to "15 يوماً", 30 to "30 يوماً", 60 to "60 يوماً").forEach { (days, label) ->
                                FilterChip(
                                    selected = selectedDays == days,
                                    onClick = { selectedDays = days },
                                    label = { Text(label) }
                                )
                            }
                        }

                        Surface(
                            color = NavyPrimary.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("آخر موعد قانوني لتقديم الطعن:", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = sdf.format(calculatedDeadline.time),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color(0xFFB3261E),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = {
                                viewModel.addLegalDeadline(
                                    LegalDeadlineEntity(
                                        title = title.ifBlank { "موعد طعن ($selectedDays يوم)" },
                                        caseNumber = caseNumber,
                                        judgmentDateMillis = judgmentCalendar.timeInMillis,
                                        durationDays = selectedDays,
                                        deadlineDateMillis = calculatedDeadline.timeInMillis
                                    )
                                )
                                title = ""
                                caseNumber = ""
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDark)
                        ) {
                            Text("حفظ الموعد في السجل", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("النسخ الاحتياطي المشفر (AES)", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        Text(
                            "احفظ نسخة مشفرة من كافة القضايا والجلسات والأتعاب على هاتفك أو Google Drive.",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { exportBackupLauncher.launch("AlMizan_Backup_${System.currentTimeMillis()}.enc") },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                            ) {
                                Icon(Icons.Default.Backup, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("تصدير نسخة")
                            }
                            OutlinedButton(
                                onClick = { restoreBackupLauncher.launch(arrayOf("*/*")) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Restore, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("استعادة نسخة")
                            }
                        }
                    }
                }
            }

            items(deadlines, key = { it.id }) { item ->
                Card(shape = RoundedCornerShape(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("${item.title} ${if (item.caseNumber.isNotBlank()) "(قضية ${item.caseNumber})" else ""}", fontWeight = FontWeight.Bold)
                            Text("ينتهي في: ${sdf.format(Date(item.deadlineDateMillis))}", color = Color(0xFFB3261E))
                        }
                        IconButton(onClick = { viewModel.deleteLegalDeadline(item) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف")
                        }
                    }
                }
            }
        }
    }
}
