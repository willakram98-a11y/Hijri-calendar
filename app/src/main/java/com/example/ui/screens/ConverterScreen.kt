package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.HourglassBottom
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HijriCalendarEngine
import com.example.model.DateSpan
import com.example.model.HijriDate
import com.example.model.NumeralStyle
import com.example.ui.components.MoonPhaseDisc
import com.example.ui.components.formatRelativeDaysArabic
import com.example.ui.theme.HeroChipBg
import com.example.ui.theme.HeroChipBorder
import com.example.ui.theme.HeroGoldAccent
import com.example.ui.theme.HeroTextPrimary
import com.example.ui.theme.HeroTextSecondary
import com.example.ui.theme.HilalTheme
import com.example.viewmodel.CalendarUiState
import com.example.viewmodel.ConversionDirection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConverterScreen(
    uiState: CalendarUiState,
    contentPadding: PaddingValues,
    onSetDirection: (ConversionDirection) -> Unit,
    onSwapDirection: () -> Unit,
    onUpdateHijri: (year: Int?, month: Int?, day: Int?) -> Unit,
    onUpdateGregorian: (year: Int?, month: Int?, day: Int?) -> Unit,
    onResetToToday: () -> Unit,
    onOpenInCalendar: (HijriDate) -> Unit,
    onCopyDate: (String) -> Unit,
    onShareDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val conv = uiState.converter
    val prefs = uiState.preferences
    val numStyle = prefs.numeralStyle
    val isHijriToGreg = conv.direction == ConversionDirection.HIJRI_TO_GREGORIAN

    var swapCount by remember { mutableIntStateOf(0) }
    val swapRotation by animateFloatAsState(
        targetValue = swapCount * 180f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "swap_icon_rotation"
    )

    var showYearDialog by remember { mutableStateOf(false) }

    if (showYearDialog) {
        val currentYear = if (isHijriToGreg) conv.inputHijri.year else conv.inputGregorian.year
        val minY = if (isHijriToGreg) HijriCalendarEngine.MIN_HIJRI_YEAR else HijriCalendarEngine.MIN_GREGORIAN_YEAR
        val maxY = if (isHijriToGreg) HijriCalendarEngine.MAX_HIJRI_YEAR else HijriCalendarEngine.MAX_GREGORIAN_YEAR
        YearInputDialog(
            initialYear = currentYear,
            minYear = minY,
            maxYear = maxY,
            numeralStyle = numStyle,
            onDismiss = { showYearDialog = false },
            onConfirm = { newYear ->
                showYearDialog = false
                if (isHijriToGreg) onUpdateHijri(newYear, null, null)
                else onUpdateGregorian(newYear, null, null)
            }
        )
    }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.converter_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.converter_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onResetToToday)
                        .testTag("converter_today_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Today,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.use_today_date),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Direction Segmented Toggle + Swap
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    DirectionTab(
                        label = stringResource(R.string.hijri_to_gregorian),
                        selected = isHijriToGreg,
                        onClick = { onSetDirection(ConversionDirection.HIJRI_TO_GREGORIAN) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_hijri_to_greg")
                    )
                    DirectionTab(
                        label = stringResource(R.string.gregorian_to_hijri),
                        selected = !isHijriToGreg,
                        onClick = { onSetDirection(ConversionDirection.GREGORIAN_TO_HIJRI) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_greg_to_hijri")
                    )
                }
            }

            // Input Card + Floating Swap Button
            Box(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
                        tonalElevation = 1.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = if (isHijriToGreg) {
                                    stringResource(R.string.source_date_hijri)
                                } else {
                                    stringResource(R.string.source_date_gregorian)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // Month Dropdown
                            val monthsList = if (isHijriToGreg) {
                                HijriCalendarEngine.hijriMonthNames
                            } else {
                                if (prefs.gregorianMonthStyle == com.example.model.GregorianMonthStyle.LEVANT) {
                                    HijriCalendarEngine.gregorianLevantNames
                                } else {
                                    HijriCalendarEngine.gregorianStandardNames
                                }
                            }
                            val activeMonth = if (isHijriToGreg) conv.inputHijri.month else conv.inputGregorian.month
                            var monthMenuExpanded by remember { mutableStateOf(false) }

                            Text(
                                text = stringResource(R.string.month_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            ExposedDropdownMenuBox(
                                expanded = monthMenuExpanded,
                                onExpandedChange = { monthMenuExpanded = it }
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                        .testTag("converter_month_dropdown")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${HijriCalendarEngine.formatNumber(activeMonth, numStyle)} — ${monthsList[(activeMonth - 1).coerceIn(0, 11)]}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.KeyboardArrowDown,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                                ExposedDropdownMenu(
                                    expanded = monthMenuExpanded,
                                    onDismissRequest = { monthMenuExpanded = false }
                                ) {
                                    monthsList.forEachIndexed { idx, name ->
                                        val mNum = idx + 1
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${HijriCalendarEngine.formatNumber(mNum, numStyle)} — $name",
                                                    fontWeight = if (mNum == activeMonth) FontWeight.Bold else FontWeight.Normal,
                                                    color = if (mNum == activeMonth) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    }
                                                )
                                            },
                                            onClick = {
                                                monthMenuExpanded = false
                                                if (isHijriToGreg) onUpdateHijri(null, mNum, null)
                                                else onUpdateGregorian(null, mNum, null)
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Day & Year Steppers side by side
                            val activeDay = if (isHijriToGreg) conv.inputHijri.day else conv.inputGregorian.day
                            val maxDay = if (isHijriToGreg) {
                                HijriCalendarEngine.daysInHijriMonth(
                                    conv.inputHijri.year,
                                    conv.inputHijri.month,
                                    prefs.calculationMethod
                                )
                            } else {
                                HijriCalendarEngine.daysInGregorianMonth(
                                    conv.inputGregorian.year,
                                    conv.inputGregorian.month
                                )
                            }
                            val activeYear = if (isHijriToGreg) conv.inputHijri.year else conv.inputGregorian.year
                            val minYear = if (isHijriToGreg) HijriCalendarEngine.MIN_HIJRI_YEAR else HijriCalendarEngine.MIN_GREGORIAN_YEAR
                            val maxYear = if (isHijriToGreg) HijriCalendarEngine.MAX_HIJRI_YEAR else HijriCalendarEngine.MAX_GREGORIAN_YEAR

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NumberStepperField(
                                    label = stringResource(R.string.day_label),
                                    valueText = HijriCalendarEngine.formatNumber(activeDay, numStyle),
                                    canDecrement = activeDay > 1,
                                    canIncrement = activeDay < maxDay,
                                    onDecrement = {
                                        if (isHijriToGreg) onUpdateHijri(null, null, activeDay - 1)
                                        else onUpdateGregorian(null, null, activeDay - 1)
                                    },
                                    onIncrement = {
                                        if (isHijriToGreg) onUpdateHijri(null, null, activeDay + 1)
                                        else onUpdateGregorian(null, null, activeDay + 1)
                                    },
                                    onValueClick = null,
                                    testTagPrefix = "converter_day",
                                    modifier = Modifier.weight(1f)
                                )

                                NumberStepperField(
                                    label = stringResource(R.string.year_label),
                                    valueText = HijriCalendarEngine.formatNumber(activeYear, numStyle),
                                    canDecrement = activeYear > minYear,
                                    canIncrement = activeYear < maxYear,
                                    onDecrement = {
                                        if (isHijriToGreg) onUpdateHijri(activeYear - 1, null, null)
                                        else onUpdateGregorian(activeYear - 1, null, null)
                                    },
                                    onIncrement = {
                                        if (isHijriToGreg) onUpdateHijri(activeYear + 1, null, null)
                                        else onUpdateGregorian(activeYear + 1, null, null)
                                    },
                                    onValueClick = { showYearDialog = true },
                                    testTagPrefix = "converter_year",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Centered Swap Button
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        FilledIconButton(
                            onClick = {
                                swapCount += 1
                                onSwapDirection()
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = HilalTheme.extended.goldAccent,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("swap_conversion_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapVert,
                                contentDescription = stringResource(R.string.swap_direction_cd),
                                modifier = Modifier.rotate(swapRotation)
                            )
                        }
                    }

                    // Conversion Result Hero Card
                    val hijriFull = HijriCalendarEngine.formatHijriFull(conv.resultHijri, numStyle)
                    val gregFull = HijriCalendarEngine.formatGregorianFull(
                        conv.resultGregorian,
                        prefs.gregorianMonthStyle,
                        numStyle
                    )
                    val primaryOutput = if (isHijriToGreg) gregFull else hijriFull
                    val secondaryOutput = if (isHijriToGreg) hijriFull else gregFull
                    val copyText = "${conv.resultDayOfWeek.fullName}، $hijriFull\nالموافق: $gregFull"

                    Surface(
                        shape = MaterialTheme.shapes.extraLarge,
                        border = BorderStroke(1.dp, HeroGoldAccent.copy(alpha = 0.4f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("converter_result_card")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF0A4032),
                                            Color(0xFF0E5A46),
                                            Color(0xFF154E41)
                                        )
                                    )
                                )
                                .padding(20.dp)
                        ) {
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = HeroChipBg,
                                        border = BorderStroke(0.75.dp, HeroChipBorder)
                                    ) {
                                        Text(
                                            text = "${stringResource(R.string.result_label)} · ${conv.resultDayOfWeek.fullName}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = HeroGoldAccent,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }

                                    Text(
                                        text = formatRelativeDaysArabic(conv.daysFromToday, numStyle),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HeroTextSecondary
                                    )
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = primaryOutput,
                                            style = MaterialTheme.typography.displaySmall,
                                            color = HeroTextPrimary
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = secondaryOutput,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = HeroTextSecondary
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        MoonPhaseDisc(
                                            phaseFraction = conv.resultMoonPhase.phaseFraction,
                                            contentDescriptionText = conv.resultMoonPhase.arabicName,
                                            modifier = Modifier.size(52.dp),
                                            showHalo = true
                                        )
                                        Text(
                                            text = conv.resultMoonPhase.arabicName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = HeroTextSecondary
                                        )
                                    }
                                }

                                if (conv.resultOccasions.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = HeroChipBg,
                                        border = BorderStroke(0.75.dp, HeroChipBorder)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.AutoAwesome,
                                                contentDescription = null,
                                                tint = HeroGoldAccent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = conv.resultOccasions.joinToString(" • ") { it.title },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = HeroTextPrimary
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Action buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = { onOpenInCalendar(conv.resultHijri) },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = HeroGoldAccent,
                                            contentColor = Color(0xFF1F1602)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("converter_open_in_calendar_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.open_in_calendar),
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    FilledTonalIconButton(
                                        onClick = { onCopyDate(copyText) },
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = HeroChipBg,
                                            contentColor = HeroTextPrimary
                                        ),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("converter_copy_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = stringResource(R.string.copy_date)
                                        )
                                    }

                                    FilledTonalIconButton(
                                        onClick = { onShareDate(copyText) },
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = HeroChipBg,
                                            contentColor = HeroTextPrimary
                                        ),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("converter_share_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = stringResource(R.string.share_date)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Age / Duration Calculator Card
            DateSpanSummaryCard(
                hijriSpan = conv.hijriSpan,
                gregorianSpan = conv.gregorianSpan,
                numeralStyle = numStyle
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DirectionTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .height(44.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NumberStepperField(
    label: String,
    valueText: String,
    canDecrement: Boolean,
    canIncrement: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onValueClick: (() -> Unit)?,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.padding(horizontal = 2.dp)
            ) {
                FilledTonalIconButton(
                    onClick = onDecrement,
                    enabled = canDecrement,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("${testTagPrefix}_dec")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.decrease_cd),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .then(if (onValueClick != null) Modifier.clickable(onClick = onValueClick) else Modifier)
                        .padding(vertical = 8.dp)
                        .testTag("${testTagPrefix}_value")
                ) {
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }

                FilledTonalIconButton(
                    onClick = onIncrement,
                    enabled = canIncrement,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("${testTagPrefix}_inc")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.increase_cd),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DateSpanSummaryCard(
    hijriSpan: DateSpan,
    gregorianSpan: DateSpan,
    numeralStyle: NumeralStyle
) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.HourglassBottom,
                    contentDescription = null,
                    tint = HilalTheme.extended.goldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Column {
                    Text(
                        text = stringResource(R.string.time_span_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when {
                            gregorianSpan.totalDays == 0L -> stringResource(R.string.same_as_today)
                            gregorianSpan.isFuture -> stringResource(R.string.future_date_note)
                            else -> stringResource(R.string.past_date_note)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (gregorianSpan.totalDays > 0L) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SpanBox(
                        title = stringResource(R.string.hijri_age_label),
                        span = hijriSpan,
                        numeralStyle = numeralStyle,
                        accentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    SpanBox(
                        title = stringResource(R.string.gregorian_age_label),
                        span = gregorianSpan,
                        numeralStyle = numeralStyle,
                        accentColor = HilalTheme.extended.goldAccent,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.total_days_label),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${HijriCalendarEngine.formatNumber(gregorianSpan.totalDays, numeralStyle)} ${stringResource(R.string.day_unit_singular)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun SpanBox(
    title: String,
    span: DateSpan,
    numeralStyle: NumeralStyle,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpanUnit(span.years, stringResource(R.string.years_short), numeralStyle)
                SpanUnit(span.months, stringResource(R.string.months_short), numeralStyle)
                SpanUnit(span.days, stringResource(R.string.days_short), numeralStyle)
            }
        }
    }
}

@Composable
private fun SpanUnit(value: Int, unit: String, style: NumeralStyle) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = HijriCalendarEngine.formatNumber(value, style),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = unit,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun YearInputDialog(
    initialYear: Int,
    minYear: Int,
    maxYear: Int,
    numeralStyle: NumeralStyle,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var text by remember(initialYear) { mutableStateOf(initialYear.toString()) }
    val normalizedDigits = text.map { ch ->
        if (ch in '٠'..'٩') ('0'.code + (ch.code - '٠'.code)).toChar() else ch
    }.joinToString("")
    val parsed = normalizedDigits.toIntOrNull()
    val isValid = parsed != null && parsed in minYear..maxYear

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.year_label),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = text,
                    onValueChange = { if (it.length <= 4) text = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = {
                        Text(
                            text = "${HijriCalendarEngine.formatNumber(minYear, numeralStyle)} – ${HijriCalendarEngine.formatNumber(maxYear, numeralStyle)}"
                        )
                    },
                    isError = text.isNotEmpty() && !isValid,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("year_dialog_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { parsed?.let(onConfirm) },
                enabled = isValid
            ) {
                Text(text = stringResource(R.string.confirm_action))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cancel_action))
            }
        }
    )
}
