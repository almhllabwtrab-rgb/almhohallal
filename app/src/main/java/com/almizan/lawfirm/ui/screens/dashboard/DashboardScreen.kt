package com.almizan.lawfirm.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryStatCard
import com.almizan.lawfirm.ui.navigation.Screen
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.DateUtils
import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val totalCases by viewModel.totalCasesCount.collectAsState()
    val activeCases by viewModel.activeCasesCount.collectAsState()
    val totalAgreed by viewModel.totalAgreedFees.collectAsState()
    val totalPaid by viewModel.totalReceivedPayments.collectAsState()
    val allSessions by viewModel.allSessionsWithCase.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    val today = LocalDate.now()
    val todaySessions = remember(allSessions) {
        allSessions.filter { DateUtils.epochToLocalDate(it.session.sessionDateEpoch) == today }
    }
    val remainingFees = (totalAgreed - totalPaid).coerceAtLeast(0.0)
    val numFmt = remember { NumberFormat.getNumberInstance(Locale.US) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Balance,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "مكتب الميزان للمحاماة",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = DateUtils.formatArabicFullDate(today),
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldLight
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleDarkMode(!isDarkMode) }) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "تبديل المظهر"
                        )
                    }
                    IconButton(onClick = { onNavigate(Screen.BackupAndSecurity.route) }) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "الأمان والنسخ الاحتياطي"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    actionIconContentColor = GoldAccent
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onNavigate(Screen.AddEditCase.createRoute(0L)) },
                containerColor = GoldAccent,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("قضية جديدة", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(NavyDark, NavyPrimary)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column {
                            Text(
                                text = "ملخص الموقف القضائي اليومي",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldLight
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (todaySessions.isEmpty())
                                    "لا توجد جلسات مجدولة لليوم، يمكنك مراجعة الجلسات القادمة أو ملفات القضايا."
                                else
                                    "لديك اليوم (${todaySessions.size}) جلسات قضائية مجدولة أمام المحاكم.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onNavigate(Screen.DailyHearings.route) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldAccent,
                                    contentColor = NavyDark
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.EventNote, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("فتح جدول الجلسات اليومية", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        JudiciaryStatCard(
                            title = "إجمالي القضايا",
                            value = "$totalCases",
                            icon = Icons.Default.FolderShared,
                            accentColor = NavyLight,
                            modifier = Modifier.weight(1f).clickable { onNavigate(Screen.CasesList.route) }
                        )
                        JudiciaryStatCard(
                            title = "جلسات اليوم",
                            value = "${todaySessions.size}",
                            icon = Icons.Default.Gavel,
                            accentColor = GoldAccent,
                            modifier = Modifier.weight(1f).clickable { onNavigate(Screen.DailyHearings.route) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        JudiciaryStatCard(
                            title = "الأتعاب المحصلة",
                            value = numFmt.format(totalPaid),
                            icon = Icons.Default.AccountBalanceWallet,
                            accentColor = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                        JudiciaryStatCard(
                            title = "الأتعاب المتبقية",
                            value = numFmt.format(remainingFees),
                            icon = Icons.Default.Payments,
                            accentColor = WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            item {
                Text(
                    text = "الأدوات القانونية والقضائية",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToolGridItem(
                            title = "سجل القضايا",
                            subtitle = "$activeCases قضية متداولة",
                            icon = Icons.Default.Balance,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Screen.CasesList.route) }
                        )
                        ToolGridItem(
                            title = "جدول الجلسات",
                            subtitle = "اليومية والقادمة",
                            icon = Icons.Default.CalendarMonth,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Screen.DailyHearings.route) }
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ToolGridItem(
                            title = "حاسبة المواريث",
                            subtitle = "فروض وتعصيب وعول ورد",
                            icon = Icons.Default.Calculate,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Screen.InheritanceCalculator.route) }
                        )
                        ToolGridItem(
                            title = "المدد القانونية",
                            subtitle = "استئناف ونقض واعتراض",
                            icon = Icons.Default.Schedule,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigate(Screen.DeadlinesCalculator.route) }
                        )
                    }
                }
            }

            if (todaySessions.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "جلسات اليوم العاجلة",
                            style = MaterialTheme.typography.titleLarge
                        )
                        TextButton(onClick = { onNavigate(Screen.DailyHearings.route) }) {
                            Text("عرض الكل", color = GoldAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                items(todaySessions) { item ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.CaseDetails.createRoute(item.caseItem.id)) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.4f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "قضية ${item.caseItem.caseNumber}/${item.caseItem.caseYear} (${item.caseItem.caseType})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = item.session.sessionTimeText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldAccent
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${item.caseItem.courtName} — ${item.caseItem.circuitChamber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "الموكل: ${item.caseItem.clientName} ضد ${item.caseItem.opponentName}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            if (item.session.requiredForNext.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "المطلوب: ${item.session.requiredForNext}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = WarningAmber
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(60.dp)) }
        }
    }
}

@Composable
private fun ToolGridItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(NavyPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
