package com.almizan.lawfirm.util

import android.content.Context
import android.net.Uri
import com.almizan.lawfirm.data.local.db.AlMizanDatabase
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

object EncryptedBackupManager {

    private const val ALGORITHM = "AES/GCM/NoPadding"
    private const val IV_SIZE = 12
    private const val TAG_BIT_LENGTH = 128

    private fun deriveKey(password: String): SecretKeySpec {
        val digest = MessageDigest.getInstance("SHA-256")
        val keyBytes = digest.digest(password.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(keyBytes, "AES")
    }

    fun exportEncryptedBackupToUri(context: Context, targetUri: Uri, password: String): Result<String> {
        return try {
            if (password.length < 4) {
                return Result.failure(IllegalArgumentException("كلمة مرور التشفير يجب أن تكون 4 أحرف على الأقل"))
            }
            AlMizanDatabase.closeAndClearInstance()
            val dbFile = context.getDatabasePath(AlMizanDatabase.DB_NAME)
            if (!dbFile.exists()) {
                AlMizanDatabase.getInstance(context)
                return Result.failure(IllegalStateException("ملف قاعدة البيانات غير موجود"))
            }

            val rawBytes = dbFile.readBytes()
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(password))
            val iv = cipher.iv
            val encryptedBytes = cipher.doFinal(rawBytes)

            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                out.write(iv)
                out.write(encryptedBytes)
            } ?: throw IllegalStateException("تعذر فتح مسار الحفظ")

            AlMizanDatabase.getInstance(context)
            Result.success("تم تصدير النسخة الاحتياطية المشفرة بنجاح")
        } catch (e: Exception) {
            AlMizanDatabase.getInstance(context)
            Result.failure(e)
        }
    }

    fun restoreEncryptedBackupFromUri(context: Context, sourceUri: Uri, password: String): Result<String> {
        return try {
            val allBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: throw IllegalStateException("تعذر قراءة ملف النسخة الاحتياطية")

            if (allBytes.size <= IV_SIZE) {
                throw IllegalArgumentException("ملف النسخة الاحتياطية تالف أو غير صالح")
            }

            val iv = allBytes.copyOfRange(0, IV_SIZE)
            val cipherText = allBytes.copyOfRange(IV_SIZE, allBytes.size)

            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(password), GCMParameterSpec(TAG_BIT_LENGTH, iv))
            val decryptedDbBytes = cipher.doFinal(cipherText)

            AlMizanDatabase.closeAndClearInstance()
            val dbFile = context.getDatabasePath(AlMizanDatabase.DB_NAME)
            val walFile = File(dbFile.path + "-wal")
            val shmFile = File(dbFile.path + "-shm")
            if (walFile.exists()) walFile.delete()
            if (shmFile.exists()) shmFile.delete()

            FileOutputStream(dbFile).use { it.write(decryptedDbBytes) }
            AlMizanDatabase.getInstance(context)
            Result.success("تمت استعادة البيانات وفك التشفير بنجاح")
        } catch (e: Exception) {
            AlMizanDatabase.getInstance(context)
            Result.failure(IllegalArgumentException("فشل فك التشفير: تأكد من صحة كلمة المرور وسلامة الملف"))
        }
    }

    fun generateBackupFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.ENGLISH).format(Date())
        return "AlMizan_Backup_$stamp.enc"
    }

    object GoogleDriveSyncHook {
        fun getDriveUploadInstructions(): String {
            return "يدعم النظام التصدير المباشر عبر Storage Access Framework لاختيار مجلد Google Drive من مستعرض الملفات، أو ربط OAuth Client ID في وحدة GoogleDriveSyncHook للمزامنة السحابية التلقائية."
        }
    }
}
