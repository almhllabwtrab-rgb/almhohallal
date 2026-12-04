package com.almizan.lawfirm.ui.screens.documents

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.almizan.lawfirm.data.local.entity.DocumentEntity
import com.almizan.lawfirm.ui.MainViewModel
import com.almizan.lawfirm.ui.components.JudiciaryTopBar
import com.almizan.lawfirm.ui.components.StatusBadge
import com.almizan.lawfirm.ui.screens.cases.DropdownSelectorField
import com.almizan.lawfirm.ui.theme.*
import com.almizan.lawfirm.util.DateUtils
import java.io.File
import java.io.FileOutputStream

@Composable
fun DocumentArchiveScreen(
    caseId: Long,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val caseItem by viewModel.getCaseFlow(caseId).collectAsState(initial = null)
    val documents by viewModel.getDocumentsForCase(caseId).collectAsState(initial = emptyList())

    var pendingCategory by remember { mutableStateOf("وكالة") }
    var pendingTitle by remember { mutableStateOf("") }
    var showAttachDialog by remember { mutableStateOf(false) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var tempCameraFile by remember { mutableStateOf<File?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val saved = copyUriToInternalArchive(context, it, caseId, pendingTitle, pendingCategory)
            if (saved != null) {
                viewModel.addDocument(saved)
                Toast.makeText(context, "تمت أرشفة المستند بنجاح", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val file = tempCameraFile
        if (success && file != null && file.exists()) {
            val title = pendingTitle.ifBlank { "صورة مستند - $pendingCategory" }
            viewModel.addDocument(
                DocumentEntity(
                    caseId = caseId,
                    title = title,
                    category = pendingCategory,
                    filePath = file.absolutePath,
                    mimeType = "image/jpeg"
                )
            )
            Toast.makeText(context, "تم التقاط وحفظ المستند", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            JudiciaryTopBar(
                title = "الأرشيف الذكي للمستندات",
                subtitle = caseItem?.let { "قضية ${it.caseNumber}/${it.caseYear} (${documents.size} مرفق)" },
                onBackClick = onBack
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    pendingTitle = ""
                    showAttachDialog = true
                },
                containerColor = GoldAccent,
                contentColor = NavyDark,
                icon = { Icon(Icons.Default.AttachFile, contentDescription = null) },
                text = { Text("إرفاق / تصوير مستند", fontWeight = FontWeight.Bold) }
            )
        }
    ) { padding ->
        if (documents.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("لا توجد مستندات مؤرشفة لهذه القضية")
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(documents, key = { it.id }) { doc ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (doc.mimeType.contains("pdf")) Icons.Default.PictureAsPdf else Icons.Default.Image,
                                contentDescription = null,
                                tint = if (doc.mimeType.contains("pdf")) MaterialTheme.colorScheme.error else NavyPrimary,
                                modifier = Modifier.size(34.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                StatusBadge(
                                    text = doc.category,
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = doc.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "تاريخ الإضافة: ${DateUtils.formatShortDate(doc.addedAt)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { shareArchivedFile(context, doc) }) {
                                Icon(Icons.Default.Share, contentDescription = "مشاركة", tint = GoldAccent)
                            }
                            IconButton(onClick = {
                                File(doc.filePath).delete()
                                viewModel.deleteDocument(doc)
                            }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(64.dp)) }
            }
        }
    }

    if (showAttachDialog) {
        AlertDialog(
            onDismissRequest = { showAttachDialog = false },
            title = { Text("إضافة مستند إلى الأرشيف", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DropdownSelectorField(
                        label = "تصنيف المستند",
                        selectedOption = pendingCategory,
                        options = listOf("وكالة", "هوية شخصية", "محضر جلسة", "مذكرة قانونية", "صك / عقد", "حكم قضائي", "أخرى"),
                        onSelect = { pendingCategory = it }
                    )
                    OutlinedTextField(
                        value = pendingTitle,
                        onValueChange = { pendingTitle = it },
                        label = { Text("عنوان المستند (اختياري)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                showAttachDialog = false
                                filePickerLauncher.launch(arrayOf("application/pdf", "image/*"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ملف PDF/صورة")
                        }
                        Button(
                            onClick = {
                                showAttachDialog = false
                                val docsDir = File(context.filesDir, "documents/case_$caseId").apply { mkdirs() }
                                val photoFile = File(docsDir, "DOC_${System.currentTimeMillis()}.jpg")
                                tempCameraFile = photoFile
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                                tempCameraUri = uri
                                cameraLauncher.launch(uri)
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("تصوير بالكاميرا")
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAttachDialog = false }) { Text("إغلاق") }
            }
        )
    }
}

private fun copyUriToInternalArchive(
    context: Context,
    uri: Uri,
    caseId: Long,
    customTitle: String,
    category: String
): DocumentEntity? {
    return try {
        val mime = context.contentResolver.getType(uri) ?: "application/pdf"
        val ext = if (mime.contains("pdf")) "pdf" else "jpg"
        val docsDir = File(context.filesDir, "documents/case_$caseId").apply { mkdirs() }
        val targetFile = File(docsDir, "DOC_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(targetFile).use { output ->
                input.copyTo(output)
            }
        }
        val title = customTitle.ifBlank { "$category (${ext.uppercase()})" }
        DocumentEntity(
            caseId = caseId,
            title = title,
            category = category,
            filePath = targetFile.absolutePath,
            mimeType = mime
        )
    } catch (e: Exception) {
        null
    }
}

private fun shareArchivedFile(context: Context, doc: DocumentEntity) {
    val file = File(doc.filePath)
    if (!file.exists()) {
        Toast.makeText(context, "الملف غير موجود على الجهاز", Toast.LENGTH_SHORT).show()
        return
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = doc.mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, doc.title)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة المستند"))
}
