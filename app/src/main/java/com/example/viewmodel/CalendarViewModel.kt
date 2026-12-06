package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HijriCalendarEngine
import com.example.data.IslamicOccasionsProvider
import com.example.data.PreferencesRepository
import com.example.model.AppThemeMode
import com.example.model.CalendarDayCell
import com.example.model.CalendarPreferences
import com.example.model.DateSpan
import com.example.model.DayOfWeekAr
import com.example.model.GregorianDate
import com.example.model.GregorianMonthStyle
import com.example.model.HijriCalculationMethod
import com.example.model.HijriDate
import com.example.model.HijriMonthInfo
import com.example.model.IslamicOccasionTemplate
import com.example.model.MoonPhaseInfo
import com.example.model.NumeralStyle
import com.example.model.OccasionCategory
import com.example.model.ResolvedOccasion
import com.example.model.WeekStartDay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ConversionDirection {
    HIJRI_TO_GREGORIAN,
    GREGORIAN_TO_HIJRI
}

data class ConverterUiState(
    val direction: ConversionDirection = ConversionDirection.HIJRI_TO_GREGORIAN,
    val inputHijri: HijriDate,
    val inputGregorian: GregorianDate,
    val resultHijri: HijriDate,
    val resultGregorian: GregorianDate,
    val resultDayOfWeek: DayOfWeekAr,
    val resultMoonPhase: MoonPhaseInfo,
    val resultOccasions: List<IslamicOccasionTemplate>,
    val daysFromToday: Long,
    val hijriSpan: DateSpan,
    val gregorianSpan: DateSpan
)

data class CalendarUiState(
    val preferences: CalendarPreferences = CalendarPreferences(),
    val todayGregorian: GregorianDate,
    val todayHijri: HijriDate,
    val todayDayOfWeek: DayOfWeekAr,
    val todayMoonPhase: MoonPhaseInfo,
    val todayOccasions: List<IslamicOccasionTemplate>,
    val displayedHijriYear: Int,
    val displayedHijriMonth: Int,
    val displayedMonthDaysCount: Int,
    val gregorianSpanLabel: String,
    val weekdayHeaders: List<DayOfWeekAr>,
    val monthGrid: List<CalendarDayCell>,
    val selectedDay: CalendarDayCell,
    val selectedDayMoonPhase: MoonPhaseInfo,
    val selectedDaysFromToday: Long,
    val isViewingCurrentMonth: Boolean,
    val eventsYear: Int,
    val selectedEventCategory: OccasionCategory?,
    val resolvedEvents: List<ResolvedOccasion>,
    val nextUpcomingOccasion: ResolvedOccasion?,
    val yearMonthsGuide: List<HijriMonthInfo>,
    val converter: ConverterUiState
)

