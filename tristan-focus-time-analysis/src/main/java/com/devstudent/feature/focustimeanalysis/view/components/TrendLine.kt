package com.devstudent.feature.focustimeanalysis.view.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.devstudent.feature.focustimeanalysis.model.analysis.DayAverage
import com.devstudent.feature.focustimeanalysis.model.format.TimeFormatter
import com.devstudent.feature.focustimeanalysis.view.theme.FocusColors
import com.devstudent.feature.focustimeanalysis.view.theme.FocusEaseOut
import java.time.Duration

@Composable
fun TrendLine(points: List<DayAverage>, modifier: Modifier = Modifier) {
    if (points.size < 2) return
    val maxMillis = points.maxOfOrNull { it.average.toMillis() } ?: 0L
    if (maxMillis <= 0L) return

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val progress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 280, easing = FocusEaseOut),
        label = "trendProgress",
    )

    val latest = points.last().average
    val peak = points.maxByOrNull { it.average }?.average ?: Duration.ZERO
    val description = "7-day trend, latest ${TimeFormatter.duration(latest)}, peak ${TimeFormatter.duration(peak)}"

    Canvas(
        modifier = modifier.semantics { contentDescription = description },
    ) {
        val horizontalPadding = 4.dp.toPx()
        val topPadding = 8.dp.toPx()
        val bottomPadding = 8.dp.toPx()
        val baselineY = size.height - bottomPadding
        val chartHeight = (size.height - topPadding - bottomPadding).coerceAtLeast(0f)
        val chartWidth = (size.width - horizontalPadding * 2f).coerceAtLeast(0f)

        drawLine(
            color = FocusColors.Hairline,
            start = Offset(horizontalPadding, baselineY),
            end = Offset(horizontalPadding + chartWidth, baselineY),
            strokeWidth = 1.dp.toPx(),
        )

        val offsets = points.mapIndexed { index, point ->
            val xFraction = index.toFloat() / (points.size - 1)
            val yFraction = (point.average.toMillis().toDouble() / maxMillis).toFloat().coerceIn(0f, 1f)
            Offset(
                x = horizontalPadding + xFraction * chartWidth,
                y = baselineY - yFraction * chartHeight,
            )
        }

        val path = Path()
        path.moveTo(offsets.first().x, offsets.first().y)
        val segmentFloat = progress.coerceIn(0f, 1f) * (offsets.size - 1)
        val fullSegments = segmentFloat.toInt().coerceIn(0, offsets.size - 1)
        for (index in 1..fullSegments) {
            path.lineTo(offsets[index].x, offsets[index].y)
        }
        if (fullSegments < offsets.size - 1) {
            val fraction = segmentFloat - fullSegments
            val from = offsets[fullSegments]
            val to = offsets[fullSegments + 1]
            path.lineTo(
                x = from.x + (to.x - from.x) * fraction,
                y = from.y + (to.y - from.y) * fraction,
            )
        }
        drawPath(
            path = path,
            color = FocusColors.Accent,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        drawCircle(
            color = FocusColors.Accent,
            radius = 3.5.dp.toPx(),
            center = offsets.last(),
        )
    }
}
