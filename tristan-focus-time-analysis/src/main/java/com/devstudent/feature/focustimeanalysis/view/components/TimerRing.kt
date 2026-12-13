package com.devstudent.feature.focustimeanalysis.view.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devstudent.feature.focustimeanalysis.model.format.TimeFormatter
import com.devstudent.feature.focustimeanalysis.view.theme.FocusColors
import java.time.Duration
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TimerRing(
    elapsed: Duration,
    caption: String,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val seconds = (elapsed.seconds % 60).toInt()
    val angle = -90f + seconds * 6f
    val fontSize = if (elapsed.toHours() > 0) 44.sp else 54.sp
    val description = if (active) "${elapsedInWords(elapsed)}, in session" else "Ready"

    Box(
        modifier = modifier
            .size(252.dp)
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 1.5.dp.toPx()
            val radius = (size.minDimension - stroke) / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            drawCircle(
                color = FocusColors.Ink.copy(alpha = 0.10f),
                radius = radius,
                center = center,
                style = Stroke(width = stroke),
            )
            drawArc(
                color = FocusColors.Accent.copy(alpha = 0.18f),
                startAngle = angle - 26f,
                sweepAngle = 26f,
                useCenter = false,
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
            )
            val radians = Math.toRadians(angle.toDouble())
            drawCircle(
                color = FocusColors.Accent,
                radius = 4.5.dp.toPx(),
                center = Offset(
                    center.x + radius * cos(radians).toFloat(),
                    center.y + radius * sin(radians).toFloat(),
                ),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = TimeFormatter.clock(elapsed),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = fontSize,
                    lineHeight = fontSize * 1.05f,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-2).sp,
                    fontFeatureSettings = "tnum",
                ),
                color = FocusColors.Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = caption.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = if (active) FocusColors.AccentText else FocusColors.Muted,
            )
        }
    }
}

private fun elapsedInWords(elapsed: Duration): String {
    val totalSeconds = elapsed.seconds.coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = totalSeconds % 3600 / 60
    val remainingSeconds = totalSeconds % 60

    fun unit(value: Long, name: String): String =
        "$value $name${if (value == 1L) "" else "s"}"

    val parts = mutableListOf<String>()
    if (hours > 0) parts.add(unit(hours, "hour"))
    parts.add(unit(minutes, "minute"))
    parts.add(unit(remainingSeconds, "second"))
    return parts.joinToString(" ")
}
