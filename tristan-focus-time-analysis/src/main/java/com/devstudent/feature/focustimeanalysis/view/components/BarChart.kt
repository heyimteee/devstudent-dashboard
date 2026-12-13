package com.devstudent.feature.focustimeanalysis.view.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devstudent.feature.focustimeanalysis.model.format.TimeFormatter
import com.devstudent.feature.focustimeanalysis.view.theme.FocusColors
import com.devstudent.feature.focustimeanalysis.view.theme.FocusEaseOut
import java.time.Duration

private const val MINIMUM_SCALE_MILLIS = 30L * 60L * 1000L

data class ChartBar(
    val label: String,
    val value: Duration,
    val highlighted: Boolean = false,
)

@Composable
fun BarChart(bars: List<ChartBar>, modifier: Modifier = Modifier) {
    val maxMillis = bars.maxOfOrNull { it.value.toMillis() }
        ?.coerceAtLeast(MINIMUM_SCALE_MILLIS) ?: MINIMUM_SCALE_MILLIS
    val summary = if (bars.isEmpty()) {
        "Bar chart, no data"
    } else {
        bars.joinToString(separator = ", ", prefix = "Bar chart: ") { bar ->
            "${bar.label}, ${TimeFormatter.duration(bar.value)}" +
                if (bar.highlighted) ", highlighted" else ""
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = summary },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        bars.forEachIndexed { index, bar ->
            BarColumn(
                bar = bar,
                index = index,
                maxMillis = maxMillis,
                showValue = !bar.value.isZero && (bar.highlighted || bars.size <= 5),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun BarColumn(
    bar: ChartBar,
    index: Int,
    maxMillis: Long,
    showValue: Boolean,
    modifier: Modifier = Modifier,
) {
    val target = if (bar.value.isZero) {
        0f
    } else {
        (bar.value.toMillis().toDouble() / maxMillis).toFloat().coerceIn(0.05f, 1f)
    }
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val fraction by animateFloatAsState(
        targetValue = if (entered) target else 0f,
        animationSpec = tween(durationMillis = 520, delayMillis = index * 45, easing = FocusEaseOut),
        label = "barFraction",
    )

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = if (showValue) TimeFormatter.duration(bar.value) else "",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontFeatureSettings = "tnum"),
            color = if (bar.highlighted) FocusColors.AccentText else FocusColors.Muted,
            maxLines = 1,
        )
        Spacer(Modifier.height(6.dp))
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
            Box(
                Modifier
                    .fillMaxWidth(0.58f)
                    .fillMaxHeight(fraction)
                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    .background(
                        if (bar.highlighted) FocusColors.Accent else FocusColors.Ink.copy(alpha = 0.12f),
                    ),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = bar.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (bar.highlighted) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (bar.highlighted) FocusColors.Ink else FocusColors.Muted,
            maxLines = 1,
        )
    }
}
