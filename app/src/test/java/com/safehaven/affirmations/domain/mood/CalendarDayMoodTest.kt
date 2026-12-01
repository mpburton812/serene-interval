package com.safehaven.affirmations.domain.mood

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class CalendarDayMoodTest {
    private val zoneId = ZoneId.of("America/New_York")

    @Test
    fun latestMoodByDate_laterTimestampWinsSameDay() {
        val day = LocalDate.of(2026, 6, 8)
        val result = CalendarDayMood.latestMoodByDate(
            samples = listOf(
                CalendarMoodSample(millis(day, 20), moodLevel = 3),
                CalendarMoodSample(millis(day, 8), moodLevel = 1),
            ),
            zoneId = zoneId,
        )

        assertEquals(mapOf(day to 3), result)
    }

    @Test
    fun latestMoodByDate_laterNullDoesNotEraseEarlierMood() {
        val day = LocalDate.of(2026, 6, 8)
        val result = CalendarDayMood.latestMoodByDate(
            samples = listOf(
                CalendarMoodSample(millis(day, 8), moodLevel = 2),
                CalendarMoodSample(millis(day, 20), moodLevel = null),
            ),
            zoneId = zoneId,
        )

        assertEquals(mapOf(day to 2), result)
    }

    @Test
    fun latestMoodByDate_keepsDifferentDaysSeparate() {
        val first = LocalDate.of(2026, 6, 8)
        val second = LocalDate.of(2026, 6, 9)
        val result = CalendarDayMood.latestMoodByDate(
            samples = listOf(
                CalendarMoodSample(millis(first, 9), moodLevel = 1),
                CalendarMoodSample(millis(second, 9), moodLevel = 4),
            ),
            zoneId = zoneId,
        )

        assertEquals(mapOf(first to 1, second to 4), result)
    }

    @Test
    fun latestMoodByDate_normalizesLegacyMoodFiveToFour() {
        val day = LocalDate.of(2026, 6, 8)
        val result = CalendarDayMood.latestMoodByDate(
            samples = listOf(CalendarMoodSample(millis(day, 9), moodLevel = 5)),
            zoneId = zoneId,
        )

        assertEquals(4, result[day])
    }

    private fun millis(date: LocalDate, hour: Int): Long =
        date.atTime(hour, 0).atZone(zoneId).toInstant().toEpochMilli()
}
