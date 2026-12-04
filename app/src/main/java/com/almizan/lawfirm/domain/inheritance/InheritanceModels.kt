package com.almizan.lawfirm.domain.inheritance

enum class DeceasedGender(val labelAr: String) {
    MALE("ذكر (مورّث)"),
    FEMALE("أنثى (مورّثة)")
}

data class HeirsInput(
    val estateAmount: Double = 0.0,
    val debtsAndFuneral: Double = 0.0,
    val willAmount: Double = 0.0,
    val deceasedGender: DeceasedGender = DeceasedGender.MALE,
    val hasSpouse: Boolean = false,
    val wivesCount: Int = 1,
    val hasFather: Boolean = false,
    val hasMother: Boolean = false,
    val hasPaternalGrandfather: Boolean = false,
    val hasMaternalGrandmother: Boolean = false,
    val hasPaternalGrandmother: Boolean = false,
    val sonsCount: Int = 0,
    val daughtersCount: Int = 0,
    val grandsonsCount: Int = 0,
    val granddaughtersCount: Int = 0,
    val fullBrothersCount: Int = 0,
    val fullSistersCount: Int = 0,
    val paternalBrothersCount: Int = 0,
    val paternalSistersCount: Int = 0,
    val maternalSiblingsCount: Int = 0
)

data class HeirShareResult(
    val heirName: String,
    val count: Int,
    val shareType: String,
    val fractionText: String,
    val percentage: Double,
    val totalAmount: Double,
    val perPersonAmount: Double,
    val legalBasis: String
)

data class InheritanceCalculationResult(
    val grossEstate: Double,
    val deductions: Double,
    val netEstate: Double,
    val baseDenominator: Int,
    val finalDenominator: Int,
    val caseStatus: String,
    val shares: List<HeirShareResult>,
    val blockedHeirs: List<HeirShareResult>
)
