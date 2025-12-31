package com.pixelpocket.app.core.util

import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

object DateUtils {
    
    private val timeZone = TimeZone.currentSystemDefault()
    
    fun now(): Long = Clock.System.now().toEpochMilliseconds()
    
    fun today(): LocalDate = Clock.System.now().toLocalDateTime(timeZone).date
    
    fun todayStartMillis(): Long {
        return today().atStartOfDayIn(timeZone).toEpochMilliseconds()
    }
    
    fun todayEndMillis(): Long {
        val tomorrow = today().plus(1, DateTimeUnit.DAY)
        return tomorrow.atStartOfDayIn(timeZone).toEpochMilliseconds() - 1
    }
    
    fun weekStartMillis(): Long {
        val today = today()
        val daysFromMonday = today.dayOfWeek.ordinal
        val monday = today.minus(daysFromMonday, DateTimeUnit.DAY)
        return monday.atStartOfDayIn(timeZone).toEpochMilliseconds()
    }
    
    fun weekEndMillis(): Long {
        val today = today()
        val daysFromMonday = today.dayOfWeek.ordinal
        val sunday = today.plus(6 - daysFromMonday, DateTimeUnit.DAY)
        val nextDay = sunday.plus(1, DateTimeUnit.DAY)
        return nextDay.atStartOfDayIn(timeZone).toEpochMilliseconds() - 1
    }
    
    fun monthStartMillis(): Long {
        val today = today()
        val firstDay = LocalDate(today.year, today.month, 1)
        return firstDay.atStartOfDayIn(timeZone).toEpochMilliseconds()
    }
    
    fun monthEndMillis(): Long {
        val today = today()
        val nextMonth = today.plus(1, DateTimeUnit.MONTH)
        val firstOfNextMonth = LocalDate(nextMonth.year, nextMonth.month, 1)
        return firstOfNextMonth.atStartOfDayIn(timeZone).toEpochMilliseconds() - 1
    }
    
    fun millisToLocalDate(millis: Long): LocalDate {
        return Instant.fromEpochMilliseconds(millis).toLocalDateTime(timeZone).date
    }
    
    fun localDateToMillis(date: LocalDate): Long {
        return date.atStartOfDayIn(timeZone).toEpochMilliseconds()
    }
    
    fun dayStartMillis(date: LocalDate): Long {
        return date.atStartOfDayIn(timeZone).toEpochMilliseconds()
    }
    
    fun dayEndMillis(date: LocalDate): Long {
        val nextDay = date.plus(1, DateTimeUnit.DAY)
        return nextDay.atStartOfDayIn(timeZone).toEpochMilliseconds() - 1
    }
    
    fun formatDate(millis: Long): String {
        val date = millisToLocalDate(millis)
        return "${date.dayOfMonth}/${date.monthNumber}/${date.year}"
    }
    
    fun formatDateShort(millis: Long): String {
        val date = millisToLocalDate(millis)
        return "${date.dayOfMonth} ${date.month.name.take(3)}"
    }
}
