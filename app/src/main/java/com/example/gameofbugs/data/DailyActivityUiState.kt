package com.example.gameofbugs.data

data class DailyActivityUiState(
    val displayName: String?,
    val streakDay: Int,
    val multiplierPercent: Int,
    val firstActivityDate: String?,
    val activityDates: Set<String>,
    val todayDate: String,
    val year: Int,
    val month: Int,
    val monthTitle: String,
    val daysInMonth: Int,
    val firstWeekdayOffset: Int,
    val isCurrentMonth: Boolean
)
