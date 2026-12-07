package com.example.gameofbugs.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gameofbugs.data.DailyActivityRepository
import com.example.gameofbugs.data.DailyActivityUiState
import com.example.gameofbugs.data.GameRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DailyActivityViewModel(
    private val gameRepository: GameRepository,
    private val dailyActivityRepository: DailyActivityRepository
) : ViewModel() {

    private val _state = MutableLiveData<DailyActivityUiState>()
    val state: LiveData<DailyActivityUiState> = _state

    private var selectedMonth = Calendar.getInstance().apply {
        set(Calendar.DAY_OF_MONTH, 1)
    }

    fun loadActivity() {
        viewModelScope.launch {
            val user = gameRepository.loadActiveUser()
            val today = Calendar.getInstance()

            if (user == null) {
                _state.value = createState(null, 0, 0, null, emptySet(), today)
                return@launch
            }

            val activity = dailyActivityRepository.registerLogin(user.id)
            val month = selectedMonth.clone() as Calendar
            val firstDay = month.clone() as Calendar
            firstDay.set(Calendar.DAY_OF_MONTH, 1)
            val lastDay = month.clone() as Calendar
            lastDay.set(Calendar.DAY_OF_MONTH, lastDay.getActualMaximum(Calendar.DAY_OF_MONTH))

            val monthActivity = dailyActivityRepository.loadMonth(
                user.id,
                dateKey(firstDay),
                dateKey(lastDay)
            )

            _state.value = createState(
                user.displayName,
                activity.streakDay,
                activity.multiplierPercent,
                monthActivity.firstActivityDate,
                monthActivity.activityDates,
                today
            )
        }
    }

    fun changeMonth(amount: Int) {
        val nextMonth = selectedMonth.clone() as Calendar
        nextMonth.add(Calendar.MONTH, amount)

        val today = Calendar.getInstance()
        if (nextMonth.get(Calendar.YEAR) > today.get(Calendar.YEAR) ||
            (nextMonth.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                nextMonth.get(Calendar.MONTH) > today.get(Calendar.MONTH))
        ) {
            return
        }

        selectedMonth = nextMonth
        loadActivity()
    }

    private fun createState(
        displayName: String?,
        streakDay: Int,
        multiplierPercent: Int,
        firstActivityDate: String?,
        activityDates: Set<String>,
        today: Calendar
    ): DailyActivityUiState {
        val month = selectedMonth.clone() as Calendar
        val firstDay = month.clone() as Calendar
        firstDay.set(Calendar.DAY_OF_MONTH, 1)

        val monthTitle = SimpleDateFormat("LLLL yyyy", Locale.forLanguageTag("ru")).format(month.time)
            .replaceFirstChar { it.titlecase(Locale.forLanguageTag("ru")) }

        return DailyActivityUiState(
            displayName = displayName,
            streakDay = streakDay,
            multiplierPercent = multiplierPercent,
            firstActivityDate = firstActivityDate,
            activityDates = activityDates,
            todayDate = dateKey(today),
            year = month.get(Calendar.YEAR),
            month = month.get(Calendar.MONTH),
            monthTitle = monthTitle,
            daysInMonth = month.getActualMaximum(Calendar.DAY_OF_MONTH),
            firstWeekdayOffset = (firstDay.get(Calendar.DAY_OF_WEEK) + 5) % 7,
            isCurrentMonth = month.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                month.get(Calendar.MONTH) == today.get(Calendar.MONTH)
        )
    }

    private fun dateKey(calendar: Calendar): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(calendar.time)
    }
}
