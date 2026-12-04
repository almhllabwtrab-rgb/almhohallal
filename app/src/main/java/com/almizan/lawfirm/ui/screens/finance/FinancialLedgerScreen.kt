package com.almizan.lawfirm.ui.screens.finance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.PaymentEntity
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.screens.cases.DropdownSelectorField
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.DateUtils
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FinancialLedgerScreen(
    caseId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val caseItem by viewModel.getCaseFlow(caseId).collectAsState(initial = null)
    val payments by viewModel.getPaymentsForCase(caseId).collectAsState(initial = emptyList())
    var showAddPayment by remember { mutableStateOf(false) }

    val agreed = caseItem?.agreedFees ?: 0.0
    val paid = payments.sumOf { it.amount }
    val remaining = (agreed - paid).coerceAtLeast(0.0)
    val numFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "السجل المالي والأتعاب",
                subtitle = caseItem?.let { "قضية ${it.caseNumber}/${it.caseYear} - ${it.clientName}" },
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddPayment = true },
                containerColor = GoldAccent,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.AddCard, contentDescription = null) },
                text = { Text("تسجيل دفعة مستلمة", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, GoldAccent),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    FinanceMetricColumn("الأتعاب المتفق عليها", numFmt.format(agreed), MaterialTheme.colorScheme.primary)
                    FinanceMetricColumn("إجمالي المدفوع", numFmt.format(paid), SuccessGreen)
                    FinanceMetricColumn("المتبقي", numFmt.format(remaining), WarningAmber)
                }
            }

            Text("سجل الدفعات وسندات القبض (${payments.size})", style = MaterialTheme.typography.titleMedium)

            if (payments.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لم يتم تسجيل أي دفعات مالية لهذه القضية", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(payments, key = { it.id }) { p ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "+ ${numFmt.format(p.amount)}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${p.paymentMethod} • ${DateUtils.formatShortDate(p.paymentDateEpoch)}" +
                                                if (p.receiptNumber.isNotBlank()) " • سند #${p.receiptNumber}" else "",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (p.notes.isNotBlank()) {
                                        Text(text = p.notes, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                IconButton(onClick = { viewModel.deletePayment(p) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddPayment) {
        var amountText by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("نقدي") }
        var receipt by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddPayment = false },
            title = { Text("تسجيل دفعة أتعاب جديدة", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("المبلغ المستلم *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    DropdownSelectorField(
                        label = "طريقة الدفع",
                        selectedOption = method,
                        options = listOf("نقدي", "تحويل بنكي", "شيك", "محفظة إلكترونية"),
                        onSelect = { method = it }
                    )
                    OutlinedTextField(
                        value = receipt,
                        onValueChange = { receipt = it },
                        label = { Text("رقم سند القبض") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("بيان / ملاحظات") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 0.0
                        if (amt > 0) {
                            viewModel.addPayment(
                                PaymentEntity(
                                    caseId = caseId,
                                    amount = amt,
                                    paymentMethod = method,
                                    receiptNumber = receipt.trim(),
                                    notes = notes.trim()
                                )
                            ) { showAddPayment = false }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                ) {
                    Text("حفظ الدفعة")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddPayment = false }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun FinanceMetricColumn(title: String, value: String, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}
