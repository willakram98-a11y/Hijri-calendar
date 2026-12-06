package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HijriCalendarEngine
import com.example.model.CalendarDayCell
import com.example.model.DayOfWeekAr
import com.example.ui.components.DayDetailCard
import com.example.ui.components.MonthYearPickerDialog
import com.example.ui.components.MoonPhaseDisc
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.HeroChipBg
import com.example.ui.theme.HeroChipBorder
import com.example.ui.theme.HeroGoldAccent
import com.example.ui.theme.HeroScrimEnd
import com.example.ui.theme.HeroScrimStart
import com.example.ui.theme.HeroTextPrimary
import com.example.ui.theme.HeroTextSecondary
import com.example.ui.theme.HilalTheme
import com.example.viewmodel.CalendarUiState

@Composable
fun CalendarScreen(
    uiState: CalendarUiState,
    contentPadding: PaddingValues,
    onNavigateMonth: (Int) -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onSelectDay: (CalendarDayCell) -> Unit,
    onJumpToToday: () -> Unit,
    onCopyDate: (String) -> Unit,
    onShareDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMonthPicker by remember { mutableStateOf(false) }
    var lastMonthDirection by remember { mutableIntStateOf(1) }

    val handleMonthStep: (Int) -> Unit = { delta ->
        lastMonthDirection = delta
        onNavigateMonth(delta)
    }

    if (showMonthPicker) {
        MonthYearPickerDialog(
            initialYear = uiState.displayedHijriYear,
            initialMonth = uiState.displayedHijriMonth,
            numeralStyle = uiState.preferences.numeralStyle,
            onDismiss = { showMonthPicker = false },
            onConfirm = { year, month ->
                showMonthPicker = false
                onSelectMonthYear(year, month)
            }
        )
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        val isExpanded = maxWidth >= 800.dp

        if (isExpanded) {
            // Canonical Two-Pane Layout for Tablets / Foldables / Wide Displays
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MonthGridCard(
                        uiState = uiState,
                        lastDirection = lastMonthDirection,
                        onNavigateMonth = handleMonthStep,
                        onOpenPicker = { showMonthPicker = true },
                        onSelectDay = onSelectDay
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    TodayHeroCard(
                        uiState = uiState,
                        onJumpToToday = onJumpToToday
                    )

                    DayDetailCard(
                        cell = uiState.selectedDay,
                        moonPhase = uiState.selectedDayMoonPhase,
                        daysFromToday = uiState.selectedDaysFromToday,
                        preferences = uiState.preferences,
                        onCopy = onCopyDate,
                        onShare = onShareDate
                    )
                }
            }
        } else {
            // Mobile & Medium Handheld Layout
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 620.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    TodayHeroCard(
                        uiState = uiState,
                        onJumpToToday = onJumpToToday
                    )

                    MonthGridCard(
                        uiState = uiState,
                        lastDirection = lastMonthDirection,
                        onNavigateMonth = handleMonthStep,
                        onOpenPicker = { showMonthPicker = true },
                        onSelectDay = onSelectDay
                    )

                    DayDetailCard(
                        cell = uiState.selectedDay,
                        moonPhase = uiState.selectedDayMoonPhase,
                        daysFromToday = uiState.selectedDaysFromToday,
                        preferences = uiState.preferences,
                        onCopy = onCopyDate,
                        onShare = onShareDate
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun TodayHeroCard(
    uiState: CalendarUiState,
    onJumpToToday: () -> Unit
) {
    val prefs = uiState.preferences
    val numStyle = prefs.numeralStyle
    val todayHijri = uiState.todayHijri
    val gregText = HijriCalendarEngine.formatGregorianFull(
        uiState.todayGregorian,
        prefs.gregorianMonthStyle,
        numStyle
    )

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, HeroGoldAccent.copy(alpha = 0.35f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("today_hero_card")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Pre-bundled atmospheric Islamic geometric emerald background
            Image(
                painter = painterResource(id = R.drawable.img_hero_crescent_1796580632805),
                contentDescription = stringResource(R.string.hero_banner_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Gradient scrim ensuring crisp WCAG-compliant Arabic text contrast
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(HeroScrimStart, HeroScrimEnd)
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Top eyebrow row: App/Today pill + optional adjustment & Jump-to-Today action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HeroChipBg,
                            border = BorderStroke(0.75.dp, HeroChipBorder)
                        ) {
                            Text(
                                text = "${stringResource(R.string.today_label)} · ${uiState.todayDayOfWeek.fullName}",
                                style = MaterialTheme.typography.labelMedium,
                                color = HeroGoldAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }

                        if (prefs.hijriAdjustmentDays != 0) {
                            Surface(
                                shape = CircleShape,
                                color = HeroChipBg
                            ) {
                                Text(
                                    text = HijriCalendarEngine.formatSignedOffset(prefs.hijriAdjustmentDays, numStyle),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = HeroTextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = !uiState.isViewingCurrentMonth || !uiState.selectedDay.isToday,
                        enter = fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.85f),
                        exit = fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.85f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = HeroGoldAccent,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onJumpToToday)
                                .testTag("jump_to_today_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Today,
                                    contentDescription = null,
                                    tint = Color(0xFF1F1602),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.jump_to_today),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1F1602)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main date composition + astronomical live moon disc
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        // Oversized illuminated day numeral
                        Text(
                            text = HijriCalendarEngine.formatNumber(todayHijri.day, numStyle),
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 54.sp,
                            lineHeight = 56.sp,
                            color = HeroGoldAccent
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = HijriCalendarEngine.hijriMonthName(todayHijri.month),
                                style = MaterialTheme.typography.displaySmall,
                                color = HeroTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${HijriCalendarEngine.formatNumber(todayHijri.year, numStyle)} ${stringResource(R.string.hijri_era_suffix)}  •  $gregText",
                                style = MaterialTheme.typography.bodySmall,
                                color = HeroTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Live Canvas Moon Phase Disc
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        MoonPhaseDisc(
                            phaseFraction = uiState.todayMoonPhase.phaseFraction,
                            contentDescriptionText = "${stringResource(R.string.moon_phase_cd)}: ${uiState.todayMoonPhase.arabicName}",
                            modifier = Modifier.size(66.dp),
                            showHalo = true
                        )
                        Text(
                            text = uiState.todayMoonPhase.arabicName,
                            style = MaterialTheme.typography.labelSmall,
                            color = HeroTextSecondary,
                            maxLines = 1
                        )
                    }
                }

                // Highlight strip if today has an occasion, is a sacred month, or white day
                val highlightText = when {
                    uiState.todayOccasions.isNotEmpty() -> uiState.todayOccasions.first().title
                    todayHijri.isWhiteDay -> stringResource(R.string.white_day_badge)
                    todayHijri.isSacredMonth -> stringResource(R.string.sacred_month_badge)
                    else -> null
                }
                if (highlightText != null) {
                    val highlightIcon = when {
                        uiState.todayOccasions.isNotEmpty() -> Icons.Outlined.AutoAwesome
                        todayHijri.isWhiteDay -> Icons.Outlined.NightlightRound
                        else -> Icons.Outlined.StarOutline
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HeroChipBg,
                        border = BorderStroke(0.75.dp, HeroChipBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Icon(
                                imageVector = highlightIcon,
                                contentDescription = null,
                                tint = HeroGoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = highlightText,
                                style = MaterialTheme.typography.labelSmall,
                                color = HeroTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthGridCard(
    uiState: CalendarUiState,
    lastDirection: Int,
    onNavigateMonth: (Int) -> Unit,
    onOpenPicker: () -> Unit,
    onSelectDay: (CalendarDayCell) -> Unit
) {
    val prefs = uiState.preferences
    val numStyle = prefs.numeralStyle
    val monthTitle = HijriCalendarEngine.formatHijriMonthYear(
        uiState.displayedHijriYear,
        uiState.displayedHijriMonth,
        numStyle
    )
    val isSacredDisplayed = uiState.displayedHijriMonth in listOf(1, 7, 11, 12)

    var totalDrag by remember { mutableFloatStateOf(0f) }

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
        tonalElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_month_grid_card")
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)) {
            // Month Header with Prev / Tappable Title / Next
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalIconButton(
                    onClick = { onNavigateMonth(-1) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("prev_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = stringResource(R.string.previous_month_cd)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenPicker)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("month_year_selector_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = monthTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.select_month_year_cd),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = uiState.gregorianSpanLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSacredDisplayed) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(HilalTheme.extended.goldAccent)
                            )
                            Text(
                                text = stringResource(R.string.sacred_tag),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = HilalTheme.extended.goldAccent
                            )
                        }
                    }
                }

                FilledTonalIconButton(
                    onClick = { onNavigateMonth(1) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("next_month_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.next_month_cd)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Weekday Header Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                uiState.weekdayHeaders.forEach { dow ->
                    val isFri = dow == DayOfWeekAr.FRIDAY
                    Text(
                        text = dow.shortName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isFri) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isFri) {
                            HilalTheme.extended.fridayTint
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Animated Swipeable Calendar Grid
            val monthKey = uiState.displayedHijriYear * 12 + uiState.displayedHijriMonth
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .pointerInput(monthKey) {
                        detectHorizontalDragGestures(
                            onDragStart = { totalDrag = 0f },
                            onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                            onDragEnd = {
                                val threshold = 90f
                                // In RTL, swiping left-to-right (positive dx) brings the next month on the left
                                if (totalDrag > threshold) {
                                    onNavigateMonth(1)
                                } else if (totalDrag < -threshold) {
                                    onNavigateMonth(-1)
                                }
                                totalDrag = 0f
                            },
                            onDragCancel = { totalDrag = 0f }
                        )
                    }
            ) {
                AnimatedContent(
                    targetState = monthKey to uiState.monthGrid,
                    contentKey = { it.first },
                    transitionSpec = {
                        val enterOffset = if (lastDirection >= 0) { w: Int -> -w / 5 } else { w: Int -> w / 5 }
                        val exitOffset = if (lastDirection >= 0) { w: Int -> w / 5 } else { w: Int -> -w / 5 }
                        (fadeIn(tween(200)) + slideInHorizontally(tween(220), enterOffset))
                            .togetherWith(fadeOut(tween(150)) + slideOutHorizontally(tween(180), exitOffset))
                    },
                    label = "hijri_month_grid_transition"
                ) { (_, cells) ->
                    val weeks = cells.chunked(7)
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        weeks.forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                week.forEach { cell ->
                                    DayGridCell(
                                        cell = cell,
                                        isSelected = cell.epochDay == uiState.selectedDay.epochDay,
                                        showGregorian = prefs.showGregorianInGrid,
                                        highlightWhiteDays = prefs.highlightWhiteDays,
                                        numeralStyle = numStyle,
                                        gregorianMonthStyle = prefs.gregorianMonthStyle,
                                        onClick = { onSelectDay(cell) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Compact Color Legend Bar
            CalendarLegendRow(highlightWhiteDays = prefs.highlightWhiteDays)
        }
    }
}

@Composable
private fun DayGridCell(
    cell: CalendarDayCell,
    isSelected: Boolean,
    showGregorian: Boolean,
    highlightWhiteDays: Boolean,
    numeralStyle: com.example.model.NumeralStyle,
    gregorianMonthStyle: com.example.model.GregorianMonthStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = HilalTheme.extended
    val hasOccasion = cell.occasions.isNotEmpty()
    val showWhite = highlightWhiteDays && cell.isWhiteDay && cell.isCurrentMonth

    val bgColor = when {
        cell.isToday -> MaterialTheme.colorScheme.primary
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        !cell.isCurrentMonth -> Color.Transparent
        hasOccasion -> ext.goldSoftBg.copy(alpha = 0.55f)
        showWhite -> ext.whiteDayBg
        cell.isFriday -> ext.fridayBg.copy(alpha = 0.7f)
        else -> Color.Transparent
    }

    val borderStroke = when {
        cell.isToday && isSelected -> BorderStroke(2.dp, ext.todayRing)
        cell.isToday -> BorderStroke(1.5.dp, ext.todayRing.copy(alpha = 0.85f))
        isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        hasOccasion && cell.isCurrentMonth -> BorderStroke(0.75.dp, ext.goldAccent.copy(alpha = 0.45f))
        showWhite -> BorderStroke(0.75.dp, ext.whiteDayTint.copy(alpha = 0.25f))
        else -> null
    }

    val hijriTextColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        cell.isFriday -> ext.fridayTint
        else -> MaterialTheme.colorScheme.onSurface
    }

    val gregTextColor = when {
        cell.isToday -> MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f)
        cell.gregorianDate.day == 1 -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    }

    val shape = RoundedCornerShape(13.dp)
    val gregLabel = if (cell.gregorianDate.day == 1) {
        "${HijriCalendarEngine.formatNumber(1, numeralStyle)} ${HijriCalendarEngine.gregorianMonthShortName(cell.gregorianDate.month, gregorianMonthStyle)}"
    } else {
        HijriCalendarEngine.formatNumber(cell.gregorianDate.day, numeralStyle)
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .clip(shape)
            .background(bgColor)
            .then(if (borderStroke != null) Modifier.border(borderStroke, shape) else Modifier)
            .clickable(onClick = onClick)
            .testTag("day_cell_${cell.hijriDate.year}_${cell.hijriDate.month}_${cell.hijriDate.day}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            Text(
                text = HijriCalendarEngine.formatNumber(cell.hijriDate.day, numeralStyle),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (cell.isToday || isSelected || hasOccasion) FontWeight.Bold else FontWeight.SemiBold,
                color = hijriTextColor,
                fontSize = 15.sp,
                lineHeight = 18.sp
            )

            if (showGregorian) {
                Text(
                    text = gregLabel,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = if (cell.gregorianDate.day == 1) 8.5.sp else 9.5.sp,
                    lineHeight = 11.sp,
                    color = gregTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Clip
                )
            }

            // Subtle indicator dots row
            if (cell.isCurrentMonth && (hasOccasion || showWhite)) {
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasOccasion) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .rotate(45f)
                                .background(
                                    if (cell.isToday) HeroGoldAccent else ext.goldAccent
                                )
                        )
                    }
                    if (showWhite) {
                        Box(
                            modifier = Modifier
                                .size(4.5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (cell.isToday) Color.White.copy(alpha = 0.9f) else ext.whiteDayTint
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarLegendRow(highlightWhiteDays: Boolean) {
    val ext = HilalTheme.extended
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        LegendItem(
            color = MaterialTheme.colorScheme.primary,
            label = stringResource(R.string.legend_today)
        )
        LegendItem(
            color = ext.goldAccent,
            label = stringResource(R.string.legend_occasion),
            isDiamond = true
        )
        if (highlightWhiteDays) {
            LegendItem(
                color = ext.whiteDayTint,
                label = stringResource(R.string.legend_white_days)
            )
        }
        LegendItem(
            color = ext.fridayTint.copy(alpha = 0.65f),
            label = stringResource(R.string.legend_friday)
        )
    }
}

@Composable
private fun LegendItem(
    color: Color,
    label: String,
    isDiamond: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (isDiamond) 7.dp else 8.dp)
                .then(
                    if (isDiamond) Modifier.rotate(45f) else Modifier.clip(CircleShape)
                )
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
