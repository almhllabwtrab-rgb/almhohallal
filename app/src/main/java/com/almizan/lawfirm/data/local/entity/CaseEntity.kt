package com.almizan.lawfirm.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cases")
data class CaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val caseNumber: String,
    val caseYear: String,
    val caseType: String,         // مدني، جنائي، تجاري، أحوال شخصية، مواريث، إداري، عمالي
    val courtName: String,
    val circuitChamber: String,
    val clientName: String,
    val clientPhone: String = "",
    val clientRole: String,       // مدعي / مدعى عليه / مستأنف / مستأنف ضده
    val opponentName: String,
    val opponentLawyer: String = "",
    val subject: String = "",
    val status: String = "متداولة", // متداولة، محجوزة للحكم، مفصولة، موقوفة
    val agreedFees: Double = 0.0,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
