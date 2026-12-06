package com.example.model

/**
 * Represents a calendar date in the Hijri (Islamic lunar) calendar.
 * @param year Hijri year (e.g., 1448).
 * @param month 1-indexed month (1 = Muharram .. 12 = Dhu al-Hijjah).
 * @param day 1-indexed day of month (1..30).
 */
data class HijriDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<HijriDate> {
    override fun compareTo(other: HijriDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }

    val isSacredMonth: Boolean
        get() = month == 1 || month == 7 || month == 11 || month == 12

    val isWhiteDay: Boolean
        get() = day in 13..15
}

/**
 * Represents a calendar date in the Gregorian calendar.
 * @param year Gregorian year (e.g., 2026).
 * @param month 1-indexed month (1 = January .. 12 = December).
 * @param day 1-indexed day of month (1..31).
 */
data class GregorianDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<GregorianDate> {
    override fun compareTo(other: GregorianDate): Int {
        if (year != other.year) return year.compareTo(other.year)
        if (month != other.month) return month.compareTo(other.month)
        return day.compareTo(other.day)
    }
}

/**
 * Day of week indexed 0 = Sunday .. 6 = Saturday.
 */
enum class DayOfWeekAr(val index: Int, val fullName: String, val shortName: String) {
    SUNDAY(0, "الأحد", "أحد"),
    MONDAY(1, "الإثنين", "إثنين"),
    TUESDAY(2, "الثلاثاء", "ثلاثاء"),
    WEDNESDAY(3, "الأربعاء", "أربعاء"),
    THURSDAY(4, "الخميس", "خميس"),
    FRIDAY(5, "الجمعة", "جمعة"),
    SATURDAY(6, "السبت", "سبت");

    companion object {
        fun fromIndex(index: Int): DayOfWeekAr {
            val normalized = ((index % 7) + 7) % 7
            return entries.first { it.index == normalized }
        }
    }
}

data class MoonPhaseInfo(
    /** Normalized cycle position from 0f (new moon) to 0.5f (full moon) to 1f (new moon). */
    val phaseFraction: Float,
    /** Illumination percentage in [0, 100]. */
    val illuminationPercent: Int,
    /** Arabic astronomical phase name. */
    val arabicName: String,
    /** Current Hijri lunar day (1..30). */
    val lunarDay: Int
)

enum class OccasionCategory {
    EID,
    RAMADAN,
    SACRED,
    GENERAL
}

data class IslamicOccasionTemplate(
    val id: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val title: String,
    val shortTitle: String,
    val description: String,
    val category: OccasionCategory,
    val durationDays: Int = 1
)

data class ResolvedOccasion(
    val template: IslamicOccasionTemplate,
    val hijriDate: HijriDate,
    val gregorianDate: GregorianDate,
    val dayOfWeek: DayOfWeekAr,
    val epochDay: Long,
    /** Signed offset relative to today: 0 = today, >0 = upcoming, <0 = passed. */
    val daysFromToday: Long
)

data class CalendarDayCell(
    val hijriDate: HijriDate,
    val gregorianDate: GregorianDate,
    val epochDay: Long,
    val dayOfWeek: DayOfWeekAr,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isWhiteDay: Boolean,
    val isFriday: Boolean,
    val occasions: List<IslamicOccasionTemplate>
)

data class HijriMonthInfo(
    val monthNumber: Int,
    val arabicName: String,
    val daysCount: Int,
    val isSacred: Boolean,
    val startGregorian: GregorianDate,
    val endGregorian: GregorianDate
)

data class DateSpan(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalDays: Long,
    val isFuture: Boolean
)

enum class HijriCalculationMethod(val key: String) {
    UMM_AL_QURA("umm_al_qura"),
    CIVIL("civil"),
    ASTRONOMICAL("astronomical"),
    TABULAR_THURSDAY("tabular_thursday");

    companion object {
        fun fromKey(key: String?): HijriCalculationMethod =
            entries.firstOrNull { it.key == key } ?: UMM_AL_QURA
    }
}

enum class NumeralStyle(val key: String) {
    ARABIC_INDIC("arabic_indic"),
    WESTERN("western");

    companion object {
        fun fromKey(key: String?): NumeralStyle =
            entries.firstOrNull { it.key == key } ?: ARABIC_INDIC
    }
}

enum class GregorianMonthStyle(val key: String) {
    STANDARD("standard"),
    LEVANT("levant");

    companion object {
        fun fromKey(key: String?): GregorianMonthStyle =
            entries.firstOrNull { it.key == key } ?: STANDARD
    }
}

enum class WeekStartDay(val key: String, val startDay: DayOfWeekAr) {
    SATURDAY("saturday", DayOfWeekAr.SATURDAY),
    SUNDAY("sunday", DayOfWeekAr.SUNDAY),
    MONDAY("monday", DayOfWeekAr.MONDAY);

    companion object {
        fun fromKey(key: String?): WeekStartDay =
            entries.firstOrNull { it.key == key } ?: SATURDAY
    }
}

enum class AppThemeMode(val key: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): AppThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class CalendarPreferences(
    val hijriAdjustmentDays: Int = 0,
    val calculationMethod: HijriCalculationMethod = HijriCalculationMethod.UMM_AL_QURA,
    val numeralStyle: NumeralStyle = NumeralStyle.ARABIC_INDIC,
    val gregorianMonthStyle: GregorianMonthStyle = GregorianMonthStyle.STANDARD,
    val weekStartDay: WeekStartDay = WeekStartDay.SATURDAY,
    val showGregorianInGrid: Boolean = true,
    val highlightWhiteDays: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
)
