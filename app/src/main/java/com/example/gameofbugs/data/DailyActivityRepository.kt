package com.example.gameofbugs.data

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class DailyActivityRepository(
    private val dailyActivityDao: DailyActivityDao
) {
    private val checkInMutex = Mutex()

    suspend fun registerLogin(userId: Long): DailyActivityEntity {
        return checkInMutex.withLock {
            val todayCalendar = Calendar.getInstance()
            val today = dateKey(todayCalendar.time)
            val todayActivity = dailyActivityDao.getByDate(userId, today)

            if (todayActivity != null) {
                return@withLock todayActivity
            }

            val yesterday = (todayCalendar.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -1)
            }.time.let { dateKey(it) }

            val previousActivity = dailyActivityDao.getLatest(userId)
            val streakDay = if (previousActivity?.activityDate == yesterday) {
                previousActivity.streakDay + 1
            } else {
                1
            }

            val activity = DailyActivityEntity(
                userId = userId,
                activityDate = today,
                streakDay = streakDay,
                multiplierPercent = streakDay.coerceAtMost(7) * 10
            )

            dailyActivityDao.insert(activity)
            dailyActivityDao.getByDate(userId, today) ?: activity
        }
    }

    suspend fun loadMonth(
        userId: Long,
        fromDate: String,
        toDate: String
    ): DailyActivityMonth {
        val firstDate = dailyActivityDao.getFirstDate(userId)
        val activities = dailyActivityDao.getForPeriod(userId, fromDate, toDate)

        return DailyActivityMonth(
            firstActivityDate = firstDate,
            activityDates = activities.map { it.activityDate }.toSet()
        )
    }

    private fun dateKey(date: Date): String {
        return SimpleDateFormat(DATE_FORMAT, Locale.US).format(date)
    }

    companion object {
        private const val DATE_FORMAT = "yyyy-MM-dd"
    }
}

data class DailyActivityMonth(
    val firstActivityDate: String?,
    val activityDates: Set<String>
)
