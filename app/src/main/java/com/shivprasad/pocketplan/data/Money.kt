
package com.shivprasad.pocketplan.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val CATEGORIES = listOf(
    "Food",
    "Travel",
    "Books",
    "Fun",
    "Other"
)

/**
 * Converts rupees into paise.
 * Example: 120.50 becomes 12050.
 */
fun toPaise(text: String): Long? = runCatching {
    text.trim()
        .toBigDecimal()
        .movePointRight(2)
        .longValueExact()
}.getOrNull()?.takeIf { it >= 0 }

/**
 * Converts a date into a month ID.
 * Example: December 2026 becomes 2026-12.
 */
fun monthIdOf(millis: Long): String =
    SimpleDateFormat("yyyy-MM", Locale.US)
        .apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        .format(Date(millis))
