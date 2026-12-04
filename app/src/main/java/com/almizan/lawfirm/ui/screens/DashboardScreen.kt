package com.almizan.lawfirm.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.R
import com.almizan.lawfirm.data.local.entity.CaseEntity
import com.almizan.lawfirm.data.local.entity.SessionEntity
import com.almizan.lawfirm.ui.theme.MutedGold
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.theme.NavyPrimary
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: LawFirmViewModel,
    onNavigateToCases: () -> Unit,
    onNavigateToCaseDetails: (Long) -> Unit,
    onNavigateToAddCase: () -> Unit,
    onNavigateToCalculator: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    val activeCount by viewModel.activeCasesCount.collectAsState()
    val allCases by viewModel.allCases.collectAsState()
    val upcomingSessions by viewModel.upcomingSessions.collectAsState()
    val totalAgreed by viewModel.totalAgreedFees.collectAsState()
    val totalCollected by viewModel.totalCollectedFees.collectAsState()

    val remainingFees = (totalAgreed - totalCollected).coerceAtLeast(0.0)
    val sdf = remember { SimpleDateFormat("EEEE dd MMM yyyy", Locale("ar")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_justice_scale),
                            contentDescription = null,
                            tint = MutedGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(settings.officeName, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text(
                                text = sdf.format(Date()),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = MutedGold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToAddCase,
                containerColor = MutedGold,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("قضية جديدة", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(NavyPrimary, NavyDark)))
                            .padding(20.dp)
                    ) {
                        Column {
                            Text(
                                "الموقف العام للمكتب",
                                color = MutedGold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatColumn("القضايا المتداولة", "$activeCount", Icons.Default.Gavel)
                                StatColumn("جلسات قادمة", "${upcomingSessions.size}", Icons.Default.EventAvailable)
                                StatColumn("إجمالي الملفات", "${allCases.size}", Icons.Default.FolderShared)
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "ملخص الأتعاب والتحصيل (${settings.currencyLabel})",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = MutedGold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            FinanceMiniItem("المتفق عليه", String.format("%,.0f", totalAgreed), NavyPrimary)
                            FinanceMiniItem("المحصّل", String.format("%,.0f", totalCollected), Color(0xFF2E7D32))
                            FinanceMiniItem("المتبقي", String.format("%,.0f", remainingFees), Color(0xFFC62828))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionCard(
                        title = "سجل القضايا",
                        subtitle = "بحث وتصفية الملفات",
                        icon = Icons.Default.Balance,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCases
                    )
                    QuickActionCard(
                        title = "حاسبة المدد",
                        subtitle = "الاستئناف والنقض",
                        icon = Icons.Default.Calculate,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateToCalculator
                    )
                }
            }

            item {
                Text(
                    "جدول الجلسات القادمة",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (upcomingSessions.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("لا توجد جلسات قادمة مجدولة حالياً")
                        }
                    }
                }
            } else {
                items(upcomingSessions) { session ->
                    val relatedCase = allCases.find { it.id == session.caseId }
                    UpcomingSessionCard(
                        session = session,
                        caseEntity = relatedCase,
                        onClick = { onNavigateToCaseDetails(session.caseId) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MutedGold, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(value, color = Color.White, style = MaterialTheme.typography.headlineMedium)
        Text(label, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun FinanceMiniItem(label: String, amount: String, color: Color) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(amount, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = MutedGold, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun UpcomingSessionCard(
    session: SessionEntity,
    caseEntity: CaseEntity?,
    onClick: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("EEEE dd/MM/yyyy - hh:mm a", Locale("ar")) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(64.dp)
                    .background(MutedGold, RoundedCornerShape(4.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "قضية رقم: ${caseEntity?.caseNumber ?: session.caseId} - ${caseEntity?.clientName ?: ""}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "الموعد: ${sdf.format(Date(session.sessionDateMillis))}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
                if (session.requiredForNext.isNotBlank()) {
                    Text(
                        text = "المطلوب: ${session.requiredForNext}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (session.alarmEnabled) {
                Icon(Icons.Default.AlarmOn, contentDescription = "منبه مفعل", tint = MutedGold)
            }
        }
    }
}
