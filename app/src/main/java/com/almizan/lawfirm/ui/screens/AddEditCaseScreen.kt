package com.almizan.lawfirm.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.ui.theme.MutedGold
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.theme.NavyPrimary
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCaseScreen(
    viewModel: LawFirmViewModel,
    onBack: () -> Unit,
    onSaved: (Long) -> Unit
) {
    var caseNumber by remember { mutableStateOf("") }
    var caseType by remember { mutableStateOf("مدني") }
    var courtName by remember { mutableStateOf("") }
    var circuit by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientRole by remember { mutableStateOf("مدعي") }
    var opponentName by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var totalAgreedFee by remember { mutableStateOf("") }

    val caseTypes = listOf("مدني", "جنائي", "تجاري", "أحوال شخصية", "إداري", "عمالي")
    val clientRoles = listOf("مدعي", "مدعى عليه", "مستأنف", "مستأنف ضده")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("فتح ملف قضية جديدة") },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = caseNumber,
                onValueChange = { caseNumber = it },
                label = { Text("رقم القضية والسنة (مثال: 145 / 2026) *") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("نوع القضية:", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                caseTypes.take(3).forEach { type ->
                    FilterChip(
                        selected = caseType == type,
                        onClick = { caseType = type },
                        label = { Text(type) }
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                caseTypes.drop(3).forEach { type ->
                    FilterChip(
                        selected = caseType == type,
                        onClick = { caseType = type },
                        label = { Text(type) }
                    )
                }
            }

            OutlinedTextField(
                value = courtName,
                onValueChange = { courtName = it },
                label = { Text("اسم المحكمة *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = circuit,
                onValueChange = { circuit = it },
                label = { Text("الدائرة القضائية") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("اسم الموكل الكامل *") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("صفة الموكل:", fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                clientRoles.forEach { role ->
                    FilterChip(
                        selected = clientRole == role,
                        onClick = { clientRole = role },
                        label = { Text(role) }
                    )
                }
            }

            OutlinedTextField(
                value = clientPhone,
                onValueChange = { clientPhone = it },
                label = { Text("رقم هاتف الموكل") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = opponentName,
                onValueChange = { opponentName = it },
                label = { Text("اسم الخصم *") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("موضوع الدعوى والطلبات الختامية") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = totalAgreedFee,
                onValueChange = { totalAgreedFee = it },
                label = { Text("إجمالي الأتعاب المتفق عليها") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (caseNumber.isNotBlank() && clientName.isNotBlank()) {
                        val newCase = CaseEntity(
                            caseNumber = caseNumber.trim(),
                            caseType = caseType,
                            courtName = courtName.trim(),
                            circuit = circuit.trim(),
                            clientName = clientName.trim(),
                            clientPhone = clientPhone.trim(),
                            clientRole = clientRole,
                            opponentName = opponentName.trim(),
                            subject = subject.trim(),
                            totalAgreedFee = totalAgreedFee.toDoubleOrNull() ?: 0.0
                        )
                        viewModel.saveCase(newCase) { savedId ->
                            onSaved(savedId)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("حفظ ملف القضية", fontWeight = FontWeight.Bold)
            }
        }
    }
}
