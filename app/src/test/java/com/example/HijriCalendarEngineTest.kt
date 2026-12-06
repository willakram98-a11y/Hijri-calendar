package com.example

import com.example.data.HijriCalendarEngine
import com.example.model.DayOfWeekAr
import com.example.model.GregorianDate
import com.example.model.NumeralStyle
import org.junit.Assert.assertEquals
import org.junit.Test

class HijriCalendarEngineTest {

    @Test
    fun epochDay_roundTrip_andKnownWeekdays() {
        val epoch = GregorianDate(1970, 1, 1)
        assertEquals(0L, HijriCalendarEngine.toEpochDay(epoch))
        assertEquals(epoch, HijriCalendarEngine.fromEpochDay(0L))
        assertEquals(DayOfWeekAr.THURSDAY, HijriCalendarEngine.dayOfWeek(epoch))

        val dec6_2026 = GregorianDate(2026, 12, 6)
        val e = HijriCalendarEngine.toEpochDay(dec6_2026)
        assertEquals(dec6_2026, HijriCalendarEngine.fromEpochDay(e))
        assertEquals(DayOfWeekAr.SUNDAY, HijriCalendarEngine.dayOfWeek(dec6_2026))
    }

    @Test
    fun formatDigits_switchesBetweenArabicAndWestern() {
        assertEquals("١٤٤٨ هـ", HijriCalendarEngine.formatDigits("1448 هـ", NumeralStyle.ARABIC_INDIC))
        assertEquals("1448 هـ", HijriCalendarEngine.formatDigits("1448 هـ", NumeralStyle.WESTERN))
    }

    @Test
    fun stepHijriMonth_wrapsAcrossYearBoundary() {
        assertEquals(1449 to 1, HijriCalendarEngine.stepHijriMonth(1448, 12, 1))
        assertEquals(1447 to 12, HijriCalendarEngine.stepHijriMonth(1448, 1, -1))
    }

    @Test
    fun gregorianSpan_computesExactYearsMonthsDays() {
        val from = GregorianDate(2020, 3, 15)
        val to = GregorianDate(2026, 12, 6)
        val span = HijriCalendarEngine.gregorianSpan(from, to)
        assertEquals(false, span.isFuture)
        assertEquals(6, span.years)
        assertEquals(8, span.months)
        assertEquals(21, span.days)
    }

    @Test
    fun moonPhase_fullOnFourteenthAndNewOnLastDay() {
        val full = HijriCalendarEngine.moonPhaseFor(com.example.model.HijriDate(1448, 9, 14), 30)
        assertEquals(100, full.illuminationPercent)
        assertEquals("بدر مكتمل", full.arabicName)

        val newMoon = HijriCalendarEngine.moonPhaseFor(com.example.model.HijriDate(1448, 9, 30), 30)
        assertEquals(0, newMoon.illuminationPercent)
        assertEquals("محاق", newMoon.arabicName)
    }
}
