package com.example.gameofbugs.ui

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.gameofbugs.R
import com.example.gameofbugs.data.DailyActivityUiState
import com.example.gameofbugs.viewmodel.DailyActivityViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel
import java.util.Locale

class DailyActivityFragment : Fragment(R.layout.tab_activity) {

    private val activityViewModel: DailyActivityViewModel by viewModel()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvUser = view.findViewById<TextView>(R.id.tvActivityUser)
        val tvStreak = view.findViewById<TextView>(R.id.tvActivityStreak)
        val tvMultiplier = view.findViewById<TextView>(R.id.tvActivityMultiplier)
        val tvHint = view.findViewById<TextView>(R.id.tvActivityHint)
        val tvMonth = view.findViewById<TextView>(R.id.tvActivityMonth)
        val tvCalendarHint = view.findViewById<TextView>(R.id.tvActivityCalendarHint)
        val grid = view.findViewById<GridLayout>(R.id.gridActivityCalendar)
        val btnPrevious = view.findViewById<View>(R.id.btnActivityPreviousMonth)
        val btnNext = view.findViewById<View>(R.id.btnActivityNextMonth)

        btnPrevious.setOnClickListener {
            activityViewModel.changeMonth(-1)
        }
        btnNext.setOnClickListener {
            activityViewModel.changeMonth(1)
        }

        activityViewModel.state.observe(viewLifecycleOwner) { state ->
            tvUser.text = state.displayName?.let { "Игрок: $it" } ?: "Игрок: не выбран"
            tvStreak.text = if (state.displayName == null) {
                "Серия: —"
            } else {
                "Серия: ${state.streakDay} ${dayWord(state.streakDay)}"
            }
            tvMultiplier.text = if (state.displayName == null) {
                "Множитель очков: —"
            } else {
                "Множитель очков: +${state.multiplierPercent}%"
            }
            tvHint.text = when {
                state.displayName == null -> "Выберите пользователя во вкладке «Регистрация», чтобы начать вести календарь."
                state.streakDay >= 7 -> "Максимальный множитель +70% сохранится, пока вы заходите каждый день."
                else -> "Завтра при входе подряд множитель вырастет до +${(state.streakDay + 1) * 10}%."
            }
            tvMonth.text = state.monthTitle
            btnNext.isEnabled = !state.isCurrentMonth
            btnNext.alpha = if (state.isCurrentMonth) 0.4f else 1f

            renderCalendar(grid, state)
            if (state.displayName == null) {
                tvCalendarHint.text = "Дни до первого входа не считаются пропусками."
            } else {
                tvCalendarHint.text = "Зелёный — вход, красный — пропущенный день. Даты до первого входа не учитываются."
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activityViewModel.loadActivity()
    }

    private fun renderCalendar(grid: GridLayout, state: DailyActivityUiState) {
        grid.removeAllViews()
        grid.columnCount = 7

        val weekdays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
        weekdays.forEach { day ->
            val label = TextView(requireContext()).apply {
                text = day
                gravity = Gravity.CENTER
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, R.color.activity_neutral_text))
            }
            grid.addView(label, createLayoutParams(28))
        }

        repeat(state.firstWeekdayOffset) {
            grid.addView(View(requireContext()), createLayoutParams(44))
        }

        for (day in 1..state.daysInMonth) {
            val date = String.format(Locale.US, "%04d-%02d-%02d", state.year, state.month + 1, day)
            val visited = date in state.activityDates
            val isToday = date == state.todayDate
            val isMissed = state.firstActivityDate != null &&
                date >= state.firstActivityDate &&
                date < state.todayDate &&
                !visited

            val backgroundColor: Int
            val textColor: Int
            val marker: String

            when {
                isToday -> {
                    backgroundColor = R.color.activity_today_background
                    textColor = R.color.activity_today_text
                    marker = if (visited) "✓" else ""
                }
                visited -> {
                    backgroundColor = R.color.activity_visited_background
                    textColor = R.color.activity_visited_text
                    marker = "✓"
                }
                isMissed -> {
                    backgroundColor = R.color.activity_missed_background
                    textColor = R.color.activity_missed_text
                    marker = "×"
                }
                else -> {
                    backgroundColor = R.color.activity_neutral_background
                    textColor = R.color.activity_neutral_text
                    marker = ""
                }
            }

            val cell = TextView(requireContext()).apply {
                text = if (marker.isEmpty()) day.toString() else "$day\n$marker"
                gravity = Gravity.CENTER
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(context, textColor))
                background = GradientDrawable().apply {
                    setColor(ContextCompat.getColor(context, backgroundColor))
                    cornerRadius = dp(10).toFloat()
                    if (isToday) {
                        setStroke(dp(2), ContextCompat.getColor(context, R.color.activity_today_border))
                    }
                }
            }
            grid.addView(cell, createLayoutParams(44))
        }
    }

    private fun createLayoutParams(height: Int): GridLayout.LayoutParams {
        return GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED),
            GridLayout.spec(GridLayout.UNDEFINED, 1f)
        ).apply {
            width = 0
            this.height = dp(height)
            setMargins(dp(2), dp(2), dp(2), dp(2))
        }
    }

    private fun dayWord(days: Int): String {
        val value = days % 100
        val lastDigit = days % 10
        return when {
            value in 11..14 -> "дней"
            lastDigit == 1 -> "день"
            lastDigit in 2..4 -> "дня"
            else -> "дней"
        }
    }

    private fun dp(value: Int): Int {
        return (value * resources.displayMetrics.density).toInt()
    }
}
