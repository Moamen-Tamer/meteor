package com.met.meteor.data

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object MockClock {
    private val zone: ZoneId = ZoneId.of("Africa/Cairo")
    private val now: LocalDateTime = LocalDateTime.of(2026, 10, 24, 8, 45)

    fun date(): LocalDate = now.toLocalDate()
    fun time(): LocalTime = now.toLocalTime()
    fun instant(): Instant = now.atZone(zone).toInstant()
    fun dateString(): String = date().toString()

    // ("2026-10-24T08:45:00+02:00")
    fun iso(date: LocalDate = date(), time: LocalTime = this.time()): String =
        date.atTime(time).atZone(zone).toOffsetDateTime().toString()
}
