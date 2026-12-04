package com.almizan.lawfirm.ui.screens

import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.ui.theme.MutedGold
import com.almizan.lawfirm.ui.theme.NavyDark
import com.almizan.lawfirm.ui.theme.NavyPrimary
import com.almizan.lawfirm.ui.viewmodel.LawFirmViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: LawFirmViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsState()

    var officeNameInput by remember(settings.officeName) { mutableStateOf(settings.officeName) }
    var currencyInput by remember(settings.currencyLabel) { mutableStateOf(settings.currencyLabel) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("إعدادات المكتب والنظام") },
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. بيانات المكتب والعملة
            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("بيانات المكتب والتقارير", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                    OutlinedTextField(
                        value = officeNameInput,
                        onValueChange = { officeNameInput = it },
                        label = { Text("اسم مكتب المحاماة") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currencyInput,
                        onValueChange = { currencyInput = it },
                        label = { Text("رمز العملة المالية (مثال: ر.ي، ر.س، ج.م، $)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            viewModel.updateSettings {
                                it.copy(
                                    officeName = officeNameInput.ifBlank { "مكتب الميزان للمحاماة" },
                                    currencyLabel = currencyInput.ifBlank { "ر.ي" }
                                )
                            }
                            Toast.makeText(context, "تم حفظ بيانات المكتب", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MutedGold, contentColor = NavyDark),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("حفظ بيانات المكتب", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2. المظهر والخصوصية
            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("المظهر والخصوصية", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.DarkMode, contentDescription = null, tint = MutedGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("الوضع الليلي (Dark Mode)", fontWeight = FontWeight.SemiBold)
                                Text("راحة للعين أثناء العمل المسائي", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Switch(
                            checked = settings.darkModeEnabled,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(darkModeEnabled = checked) }
                            }
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Fingerprint, contentDescription = null, tint = MutedGold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("قفل التطبيق بالبصمة", fontWeight = FontWeight.SemiBold)
                                Text("حماية سرية القضايا عند فتح التطبيق", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Switch(
                            checked = settings.biometricLockEnabled,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(biometricLockEnabled = checked) }
                            }
                        )
                    }
                }
            }

            // 3. إعدادات التنبيهات والمنبهات
            Card(shape = RoundedCornerShape(14.dp), elevation = CardDefaults.cardElevation(2.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("إعدادات التنبيهات قبل الجلسات بيوم", style = MaterialTheme.typography.titleMedium, color = NavyPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("الوقت الافتراضي لمنبه اليوم السابق", fontWeight = FontWeight.SemiBold)
                            Text(
                                String.format(Locale("ar"), "%02d:%02d", settings.defaultAlarmHour, settings.defaultAlarmMinute),
                                color = MutedGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(onClick = {
                            TimePickerDialog(
                                context,
                                { _, h, m ->
                                    viewModel.updateSettings { it.copy(defaultAlarmHour = h, defaultAlarmMinute = m) }
                                },
                                settings.defaultAlarmHour,
                                settings.defaultAlarmMinute,
                                false
                            ).show()
                        }) {
                            Icon(Icons.Default.AccessTime, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تغيير الوقت")
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تفعيل الاهتزاز مع رنين المنبه", fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = settings.vibrationEnabled,
                            onCheckedChange = { checked ->
                                viewModel.updateSettings { it.copy(vibrationEnabled = checked) }
                            }
                        )
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                                    data = Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Alarm, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("إذن المنبهات الدقيقة في نظام أندرويد")
                        }
                    }
                }
            }
        }
    }
}
