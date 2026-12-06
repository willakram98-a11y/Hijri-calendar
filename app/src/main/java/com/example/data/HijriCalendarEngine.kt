package com.example.data

import android.icu.util.IslamicCalendar
import android.icu.util.TimeZone as IcuTimeZone
import com.example.model.CalendarDayCell
import com.example.model.CalendarPreferences
import com.example.model.DateSpan
import com.example.model.DayOfWeekAr
import com.example.model.GregorianDate
import com.example.model.GregorianMonthStyle
import com.example.model.HijriCalculationMethod
import com.example.model.HijriDate
import com.example.model.HijriMonthInfo
import com.example.model.MoonPhaseInfo
import com.example.model.NumeralStyle
import com.example.model.WeekStartDay
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

/**
 * Timezone-safe Hijri/Gregorian calendar calculation engine backed by Android ICU's
 * [IslamicCalendar] (Umm al-Qura, Civil, Astronomical, and Tabular Thursday).
 */
object HijriCalendarEngine {

    private const val MILLIS_PER_DAY = 86_400_000L
    private const val NOON_OFFSET_MILLIS = 43_200_000L

    /** Safe range supported reliably by ICU's Umm al-Qura lookup table. */
    private const val UMM_AL_QURA_MIN_YEAR = 1318
    private const val UMM_AL_QURA_MAX_YEAR = 1500
    private const val UMM_AL_QURA_MIN_GREG_YEAR = 1900
    private const val UMM_AL_QURA_MAX_GREG_YEAR = 2076

    const val MIN_HIJRI_YEAR = 1300
    const val MAX_HIJRI_YEAR = 1550
    const val MIN_GREGORIAN_YEAR = 1883
    const val MAX_GREGORIAN_YEAR = 2125

    val hijriMonthNames: List<String> = listOf(
        "محرم",
        "صفر",
        "ربيع الأول",
        "ربيع الآخر",
        "جمادى الأولى",
        "جمادى الآخرة",
        "رجب",
        "شعبان",
        "رمضان",
        "شوال",
        "ذو القعدة",
        "ذو الحجة"
    )

    val gregorianStandardNames: List<String> = listOf(
        "يناير",
        "فبراير",
        "مارس",
        "أبريل",
        "مايو",
        "يونيو",
        "يوليو",
        "أغسطس",
        "سبتمبر",
        "أكتوبر",
        "نوفمبر",
        "ديسمبر"
    )

    val gregorianStandardShortNames: List<String> = listOf(
        "ينا",
        "فبر",
        "مار",
        "أبر",
        "ماي",
        "يون",
        "يول",
        "أغس",
        "سبت",
        "أكت",
        "نوف",
        "ديس"
    )

    val gregorianLevantNames: List<String> = listOf(
        "كانون الثاني",
        "شباط",
        "آذار",
        "نيسان",
        "أيار",
        "حزيران",
        "تموز",
        "آب",
        "أيلول",
        "تشرين الأول",
        "تشرين الثاني",
        "كانون الأول"
    )

    val gregorianLevantShortNames: List<String> = listOf(
        "ك٢",
        "شباط",
        "آذار",
        "نيس",
        "أيار",
        "حزير",
        "تموز",
        "آب",
        "أيل",
        "ت١",
        "ت٢",
        "ك١"
    )

    fun hijriMonthName(month: Int): String =
        hijriMonthNames[(month - 1).coerceIn(0, 11)]

