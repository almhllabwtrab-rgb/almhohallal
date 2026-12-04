package com.almizan.lawfirm.util

import android.content.Context
import android.net.Uri
import com.almizan.lawfirm.data.local.AppDatabase
import java.io.File
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object BackupManager {

    private const val ALGORITHM = "AES"

    private fun deriveKey(): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val keyBytes = digest.digest("AlMizanLawFirm#2026!SecureKey".toByteArray(Charsets.UTF_8))
        return SecretKeySpec(keyBytes, 0, 16, ALGORITHM)
    }

    fun exportEncryptedBackup(context: Context, destinationUri: Uri): Result<Unit> {
        return try {
            val dbFile = context.getDatabasePath(AppDatabase.DATABASE_NAME)
            val rawBytes = if (dbFile.exists()) dbFile.readBytes() else ByteArray(0)
            AppDatabase.closeAndReset()

            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey())
            val encryptedBytes = cipher.doFinal(rawBytes)

            context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                out.write(encryptedBytes)
            } ?: return Result.failure(IllegalStateException("تعذر فتح ملف التصدير"))

            AppDatabase.getInstance(context)
            Result.success(Unit)
        } catch (e: Exception) {
            AppDatabase.getInstance(context)
            Result.failure(e)
        }
    }

    fun restoreEncryptedBackup(context: Context, sourceUri: Uri): Result<Unit> {
        return try {
            val encryptedBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return Result.failure(IllegalStateException("تعذر قراءة ملف النسخة الاحتياطية"))

            AppDatabase.closeAndReset()

            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, deriveKey())
            val decryptedBytes = cipher.doFinal(encryptedBytes)

            val dbFile: File = context.getDatabasePath(AppDatabase.DATABASE_NAME)
            dbFile.parentFile?.mkdirs()
            dbFile.writeBytes(decryptedBytes)

            AppDatabase.getInstance(context)
            Result.success(Unit)
        } catch (e: Exception) {
            AppDatabase.getInstance(context)
            Result.failure(e)
        }
    }
}
