package com.almizan.lawfirm.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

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
    indices = [
        Index(value = ["caseId"]),
        Index(value = ["sessionDateEpoch"])
    ]
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val sessionDateEpoch: Long,
    val sessionTimeText: String = "09:00 ص",
    val whatHappened: String,
    val requiredForNext: String,
    val nextSessionDateEpoch: Long? = null,
    val alarmEnabled: Boolean = true,
    val alarmHour: Int = 20,
    val alarmMinute: Int = 0,
    val isCompleted: Boolean = false
)
