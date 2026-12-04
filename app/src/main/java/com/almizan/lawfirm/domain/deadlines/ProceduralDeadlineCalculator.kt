package com.almizan.lawfirm.domain.deadlines

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class DeadlineType(val titleAr: String, val defaultDays: Int, val descriptionAr: String) {
    APPEAL_CIVIL("الاستئناف في الأحكام المدنية والتجارية", 30, "ميعاد الطعن بالاستئناف خلال 30 يوماً من تاريخ النطق بالحكم أو إعلانه"),
    APPEAL_URGENT("الاستئناف في القضايا المستعجلة", 15, "ميعاد الطعن بالاستئناف في المسائل المستعجلة خلال 15 يوماً"),
    CASSATION("الطعن بالنقض (المحكمة العليا)", 40, "ميعاد الطعن بالنقض أمام المحكمة العليا خلال 40 يوماً من تاريخ صدور الحكم الاستئنافي"),
    OBJECTION_ABSENTIA("الاعتراض على الحكم الغيابي", 15, "ميعاد المعارضة في الأحكام الغيابية خلال 15 يوماً من تاريخ الإعلان"),
    EXECUTION_GRIEVANCE("التظلم من أوامر الأداء والتنفيذ", 10, "ميعاد التظلم من أمر الأداء أو إشكالات التنفيذ الوقتية خلال 10 أيام"),
    CUSTOM("مدة قانونية مخصصة", 15, "تحديد عدد أيام المدة القانونية يدوياً")
}

data class DeadlineCalculationResult(
    val judgmentDate: LocalDate,
    val daysAdded: Int,
    val rawEndDate: LocalDate,
    val finalDeadlineDate: LocalDate,
    val extendedForWeekend: Boolean,
    val remainingDays: Long,
    val statusText: String
)

object ProceduralDeadlineCalculator {

    fun calculate(judgmentDate: LocalDate, days: Int, today: LocalDate = LocalDate.now()): DeadlineCalculationResult {
        val rawEnd = judgmentDate.plusDays(days.toLong())
        var finalEnd = rawEnd
        var extended = false

        while (finalEnd.dayOfWeek == DayOfWeek.FRIDAY || finalEnd.dayOfWeek == DayOfWeek.SATURDAY) {
            finalEnd = finalEnd.plusDays(1)
            extended = true
        }

        val remaining = ChronoUnit.DAYS.between(today, finalEnd)
        val status = when {
            remaining < 0 -> "انتهى الميعاد القانوني منذ ${-remaining} يوم"
            remaining == 0L -> "اليوم هو آخر يوم في الميعاد القانوني!"
            remaining <= 3L -> "تنبيه عاجل: متبقي $remaining أيام فقط على انتهاء الميعاد"
            else -> "ساري — متبقي $remaining يوماً"
        }

        return DeadlineCalculationResult(
            judgmentDate = judgmentDate,
            daysAdded = days,
            rawEndDate = rawEnd,
            finalDeadlineDate = finalEnd,
            extendedForWeekend = extended,
            remainingDays = remaining,
            statusText = status
        )
    }
}
