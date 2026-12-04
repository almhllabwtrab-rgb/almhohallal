package com.almizan.lawfirm.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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
