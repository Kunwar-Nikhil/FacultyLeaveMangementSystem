package com.facultyms.mobile.core

import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

object DateUtils {
    private val outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US)

    fun formatIsoDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            OffsetDateTime.parse(isoDate).format(outputFormatter)
        } catch (_: DateTimeParseException) {
            isoDate.take(10)
        }
    }
}
