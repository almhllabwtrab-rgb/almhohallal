package com.almizan.lawfirm.ui.screens.cases

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.theme.GoldAccent
import com.almizan.lawfirm.ui.theme.NavyDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditCaseScreen(
    caseId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val isEdit = caseId > 0L
    var existingCase by remember { mutableStateOf<CaseEntity?>(null) }

    var caseNumber by remember { mutableStateOf("") }
    var caseYear by remember { mutableStateOf("2026") }
    var caseType by remember { mutableStateOf("مدني") }
    var courtName by remember { mutableStateOf("") }
    var circuitChamber by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var clientPhone by remember { mutableStateOf("") }
    var clientRole by remember { mutableStateOf("مدعي") }
    var opponentName by remember { mutableStateOf("") }
    var opponentLawyer by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("متداولة") }
    var agreedFees by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(caseId) {
        if (isEdit) {
            viewModel.getCaseById(caseId)?.let { c ->
                existingCase = c
                caseNumber = c.caseNumber
                caseYear = c.caseYear
                caseType = c.caseType
                courtName = c.courtName
                circuitChamber = c.circuitChamber
                clientName = c.clientName
                clientPhone = c.clientPhone
                clientRole = c.clientRole
                opponentName = c.opponentName
                opponentLawyer = c.opponentLawyer
                subject = c.subject
                status = c.status
                agreedFees = if (c.agreedFees > 0) c.agreedFees.toString() else ""
                notes = c.notes
            }
        }
    }

    val typesList = listOf("مدني", "جنائي", "تجاري", "أحوال شخصية", "مواريث", "إداري", "عمالي")
    val rolesList = listOf("مدعي", "مدعى عليه", "مستأنف", "مستأنف ضده", "طاعن", "مطعون ضده")
    val statusesList = listOf("متداولة", "محجوزة للحكم", "مفصولة", "موقوفة", "مشطوبة")

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = if (isEdit) "تعديل بيانات القضية" else "تسجيل قضية جديدة",
                subtitle = if (isEdit) "رقم ${caseNumber}/${caseYear}" else "إدخال البيانات القضائية والمالية",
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (errorMsg != null) {
                Text(text = errorMsg!!, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = caseNumber,
                    onValueChange = { caseNumber = it },
                    label = { Text("رقم القضية *") },
                    modifier = Modifier.weight(1.4f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = caseYear,
                    onValueChange = { caseYear = it },
                    label = { Text("السنة *") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            DropdownSelectorField(
                label = "نوع القضية",
                selectedOption = caseType,
                options = typesList,
                onSelect = { caseType = it }
            )

            OutlinedTextField(
                value = courtName,
                onValueChange = { courtName = it },
                label = { Text("اسم المحكمة *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = circuitChamber,
                onValueChange = { circuitChamber = it },
                label = { Text("الدائرة / الشعبة القضائية *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            HorizontalDivider()

            OutlinedTextField(
                value = clientName,
                onValueChange = { clientName = it },
                label = { Text("اسم الموكل *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    DropdownSelectorField(
                        label = "صفة الموكل",
                        selectedOption = clientRole,
                        options = rolesList,
                        onSelect = { clientRole = it }
                    )
                }
                OutlinedTextField(
                    value = clientPhone,
                    onValueChange = { clientPhone = it },
                    label = { Text("هاتف الموكل") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            }

            OutlinedTextField(
                value = opponentName,
                onValueChange = { opponentName = it },
                label = { Text("اسم الخصم *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = opponentLawyer,
                onValueChange = { opponentLawyer = it },
                label = { Text("محامي الخصم (إن وجد)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            HorizontalDivider()

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(modifier = Modifier.weight(1f)) {
                    DropdownSelectorField(
                        label = "حالة القضية",
                        selectedOption = status,
                        options = statusesList,
                        onSelect = { status = it }
                    )
                }
                OutlinedTextField(
                    value = agreedFees,
                    onValueChange = { agreedFees = it },
                    label = { Text("الأتعاب المتفق عليها") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("موضوع الدعوى") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("ملاحظات قانونية إضافية") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (caseNumber.isBlank() || courtName.isBlank() || clientName.isBlank() || opponentName.isBlank()) {
                        errorMsg = "يرجى تعبئة الحقول الأساسية المطلوبة (*)"
                        return@Button
                    }
                    val entity = CaseEntity(
                        id = existingCase?.id ?: 0L,
                        caseNumber = caseNumber.trim(),
                        caseYear = caseYear.trim().ifBlank { "2026" },
                        caseType = caseType,
                        courtName = courtName.trim(),
                        circuitChamber = circuitChamber.trim().ifBlank { "الدائرة العامة" },
                        clientName = clientName.trim(),
                        clientPhone = clientPhone.trim(),
                        clientRole = clientRole,
                        opponentName = opponentName.trim(),
                        opponentLawyer = opponentLawyer.trim(),
                        subject = subject.trim(),
                        status = status,
                        agreedFees = agreedFees.toDoubleOrNull() ?: 0.0,
                        notes = notes.trim(),
                        createdAt = existingCase?.createdAt ?: System.currentTimeMillis()
                    )
                    viewModel.saveCase(entity) { onBack() }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = NavyDark
                )
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isEdit) "حفظ التعديلات" else "حفظ القضية",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelectorField(
    label: String,
    selectedOption: String,
    options: List<String>,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}
