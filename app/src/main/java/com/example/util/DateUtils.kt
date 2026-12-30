package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
  private val spanishLocale = Locale.forLanguageTag("es-ES")

  /** Returns local calendar day as days since 1970-01-01 (timezone-safe for comparisons). */
  fun todayEpochDay(): Long = calendarToEpochDay(Calendar.getInstance())

  fun calendarToEpochDay(cal: Calendar): Long {
    val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    utc.clear()
    utc.set(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH))
    return TimeUnit.MILLISECONDS.toDays(utc.timeInMillis)
  }

  fun epochDayToCalendar(epochDay: Long): Calendar {
    val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
    utc.timeInMillis = TimeUnit.DAYS.toMillis(epochDay)
    val local = Calendar.getInstance()
    local.clear()
    local.set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
    return local
  }

  fun utcMillisToEpochDay(utcMillis: Long): Long = TimeUnit.MILLISECONDS.toDays(utcMillis)

  fun epochDayToUtcMillis(epochDay: Long): Long = TimeUnit.DAYS.toMillis(epochDay)

  fun formatFullDateHeader(epochDay: Long): String {
    val cal = epochDayToCalendar(epochDay)
    val formatter = SimpleDateFormat("EEEE, d 'de' MMMM", spanishLocale)
    return formatter.format(cal.time).replaceFirstChar { it.titlecase(spanishLocale) }
  }

  fun formatMonthYear(year: Int, monthZeroBased: Int): String {
    val cal = Calendar.getInstance()
    cal.clear()
    cal.set(year, monthZeroBased, 1)
    val formatter = SimpleDateFormat("MMMM yyyy", spanishLocale)
    return formatter.format(cal.time).replaceFirstChar { it.titlecase(spanishLocale) }
  }

  fun formatShortDate(epochDay: Long): String {
    val today = todayEpochDay()
    return when (epochDay) {
      today -> "Hoy"
      today + 1 -> "Mañana"
      today - 1 -> "Ayer"
      else -> {
        val cal = epochDayToCalendar(epochDay)
        val sameYear = cal.get(Calendar.YEAR) == Calendar.getInstance().get(Calendar.YEAR)
        val pattern = if (sameYear) "d MMM" else "d MMM yyyy"
        SimpleDateFormat(pattern, spanishLocale).format(cal.time).replace(".", "")
      }
    }
  }

  fun formatDayOfWeekShort(epochDay: Long): String {
    val cal = epochDayToCalendar(epochDay)
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "L"
      Calendar.TUESDAY -> "M"
      Calendar.WEDNESDAY -> "X"
      Calendar.THURSDAY -> "J"
      Calendar.FRIDAY -> "V"
      Calendar.SATURDAY -> "S"
      else -> "D"
    }
  }

  fun formatDayOfWeekThreeLetters(epochDay: Long): String {
    val cal = epochDayToCalendar(epochDay)
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
      Calendar.MONDAY -> "Lun"
      Calendar.TUESDAY -> "Mar"
      Calendar.WEDNESDAY -> "Mié"
      Calendar.THURSDAY -> "Jue"
      Calendar.FRIDAY -> "Vie"
      Calendar.SATURDAY -> "Sáb"
      else -> "Dom"
    }
  }

  fun dayOfMonth(epochDay: Long): Int = epochDayToCalendar(epochDay).get(Calendar.DAY_OF_MONTH)

  fun formatMinutes(minutesFromMidnight: Int): String {
    val clamped = minutesFromMidnight.coerceIn(0, 23 * 60 + 59)
    val h = clamped / 60
    val m = clamped % 60
    return String.format(Locale.US, "%02d:%02d", h, m)
  }

  fun formatRelativeTimestamp(epochMillis: Long): String {
    val now = System.currentTimeMillis()
    val diffMinutes = TimeUnit.MILLISECONDS.toMinutes(now - epochMillis).coerceAtLeast(0)
    return when {
      diffMinutes < 1 -> "Ahora mismo"
      diffMinutes < 60 -> "Hace ${diffMinutes} min"
      diffMinutes < 24 * 60 -> {
        val hours = diffMinutes / 60
        "Hace $hours h"
      }
      else -> {
        val formatter = SimpleDateFormat("d MMM, HH:mm", spanishLocale)
        formatter.format(Date(epochMillis)).replace(".", "")
      }
    }
  }

  fun greetingForCurrentHour(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
      in 5..11 -> "Buenos días"
      in 12..19 -> "Buenas tardes"
      else -> "Buenas noches"
    }
  }

  /** Returns 7 epoch days starting on Monday of the week containing [anchorEpochDay]. */
  fun weekEpochDays(anchorEpochDay: Long): List<Long> {
    val cal = epochDayToCalendar(anchorEpochDay)
    val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val offsetFromMonday =
      when (dayOfWeek) {
        Calendar.SUNDAY -> 6
        else -> dayOfWeek - Calendar.MONDAY
      }
    val monday = anchorEpochDay - offsetFromMonday
    return (0..6).map { monday + it }
  }

  /** Returns a list of nullable epoch days (Monday-first grid) for the given month. */
  fun monthGrid(year: Int, monthZeroBased: Int): List<Long?> {
    val cal = Calendar.getInstance()
    cal.clear()
    cal.set(year, monthZeroBased, 1)
    val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    val leadingBlanks =
      when (firstDayOfWeek) {
        Calendar.SUNDAY -> 6
        else -> firstDayOfWeek - Calendar.MONDAY
      }
    val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstEpochDay = calendarToEpochDay(cal)

    val cells = mutableListOf<Long?>()
    repeat(leadingBlanks) { cells.add(null) }
    for (d in 0 until daysInMonth) {
      cells.add(firstEpochDay + d)
    }
    while (cells.size % 7 != 0) {
      cells.add(null)
    }
    return cells
  }

  fun yearOf(epochDay: Long): Int = epochDayToCalendar(epochDay).get(Calendar.YEAR)

  fun monthOf(epochDay: Long): Int = epochDayToCalendar(epochDay).get(Calendar.MONTH)
}
