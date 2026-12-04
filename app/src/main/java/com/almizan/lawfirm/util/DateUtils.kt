package com.almizan.lawfirm.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val arabicLocale = Locale("ar")
    private val fullDateFormatter = DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", arabicLocale)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.ENGLISH)

    fun epochToLocalDate(epochMillis: Long): LocalDate {
        return Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
    }

    fun localDateToEpoch(date: LocalDate): Long {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun formatArabicFullDate(epochMillis: Long): String {
        return epochToLocalDate(epochMillis).format(fullDateFormatter)
    }

    fun formatArabicFullDate(date: LocalDate): String {
        return date.format(fullDateFormatter)
    }

    fun formatShortDate(epochMillis: Long): String {
        return epochToLocalDate(epochMillis).format(shortDateFormatter)
    }

    fun formatShortDate(date: LocalDate): String {
        return date.format(shortDateFormatter)
    }

    fun getRelativeDayTitle(epochMillis: Long): String {
        val date = epochToLocalDate(epochMillis)
        val today = LocalDate.now()
        return when (date) {
            today -> "اليوم — ${date.format(fullDateFormatter)}"
            today.plusDays(1) -> "غداً — ${date.format(fullDateFormatter)}"
            today.minusDays(1) -> "أمس — ${date.format(fullDateFormatter)}"
            else -> date.format(fullDateFormatter)
        }
    }
}