    fun gregorianMonthName(month: Int, style: GregorianMonthStyle): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (style == GregorianMonthStyle.LEVANT) {
            gregorianLevantNames[idx]
        } else {
            gregorianStandardNames[idx]
        }
    }

    fun gregorianMonthShortName(month: Int, style: GregorianMonthStyle): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (style == GregorianMonthStyle.LEVANT) {
            gregorianLevantShortNames[idx]
        } else {
            gregorianStandardShortNames[idx]
        }
    }

    /** Formats digits inside a string according to the user's chosen numeral system. */
    fun formatDigits(text: String, style: NumeralStyle): String {
        if (style == NumeralStyle.WESTERN) return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '0'..'9') {
                sb.append(('٠'.code + (ch.code - '0'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, style: NumeralStyle): String =
        formatDigits(value.toString(), style)

    fun formatNumber(value: Long, style: NumeralStyle): String =
        formatDigits(value.toString(), style)

    fun formatSignedOffset(offset: Int, style: NumeralStyle): String {
        val raw = when {
            offset > 0 -> "+$offset"
            offset < 0 -> "$offset"
            else -> "0"
        }
        return formatDigits(raw, style)
    }

    fun formatHijriFull(date: HijriDate, style: NumeralStyle): String {
        val d = formatNumber(date.day, style)
        val m = hijriMonthName(date.month)
        val y = formatNumber(date.year, style)
        return "$d $m $y هـ"
    }

    fun formatHijriMonthYear(year: Int, month: Int, style: NumeralStyle): String {
        return "${hijriMonthName(month)} ${formatNumber(year, style)} هـ"
    }

    fun formatGregorianFull(
        date: GregorianDate,
        monthStyle: GregorianMonthStyle,
        numeralStyle: NumeralStyle
    ): String {
        val d = formatNumber(date.day, numeralStyle)
        val m = gregorianMonthName(date.month, monthStyle)
        val y = formatNumber(date.year, numeralStyle)
        return "$d $m $y م"
    }

    fun formatGregorianSpan(
        start: GregorianDate,
        end: GregorianDate,
        monthStyle: GregorianMonthStyle,
        numeralStyle: NumeralStyle
    ): String {
        val sm = gregorianMonthName(start.month, monthStyle)
        val em = gregorianMonthName(end.month, monthStyle)
        return when {
            start.year == end.year && start.month == end.month ->
                "$sm ${formatNumber(start.year, numeralStyle)} م"
            start.year == end.year ->
                "$sm – $em ${formatNumber(start.year, numeralStyle)} م"
            else ->
                "$sm ${formatNumber(start.year, numeralStyle)} – $em ${formatNumber(end.year, numeralStyle)} م"
        }
    }

    /** Returns today's Gregorian date in the device's current local timezone. */
    fun todayGregorian(): GregorianDate {
        val cal = Calendar.getInstance()
        return GregorianDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    /**
     * Converts a proleptic Gregorian date to Unix epoch day (1970-01-01 = 0).
     * Uses Howard Hinnant's civil-to-days algorithm; completely immune to DST.
     */
    fun toEpochDay(date: GregorianDate): Long {
        val y = date.year.toLong() - if (date.month <= 2) 1L else 0L
        val era = (if (y >= 0) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val m = date.month.toLong()
        val doy = (153L * (m + if (m > 2) -3L else 9L) + 2L) / 5L + date.day.toLong() - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146_097L + doe - 719_468L
    }

    /**
     * Converts a Unix epoch day (1970-01-01 = 0) back to a Gregorian date.
     */
    fun fromEpochDay(epochDay: Long): GregorianDate {
        val z = epochDay + 719_468L
        val era = (if (z >= 0) z else z - 146_096L) / 146_097L
        val doe = z - era * 146_097L
        val yoe = (doe - doe / 1460L + doe / 36_524L - doe / 146_096L) / 365L
        val y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = doy - (153L * mp + 2L) / 5L + 1L
        val m = mp + if (mp < 10L) 3L else -9L
        val year = (y + if (m <= 2L) 1L else 0L).toInt()
        return GregorianDate(year, m.toInt(), d.toInt())
    }

    fun dayOfWeek(epochDay: Long): DayOfWeekAr {
        // 1970-01-01 (epochDay = 0) was Thursday (index 4).
        val idx = (((epochDay + 4L) % 7L) + 7L) % 7L
        return DayOfWeekAr.fromIndex(idx.toInt())
    }

    fun dayOfWeek(date: GregorianDate): DayOfWeekAr = dayOfWeek(toEpochDay(date))

    fun daysInGregorianMonth(year: Int, month: Int): Int {
        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isGregorianLeapYear(year)) 29 else 28
            else -> 30
        }
    }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    private fun resolveCalculationType(
        method: HijriCalculationMethod,
        isWithinUmmAlQuraRange: Boolean
    ): IslamicCalendar.CalculationType {
        return when (method) {
            HijriCalculationMethod.UMM_AL_QURA ->
                if (isWithinUmmAlQuraRange) {
                    IslamicCalendar.CalculationType.ISLAMIC_UMALQURA
                } else {
                    IslamicCalendar.CalculationType.ISLAMIC_CIVIL
                }
            HijriCalculationMethod.CIVIL -> IslamicCalendar.CalculationType.ISLAMIC_CIVIL
            HijriCalculationMethod.ASTRONOMICAL -> IslamicCalendar.CalculationType.ISLAMIC
            HijriCalculationMethod.TABULAR_THURSDAY -> IslamicCalendar.CalculationType.ISLAMIC_TBLA
        }
    }

    private fun newIcuCalendar(type: IslamicCalendar.CalculationType): IslamicCalendar {
        return IslamicCalendar(IcuTimeZone.getTimeZone("UTC")).apply {
            calculationType = type
        }
    }

    /**
     * Converts a Gregorian date to a Hijri date applying [adjustmentDays] (-2..+2).
     * Positive adjustment advances the displayed Hijri date (local moon sighted earlier).
     */
    fun gregorianToHijri(
        gregorian: GregorianDate,
        method: HijriCalculationMethod = HijriCalculationMethod.UMM_AL_QURA,
        adjustmentDays: Int = 0
    ): HijriDate {
        val shiftedEpoch = toEpochDay(gregorian) + adjustmentDays.toLong()
        val shiftedGreg = fromEpochDay(shiftedEpoch)
        val inRange = shiftedGreg.year in UMM_AL_QURA_MIN_GREG_YEAR..UMM_AL_QURA_MAX_GREG_YEAR
        val cal = newIcuCalendar(resolveCalculationType(method, inRange))
        cal.timeInMillis = shiftedEpoch * MILLIS_PER_DAY + NOON_OFFSET_MILLIS
        return HijriDate(
            year = cal.get(IslamicCalendar.YEAR),
            month = cal.get(IslamicCalendar.MONTH) + 1,
            day = cal.get(IslamicCalendar.DAY_OF_MONTH)
        )
    }

    /**
     * Converts a Hijri date to its matching Gregorian date applying [adjustmentDays] (-2..+2).
     * Exact inverse of [gregorianToHijri].
     */
    fun hijriToGregorian(
        hijri: HijriDate,
        method: HijriCalculationMethod = HijriCalculationMethod.UMM_AL_QURA,
        adjustmentDays: Int = 0
    ): GregorianDate {
        val inRange = hijri.year in UMM_AL_QURA_MIN_YEAR..UMM_AL_QURA_MAX_YEAR
        val maxDay = daysInHijriMonth(hijri.year, hijri.month, method)
        val safeDay = hijri.day.coerceIn(1, maxDay)
        val cal = newIcuCalendar(resolveCalculationType(method, inRange))
        cal.clear()
        cal.set(IslamicCalendar.YEAR, hijri.year)
        cal.set(IslamicCalendar.MONTH, hijri.month - 1)
        cal.set(IslamicCalendar.DAY_OF_MONTH, safeDay)
        cal.set(IslamicCalendar.HOUR_OF_DAY, 12)
        cal.set(IslamicCalendar.MINUTE, 0)
        cal.set(IslamicCalendar.SECOND, 0)
        cal.set(IslamicCalendar.MILLISECOND, 0)

        val utcGreg = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = cal.timeInMillis
        }
        val rawGreg = GregorianDate(
            year = utcGreg.get(Calendar.YEAR),
            month = utcGreg.get(Calendar.MONTH) + 1,
            day = utcGreg.get(Calendar.DAY_OF_MONTH)
        )
        return fromEpochDay(toEpochDay(rawGreg) - adjustmentDays.toLong())
    }

    /** Returns the exact number of days (29 or 30) in the specified Hijri month. */
    fun daysInHijriMonth(
        year: Int,
        month: Int,
        method: HijriCalculationMethod = HijriCalculationMethod.UMM_AL_QURA
    ): Int {
        val safeMonth = month.coerceIn(1, 12)
        val inRange = year in UMM_AL_QURA_MIN_YEAR..UMM_AL_QURA_MAX_YEAR
        val cal = newIcuCalendar(resolveCalculationType(method, inRange))
        cal.clear()
        cal.set(IslamicCalendar.YEAR, year)
        cal.set(IslamicCalendar.MONTH, safeMonth - 1)
        cal.set(IslamicCalendar.DAY_OF_MONTH, 1)
        cal.set(IslamicCalendar.HOUR_OF_DAY, 12)
        return cal.getActualMaximum(IslamicCalendar.DAY_OF_MONTH).coerceIn(29, 30)
    }

    fun stepHijriMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
        val total = year * 12 + (month - 1) + delta
        val newYear = Math.floorDiv(total, 12).coerceIn(MIN_HIJRI_YEAR, MAX_HIJRI_YEAR)
        val newMonth = Math.floorMod(total, 12) + 1
        return newYear to newMonth
    }

    /** Ordered weekday headers starting from the user's preferred first day of week. */
    fun orderedWeekdays(weekStartDay: WeekStartDay): List<DayOfWeekAr> {
        val start = weekStartDay.startDay.index
        return (0 until 7).map { offset -> DayOfWeekAr.fromIndex(start + offset) }
    }

    /**
     * Builds the full 35-cell or 42-cell calendar grid for the specified Hijri month,
     * including subtle leading/trailing days from adjacent months.
     */
    fun buildMonthGrid(
        year: Int,
        month: Int,
        todayGregorian: GregorianDate,
        prefs: CalendarPreferences
    ): List<CalendarDayCell> {
        val todayEpoch = toEpochDay(todayGregorian)
        val daysCount = daysInHijriMonth(year, month, prefs.calculationMethod)
        val firstGreg = hijriToGregorian(
            HijriDate(year, month, 1),
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        val firstEpoch = toEpochDay(firstGreg)
        val firstDow = dayOfWeek(firstEpoch)
        val startDowIndex = prefs.weekStartDay.startDay.index
        val leadingCount = ((firstDow.index - startDowIndex) + 7) % 7

        val totalCells = if (leadingCount + daysCount <= 35) 35 else 42
        val cells = ArrayList<CalendarDayCell>(totalCells)

        // Leading days from previous Hijri month
        if (leadingCount > 0) {
            val (prevYear, prevMonth) = stepHijriMonth(year, month, -1)
            val prevDays = daysInHijriMonth(prevYear, prevMonth, prefs.calculationMethod)
            for (i in 0 until leadingCount) {
                val hDay = prevDays - leadingCount + 1 + i
                val epoch = firstEpoch - (leadingCount - i).toLong()
                val hDate = HijriDate(prevYear, prevMonth, hDay)
                val gDate = fromEpochDay(epoch)
                val dow = dayOfWeek(epoch)
                cells.add(
                    CalendarDayCell(
                        hijriDate = hDate,
                        gregorianDate = gDate,
                        epochDay = epoch,
                        dayOfWeek = dow,
                        isCurrentMonth = false,
                        isToday = epoch == todayEpoch,
                        isWhiteDay = hDate.isWhiteDay,
                        isFriday = dow == DayOfWeekAr.FRIDAY,
                        occasions = IslamicOccasionsProvider.occasionsFor(hDate)
                    )
                )
            }
        }

        // Current Hijri month days
        for (day in 1..daysCount) {
            val epoch = firstEpoch + (day - 1).toLong()
            val hDate = HijriDate(year, month, day)
            val gDate = fromEpochDay(epoch)
            val dow = dayOfWeek(epoch)
            cells.add(
                CalendarDayCell(
                    hijriDate = hDate,
                    gregorianDate = gDate,
                    epochDay = epoch,
                    dayOfWeek = dow,
                    isCurrentMonth = true,
                    isToday = epoch == todayEpoch,
                    isWhiteDay = hDate.isWhiteDay,
                    isFriday = dow == DayOfWeekAr.FRIDAY,
                    occasions = IslamicOccasionsProvider.occasionsFor(hDate)
                )
            )
        }

        // Trailing days from next Hijri month
        val trailingCount = totalCells - cells.size
        if (trailingCount > 0) {
            val (nextYear, nextMonth) = stepHijriMonth(year, month, 1)
            for (i in 1..trailingCount) {
                val epoch = firstEpoch + (daysCount - 1 + i).toLong()
                val hDate = HijriDate(nextYear, nextMonth, i)
                val gDate = fromEpochDay(epoch)
                val dow = dayOfWeek(epoch)
                cells.add(
                    CalendarDayCell(
                        hijriDate = hDate,
                        gregorianDate = gDate,
                        epochDay = epoch,
                        dayOfWeek = dow,
                        isCurrentMonth = false,
                        isToday = epoch == todayEpoch,
                        isWhiteDay = hDate.isWhiteDay,
                        isFriday = dow == DayOfWeekAr.FRIDAY,
                        occasions = IslamicOccasionsProvider.occasionsFor(hDate)
                    )
                )
            }
        }

        return cells
    }

    /** Returns metadata for all 12 months in the given Hijri year. */
    fun buildYearMonthsGuide(
        year: Int,
        prefs: CalendarPreferences
    ): List<HijriMonthInfo> {
        return (1..12).map { month ->
            val count = daysInHijriMonth(year, month, prefs.calculationMethod)
            val start = hijriToGregorian(
                HijriDate(year, month, 1),
                prefs.calculationMethod,
                prefs.hijriAdjustmentDays
            )
            val end = hijriToGregorian(
                HijriDate(year, month, count),
                prefs.calculationMethod,
                prefs.hijriAdjustmentDays
            )
            HijriMonthInfo(
                monthNumber = month,
                arabicName = hijriMonthName(month),
                daysCount = count,
                isSacred = month == 1 || month == 7 || month == 11 || month == 12,
                startGregorian = start,
                endGregorian = end
            )
        }
    }

    /**
     * Computes lunar phase information aligned directly with the displayed Hijri day
     * so moon sighting adjustments keep the crescent & full moon perfectly in sync.
     */
    fun moonPhaseFor(hijriDate: HijriDate, daysInMonth: Int): MoonPhaseInfo {
        val clampedLen = daysInMonth.coerceIn(29, 30).toDouble()
        val d = hijriDate.day.coerceIn(1, daysInMonth)
        // Map day 1 -> ~0.045 (delicate new crescent), day 14-15 -> 0.50 (full moon), day 29/30 -> ~0.99 (new moon)
        val fraction = when {
            d == 1 -> 0.045f
            d == daysInMonth -> 0.99f
            else -> (((d - 0.5) / clampedLen).coerceIn(0.0, 1.0)).toFloat()
        }
        val illumination = (((1.0 - cos(2.0 * PI * fraction)) / 2.0) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val arabicName = when (d) {
            1 -> "هلال أول الشهر"
            in 2..6 -> "هلال متزايد"
            7, 8 -> "تربيع أول"
            in 9..12 -> "أحدب متزايد"
            13, 14, 15 -> "بدر مكتمل"
            in 16..20 -> "أحدب متناقص"
            21, 22 -> "تربيع أخير"
            in 23..28 -> "هلال متناقص"
            else -> "محاق"
        }

        return MoonPhaseInfo(
            phaseFraction = fraction,
            illuminationPercent = if (d == 14 || d == 15) 100 else if (d == daysInMonth) 0 else illumination,
            arabicName = arabicName,
            lunarDay = d
        )
    }

    /** Computes exact calendar span (years, months, days) between two Gregorian dates. */
    fun gregorianSpan(from: GregorianDate, to: GregorianDate): DateSpan {
        val fromEpoch = toEpochDay(from)
        val toEpoch = toEpochDay(to)
        val total = abs(toEpoch - fromEpoch)
        val isFuture = fromEpoch > toEpoch
        val start = if (isFuture) to else from
        val end = if (isFuture) from else to

        var years = end.year - start.year
        var months = end.month - start.month
        var days = end.day - start.day

        if (days < 0) {
            months -= 1
            val prevMonth = if (end.month == 1) 12 else end.month - 1
            val prevYear = if (end.month == 1) end.year - 1 else end.year
            days += daysInGregorianMonth(prevYear, prevMonth)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        return DateSpan(
            years = years.coerceAtLeast(0),
            months = months.coerceAtLeast(0),
            days = days.coerceAtLeast(0),
            totalDays = total,
            isFuture = isFuture
        )
    }

    /** Computes exact calendar span (years, months, days) between two Hijri dates. */
    fun hijriSpan(
        from: HijriDate,
        to: HijriDate,
        method: HijriCalculationMethod,
        totalDays: Long,
        isFuture: Boolean
    ): DateSpan {
        val start = if (isFuture) to else from
        val end = if (isFuture) from else to

        var years = end.year - start.year
        var months = end.month - start.month
        var days = end.day - start.day

        if (days < 0) {
            months -= 1
            val (prevYear, prevMonth) = stepHijriMonth(end.year, end.month, -1)
            days += daysInHijriMonth(prevYear, prevMonth, method)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }
        return DateSpan(
            years = years.coerceAtLeast(0),
            months = months.coerceAtLeast(0),
            days = days.coerceAtLeast(0),
            totalDays = totalDays,
            isFuture = isFuture
        )
    }
}
