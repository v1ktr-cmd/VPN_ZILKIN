package com.khti.fastikvpn.core.common

import java.util.Locale

// Форматирование чисел
object Formatters {

    // Единицы размера
    private val UNITS = arrayOf("Б", "КБ", "МБ", "ГБ", "ТБ")

    // Объём данных
    fun formatBytes(bytes: Long, locale: Locale = Locale.getDefault()): String {
        var value = bytes.coerceAtLeast(0).toDouble()
        var unitIndex = 0

        while (value >= 1024 && unitIndex < UNITS.lastIndex) {
            value /= 1024
            unitIndex++
        }

        return if (unitIndex == 0) {
            "${value.toLong()} ${UNITS[0]}"
        } else {
            String.format(locale, "%.1f %s", value, UNITS[unitIndex])
        }
    }

    // Скорость передачи
    fun formatSpeed(bytesPerSecond: Long, locale: Locale = Locale.getDefault()): String =
        formatBytes(bytesPerSecond, locale) + "/с"

    // Длительность сессии
    fun formatDuration(totalSeconds: Long): String {
        val seconds = totalSeconds.coerceAtLeast(0)
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val rest = seconds % 60

        return if (hours > 0) {
            String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, rest)
        } else {
            String.format(Locale.ROOT, "%02d:%02d", minutes, rest)
        }
    }
}
