package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun newFormatter(): SimpleDateFormat =
        SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun newDisplayFormatter(): SimpleDateFormat =
        SimpleDateFormat("MMM dd, yyyy", Locale.US)

    fun todayKey(nowMs: Long = System.currentTimeMillis()): String =
        newFormatter().format(Date(nowMs))

    fun formatDisplayDate(dateKey: String): String {
        return runCatching {
            val parsed = newFormatter().parse(dateKey) ?: return dateKey
            newDisplayFormatter().format(parsed)
        }.getOrDefault(dateKey)
    }

    fun daysAgoKey(daysAgo: Int, nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance()
        cal.timeInMillis = nowMs
        cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
        return newFormatter().format(cal.time)
    }

    fun tomorrowKey(nowMs: Long = System.currentTimeMillis()): String =
        daysAgoKey(-1, nowMs)

    fun daysBetween(olderKey: String, newerKey: String): Int {
        return runCatching {
            val fmt = newFormatter()
            val d1 = fmt.parse(olderKey) ?: return 0
            val d2 = fmt.parse(newerKey) ?: return 0
            val diffMs = d2.time - d1.time
            (diffMs / (24L * 60L * 60L * 1000L)).toInt()
        }.getOrDefault(0)
    }

    fun isOlderThanDays(dateKey: String, maxDays: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        val today = todayKey(nowMs)
        return daysBetween(dateKey, today) >= maxDays
    }

    fun hasElapsedHours(startMs: Long, hours: Int, nowMs: Long = System.currentTimeMillis()): Boolean {
        if (startMs <= 0L) return false
        return (nowMs - startMs) >= hours * 60L * 60L * 1000L
    }
}
