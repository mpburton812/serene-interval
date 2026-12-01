package com.safehaven.affirmations.domain.mood

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class CalendarMoodSample(
    val completedAtMillis: Long,
    val moodLevel: Int?,
)

object CalendarDayMood {
    fun latestMoodByDate(
        samples: List<CalendarMoodSample>,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): Map<LocalDate, Int> {
        val latest = linkedMapOf<LocalDate, Int>()
        samples.sortedBy { it.completedAtMillis }.forEach { sample ->
            val mood = MoodScale.normalize(sample.moodLevel) ?: return@forEach
            val date = Instant.ofEpochMilli(sample.completedAtMillis).atZone(zoneId).toLocalDate()
            latest[date] = mood
        }
        return latest
    }
}
