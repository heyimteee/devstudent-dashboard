package com.devstudent.feature.focustimeanalysis.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.focustimeanalysis.model.analysis.AnalysisPeriod
import com.devstudent.feature.focustimeanalysis.model.analysis.DayTotal
import com.devstudent.feature.focustimeanalysis.model.analysis.InsightsReport
import com.devstudent.feature.focustimeanalysis.model.analysis.WeekTotal
import com.devstudent.feature.focustimeanalysis.model.format.TimeFormatter
import com.devstudent.feature.focustimeanalysis.view.components.BarChart
import com.devstudent.feature.focustimeanalysis.view.components.ChartBar
import com.devstudent.feature.focustimeanalysis.view.components.TrendLine
import com.devstudent.feature.focustimeanalysis.view.theme.FocusColors
import com.devstudent.feature.focustimeanalysis.viewmodel.InsightsUiState
import com.devstudent.feature.focustimeanalysis.viewmodel.InsightsViewModel
import java.time.Duration
import java.time.LocalDate
import java.time.format.TextStyle
import kotlin.math.roundToInt

@Composable
fun InsightsRoute(modifier: Modifier = Modifier, onOpenTrack: () -> Unit = {}) {
    val viewModel: InsightsViewModel = viewModel(factory = InsightsViewModel.Factory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsScreen(
        uiState = uiState,
        onSelectPeriod = viewModel::selectPeriod,
        onOpenTrack = onOpenTrack,
        modifier = modifier,
    )
}

@Composable
fun InsightsScreen(
    uiState: InsightsUiState,
    onSelectPeriod: (AnalysisPeriod) -> Unit,
    onOpenTrack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 20.dp, bottom = 40.dp),
    ) {
        InsightsHeader(uiState)
        Spacer(Modifier.height(20.dp))
        PeriodSwitch(selected = uiState.period, onSelect = onSelectPeriod)
        Spacer(Modifier.height(28.dp))

        val report = uiState.report
        if (report == null) {
            Spacer(Modifier.height(32.dp))
        } else if (report.total.isZero) {
            EmptyInsights(uiState, onOpenTrack)
        } else {
            BestDayBlock(best = report.bestDay, total = report.total, period = uiState.period)
            Spacer(Modifier.height(32.dp))
            FocusLedger(report)
            Spacer(Modifier.height(32.dp))
            ChartBlock(uiState = uiState, report = report)
        }
    }
}

@Composable
private fun InsightsHeader(uiState: InsightsUiState) {
    Column {
        Text(
            text = "INSIGHTS",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = FocusColors.Muted,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "Your focus",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.8).sp,
                ),
                color = FocusColors.Ink,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = rangeLabel(uiState),
                style = MaterialTheme.typography.labelMedium,
                color = FocusColors.Muted,
                textAlign = TextAlign.End,
            )
        }
    }
}

@Composable
private fun PeriodSwitch(selected: AnalysisPeriod, onSelect: (AnalysisPeriod) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(FocusColors.Raised)
            .padding(4.dp),
    ) {
        AnalysisPeriod.entries.forEach { period ->
            val active = period == selected
            val background by animateColorAsState(
                targetValue = if (active) FocusColors.Ink else Color.Transparent,
                animationSpec = tween(180),
                label = "periodBackground",
            )
            val foreground by animateColorAsState(
                targetValue = if (active) FocusColors.Paper else FocusColors.Muted,
                animationSpec = tween(180),
                label = "periodForeground",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(background)
                    .selectable(selected = active, role = Role.Tab, onClick = { onSelect(period) })
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = period.label,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = foreground,
                )
            }
        }
    }
}

@Composable
private fun BestDayBlock(best: DayTotal?, total: Duration, period: AnalysisPeriod) {
    if (best == null) return

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(FocusColors.Accent))
            Spacer(Modifier.width(8.dp))
            Kicker("MOST PRODUCTIVE DAY")
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = TimeFormatter.dateLong(best.date),
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Medium,
                letterSpacing = (-0.6).sp,
            ),
            color = FocusColors.Ink,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = TimeFormatter.duration(best.duration),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 54.sp,
                    lineHeight = 58.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-2.5).sp,
                    fontFeatureSettings = "tnum",
                ),
                color = FocusColors.Ink,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "focused",
                style = MaterialTheme.typography.bodyLarge,
                color = FocusColors.Muted,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "${share(best, total)}% of your focus ${period.noun}",
            style = MaterialTheme.typography.bodySmall,
            color = FocusColors.Muted,
        )
    }
}

