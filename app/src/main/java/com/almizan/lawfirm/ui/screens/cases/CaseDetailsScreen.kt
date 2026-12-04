package com.almizan.lawfirm.ui.screens.cases

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.components.StatusBadge
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.PdfReportGenerator
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CaseDetailsScreen(
    caseId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onEditCase: (Long) -> Unit,
    onOpenSessionLog: (Long) -> Unit,
    onOpenFinancialLedger: (Long) -> Unit,
    onOpenDocumentArchive: (Long) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val caseItem by viewModel.getCaseFlow(caseId).collectAsState(initial = null)
    val sessions by viewModel.getSessionsForCase(caseId).collectAsState(initial = emptyList())
    val payments by viewModel.getPaymentsForCase(caseId).collectAsState(initial = emptyList())
    val documents by viewModel.getDocumentsForCase(caseId).collectAsState(initial = emptyList())

    var showDeleteDialog by remember { mutableStateOf(false) }
    val numFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    val currentCase = caseItem
    if (currentCase == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val totalPaid = payments.sumOf { it.amount }
    val balance = (currentCase.agreedFees - totalPaid).coerceAtLeast(0.0)

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("حذف ملف القضية") },
            text = { Text("هل أنت متأكد من حذف القضية رقم ${currentCase.caseNumber}/${currentCase.caseYear} وجميع جلساتها ومستنداتها نهائياً؟") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteCase(currentCase) { onBack() }
                    }
                ) {
                    Text("حذف نهائي", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("إلغاء") }
            }
        )
    }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "قضية ${currentCase.caseNumber} / ${currentCase.caseYear}",
                subtitle = "${currentCase.caseType} • ${currentCase.status}",
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            PdfReportGenerator.generateAndShareCaseReport(
                                context = context,
                                caseItem = currentCase,
                                sessions = sessions,
                                payments = payments,
                                documents = documents
                            )
                        }
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "تصدير تقرير PDF")
                    }
                    IconButton(onClick = { onEditCase(currentCase.id) }) {
                        Icon(Icons.Default.Edit, contentDescription = "تعديل")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "حذف")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatusBadge(
                            text = currentCase.caseType,
                            containerColor = NavyPrimary,
                            contentColor = GoldAccent
                        )
                        StatusBadge(
                            text = currentCase.status,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    InfoRow("المحكمة:", currentCase.courtName)
                    InfoRow("الدائرة:", currentCase.circuitChamber)
                    HorizontalDivider()
                    InfoRow("الموكل:", "${currentCase.clientName} (${currentCase.clientRole})")
                    if (currentCase.clientPhone.isNotBlank()) {
                        InfoRow("هاتف الموكل:", currentCase.clientPhone)
                    }
                    InfoRow("الخصم:", currentCase.opponentName)
                    if (currentCase.opponentLawyer.isNotBlank()) {
                        InfoRow("محامي الخصم:", currentCase.opponentLawyer)
                    }
                    if (currentCase.subject.isNotBlank()) {
                        HorizontalDivider()
                        Text("موضوع الدعوى:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(currentCase.subject, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            ModuleActionCard(
                title = "سجل الجلسات والقرارات",
                subtitle = "${sessions.size} جلسات مسجلة • تدوين ما تم والمطلوب للجلسة القادمة",
                icon = Icons.Default.Gavel,
                accentColor = NavyPrimary,
                onClick = { onOpenSessionLog(currentCase.id) }
            )

            ModuleActionCard(
                title = "السجل المالي والأتعاب",
                subtitle = "المتفق: ${numFmt.format(currentCase.agreedFees)} | المدفوع: ${numFmt.format(totalPaid)} | المتبقي: ${numFmt.format(balance)}",
                icon = Icons.Default.AccountBalanceWallet,
                accentColor = SuccessGreen,
                onClick = { onOpenFinancialLedger(currentCase.id) }
            )

            ModuleActionCard(
                title = "الأرشيف الذكي للمستندات",
                subtitle = "${documents.size} مستندات • هويات، وكالات، محاضر، ومذكرات",
                icon = Icons.Default.FolderSpecial,
                accentColor = GoldDark,
                onClick = { onOpenDocumentArchive(currentCase.id) }
            )

            Button(
                onClick = {
                    scope.launch {
                        PdfReportGenerator.generateAndShareCaseReport(
                            context = context,
                            caseItem = currentCase,
                            sessions = sessions,
                            payments = payments,
                            documents = documents
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NavyPrimary,
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Default.PictureAsPdf, contentDescription = null, tint = GoldAccent)
                Spacer(modifier = Modifier.width(8.dp))
                Text("تصدير ومشاركة تقرير القضية الشامل (PDF)", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(105.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ModuleActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = GoldAccent)
        }
    }
}
