package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HijriCalendarEngine
import com.example.model.CalendarPreferences
import com.example.model.HijriDate
import com.example.model.HijriMonthInfo
import com.example.model.OccasionCategory
import com.example.model.ResolvedOccasion
import com.example.ui.components.formatRelativeDaysArabic
import com.example.ui.theme.HeroChipBg
import com.example.ui.theme.HeroChipBorder
import com.example.ui.theme.HeroGoldAccent
import com.example.ui.theme.HeroTextPrimary
import com.example.ui.theme.HeroTextSecondary
import com.example.ui.theme.HilalTheme
import com.example.viewmodel.CalendarUiState

@Composable
fun EventsScreen(
    uiState: CalendarUiState,
    contentPadding: PaddingValues,
    onStepYear: (Int) -> Unit,
    onSelectCategory: (OccasionCategory?) -> Unit,
    onOpenInCalendar: (HijriDate) -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = uiState.preferences
    val numStyle = prefs.numeralStyle
    var expandedEventId by remember { mutableStateOf<String?>(null) }
    var showMonthsGuide by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(contentPadding),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Next Upcoming Occasion Hero Banner with pre-bundled lantern artwork
            uiState.nextUpcomingOccasion?.let { next ->
                item(key = "next_occasion_hero") {
                    NextOccasionBanner(
                        occasion = next,
                        preferences = prefs,
                        onClick = { onOpenInCalendar(next.hijriDate) }
                    )
                }
            }

            // Title & Year Switcher
            item(key = "events_year_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.events_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = { onStepYear(-1) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("events_prev_year_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = stringResource(R.string.previous_year_cd)
                                )
                            }

                            Text(
                                text = "${HijriCalendarEngine.formatNumber(uiState.eventsYear, numStyle)} ${stringResource(R.string.hijri_era_suffix)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )

                            FilledTonalIconButton(
                                onClick = { onStepYear(1) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = Color.Transparent,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("events_next_year_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.next_year_cd)
                                )
                            }
                        }
                    }
                }
            }

            // Category Filter Chips
            item(key = "events_filter_row") {
                val filters = listOf(
                    null to stringResource(R.string.filter_all),
                    OccasionCategory.EID to stringResource(R.string.filter_eid),
                    OccasionCategory.RAMADAN to stringResource(R.string.filter_ramadan),
                    OccasionCategory.SACRED to stringResource(R.string.filter_sacred),
                    OccasionCategory.GENERAL to stringResource(R.string.filter_general)
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(filters, key = { it.first?.name ?: "ALL" }) { (category, label) ->
                        val selected = uiState.selectedEventCategory == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = CircleShape,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("events_filter_${category?.name ?: "all"}")
                        )
                    }
                }
            }

            // Empty fallback
            if (uiState.resolvedEvents.isEmpty()) {
                item(key = "events_empty") {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EventBusy,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.no_filtered_events),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(uiState.resolvedEvents, key = { "${uiState.eventsYear}_${it.template.id}" }) { occasion ->
                    val isExpanded = expandedEventId == occasion.template.id
                    OccasionListCard(
                        occasion = occasion,
                        preferences = prefs,
                        expanded = isExpanded,
                        onToggleExpand = {
                            expandedEventId = if (isExpanded) null else occasion.template.id
                        },
                        onOpenInCalendar = { onOpenInCalendar(occasion.hijriDate) }
                    )
                }
            }

            // Collapsible 12 Hijri Months Reference Guide
            item(key = "hijri_months_guide") {
                Spacer(modifier = Modifier.height(4.dp))
                HijriMonthsGuideCard(
                    year = uiState.eventsYear,
                    months = uiState.yearMonthsGuide,
                    preferences = prefs,
                    expanded = showMonthsGuide,
                    onToggle = { showMonthsGuide = !showMonthsGuide },
                    onSelectMonth = { monthNum ->
                        onOpenInCalendar(HijriDate(uiState.eventsYear, monthNum, 1))
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun NextOccasionBanner(
    occasion: ResolvedOccasion,
    preferences: CalendarPreferences,
    onClick: () -> Unit
) {
    val numStyle = preferences.numeralStyle
    val countdownText = when {
        occasion.daysFromToday == 0L -> stringResource(R.string.today_occasion_badge)
        else -> "${stringResource(R.string.remaining_prefix)} ${formatRelativeDaysArabic(occasion.daysFromToday, numStyle).removePrefix("بعد ")}"
    }

    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        border = BorderStroke(1.dp, HeroGoldAccent.copy(alpha = 0.4f)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick)
            .testTag("next_occasion_banner")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
        ) {
            // Lantern is composed on the left side, leaving calm dark emerald on the right for RTL Arabic text
            Image(
                painter = painterResource(id = R.drawable.img_occasions_lantern_1796580633234),
                contentDescription = stringResource(R.string.occasions_banner_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )

            // Scrim stronger on the RTL start (right) side where text sits, lighter on left to showcase lantern
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0x26073428),
                                Color(0xA6093E30),
                                Color(0xDE073428)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = CircleShape,
                    color = HeroChipBg,
                    border = BorderStroke(0.75.dp, HeroChipBorder)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = HeroGoldAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = stringResource(R.string.next_occasion_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = HeroGoldAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = occasion.template.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = HeroTextPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${HijriCalendarEngine.formatHijriFull(occasion.hijriDate, numStyle)}  •  ${HijriCalendarEngine.formatGregorianFull(occasion.gregorianDate, preferences.gregorianMonthStyle, numStyle)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = HeroTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(10.dp))

                Surface(
                    shape = CircleShape,
                    color = HeroGoldAccent
                ) {
                    Text(
                        text = countdownText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F1602),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OccasionListCard(
    occasion: ResolvedOccasion,
    preferences: CalendarPreferences,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenInCalendar: () -> Unit
) {
    val numStyle = preferences.numeralStyle
    val ext = HilalTheme.extended
    val isPast = occasion.daysFromToday < 0L
    val isToday = occasion.daysFromToday == 0L

    val badgeColors = when (occasion.template.category) {
        OccasionCategory.EID -> ext.goldSoftBg to ext.goldAccent
        OccasionCategory.RAMADAN -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary
        OccasionCategory.SACRED -> ext.whiteDayBg to ext.whiteDayTint
        OccasionCategory.GENERAL -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isToday) 1.5.dp else 1.dp,
            color = if (isToday) ext.goldAccent else ext.cardBorder
        ),
        tonalElevation = if (expanded) 2.dp else 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onToggleExpand)
            .testTag("occasion_card_${occasion.template.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hijri Day & Month Badge
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = badgeColors.first,
                    modifier = Modifier.width(62.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = HijriCalendarEngine.formatNumber(occasion.hijriDate.day, numStyle),
                            style = MaterialTheme.typography.titleLarge,
                            color = badgeColors.second
                        )
                        Text(
                            text = HijriCalendarEngine.hijriMonthName(occasion.hijriDate.month),
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColors.second,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Title & Gregorian mapping
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = occasion.template.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isPast) {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${occasion.dayOfWeek.fullName}، ${HijriCalendarEngine.formatGregorianFull(occasion.gregorianDate, preferences.gregorianMonthStyle, numStyle)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Surface(
                        shape = CircleShape,
                        color = when {
                            isToday -> ext.goldAccent
                            isPast -> MaterialTheme.colorScheme.surfaceContainerLow
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }
                    ) {
                        Text(
                            text = if (isToday) {
                                stringResource(R.string.today_occasion_badge)
                            } else {
                                formatRelativeDaysArabic(occasion.daysFromToday, numStyle)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                            color = when {
                                isToday -> Color.White
                                isPast -> MaterialTheme.colorScheme.onSurfaceVariant
                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(
                            if (expanded) R.string.collapse_details_cd else R.string.expand_details_cd
                        ),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = occasion.template.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FilledTonalButton(
                        onClick = onOpenInCalendar,
                        shape = CircleShape,
                        modifier = Modifier
                            .height(44.dp)
                            .testTag("occasion_open_${occasion.template.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CalendarMonth,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.open_in_calendar))
                    }
                }
            }
        }
    }
}

@Composable
private fun HijriMonthsGuideCard(
    year: Int,
    months: List<HijriMonthInfo>,
    preferences: CalendarPreferences,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelectMonth: (Int) -> Unit
) {
    val numStyle = preferences.numeralStyle
    val ext = HilalTheme.extended

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hijri_months_guide_card")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "${stringResource(R.string.hijri_months_guide_title)} (${HijriCalendarEngine.formatNumber(year, numStyle)} ${stringResource(R.string.hijri_era_suffix)})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.hijri_months_guide_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = stringResource(
                        if (expanded) R.string.collapse_details_cd else R.string.expand_details_cd
                    ),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    months.forEachIndexed { idx, info ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectMonth(info.monthNumber) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (info.isSacred) ext.goldSoftBg
                                            else MaterialTheme.colorScheme.surfaceContainerLow
                                        )
                                ) {
                                    Text(
                                        text = HijriCalendarEngine.formatNumber(info.monthNumber, numStyle),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (info.isSacred) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = info.arabicName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (info.isSacred) {
                                            Surface(
                                                shape = CircleShape,
                                                color = ext.goldSoftBg
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.sacred_tag),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ext.goldAccent,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = HijriCalendarEngine.formatGregorianSpan(
                                            info.startGregorian,
                                            info.endGregorian,
                                            preferences.gregorianMonthStyle,
                                            numStyle
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Text(
                                text = "${HijriCalendarEngine.formatNumber(info.daysCount, numStyle)} ${stringResource(R.string.days_in_month_suffix)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (idx < months.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }
        }
    }
}
