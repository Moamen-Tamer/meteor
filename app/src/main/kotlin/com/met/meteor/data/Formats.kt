package com.met.meteor.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

object Formats {

    private val DAY_NAMES = listOf(
        "Saturday", "Sunday", "Monday",
        "Tuesday", "Wednesday", "Thursday",
        "Friday"
    )

    private val SHORT_DAY_NAMES = listOf(
        "Sat", "Sun", "Mon",
        "Tue", "Wed", "Thu",
        "Fri"
    )

    private val MONTH_NAMES = listOf(
        "January", "February", "March",
        "April", "May", "June",
        "July", "August", "September",
        "October", "November", "December"
    )

    fun dayName(dayOfWeek: Int): String = DAY_NAMES.getOrElse(dayOfWeek) { "" }

    fun shortDayName(dayOfWeek: Int): String = SHORT_DAY_NAMES.getOrElse(dayOfWeek) { "" }

    fun monthName(month: Int): String = MONTH_NAMES.getOrElse(month - 1) { "" }

    // "2026-10-24" => "Saturday, 24 October"
    fun prettyDate(date: String): String = runCatching {
        val d = LocalDate.parse(date)

        "${dayName(dayOfWeekNumber(d))} ${d.dayOfMonth} ${monthName(d.monthValue)}"
    }.getOrDefault(date)

    // "2026-10-24" => "24 Oct"
    fun prettyDateShort(date: String): String = runCatching {
        val d = LocalDate.parse(date)

        "${d.dayOfMonth} ${monthName(d.monthValue).take(3)}"
    }.getOrDefault(date)

    // "09:00:00" => "09:00"
    fun clockTime(time: String): String = if (time.length >= 5) time.take(5) else time

    // "09:00:00" + "10:10:00" => "09:00 – 10:10"
    fun timeRange(start: String, end: String): String = "${clockTime(start)} – ${clockTime(end)}"

    fun parseDate(date: String): LocalDate? = runCatching { LocalDate.parse(date) }.getOrNull()

    // Parses "HH:MM" or "HH:MM:SS"
    fun parseTime(time: String): LocalTime? = runCatching {
        LocalTime.parse(time.take(5))
    }.getOrNull()

    fun addDays(date: String, days: Int): String = runCatching {
        LocalDate.parse(date).plusDays(days.toLong()).toString()
    }.getOrDefault(date)

    fun weekStartSaturday(date: String): String = runCatching {
        val d = LocalDate.parse(date)

        d.minusDays(dayOfWeekNumber(d).toLong()).toString()
    }.getOrDefault(date)

    // "Today" / "Yesterday" / "Mon 20 Oct"
    fun relativeDay(date: String, today: String): String {
        val d = parseDate(date) ?: return date
        val t = parseDate(today) ?: return date
        return when (val diff = t.toEpochDay() - d.toEpochDay()) {
            0L -> "Today"
            1L -> "Yesterday"
            else -> {
                val weekday = DAY_NAMES[dayOfWeekNumber(d)]

                if (diff in 2..6) {
                    weekday
                } else {
                    "${shortDayName(dayOfWeekNumber(d))} ${d.dayOfMonth} ${monthName(d.monthValue).take(3)}"
                }
            }
        }
    }

    // 0 = Saturday => 6 = Friday
    fun dayOfWeekNumber(date: LocalDate): Int = (date.dayOfWeek.value + 1) % 7

    fun daysInMonth(date: String): Int = runCatching {
        YearMonth.from(LocalDate.parse(date)).lengthOfMonth()
    }.getOrDefault(30)

    // "2026-10" from "2026-10-24"
    fun monthKey(date: String): String = if (date.length >= 7) date.take(7) else date

}
