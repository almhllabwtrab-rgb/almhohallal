package com.almizan.lawfirm.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class SessionWithCase(
    @Embedded val session: SessionEntity,
    @Relation(
        parentColumn = "caseId",
        entityColumn = "id"
    )
    val caseItem: CaseEntity
)
