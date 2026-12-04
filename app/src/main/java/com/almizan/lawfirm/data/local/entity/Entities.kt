package com.almizan.lawfirm.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseNumber: String,
    val caseType: String,
    val courtName: String,
    val circuit: String,
    val clientName: String,
    val clientPhone: String = "",
    val clientRole: String,
    val opponentName: String,
    val subject: String = "",
    val status: String = "متداولة",
    val totalAgreedFee: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = CaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val sessionDateMillis: Long,
    val whatHappened: String,
    val requiredForNext: String,
    val nextSessionDateMillis: Long? = null,
    val alarmEnabled: Boolean = true,
    val alarmHour: Int = 20,
    val alarmMinute: Int = 0,
    val isCompleted: Boolean = false
)

@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = CaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val title: String,
    val category: String,
    val fileUri: String,
    val mimeType: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "fee_payments",
    foreignKeys = [
        ForeignKey(
            entity = CaseEntity::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class FeePaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val amount: Double,
    val paymentDateMillis: Long = System.currentTimeMillis(),
    val note: String = ""
)

@Entity(tableName = "legal_deadlines")
data class LegalDeadlineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val caseNumber: String,
    val judgmentDateMillis: Long,
    val durationDays: Int,
    val deadlineDateMillis: Long,
    val reminderEnabled: Boolean = true
)