private data class InternalNavState(
    val todayGregorian: GregorianDate,
    val displayedYear: Int,
    val displayedMonth: Int,
    val selectedEpochDay: Long,
    val eventsYear: Int,
    val selectedCategory: OccasionCategory?,
    val conversionDirection: ConversionDirection,
    val converterHijri: HijriDate,
    val converterGregorian: GregorianDate
)

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = PreferencesRepository(application.applicationContext)

    private val initialTodayGreg = HijriCalendarEngine.todayGregorian()
    private val initialTodayHijri = HijriCalendarEngine.gregorianToHijri(initialTodayGreg)

    private val internalState = MutableStateFlow(
        InternalNavState(
            todayGregorian = initialTodayGreg,
            displayedYear = initialTodayHijri.year,
            displayedMonth = initialTodayHijri.month,
            selectedEpochDay = HijriCalendarEngine.toEpochDay(initialTodayGreg),
            eventsYear = initialTodayHijri.year,
            selectedCategory = null,
            conversionDirection = ConversionDirection.HIJRI_TO_GREGORIAN,
            converterHijri = initialTodayHijri,
            converterGregorian = initialTodayGreg
        )
    )

    val uiState: StateFlow<CalendarUiState> = combine(
        prefsRepo.preferencesFlow,
        internalState
    ) { prefs, state ->
        buildUiState(prefs, state)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(CalendarPreferences(), internalState.value)
    )

    private fun buildUiState(
        prefs: CalendarPreferences,
        state: InternalNavState
    ): CalendarUiState {
        val todayGreg = state.todayGregorian
        val todayEpoch = HijriCalendarEngine.toEpochDay(todayGreg)
        val todayHijri = HijriCalendarEngine.gregorianToHijri(
            todayGreg,
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        val todayDow = HijriCalendarEngine.dayOfWeek(todayEpoch)
        val todayMonthDays = HijriCalendarEngine.daysInHijriMonth(
            todayHijri.year,
            todayHijri.month,
            prefs.calculationMethod
        )
        val todayMoon = HijriCalendarEngine.moonPhaseFor(todayHijri, todayMonthDays)
        val todayOccasions = IslamicOccasionsProvider.occasionsFor(todayHijri)

        val dispYear = state.displayedYear
        val dispMonth = state.displayedMonth
        val dispMonthDays = HijriCalendarEngine.daysInHijriMonth(
            dispYear,
            dispMonth,
            prefs.calculationMethod
        )
        val monthGrid = HijriCalendarEngine.buildMonthGrid(
            year = dispYear,
            month = dispMonth,
            todayGregorian = todayGreg,
            prefs = prefs
        )
        val firstOfMonthGreg = HijriCalendarEngine.hijriToGregorian(
            HijriDate(dispYear, dispMonth, 1),
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        val endOfMonthGreg = HijriCalendarEngine.hijriToGregorian(
            HijriDate(dispYear, dispMonth, dispMonthDays),
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        val spanLabel = HijriCalendarEngine.formatGregorianSpan(
            firstOfMonthGreg,
            endOfMonthGreg,
            prefs.gregorianMonthStyle,
            prefs.numeralStyle
        )

        val selectedCell = monthGrid.firstOrNull { it.epochDay == state.selectedEpochDay }
            ?: run {
                val selGreg = HijriCalendarEngine.fromEpochDay(state.selectedEpochDay)
                val selHijri = HijriCalendarEngine.gregorianToHijri(
                    selGreg,
                    prefs.calculationMethod,
                    prefs.hijriAdjustmentDays
                )
                val dow = HijriCalendarEngine.dayOfWeek(state.selectedEpochDay)
                CalendarDayCell(
                    hijriDate = selHijri,
                    gregorianDate = selGreg,
                    epochDay = state.selectedEpochDay,
                    dayOfWeek = dow,
                    isCurrentMonth = selHijri.year == dispYear && selHijri.month == dispMonth,
                    isToday = state.selectedEpochDay == todayEpoch,
                    isWhiteDay = selHijri.isWhiteDay,
                    isFriday = dow == DayOfWeekAr.FRIDAY,
                    occasions = IslamicOccasionsProvider.occasionsFor(selHijri)
                )
            }

        val selMonthLen = HijriCalendarEngine.daysInHijriMonth(
            selectedCell.hijriDate.year,
            selectedCell.hijriDate.month,
            prefs.calculationMethod
        )
        val selectedMoon = HijriCalendarEngine.moonPhaseFor(selectedCell.hijriDate, selMonthLen)

        val allEvents = IslamicOccasionsProvider.resolveForYear(
            hijriYear = state.eventsYear,
            todayGregorian = todayGreg,
            prefs = prefs
        )
        val filteredEvents = if (state.selectedCategory == null) {
            allEvents
        } else {
            allEvents.filter { it.template.category == state.selectedCategory }
        }
        val nextOccasion = IslamicOccasionsProvider.findNextUpcoming(todayGreg, prefs)
        val monthsGuide = HijriCalendarEngine.buildYearMonthsGuide(state.eventsYear, prefs)

        // Converter calculations
        val convHijri: HijriDate
        val convGreg: GregorianDate
        if (state.conversionDirection == ConversionDirection.HIJRI_TO_GREGORIAN) {
            val maxHDay = HijriCalendarEngine.daysInHijriMonth(
                state.converterHijri.year,
                state.converterHijri.month,
                prefs.calculationMethod
            )
            convHijri = state.converterHijri.copy(day = state.converterHijri.day.coerceIn(1, maxHDay))
            convGreg = HijriCalendarEngine.hijriToGregorian(
                convHijri,
                prefs.calculationMethod,
                prefs.hijriAdjustmentDays
            )
        } else {
            val maxGDay = HijriCalendarEngine.daysInGregorianMonth(
                state.converterGregorian.year,
                state.converterGregorian.month
            )
            convGreg = state.converterGregorian.copy(day = state.converterGregorian.day.coerceIn(1, maxGDay))
            convHijri = HijriCalendarEngine.gregorianToHijri(
                convGreg,
                prefs.calculationMethod,
                prefs.hijriAdjustmentDays
            )
        }
        val convEpoch = HijriCalendarEngine.toEpochDay(convGreg)
        val convDaysFromToday = convEpoch - todayEpoch
        val convMonthLen = HijriCalendarEngine.daysInHijriMonth(
            convHijri.year,
            convHijri.month,
            prefs.calculationMethod
        )
        val gSpan = HijriCalendarEngine.gregorianSpan(convGreg, todayGreg)
        val hSpan = HijriCalendarEngine.hijriSpan(
            from = convHijri,
            to = todayHijri,
            method = prefs.calculationMethod,
            totalDays = gSpan.totalDays,
            isFuture = gSpan.isFuture
        )

        val converterState = ConverterUiState(
            direction = state.conversionDirection,
            inputHijri = state.converterHijri,
            inputGregorian = state.converterGregorian,
            resultHijri = convHijri,
            resultGregorian = convGreg,
            resultDayOfWeek = HijriCalendarEngine.dayOfWeek(convEpoch),
            resultMoonPhase = HijriCalendarEngine.moonPhaseFor(convHijri, convMonthLen),
            resultOccasions = IslamicOccasionsProvider.occasionsFor(convHijri),
            daysFromToday = convDaysFromToday,
            hijriSpan = hSpan,
            gregorianSpan = gSpan
        )

        return CalendarUiState(
            preferences = prefs,
            todayGregorian = todayGreg,
            todayHijri = todayHijri,
            todayDayOfWeek = todayDow,
            todayMoonPhase = todayMoon,
            todayOccasions = todayOccasions,
            displayedHijriYear = dispYear,
            displayedHijriMonth = dispMonth,
            displayedMonthDaysCount = dispMonthDays,
            gregorianSpanLabel = spanLabel,
            weekdayHeaders = HijriCalendarEngine.orderedWeekdays(prefs.weekStartDay),
            monthGrid = monthGrid,
            selectedDay = selectedCell,
            selectedDayMoonPhase = selectedMoon,
            selectedDaysFromToday = selectedCell.epochDay - todayEpoch,
            isViewingCurrentMonth = dispYear == todayHijri.year && dispMonth == todayHijri.month,
            eventsYear = state.eventsYear,
            selectedEventCategory = state.selectedCategory,
            resolvedEvents = filteredEvents,
            nextUpcomingOccasion = nextOccasion,
            yearMonthsGuide = monthsGuide,
            converter = converterState
        )
    }

    /** Refreshes today's date in case midnight passed while the app stayed open. */
    fun refreshTodayIfNeeded() {
        val nowGreg = HijriCalendarEngine.todayGregorian()
        if (nowGreg != internalState.value.todayGregorian) {
            internalState.update { it.copy(todayGregorian = nowGreg) }
        }
    }

    fun navigateMonth(delta: Int) {
        internalState.update { state ->
            val (newYear, newMonth) = HijriCalendarEngine.stepHijriMonth(
                state.displayedYear,
                state.displayedMonth,
                delta
            )
            state.copy(displayedYear = newYear, displayedMonth = newMonth)
        }
    }

    fun selectMonthYear(year: Int, month: Int) {
        val prefs = uiState.value.preferences
        val safeYear = year.coerceIn(HijriCalendarEngine.MIN_HIJRI_YEAR, HijriCalendarEngine.MAX_HIJRI_YEAR)
        val safeMonth = month.coerceIn(1, 12)
        val firstGreg = HijriCalendarEngine.hijriToGregorian(
            HijriDate(safeYear, safeMonth, 1),
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        internalState.update {
            it.copy(
                displayedYear = safeYear,
                displayedMonth = safeMonth,
                selectedEpochDay = HijriCalendarEngine.toEpochDay(firstGreg)
            )
        }
    }

    fun selectDay(cell: CalendarDayCell) {
        internalState.update { state ->
            state.copy(
                displayedYear = cell.hijriDate.year,
                displayedMonth = cell.hijriDate.month,
                selectedEpochDay = cell.epochDay
            )
        }
    }

    fun jumpToToday() {
        val current = uiState.value
        val nowGreg = HijriCalendarEngine.todayGregorian()
        val nowHijri = HijriCalendarEngine.gregorianToHijri(
            nowGreg,
            current.preferences.calculationMethod,
            current.preferences.hijriAdjustmentDays
        )
        internalState.update {
            it.copy(
                todayGregorian = nowGreg,
                displayedYear = nowHijri.year,
                displayedMonth = nowHijri.month,
                selectedEpochDay = HijriCalendarEngine.toEpochDay(nowGreg)
            )
        }
    }

    fun openHijriDateInCalendar(hijriDate: HijriDate) {
        val prefs = uiState.value.preferences
        val greg = HijriCalendarEngine.hijriToGregorian(
            hijriDate,
            prefs.calculationMethod,
            prefs.hijriAdjustmentDays
        )
        internalState.update {
            it.copy(
                displayedYear = hijriDate.year,
                displayedMonth = hijriDate.month,
                selectedEpochDay = HijriCalendarEngine.toEpochDay(greg)
            )
        }
    }

    // Events Actions
    fun stepEventsYear(delta: Int) {
        internalState.update { state ->
            state.copy(
                eventsYear = (state.eventsYear + delta).coerceIn(
                    HijriCalendarEngine.MIN_HIJRI_YEAR,
                    HijriCalendarEngine.MAX_HIJRI_YEAR
                )
            )
        }
    }

    fun selectEventCategory(category: OccasionCategory?) {
        internalState.update { it.copy(selectedCategory = category) }
    }

    // Converter Actions
    fun setConversionDirection(direction: ConversionDirection) {
        val currentConv = uiState.value.converter
        internalState.update {
            it.copy(
                conversionDirection = direction,
                converterHijri = currentConv.resultHijri,
                converterGregorian = currentConv.resultGregorian
            )
        }
    }

    fun swapConversionDirection() {
        val next = if (internalState.value.conversionDirection == ConversionDirection.HIJRI_TO_GREGORIAN) {
            ConversionDirection.GREGORIAN_TO_HIJRI
        } else {
            ConversionDirection.HIJRI_TO_GREGORIAN
        }
        setConversionDirection(next)
    }

    fun updateConverterHijri(year: Int? = null, month: Int? = null, day: Int? = null) {
        val prefs = uiState.value.preferences
        internalState.update { state ->
            val newYear = (year ?: state.converterHijri.year).coerceIn(
                HijriCalendarEngine.MIN_HIJRI_YEAR,
                HijriCalendarEngine.MAX_HIJRI_YEAR
            )
            val newMonth = (month ?: state.converterHijri.month).coerceIn(1, 12)
            val maxDay = HijriCalendarEngine.daysInHijriMonth(newYear, newMonth, prefs.calculationMethod)
            val newDay = (day ?: state.converterHijri.day).coerceIn(1, maxDay)
            state.copy(converterHijri = HijriDate(newYear, newMonth, newDay))
        }
    }

    fun updateConverterGregorian(year: Int? = null, month: Int? = null, day: Int? = null) {
        internalState.update { state ->
            val newYear = (year ?: state.converterGregorian.year).coerceIn(
                HijriCalendarEngine.MIN_GREGORIAN_YEAR,
                HijriCalendarEngine.MAX_GREGORIAN_YEAR
            )
            val newMonth = (month ?: state.converterGregorian.month).coerceIn(1, 12)
            val maxDay = HijriCalendarEngine.daysInGregorianMonth(newYear, newMonth)
            val newDay = (day ?: state.converterGregorian.day).coerceIn(1, maxDay)
            state.copy(converterGregorian = GregorianDate(newYear, newMonth, newDay))
        }
    }

    fun resetConverterToToday() {
        val current = uiState.value
        internalState.update {
            it.copy(
                converterHijri = current.todayHijri,
                converterGregorian = current.todayGregorian
            )
        }
    }

    // Settings Actions (persisted via DataStore)
    fun setHijriAdjustment(days: Int) {
        viewModelScope.launch { prefsRepo.setHijriAdjustment(days) }
    }

    fun setCalculationMethod(method: HijriCalculationMethod) {
        viewModelScope.launch { prefsRepo.setCalculationMethod(method) }
    }

    fun setNumeralStyle(style: NumeralStyle) {
        viewModelScope.launch { prefsRepo.setNumeralStyle(style) }
    }

    fun setGregorianMonthStyle(style: GregorianMonthStyle) {
        viewModelScope.launch { prefsRepo.setGregorianMonthStyle(style) }
    }

    fun setWeekStartDay(day: WeekStartDay) {
        viewModelScope.launch { prefsRepo.setWeekStartDay(day) }
    }

    fun setShowGregorianInGrid(show: Boolean) {
        viewModelScope.launch { prefsRepo.setShowGregorianInGrid(show) }
    }

    fun setHighlightWhiteDays(highlight: Boolean) {
        viewModelScope.launch { prefsRepo.setHighlightWhiteDays(highlight) }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun resetPreferences() {
        viewModelScope.launch { prefsRepo.resetDefaults() }
    }
}
