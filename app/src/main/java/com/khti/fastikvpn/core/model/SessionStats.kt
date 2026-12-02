package com.khti.fastikvpn.core.model

// Статистика сессии
data class SessionStats(
    // Отдано байт
    val uploadBytes: Long = 0,

    // Получено байт
    val downloadBytes: Long = 0,

    // Скорость отдачи
    val uploadSpeed: Long = 0,

    // Скорость загрузки
    val downloadSpeed: Long = 0,

    // Время сессии
    val elapsedSeconds: Long = 0
) {
    companion object {
        // Пустая статистика
        val EMPTY = SessionStats()
    }
}
