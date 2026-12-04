package com.almizan.lawfirm.ui.screens.inheritance

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.domain.inheritance.*
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.components.StatusBadge
import com.almizan.lawfirm.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun InheritanceCalculatorScreen(
    onBack: () -> Unit
) {
    var estateText by remember { mutableStateOf("100000") }
    var debtsText by remember { mutableStateOf("0") }
    var willText by remember { mutableStateOf("0") }
    var gender by remember { mutableStateOf(DeceasedGender.MALE) }

    var hasSpouse by remember { mutableStateOf(true) }
    var wivesCount by remember { mutableIntStateOf(1) }
    var hasFather by remember { mutableStateOf(false) }
    var hasMother by remember { mutableStateOf(true) }
    var hasGrandfather by remember { mutableStateOf(false) }
    var hasMaternalGrandmother by remember { mutableStateOf(false) }
    var hasPaternalGrandmother by remember { mutableStateOf(false) }

    var sonsCount by remember { mutableIntStateOf(1) }
    var daughtersCount by remember { mutableIntStateOf(2) }
    var grandsonsCount by remember { mutableIntStateOf(0) }
    var granddaughtersCount by remember { mutableIntStateOf(0) }

    var fullBrothersCount by remember { mutableIntStateOf(0) }
    var fullSistersCount by remember { mutableIntStateOf(0) }
    var paternalBrothersCount by remember { mutableIntStateOf(0) }
    var paternalSistersCount by remember { mutableIntStateOf(0) }
    var maternalSiblingsCount by remember { mutableIntStateOf(0) }

    var result by remember { mutableStateOf<InheritanceCalculationResult?>(null) }
    val numFmt = remember {
        NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
            minimumFractionDigits = 2
        }
    }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "حاسبة المواريث الشرعية",
                subtitle = "فروض • تعصيب • حجب • عول • رد",
                onBackClick = onBack,
                actions = {
                    IconButton(onClick = {
                        hasSpouse = false
                        wivesCount = 1
                        hasFather = false
                        hasMother = false
                        hasGrandfather = false
                        hasMaternalGrandmother = false
                        hasPaternalGrandmother = false
                        sonsCount = 0
                        daughtersCount = 0
                        grandsonsCount = 0
                        granddaughtersCount = 0
                        fullBrothersCount = 0
                        fullSistersCount = 0
                        paternalBrothersCount = 0
                        paternalSistersCount = 0
                        maternalSiblingsCount = 0
                        result = null
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "إعادة تعيين")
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("1. بيانات التركة والمورّث", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                    OutlinedTextField(
                        value = estateText,
                        onValueChange = { estateText = it },
                        label = { Text("إجمالي قيمة التركة") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = debtsText,
                            onValueChange = { debtsText = it },
                            label = { Text("الديون والتجهيز") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = willText,
                            onValueChange = { willText = it },
                            label = { Text("الوصية (بحد 1/3)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DeceasedGender.entries.forEach { g ->
                            FilterChip(
                                selected = gender == g,
                                onClick = { gender = g },
                                label = { Text(g.labelAr) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("2. الزوجية والأصول", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                    HeirSwitchRow(
                        label = if (gender == DeceasedGender.MALE) "وجود زوجة" else "وجود زوج",
                        checked = hasSpouse,
                        onCheckedChange = { hasSpouse = it }
                    )
                    if (hasSpouse && gender == DeceasedGender.MALE) {
                        HeirCounterRow(
                            label = "عدد الزوجات (1 - 4)",
                            count = wivesCount,
                            min = 1,
                            max = 4,
                            onCountChange = { wivesCount = it }
                        )
                    }
                    HeirSwitchRow("الأب", hasFather) { hasFather = it }
                    HeirSwitchRow("الأم", hasMother) { hasMother = it }
                    HeirSwitchRow("الجد الصحيح (أب الأب)", hasGrandfather) { hasGrandfather = it }
                    HeirSwitchRow("الجدة لأم", hasMaternalGrandmother) { hasMaternalGrandmother = it }
                    HeirSwitchRow("الجدة لأب", hasPaternalGrandmother) { hasPaternalGrandmother = it }
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("3. الفروع الوارثة", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    HeirCounterRow("الأبناء الذكور", sonsCount) { sonsCount = it }
                    HeirCounterRow("البنات", daughtersCount) { daughtersCount = it }
                    HeirCounterRow("أبناء الابن", grandsonsCount) { grandsonsCount = it }
                    HeirCounterRow("بنات الابن", granddaughtersCount) { granddaughtersCount = it }
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("4. الحواشي (الإخوة والأخوات)", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    HeirCounterRow("الإخوة الأشقاء", fullBrothersCount) { fullBrothersCount = it }
                    HeirCounterRow("الأخوات الشقيقات", fullSistersCount) { fullSistersCount = it }
                    HeirCounterRow("الإخوة لأب", paternalBrothersCount) { paternalBrothersCount = it }
                    HeirCounterRow("الأخوات لأب", paternalSistersCount) { paternalSistersCount = it }
                    HeirCounterRow("الإخوة والأخوات لأم", maternalSiblingsCount) { maternalSiblingsCount = it }
                }
            }

            Button(
                onClick = {
                    val input = HeirsInput(
                        estateAmount = estateText.toDoubleOrNull() ?: 0.0,
                        debtsAndFuneral = debtsText.toDoubleOrNull() ?: 0.0,
                        willAmount = willText.toDoubleOrNull() ?: 0.0,
                        deceasedGender = gender,
                        hasSpouse = hasSpouse,
                        wivesCount = wivesCount,
                        hasFather = hasFather,
                        hasMother = hasMother,
                        hasPaternalGrandfather = hasGrandfather,
                        hasMaternalGrandmother = hasMaternalGrandmother,
                        hasPaternalGrandmother = hasPaternalGrandmother,
                        sonsCount = sonsCount,
                        daughtersCount = daughtersCount,
                        grandsonsCount = grandsonsCount,
                        granddaughtersCount = granddaughtersCount,
                        fullBrothersCount = fullBrothersCount,
                        fullSistersCount = fullSistersCount,
                        paternalBrothersCount = paternalBrothersCount,
                        paternalSistersCount = paternalSistersCount,
                        maternalSiblingsCount = maternalSiblingsCount
                    )
                    result = InheritanceCalculatorEngine.calculate(input)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GoldAccent,
                    contentColor = NavyDark
                )
            ) {
                Icon(Icons.Default.Calculate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("احتساب الأنصبة الشرعية", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            result?.let { res ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, GoldAccent),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "نتيجة القسمة الشرعية",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "صافي التركة القابلة للقسمة: ${numFmt.format(res.netEstate)}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "أصل المسألة: ${res.baseDenominator} | العول/المصح: ${res.finalDenominator}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(NavyPrimary.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "تكييف المسألة: ${res.caseStatus}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        HorizontalDivider()

                        res.shares.forEach { share ->
                            Card(
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${share.heirName} (${share.count})",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        StatusBadge(
                                            text = "${share.fractionText}  (${String.format(Locale.US, "%.2f", share.percentage)}%)",
                                            containerColor = NavyPrimary,
                                            contentColor = GoldLight
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "نوع الاستحقاق: ${share.shareType}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldDark
                                    )
                                    Text(
                                        text = "إجمالي النصيب: ${numFmt.format(share.totalAmount)}" +
                                                if (share.count > 1) "  |  نصيب الفرد الواحد: ${numFmt.format(share.perPersonAmount)}" else "",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen
                                    )
                                    Text(
                                        text = share.legalBasis,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (res.blockedHeirs.isNotEmpty()) {
                            Text(
                                text = "الورثة المحجوبون (حجب حرمان):",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            res.blockedHeirs.forEach { b ->
                                Text(
                                    text = "• ${b.heirName} (${b.count}): ${b.legalBasis}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun HeirSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun HeirCounterRow(
    label: String,
    count: Int,
    min: Int = 0,
    max: Int = 20,
    onCountChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilledTonalIconButton(
                onClick = { if (count > min) onCountChange(count - 1) },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "إنقاص")
            }
            Text(
                text = "$count",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            FilledTonalIconButton(
                onClick = { if (count < max) onCountChange(count + 1) },
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "زيادة")
            }
        }
    }
}
