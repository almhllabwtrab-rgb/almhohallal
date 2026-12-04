package com.almizan.lawfirm.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.*
import com.almizan.lawfirm.ui.theme.MutedGold
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.theme.NavyPrimary
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel
import com.almizan.lawfirm.util.PdfReportGenerator
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CaseDetailsScreen(
    caseId: Long,
    viewModel: LawFirmViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()
    val caseEntity by viewModel.getCaseById(caseId).collectAsState(initial = null)
    val sessions by viewModel.getSessionsForCase(caseId).collectAsState(initial = emptyList())
    val documents by viewModel.getDocumentsForCase(caseId).collectAsState(initial = emptyList())
    val payments by viewModel.getPaymentsForCase(caseId).collectAsState(initial = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("ملف القضية", "سجل الجلسات", "المستندات", "الأتعاب")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("قضية رقم: ${caseEntity?.caseNumber ?: ""}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = {
                        caseEntity?.let { c ->
                            PdfReportGenerator.generateAndShareCasePdf(
                                context = context,
                                caseEntity = c,
                                sessions = sessions,
                                payments = payments,
                                officeName = settings.officeName,
                                currencyLabel = settings.currencyLabel
                            )
                        }
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "تصدير PDF", tint = MutedGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = NavyPrimary,
                contentColor = MutedGold
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                color = if (selectedTab == index) MutedGold else Color.White.copy(alpha = 0.75f),
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                0 -> caseEntity?.let { CaseOverviewTab(it) }
                1 -> caseEntity?.let {
                    SessionLogTab(
                        caseEntity = it,
                        sessions = sessions,
                        defaultAlarmHour = settings.defaultAlarmHour,
                        defaultAlarmMinute = settings.defaultAlarmMinute,
                        onSaveSession = { s -> viewModel.saveSessionWithAlarm(s, it) },
                        onDeleteSession = { s -> viewModel.deleteSession(s) }
                    )
                }
                2 -> DocumentArchiveTab(
                    caseId = caseId,
                    documents = documents,
                    onAddDocument = { viewModel.addDocument(it) },
                    onDeleteDocument = { viewModel.deleteDocument(it) }
                )
                3 -> caseEntity?.let {
                    FinancialLedgerTab(
                        caseEntity = it,
                        payments = payments,
                        currencyLabel = settings.currencyLabel,
                        onAddPayment = { p -> viewModel.addPayment(p) },
                        onDeletePayment = { p -> viewModel.deletePayment(p) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CaseOverviewTab(caseEntity: CaseEntity) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("البيانات القضائية", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    InfoRow("رقم القضية:", caseEntity.caseNumber)
                    InfoRow("نوع الدعوى:", caseEntity.caseType)
                    InfoRow("المحكمة:", caseEntity.courtName)
                    InfoRow("الدائرة:", caseEntity.circuit)
                    InfoRow("حالة القضية:", caseEntity.status)
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("أطراف الدعوى", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    InfoRow("الموكل:", "${caseEntity.clientName} (${caseEntity.clientRole})")
                    InfoRow("هاتف الموكل:", caseEntity.clientPhone.ifBlank { "غير مسجل" })
                    InfoRow("الخصم:", caseEntity.opponentName)
                }
            }
        }
        if (caseEntity.subject.isNotBlank()) {
            item {
                Card(shape = RoundedCornerShape(14.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("موضوع الدعوى", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(caseEntity.subject, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SessionLogTab(
    caseEntity: CaseEntity,
    sessions: List<SessionEntity>,
    defaultAlarmHour: Int,
    defaultAlarmMinute: Int,
    onSaveSession: (SessionEntity) -> Unit,
    onDeleteSession: (SessionEntity) -> Unit
) {
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    val sdf = remember { SimpleDateFormat("EEEE dd/MM/yyyy - hh:mm a", Locale("ar")) }

    Scaffold(
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MutedGold,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.EventNote, contentDescription = null) },
                text = { Text("إضافة جلسة") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sessions.isEmpty()) {
                item {
                    Text("لم يتم تسجيل جلسات لهذه القضية بعد. اضغط على (إضافة جلسة) للبدء.")
                }
            }
            items(sessions, key = { it.id }) { session ->
                Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sdf.format(Date(session.sessionDateMillis)),
                                fontWeight = FontWeight.Bold,
                                color = NavyPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (session.alarmEnabled) {
                                    Icon(
                                        Icons.Default.AlarmOn,
                                        contentDescription = "منبه قبل الجلسة بيوم",
                                        tint = MutedGold
                                    )
                                }
                                IconButton(onClick = { onDeleteSession(session) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = Color.Gray)
                                }
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text("ما تم في الجلسة:", fontWeight = FontWeight.Bold, color = NavyPrimary)
                        Text(session.whatHappened.ifBlank { "لم يُدوّن بعد" })
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("المطلوب للجلسة القادمة:", fontWeight = FontWeight.Bold, color = Color(0xFFB3261E))
                        Text(session.requiredForNext.ifBlank { "لا يوجد" })
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var sessionCalendar by remember {
            mutableStateOf(Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 7)
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
            })
        }
        var whatHappened by remember { mutableStateOf("") }
        var requiredForNext by remember { mutableStateOf("") }
        var alarmEnabled by remember { mutableStateOf(true) }
        var alarmHour by remember { mutableIntStateOf(defaultAlarmHour) }
        var alarmMinute by remember { mutableIntStateOf(defaultAlarmMinute) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("تسجيل جلسة وتفعيل التنبيه") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    val updated = (sessionCalendar.clone() as Calendar).apply {
                                        set(Calendar.YEAR, y)
                                        set(Calendar.MONTH, m)
                                        set(Calendar.DAY_OF_MONTH, d)
                                    }
                                    sessionCalendar = updated
                                },
                                sessionCalendar.get(Calendar.YEAR),
                                sessionCalendar.get(Calendar.MONTH),
                                sessionCalendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("تاريخ الجلسة: ${SimpleDateFormat("yyyy/MM/dd", Locale("ar")).format(sessionCalendar.time)}")
                    }

                    OutlinedTextField(
                        value = whatHappened,
                        onValueChange = { whatHappened = it },
                        label = { Text("ما تم في الجلسة (قرار القاضي)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = requiredForNext,
                        onValueChange = { requiredForNext = it },
                        label = { Text("المطلوب للجلسة القادمة (مذكرات/شهود) *") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("منبه ملء الشاشة قبل الجلسة بيوم")
                        Switch(checked = alarmEnabled, onCheckedChange = { alarmEnabled = it })
                    }

                    if (alarmEnabled) {
                        TextButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, min ->
                                    alarmHour = h
                                    alarmMinute = min
                                },
                                alarmHour,
                                alarmMinute,
                                false
                            ).show()
                        }) {
                            Icon(Icons.Default.AccessTime, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(String.format(Locale("ar"), "وقت الرنين قبل بيوم: %02d:%02d", alarmHour, alarmMinute))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSession(
                            SessionEntity(
                                caseId = caseEntity.id,
                                sessionDateMillis = sessionCalendar.timeInMillis,
                                whatHappened = whatHappened.trim(),
                                requiredForNext = requiredForNext.trim(),
                                alarmEnabled = alarmEnabled,
                                alarmHour = alarmHour,
                                alarmMinute = alarmMinute
                            )
                        )
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("حفظ وجدولة المنبه")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun DocumentArchiveTab(
    caseId: Long,
    documents: List<DocumentEntity>,
    onAddDocument: (DocumentEntity) -> Unit,
    onDeleteDocument: (DocumentEntity) -> Unit
) {
    val context = LocalContext.current
    var pendingCategory by remember { mutableStateOf("وكالة") }
    var pendingTitle by remember { mutableStateOf("") }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
            }
            val mime = context.contentResolver.getType(it) ?: "application/octet-stream"
            onAddDocument(
                DocumentEntity(
                    caseId = caseId,
                    title = pendingTitle.ifBlank { "مستند $pendingCategory" },
                    category = pendingCategory,
                    fileUri = it.toString(),
                    mimeType = mime
                )
            )
            pendingTitle = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(shape = RoundedCornerShape(12.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("إرفاق مستند جديد (PDF أو صورة)", fontWeight = FontWeight.Bold, color = NavyPrimary)
                OutlinedTextField(
                    value = pendingTitle,
                    onValueChange = { pendingTitle = it },
                    label = { Text("عنوان المستند (مثال: صورة الوكالة الشرعية)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("وكالة", "هوية", "محضر", "مذكرة").forEach { cat ->
                        FilterChip(
                            selected = pendingCategory == cat,
                            onClick = { pendingCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Button(
                    onClick = { filePickerLauncher.launch(arrayOf("application/pdf", "image/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDark),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.AttachFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("اختيار ملف من الجهاز أو المعرض", fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(documents, key = { it.id }) { doc ->
                Card(shape = RoundedCornerShape(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                if (doc.mimeType.contains("pdf")) Icons.Default.PictureAsPdf else Icons.Default.Image,
                                contentDescription = null,
                                tint = MutedGold
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(doc.title, fontWeight = FontWeight.Bold)
                                Text("التصنيف: ${doc.category}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        IconButton(onClick = { onDeleteDocument(doc) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FinancialLedgerTab(
    caseEntity: CaseEntity,
    payments: List<FeePaymentEntity>,
    currencyLabel: String,
    onAddPayment: (FeePaymentEntity) -> Unit,
    onDeletePayment: (FeePaymentEntity) -> Unit
) {
    val totalPaid = payments.sumOf { it.amount }
    val remaining = (caseEntity.totalAgreedFee - totalPaid).coerceAtLeast(0.0)
    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    val sdf = remember { SimpleDateFormat("yyyy/MM/dd", Locale("ar")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = NavyPrimary),
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("الأتعاب ($currencyLabel)", color = Color.White.copy(alpha = 0.8f))
                    Text(String.format("%,.0f", caseEntity.totalAgreedFee), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("المستلم", color = Color.White.copy(alpha = 0.8f))
                    Text(String.format("%,.0f", totalPaid), color = MutedGold, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("المتبقي", color = Color.White.copy(alpha = 0.8f))
                    Text(String.format("%,.0f", remaining), color = Color(0xFFFFCDD2), fontWeight = FontWeight.Bold)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("المبلغ المستلم") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("بيان الدفعة") },
                modifier = Modifier.weight(1.2f)
            )
            Button(
                onClick = {
                    val amt = amountInput.toDoubleOrNull()
                    if (amt != null && amt > 0) {
                        onAddPayment(
                            FeePaymentEntity(
                                caseId = caseEntity.id,
                                amount = amt,
                                note = noteInput.ifBlank { "دفعة أتعاب" }
                            )
                        )
                        amountInput = ""
                        noteInput = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDark)
            ) {
                Text("إضافة", fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(payments, key = { it.id }) { pay ->
                Card(shape = RoundedCornerShape(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("المبلغ: ${String.format("%,.0f", pay.amount)} $currencyLabel", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                            Text("${pay.note} - ${sdf.format(Date(pay.paymentDateMillis))}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onDeletePayment(pay) }) {
                            Icon(Icons.Default.Delete, contentDescription = "حذف")
                        }
                    }
                }
            }
        }
    }
}
