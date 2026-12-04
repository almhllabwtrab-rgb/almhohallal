package com.almizan.lawfirm.ui.screens.cases

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.components.StatusBadge
import com.almizan.lawfirm.ui.theme.GoldAccent
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.theme.NavyPrimary

val CASE_TYPES = listOf("الكل", "مدني", "جنائي", "تجاري", "أحوال شخصية", "مواريث", "إداري", "عمالي")

@Composable
fun CasesListScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onAddCase: () -> Unit,
    onOpenCaseDetails: (Long) -> Unit,
    onEditCase: (Long) -> Unit
) {
    val cases by viewModel.filteredCases.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedType by viewModel.selectedCaseTypeFilter.collectAsState()

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "سجل القضايا",
                subtitle = "إجمالي المعروض: ${cases.size} قضية",
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddCase,
                containerColor = GoldAccent,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("إضافة قضية", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                placeholder = { Text("بحث برقم القضية، اسم الموكل، الخصم، أو المحكمة...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "مسح")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CASE_TYPES.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { viewModel.updateCaseTypeFilter(type) },
                        label = { Text(type) }
                    )
                }
            }

            if (cases.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "لا توجد قضايا مطابقة للبحث",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(cases, key = { it.id }) { item ->
                        CaseCardItem(
                            caseItem = item,
                            onClick = { onOpenCaseDetails(item.id) },
                            onEditClick = { onEditCase(item.id) }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(64.dp)) }
                }
            }
        }
    }
}

@Composable
private fun CaseCardItem(
    caseItem: CaseEntity,
    onClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(
                        text = caseItem.caseType,
                        containerColor = NavyPrimary,
                        contentColor = GoldAccent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "رقم ${caseItem.caseNumber} / ${caseItem.caseYear}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = "تعديل القضية", tint = GoldAccent)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "الموكل (${caseItem.clientRole}): ${caseItem.clientName}",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "الخصم: ${caseItem.opponentName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${caseItem.courtName} - ${caseItem.circuitChamber}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = caseItem.status,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = GoldAccent
                )
            }
        }
    }
}
