package com.safehaven.affirmations.ui.toolkit

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.safehaven.affirmations.R
import com.safehaven.affirmations.domain.affirmations.AffirmationCalendarDay
import com.safehaven.affirmations.ui.components.CalendarDayCell
import com.safehaven.affirmations.ui.components.CalendarMoodLegend
import com.safehaven.affirmations.ui.components.MonthCalendarCard
import com.safehaven.affirmations.ui.components.moodColor

@Composable
fun AffirmationCalendarSection(
    monthTitle: String,
    days: List<AffirmationCalendarDay>,
    weekdayHeaders: List<String>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    canGoForward: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val weeks = days.chunked(7)
    MonthCalendarCard(
        title = stringResource(R.string.calendar_affirmation_title),
        monthTitle = monthTitle,
        onPreviousMonth = onPreviousMonth,
        onNextMonth = onNextMonth,
        canGoForward = canGoForward,
        weekdayHeaders = weekdayHeaders,
        weekCount = weeks.size,
        dayContent = { weekIndex, dayIndex, cellModifier ->
            val day = weeks.getOrNull(weekIndex)?.getOrNull(dayIndex) ?: return@MonthCalendarCard
            CalendarDayCell(
                dayOfMonth = day.date.dayOfMonth,
                inMonth = day.inMonth,
                highlighted = day.reviewed || day.moodLevel != null,
                highlightColor = day.moodLevel?.let { moodColor(it).copy(alpha = 0.85f) },
                modifier = cellModifier,
            )
        },
        legend = {
            CalendarMoodLegend(
                activityLabel = stringResource(R.string.calendar_reviewed),
                emptyLabel = stringResource(R.string.calendar_no_review),
            )
        },
        modifier = modifier,
    )
}
