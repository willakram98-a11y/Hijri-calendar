package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppThemeMode
import com.example.model.CalendarPreferences
import com.example.model.GregorianMonthStyle
import com.example.model.HijriCalculationMethod
import com.example.model.NumeralStyle
import com.example.model.WeekStartDay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.hilalDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "hilal_calendar_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val HIJRI_ADJUSTMENT = intPreferencesKey("hijri_adjustment_days")
        val CALCULATION_METHOD = stringPreferencesKey("calculation_method")
        val NUMERAL_STYLE = stringPreferencesKey("numeral_style")
        val GREGORIAN_MONTH_STYLE = stringPreferencesKey("gregorian_month_style")
        val WEEK_START_DAY = stringPreferencesKey("week_start_day")
        val SHOW_GREGORIAN_IN_GRID = booleanPreferencesKey("show_gregorian_in_grid")
        val HIGHLIGHT_WHITE_DAYS = booleanPreferencesKey("highlight_white_days")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val preferencesFlow: Flow<CalendarPreferences> = context.hilalDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            CalendarPreferences(
                hijriAdjustmentDays = (prefs[Keys.HIJRI_ADJUSTMENT] ?: 0).coerceIn(-2, 2),
                calculationMethod = HijriCalculationMethod.fromKey(prefs[Keys.CALCULATION_METHOD]),
                numeralStyle = NumeralStyle.fromKey(prefs[Keys.NUMERAL_STYLE]),
                gregorianMonthStyle = GregorianMonthStyle.fromKey(prefs[Keys.GREGORIAN_MONTH_STYLE]),
                weekStartDay = WeekStartDay.fromKey(prefs[Keys.WEEK_START_DAY]),
                showGregorianInGrid = prefs[Keys.SHOW_GREGORIAN_IN_GRID] ?: true,
                highlightWhiteDays = prefs[Keys.HIGHLIGHT_WHITE_DAYS] ?: true,
                themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE])
            )
        }

    suspend fun setHijriAdjustment(days: Int) {
        context.hilalDataStore.edit { it[Keys.HIJRI_ADJUSTMENT] = days.coerceIn(-2, 2) }
    }

    suspend fun setCalculationMethod(method: HijriCalculationMethod) {
        context.hilalDataStore.edit { it[Keys.CALCULATION_METHOD] = method.key }
    }

    suspend fun setNumeralStyle(style: NumeralStyle) {
        context.hilalDataStore.edit { it[Keys.NUMERAL_STYLE] = style.key }
    }

    suspend fun setGregorianMonthStyle(style: GregorianMonthStyle) {
        context.hilalDataStore.edit { it[Keys.GREGORIAN_MONTH_STYLE] = style.key }
    }

    suspend fun setWeekStartDay(weekStartDay: WeekStartDay) {
        context.hilalDataStore.edit { it[Keys.WEEK_START_DAY] = weekStartDay.key }
    }

    suspend fun setShowGregorianInGrid(show: Boolean) {
        context.hilalDataStore.edit { it[Keys.SHOW_GREGORIAN_IN_GRID] = show }
    }

    suspend fun setHighlightWhiteDays(highlight: Boolean) {
        context.hilalDataStore.edit { it[Keys.HIGHLIGHT_WHITE_DAYS] = highlight }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.hilalDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun resetDefaults() {
        context.hilalDataStore.edit { it.clear() }
    }
}
