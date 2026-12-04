package com.almizan.lawfirm.ui.screens.backup

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.EncryptedBackupManager

@Composable
fun BackupAndSecurityScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val isBiometricEnabled by viewModel.isBiometricEnabled.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()

    var backupPassword by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        uri?.let {
            val res = EncryptedBackupManager.exportEncryptedBackupToUri(context, it, backupPassword)
            statusMessage = res.getOrElse { err -> err.message ?: "حدث خطأ أثناء التصدير" }
            Toast.makeText(context, statusMessage, Toast.LENGTH_LONG).show()
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val res = EncryptedBackupManager.restoreEncryptedBackupFromUri(context, it, backupPassword)
            statusMessage = res.getOrElse { err -> err.message ?: "حدث خطأ أثناء الاستعادة" }
            Toast.makeText(context, statusMessage, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "النسخ الاحتياطي المشفر والأمان",
                subtitle = "حماية البيانات القضائية والتشفير AES-256",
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("إعدادات الخصوصية والمظهر", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("قفل التطبيق بالبصمة (Biometric Lock)", fontWeight = FontWeight.Bold)
                            Text(
                                "طلب التحقق البيومتري عند فتح التطبيق لحماية سرية الموكلين",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isBiometricEnabled,
                            onCheckedChange = { viewModel.toggleBiometricLock(it) }
                        )
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الوضع الليلي (Dark Mode)", fontWeight = FontWeight.Bold)
                            Text(
                                "مظهر مريح للعين أثناء المرافعات والعمل الليلي",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isDarkMode,
                            onCheckedChange = { viewModel.toggleDarkMode(it) }
                        )
                    }
                }
            }

            Card(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GoldAccent),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EnhancedEncryption, contentDescription = null, tint = GoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("النسخ الاحتياطي المشفر (AES-256-GCM)", style = MaterialTheme.typography.titleMedium)
                    }

                    Text(
                        text = "يتم تشفير قاعدة البيانات بالكامل بكلمة مرور خاصة قبل حفظها على الهاتف أو رفعها إلى Google Drive.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = backupPassword,
                        onValueChange = { backupPassword = it },
                        label = { Text("كلمة مرور التشفير / فك التشفير *") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (backupPassword.length < 4) {
                                    statusMessage = "يرجى إدخال كلمة مرور لا تقل عن 4 أحرف"
                                } else {
                                    exportLauncher.launch(EncryptedBackupManager.generateBackupFileName())
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("تصدير مشفر")
                        }

                        OutlinedButton(
                            onClick = {
                                if (backupPassword.length < 4) {
                                    statusMessage = "يرجى إدخال كلمة مرور فك التشفير أولاً"
                                } else {
                                    restoreLauncher.launch(arrayOf("*/*"))
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("استعادة نسخة")
                        }
                    }

                    Text(
                        text = EncryptedBackupManager.GoogleDriveSyncHook.getDriveUploadInstructions(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (statusMessage != null) {
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
