
package com.shivprasad.pocketplan.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.math.BigDecimal
import java.text.DateFormatSymbols
import java.util.Calendar
import kotlin.math.abs
import com.shivprasad.pocketplan.data.CATEGORIES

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

/** Gets current month using the phone's local time. */
fun currentMonthId(): String {
    val c = Calendar.getInstance()
    val month = c.get(Calendar.MONTH) + 1

    return String.format(
        Locale.US,
        "%04d-%02d",
        c.get(Calendar.YEAR),
        month
    )
}

/** Moves forward or backward by a given number of months. */
fun shiftMonth(monthId: String, delta: Int): String {
    val (y, m) = monthId.split("-").map { it.toInt() }

    val t = y * 12 + (m - 1) + delta

    return String.format(
        Locale.US,
        "%04d-%02d",
        t / 12,
        t % 12 + 1
    )
}

fun monthLabel(monthId: String): String {
    val (y, m) = monthId.split("-").map { it.toInt() }

    val name = DateFormatSymbols.getInstance(
        Locale.ENGLISH
    ).months[m - 1]

    return "$name $y"
}

/** Converts paise into rupees for displaying money. */
fun formatRupees(paise: Long): String {
    val sign = if (paise < 0) "-" else ""
    val value = BigDecimal.valueOf(abs(paise))
        .movePointLeft(2)
        .setScale(2)

    return sign + "₹" + value.toPlainString()
}