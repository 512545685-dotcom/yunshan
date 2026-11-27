package com.example.data

import java.util.Calendar
import java.util.TimeZone

data class SwimYearMonth(val year: Int, val month: Int) {
    fun previous(): SwimYearMonth =
        if (month == 1) SwimYearMonth(year - 1, 12) else SwimYearMonth(year, month - 1)

    fun next(): SwimYearMonth =
        if (month == 12) SwimYearMonth(year + 1, 1) else SwimYearMonth(year, month + 1)

    fun formatChinese(): String = "${year}年${month}月"
}

object SwimDateUtils {

    private val weekdayNames = listOf("一", "二", "三", "四", "五", "六", "日")

    fun todayKey(): Int {
        val cal = Calendar.getInstance()
        return toDateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    fun currentYearMonth(): SwimYearMonth {
        val cal = Calendar.getInstance()
        return SwimYearMonth(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    fun toDateKey(year: Int, month: Int, day: Int): Int = year * 10000 + month * 100 + day

    fun yearOf(dateKey: Int): Int = dateKey / 10000

    fun monthOf(dateKey: Int): Int = (dateKey / 100) % 100

    fun dayOf(dateKey: Int): Int = dateKey % 100

    fun yearMonthOf(dateKey: Int): SwimYearMonth = SwimYearMonth(yearOf(dateKey), monthOf(dateKey))

    private fun toLocalCalendar(dateKey: Int): Calendar =
        Calendar.getInstance().apply {
            clear()
            set(yearOf(dateKey), monthOf(dateKey) - 1, dayOf(dateKey), 12, 0, 0)
        }

    fun addDays(dateKey: Int, deltaDays: Int): Int {
        val cal = toLocalCalendar(dateKey)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return toDateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    /** Returns 1 (Monday) .. 7 (Sunday). */
    fun dayOfWeekMondayFirst(dateKey: Int): Int {
        val cal = toLocalCalendar(dateKey)
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 1
            Calendar.TUESDAY -> 2
            Calendar.WEDNESDAY -> 3
            Calendar.THURSDAY -> 4
            Calendar.FRIDAY -> 5
            Calendar.SATURDAY -> 6
            Calendar.SUNDAY -> 7
            else -> 1
        }
    }

    fun weekdayShortLabel(dateKey: Int): String = weekdayNames[dayOfWeekMondayFirst(dateKey) - 1]

    fun weekDaysOf(anchorDateKey: Int): List<Int> {
        val offsetFromMonday = dayOfWeekMondayFirst(anchorDateKey) - 1
        val monday = addDays(anchorDateKey, -offsetFromMonday)
        return (0..6).map { addDays(monday, it) }
    }

    fun lastNDays(endDateKey: Int, count: Int): List<Int> =
        ((count - 1) downTo 0).map { offset -> addDays(endDateKey, -offset) }

    fun daysInMonth(ym: SwimYearMonth): Int {
        val cal = Calendar.getInstance().apply {
            clear()
            set(ym.year, ym.month - 1, 1)
        }
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    /** Returns leading empty cell count (0..6) for a Monday-first calendar grid. */
    fun leadingEmptyCells(ym: SwimYearMonth): Int {
        val firstDayKey = toDateKey(ym.year, ym.month, 1)
        return dayOfWeekMondayFirst(firstDayKey) - 1
    }

    fun formatDateChinese(dateKey: Int): String {
        val m = monthOf(dateKey)
        val d = dayOf(dateKey)
        val weekday = weekdayShortLabel(dateKey)
        return "${m}月${d}日 周$weekday"
    }

    fun formatFullDateChinese(dateKey: Int): String {
        val y = yearOf(dateKey)
        val m = monthOf(dateKey)
        val d = dayOf(dateKey)
        return "${y}年${m}月${d}日"
    }

    fun formatMonthDayShort(dateKey: Int): String = "${monthOf(dateKey)}/${dayOf(dateKey)}"

    /** Material3 DatePicker uses UTC midnight millis. */
    fun toUtcMillis(dateKey: Int): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(yearOf(dateKey), monthOf(dateKey) - 1, dayOf(dateKey), 0, 0, 0)
        }
        return cal.timeInMillis
    }

    fun fromUtcMillis(utcMillis: Long): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = utcMillis
        }
        return toDateKey(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    /** Computes current consecutive check-in streak ending today or yesterday. */
    fun computeCurrentStreak(checkedDateKeys: Set<Int>, today: Int = todayKey()): Int {
        if (checkedDateKeys.isEmpty()) return 0
        var cursor = when {
            checkedDateKeys.contains(today) -> today
            checkedDateKeys.contains(addDays(today, -1)) -> addDays(today, -1)
            else -> return 0
        }
        var streak = 0
        while (checkedDateKeys.contains(cursor)) {
            streak++
            cursor = addDays(cursor, -1)
        }
        return streak
    }

    /** Computes longest consecutive check-in streak in history. */
    fun computeLongestStreak(checkedDateKeys: Set<Int>): Int {
        if (checkedDateKeys.isEmpty()) return 0
        val sorted = checkedDateKeys.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (addDays(sorted[i - 1], 1) == sorted[i]) {
                current++
                if (current > best) best = current
            } else {
                current = 1
            }
        }
        return best
    }
}
