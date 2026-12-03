package com.example.carcare.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val MILLIS_IN_DAY = 86_400_000L

private val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

val monthLabels = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI", "XII")

fun today(): Long = LocalDate.now().toEpochDay()

fun formatDate(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dateFormatter)

// date picker uses millis (UTC), the database uses days
fun epochDayToMillis(epochDay: Long): Long = epochDay * MILLIS_IN_DAY

fun millisToEpochDay(millis: Long): Long = millis / MILLIS_IN_DAY

const val PERIOD_ALL = "Cały okres"
const val PERIOD_THIS_MONTH = "Bieżący miesiąc"
const val PERIOD_THIS_YEAR = "Bieżący rok"
const val PERIOD_LAST_YEAR = "Poprzedni rok"

val periodOptions = listOf(PERIOD_ALL, PERIOD_THIS_MONTH, PERIOD_THIS_YEAR, PERIOD_LAST_YEAR)

fun isInPeriod(epochDay: Long, period: String, today: LocalDate = LocalDate.now()): Boolean {
    val date = LocalDate.ofEpochDay(epochDay)
    return when (period) {
        PERIOD_THIS_MONTH -> date.year == today.year && date.month == today.month
        PERIOD_THIS_YEAR -> date.year == today.year
        PERIOD_LAST_YEAR -> date.year == today.year - 1
        else -> true
    }
}
