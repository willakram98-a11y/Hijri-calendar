package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HijriCalendarEngine
import com.example.model.AppThemeMode
import com.example.model.GregorianMonthStyle
import com.example.model.HijriCalculationMethod
import com.example.model.NumeralStyle
import com.example.model.WeekStartDay
import com.example.ui.theme.HilalTheme
import com.example.viewmodel.CalendarUiState

@Composable
fun SettingsScreen(
    uiState: CalendarUiState,
    contentPadding: PaddingValues,
    onSetHijriAdjustment: (Int) -> Unit,
    onSetCalculationMethod: (HijriCalculationMethod) -> Unit,
    onSetNumeralStyle: (NumeralStyle) -> Unit,
    onSetGregorianMonthStyle: (GregorianMonthStyle) -> Unit,
    onSetWeekStartDay: (WeekStartDay) -> Unit,
    onSetShowGregorianInGrid: (Boolean) -> Unit,
    onSetHighlightWhiteDays: (Boolean) -> Unit,
    onSetThemeMode: (AppThemeMode) -> Unit,
    onResetDefaults: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val numStyle = prefs.numeralStyle

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Column {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = stringResource(R.string.settings_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // 1. Moon Sighting Adjustment Card
            SettingsSectionCard(
                icon = Icons.Outlined.NightlightRound,
                title = stringResource(R.string.setting_sighting_title),
                subtitle = stringResource(R.string.setting_sighting_desc)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val offsets = listOf(-2, -1, 0, 1, 2)
                    offsets.forEach { offset ->
                        val selected = prefs.hijriAdjustmentDays == offset
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    HilalTheme.extended.cardBorder
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onSetHijriAdjustment(offset) }
                                .testTag("setting_offset_$offset")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = HijriCalendarEngine.formatSignedOffset(offset, numStyle),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.setting_sighting_preview),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = HijriCalendarEngine.formatHijriFull(uiState.todayHijri, numStyle),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.testTag("setting_sighting_preview_text")
                        )
                    }
                }
            }

            // 2. Calculation Method Card
            SettingsSectionCard(
                icon = Icons.Outlined.Calculate,
                title = stringResource(R.string.setting_method_title),
                subtitle = stringResource(R.string.setting_method_desc)
            ) {
                val methods = listOf(
                    Triple(
                        HijriCalculationMethod.UMM_AL_QURA,
                        stringResource(R.string.method_umm_alqura),
                        stringResource(R.string.method_umm_alqura_desc)
                    ),
                    Triple(
                        HijriCalculationMethod.CIVIL,
                        stringResource(R.string.method_civil),
                        stringResource(R.string.method_civil_desc)
                    ),
                    Triple(
                        HijriCalculationMethod.ASTRONOMICAL,
                        stringResource(R.string.method_astronomical),
                        stringResource(R.string.method_astronomical_desc)
                    ),
                    Triple(
                        HijriCalculationMethod.TABULAR_THURSDAY,
                        stringResource(R.string.method_tabular),
                        stringResource(R.string.method_tabular_desc)
                    )
                )

                methods.forEachIndexed { idx, (method, title, desc) ->
                    val selected = prefs.calculationMethod == method
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSetCalculationMethod(method) }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("setting_method_${method.key}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selected,
                            onClick = { onSetCalculationMethod(method) }
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = desc,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (idx < methods.lastIndex) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                    }
                }
            }

            // 3. Display Preferences Card
            SettingsSectionCard(
                icon = Icons.Outlined.Tune,
                title = stringResource(R.string.setting_display_section),
                subtitle = null
            ) {
                // Numerals style
                SettingLabel(stringResource(R.string.setting_numerals_title))
                SegmentedPillRow(
                    options = listOf(
                        NumeralStyle.ARABIC_INDIC to stringResource(R.string.numerals_arabic),
                        NumeralStyle.WESTERN to stringResource(R.string.numerals_western)
                    ),
                    selected = prefs.numeralStyle,
                    onSelect = onSetNumeralStyle,
                    tagPrefix = "setting_numerals"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Gregorian month naming
                SettingLabel(stringResource(R.string.setting_gregorian_names_title))
                SegmentedPillRow(
                    options = listOf(
                        GregorianMonthStyle.STANDARD to stringResource(R.string.gregorian_standard),
                        GregorianMonthStyle.LEVANT to stringResource(R.string.gregorian_levant)
                    ),
                    selected = prefs.gregorianMonthStyle,
                    onSelect = onSetGregorianMonthStyle,
                    tagPrefix = "setting_greg_style"
                )

                Spacer(modifier = Modifier.height(14.dp))

                // First day of week
                SettingLabel(stringResource(R.string.setting_week_start_title))
                SegmentedPillRow(
                    options = listOf(
                        WeekStartDay.SATURDAY to stringResource(R.string.week_saturday),
                        WeekStartDay.SUNDAY to stringResource(R.string.week_sunday),
                        WeekStartDay.MONDAY to stringResource(R.string.week_monday)
                    ),
                    selected = prefs.weekStartDay,
                    onSelect = onSetWeekStartDay,
                    tagPrefix = "setting_week_start"
                )

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(6.dp))

                SettingSwitchRow(
                    title = stringResource(R.string.setting_show_gregorian),
                    subtitle = stringResource(R.string.setting_show_gregorian_desc),
                    checked = prefs.showGregorianInGrid,
                    onCheckedChange = onSetShowGregorianInGrid,
                    testTag = "setting_switch_gregorian"
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )

                SettingSwitchRow(
                    title = stringResource(R.string.setting_show_white_days),
                    subtitle = stringResource(R.string.setting_show_white_days_desc),
                    checked = prefs.highlightWhiteDays,
                    onCheckedChange = onSetHighlightWhiteDays,
                    testTag = "setting_switch_white_days"
                )
            }

            // 4. Theme Card
            SettingsSectionCard(
                icon = Icons.Outlined.Palette,
                title = stringResource(R.string.setting_theme_title),
                subtitle = null
            ) {
                SegmentedPillRow(
                    options = listOf(
                        AppThemeMode.SYSTEM to stringResource(R.string.theme_system),
                        AppThemeMode.LIGHT to stringResource(R.string.theme_light),
                        AppThemeMode.DARK to stringResource(R.string.theme_dark)
                    ),
                    selected = prefs.themeMode,
                    onSelect = onSetThemeMode,
                    tagPrefix = "setting_theme"
                )
            }

            // 5. About Card
            SettingsSectionCard(
                icon = Icons.Outlined.Info,
                title = stringResource(R.string.about_card_title),
                subtitle = null
            ) {
                Text(
                    text = stringResource(R.string.about_card_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Reset Defaults Button
            OutlinedButton(
                onClick = onResetDefaults,
                shape = CircleShape,
                border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("setting_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.setting_reset))
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SettingsSectionCard(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    content: @Composable () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun SettingLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun <T> SegmentedPillRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    tagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEachIndexed { idx, (value, label) ->
            val isSelected = value == selected
            Surface(
                shape = RoundedCornerShape(13.dp),
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        HilalTheme.extended.cardBorder
                    }
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .clickable { onSelect(value) }
                    .testTag("${tagPrefix}_$idx")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
