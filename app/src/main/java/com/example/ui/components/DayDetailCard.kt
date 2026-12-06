package com.example.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.NightlightRound
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HijriCalendarEngine
import com.example.model.CalendarDayCell
import com.example.model.CalendarPreferences
import com.example.model.DayOfWeekAr
import com.example.model.MoonPhaseInfo
import com.example.model.NumeralStyle
import com.example.ui.theme.HilalTheme
import kotlin.math.abs

@Composable
fun formatRelativeDaysArabic(daysFromToday: Long, style: NumeralStyle): String {
    val absDays = abs(daysFromToday)
    val formatted = HijriCalendarEngine.formatNumber(absDays, style)
    return when {
        daysFromToday == 0L -> stringResource(R.string.today_label)
        daysFromToday == 1L -> stringResource(R.string.tomorrow_label)
        daysFromToday == -1L -> stringResource(R.string.yesterday_label)
        daysFromToday == 2L -> stringResource(R.string.in_days_two)
        daysFromToday == -2L -> stringResource(R.string.ago_days_two)
        daysFromToday in 3L..10L -> stringResource(R.string.in_days_few, formatted)
        daysFromToday > 10L -> stringResource(R.string.in_days_many, formatted)
        daysFromToday in -10L..-3L -> stringResource(R.string.ago_days_few, formatted)
        else -> stringResource(R.string.ago_days_many, formatted)
    }
}

fun shareFormattedDate(context: Context, text: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(
        Intent.createChooser(intent, context.getString(R.string.share_date_chooser))
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayDetailCard(
    cell: CalendarDayCell,
    moonPhase: MoonPhaseInfo,
    daysFromToday: Long,
    preferences: CalendarPreferences,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val numStyle = preferences.numeralStyle
    val hijriFull = HijriCalendarEngine.formatHijriFull(cell.hijriDate, numStyle)
    val gregFull = HijriCalendarEngine.formatGregorianFull(
        cell.gregorianDate,
        preferences.gregorianMonthStyle,
        numStyle
    )
    val sharePayload = buildString {
        append("${cell.dayOfWeek.fullName}، $hijriFull")
        append("\nالموافق: $gregFull")
        if (cell.occasions.isNotEmpty()) {
            append("\nالمناسبة: ${cell.occasions.joinToString(" • ") { it.title }}")
        }
    }
    val relativeLabel = formatRelativeDaysArabic(daysFromToday, numStyle)

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("selected_day_detail_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header row: Day name + relative badge + live moon disc
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = cell.dayOfWeek.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            shape = CircleShape,
                            color = if (daysFromToday == 0L) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Text(
                                text = relativeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (daysFromToday == 0L) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = hijriFull,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = gregFull,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Compact Lunar Phase Box
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, HilalTheme.extended.cardBorder)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        MoonPhaseDisc(
                            phaseFraction = moonPhase.phaseFraction,
                            contentDescriptionText = "${stringResource(R.string.moon_phase_cd)}: ${moonPhase.arabicName}",
                            modifier = Modifier.size(46.dp),
                            showHalo = true
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = moonPhase.arabicName,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${HijriCalendarEngine.formatNumber(moonPhase.illuminationPercent, numStyle)}٪",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Contextual Badges (Sacred Month, White Day, Friday, Sunnah Fasting)
            val badges = buildList {
                if (cell.hijriDate.isSacredMonth) {
                    add(Triple(stringResource(R.string.sacred_month_badge), Icons.Outlined.StarOutline, HilalTheme.extended.goldSoftBg to HilalTheme.extended.goldAccent))
                }
                if (cell.isWhiteDay) {
                    add(Triple(stringResource(R.string.sunnah_fast_white_days), Icons.Outlined.NightlightRound, HilalTheme.extended.whiteDayBg to HilalTheme.extended.whiteDayTint))
                }
                if (cell.isFriday) {
                    add(Triple(stringResource(R.string.friday_badge), Icons.Outlined.AutoAwesome, HilalTheme.extended.fridayBg to HilalTheme.extended.fridayTint))
                } else if (cell.dayOfWeek == DayOfWeekAr.MONDAY) {
                    add(Triple(stringResource(R.string.sunnah_fast_monday), Icons.Outlined.AutoAwesome, MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer))
                } else if (cell.dayOfWeek == DayOfWeekAr.THURSDAY) {
                    add(Triple(stringResource(R.string.sunnah_fast_thursday), Icons.Outlined.AutoAwesome, MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer))
                }
            }

            if (badges.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    badges.forEach { (label, icon, colors) ->
                        InfoBadgePill(
                            text = label,
                            icon = icon,
                            containerColor = colors.first,
                            contentColor = colors.second
                        )
                    }
                }
            }

            // Occasions for selected date
            if (cell.occasions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                cell.occasions.forEachIndexed { idx, occasion ->
                    if (idx > 0) Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(HilalTheme.extended.goldSoftBg.copy(alpha = 0.65f))
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(HilalTheme.extended.goldAccent)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = occasion.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = occasion.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Action Row: Copy & Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilledTonalButton(
                    onClick = { onCopy(sharePayload) },
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_selected_date_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.copy_date))
                }

                OutlinedButton(
                    onClick = { onShare(sharePayload) },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, HilalTheme.extended.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_selected_date_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.share_date))
                }
            }
        }
    }
}

@Composable
fun InfoBadgePill(
    text: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor
            )
        }
    }
}