@Composable
private fun FocusLedger(report: InsightsReport) {
    val locale = LocalConfiguration.current.locales[0]

    Column {
        Kicker("TOTALS")
        Spacer(Modifier.height(4.dp))
        LedgerRow(label = "Last 7 days", value = TimeFormatter.duration(report.weekTotal))
        LedgerRow(label = "This month", value = TimeFormatter.duration(report.monthTotal))
        LedgerRow(
            label = "Daily average",
            value = TimeFormatter.duration(report.dailyAverage),
            caption = "Across ${report.daysElapsed} days",
        )
        LedgerRow(
            label = "7-day average",
            value = TimeFormatter.duration(report.latestMovingAverage ?: Duration.ZERO),
        )
        LedgerRow(label = "Active days", value = "${report.activeDays} of ${report.daysElapsed}")
        LedgerRow(label = "Sessions", value = report.sessionCount.toString())

        Spacer(Modifier.height(28.dp))
        Kicker("RHYTHM")
        Spacer(Modifier.height(4.dp))
        LedgerRow(
            label = "Current streak",
            value = if (report.currentStreak == 1) "1 day" else "${report.currentStreak} days",
        )
        report.longestSession?.let { longest ->
            LedgerRow(
                label = "Longest session",
                value = TimeFormatter.duration(longest.duration),
                caption = longest.session.title,
            )
        }
        report.busiestWeekday?.let { weekday ->
            LedgerRow(
                label = "Busiest weekday",
                value = weekday.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
                caption = "${TimeFormatter.duration(weekday.average)} average",
            )
        }
        report.topTimeOfDay?.let { timeOfDay ->
            LedgerRow(
                label = "Most productive time",
                value = timeOfDay.timeOfDay.label,
                caption = TimeFormatter.duration(timeOfDay.duration),
            )
        }
        report.topActivity?.let { activity ->
            LedgerRow(
                label = "Top activity",
                value = activity.title,
                caption = TimeFormatter.duration(activity.duration),
            )
        }
        LedgerRow(
            label = "Pickups per hour",
            value = String.format(locale, "%.1f", report.pickupsPerHour),
            caption = when (report.pickups) {
                0 -> "No pickups"
                1 -> "1 pickup in total"
                else -> "${report.pickups} pickups in total"
            },
        )
    }
}

@Composable
private fun LedgerRow(label: String, value: String, caption: String? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(Modifier.weight(1.15f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = FocusColors.Muted,
            )
            if (caption != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = FocusColors.MutedStrong,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = FocusColors.Ink,
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
    }
    HorizontalDivider(color = FocusColors.Hairline)
}

@Composable
private fun ChartBlock(uiState: InsightsUiState, report: InsightsReport) {
    val locale = LocalConfiguration.current.locales[0]
    val weekly = uiState.period == AnalysisPeriod.MONTH
    val bestWeek = report.weeklySeries.maxByOrNull { it.duration }
    val bars = if (weekly) {
        report.weeklySeries.mapIndexed { index, week ->
            ChartBar(
                label = "W${index + 1}",
                value = week.duration,
                highlighted = week == bestWeek,
            )
        }
    } else {
        report.dailySeries.map { day ->
            ChartBar(
                label = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
                value = day.duration,
                highlighted = day.date == report.bestDay?.date,
            )
        }
    }

    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (weekly) "Weekly focus" else "Daily focus",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = FocusColors.Ink,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = TimeFormatter.duration(report.total),
                style = MaterialTheme.typography.labelMedium,
                color = FocusColors.Muted,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = chartCaption(weekly, report, bestWeek),
            style = MaterialTheme.typography.bodySmall,
            color = FocusColors.Muted,
        )
        Spacer(Modifier.height(18.dp))
        BarChart(bars = bars, modifier = Modifier.fillMaxWidth().height(150.dp))

        val movingAverage = report.movingAverage
        if (movingAverage.size >= 2 && movingAverage.any { !it.average.isZero }) {
            Spacer(Modifier.height(28.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "7-day trend",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = FocusColors.Ink,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = TimeFormatter.duration(report.latestMovingAverage ?: Duration.ZERO),
                    style = MaterialTheme.typography.labelMedium,
                    color = FocusColors.Muted,
                )
            }
            Spacer(Modifier.height(12.dp))
            TrendLine(points = movingAverage, modifier = Modifier.fillMaxWidth().height(120.dp))
        }
    }
}

@Composable
private fun EmptyInsights(uiState: InsightsUiState, onOpenTrack: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "Nothing tracked yet",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
            color = FocusColors.Ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Start a session in Track and this screen will show your most productive day, weekly totals, and where your time goes.",
            style = MaterialTheme.typography.bodyMedium,
            color = FocusColors.Muted,
        )
        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(FocusColors.AccentSoft)
                .clickable(onClick = onOpenTrack)
                .padding(horizontal = 18.dp, vertical = 12.dp),
        ) {
            Text(
                text = "Open Track",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = FocusColors.AccentText,
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Nothing tracked ${uiState.period.noun} yet",
            style = MaterialTheme.typography.bodySmall,
            color = FocusColors.Muted,
        )
    }
}

@Composable
private fun Kicker(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            letterSpacing = 1.8.sp,
            fontWeight = FontWeight.Medium,
        ),
        color = FocusColors.Muted,
    )
}

private fun share(best: DayTotal, total: Duration): Int {
    if (total.isZero) return 0
    return ((best.duration.toMillis().toDouble() / total.toMillis().toDouble()) * 100).roundToInt()
}

private fun rangeLabel(uiState: InsightsUiState): String {
    val range = uiState.period.rangeFor(uiState.today)
    return if (uiState.period == AnalysisPeriod.MONTH) {
        TimeFormatter.month(uiState.today)
    } else {
        TimeFormatter.range(range.start, range.endInclusive)
    }
}

private fun chartCaption(weekly: Boolean, report: InsightsReport, bestWeek: WeekTotal?): String = when {
    weekly -> {
        val index = bestWeek?.let { best -> report.weeklySeries.indexOf(best) } ?: -1
        if (index >= 0) "Best week W${index + 1}" else "No focus time yet"
    }
    report.bestDay != null -> "Best day ${TimeFormatter.dateShort(report.bestDay.date)}"
    else -> "No focus time yet"
}
