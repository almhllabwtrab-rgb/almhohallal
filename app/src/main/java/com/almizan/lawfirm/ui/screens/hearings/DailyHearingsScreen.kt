package com.almizan.lawfirm.ui.screens.hearings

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.data.local.entity.SessionWithCase
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.components.StatusBadge
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.DateUtils
import java.time.LocalDate

@Composable
fun DailyHearingsScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onOpenCaseDetails: (Long) -> Unit,
    onOpenSessionLog: (Long) -> Unit
) {
    val allSessions by viewModel.allSessionsWithCase.collectAsState()
    var filterTab by remember { mutableIntStateOf(0) }

    val today = LocalDate.now()
    val filteredSessions = remember(allSessions, filterTab) {
        when (filterTab) {
            1 -> allSessions.filter { DateUtils.epochToLocalDate(it.session.sessionDateEpoch) == today }
            2 -> allSessions.sortedByDescending { it.session.sessionDateEpoch }
            else -> allSessions.filter { !DateUtils.epochToLocalDate(it.session.sessionDateEpoch).isBefore(today) }
        }
    }

    val groupedByDay: Map<LocalDate, List<SessionWithCase>> = remember(filteredSessions) {
        filteredSessions.groupBy { DateUtils.epochToLocalDate(it.session.sessionDateEpoch) }
    }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "جدول الجلسات اليومية",
                subtitle = "رول الجلسات مرتباً حسب الأيام والمحاكم",
                onBackClick = onBack
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = filterTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = NavyPrimary
            ) {
                Tab(
                    selected = filterTab == 0,
                    onClick = { filterTab = 0 },
                    text = { Text("اليوم والقادمة", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = filterTab == 1,
                    onClick = { filterTab = 1 },
                    text = { Text("جلسات اليوم", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = filterTab == 2,
                    onClick = { filterTab = 2 },
                    text = { Text("الأرشيف الكامل", fontWeight = FontWeight.Bold) }
                )
            }

            if (groupedByDay.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.EventAvailable,
                            contentDescription = null,
                            tint = GoldAccent,
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "لا توجد جلسات في هذا التصنيف",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    groupedByDay.forEach { (date, sessionsInDay) ->
                        item(key = date.toString()) {
                            val isToday = date == today
                            Surface(
                                color = if (isToday) NavyPrimary else MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = DateUtils.getRelativeDayTitle(DateUtils.localDateToEpoch(date)),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (isToday) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    StatusBadge(
                                        text = "${sessionsInDay.size} جلسات",
                                        containerColor = GoldAccent,
                                        contentColor = NavyDark
                                    )
                                }
                            }
                        }

                        items(sessionsInDay, key = { it.session.id }) { item ->
                            HearingScheduleCard(
                                item = item,
                                onOpenCase = { onOpenCaseDetails(item.caseItem.id) },
                                onOpenLog = { onOpenSessionLog(item.caseItem.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HearingScheduleCard(
    item: SessionWithCase,
    onOpenCase: () -> Unit,
    onOpenLog: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenCase),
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
                    Icon(Icons.Default.Gavel, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "قضية ${item.caseItem.caseNumber} / ${item.caseItem.caseYear}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                StatusBadge(
                    text = "${item.session.sessionTimeText} • ${item.caseItem.caseType}",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "المحكمة: ${item.caseItem.courtName} (${item.caseItem.circuitChamber})",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "الموكل (${item.caseItem.clientRole}): ${item.caseItem.clientName}  |  الخصم: ${item.caseItem.opponentName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (item.session.requiredForNext.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(GoldAccent.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        text = "المطلوب للجلسة: ${item.session.requiredForNext}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onOpenLog,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("تدوين محضر الجلسة", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onOpenCase,
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("ملف القضية", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
