package com.devstudent.feature.focustimeanalysis.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.focustimeanalysis.model.Session
import com.devstudent.feature.focustimeanalysis.model.format.TimeFormatter
import com.devstudent.feature.focustimeanalysis.model.sensor.PhonePosture
import com.devstudent.feature.focustimeanalysis.view.components.BarChart
import com.devstudent.feature.focustimeanalysis.view.components.ChartBar
import com.devstudent.feature.focustimeanalysis.view.components.TimerRing
import com.devstudent.feature.focustimeanalysis.view.theme.FocusColors
import com.devstudent.feature.focustimeanalysis.view.theme.FocusEaseOut
import com.devstudent.feature.focustimeanalysis.view.theme.FocusTheme
import com.devstudent.feature.focustimeanalysis.viewmodel.DayHistory
import com.devstudent.feature.focustimeanalysis.viewmodel.HistoryEntry
import com.devstudent.feature.focustimeanalysis.viewmodel.TrackUiState
import com.devstudent.feature.focustimeanalysis.viewmodel.TrackViewModel
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle

@Composable
fun TrackRoute(modifier: Modifier = Modifier) {
    val viewModel: TrackViewModel = viewModel(factory = TrackViewModel.Factory)
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.refresh() }
    LifecycleResumeEffect(viewModel) {
        viewModel.onScreenResumed()
        onPauseOrDispose { viewModel.onScreenPaused() }
    }
    KeepScreenOn(enabled = uiState.posture != null)
    TrackScreen(
        uiState = uiState,
        onStart = viewModel::start,
        onFinish = viewModel::finish,
        onDiscard = viewModel::discard,
        onSeedDemoData = viewModel::seedDemoData,
        modifier = modifier,
    )
}

@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
fun TrackScreen(
    uiState: TrackUiState,
    onStart: (String) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
    onSeedDemoData: () -> Unit,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    var draft by rememberSaveable { mutableStateOf("") }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(start = 24.dp, top = 20.dp, end = 24.dp, bottom = 40.dp),
    ) {
        item(key = "header") {
            Column {
                TrackHeader(uiState)
                Spacer(Modifier.height(24.dp))
                TimerBlock(uiState)
                Spacer(Modifier.height(28.dp))
            }
        }
        item(key = "session") {
            SessionPanel(
                uiState = uiState,
                draft = draft,
                onDraftChange = { draft = it },
                onStart = { title ->
                    onStart(title)
                    draft = ""
                },
                onFinish = onFinish,
                onDiscard = onDiscard,
            )
        }
        if (uiState.demoEnabled) {
            item(key = "demo") { DemoDataAction(onSeed = onSeedDemoData) }
        }
        item(key = "recent") { RecentHeader(uiState) }
        uiState.history.forEachIndexed { index, day ->
            item(key = "day-${day.date}") {
                DayHeader(day = day, today = uiState.today, showDivider = index > 0)
            }
            items(items = day.entries, key = { entry -> "${day.date}-${entry.session.id}" }) { entry ->
                HistoryRow(entry)
            }
        }
        item(key = "week") {
            Column {
                Spacer(Modifier.height(36.dp))
                WeekSection(uiState)
            }
        }
    }
}

@Composable
private fun TrackHeader(uiState: TrackUiState) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "FOCUS TRACKING",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.8.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = FocusColors.Muted,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = TimeFormatter.dateShort(uiState.today),
                style = MaterialTheme.typography.labelMedium,
                color = FocusColors.Muted,
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Today",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.8).sp,
            ),
            color = FocusColors.Ink,
        )
    }
}

@Composable
private fun TimerBlock(uiState: TrackUiState) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        TimerRing(
            elapsed = uiState.elapsed,
            caption = when {
                uiState.running == null -> "ready"
                uiState.posture == PhonePosture.FACE_DOWN -> "focus mode"
                else -> "in session"
            },
            active = uiState.running != null,
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = todaySummary(uiState),
            style = MaterialTheme.typography.bodyMedium,
            color = FocusColors.Muted,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun SessionPanel(
    uiState: TrackUiState,
    draft: String,
    onDraftChange: (String) -> Unit,
    onStart: (String) -> Unit,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    AnimatedContent(
        targetState = uiState.running,
        modifier = Modifier.animateContentSize(tween(220, easing = FocusEaseOut)),
        transitionSpec = {
            (
                fadeIn(tween(220, easing = FocusEaseOut)) +
                    scaleIn(tween(220, easing = FocusEaseOut), initialScale = 0.98f)
                ) togetherWith fadeOut(tween(140))
        },
        contentKey = { it?.id },
        label = "sessionPanel",
    ) { running ->
        if (running == null) {
            NewSessionForm(draft = draft, onDraftChange = onDraftChange, onStart = onStart)
        } else {
            RunningSession(
                running = running,
                posture = uiState.posture,
                zone = uiState.zone,
                onFinish = onFinish,
                onDiscard = onDiscard,
            )
        }
    }
}

@Composable
private fun NewSessionForm(
    draft: String,
    onDraftChange: (String) -> Unit,
    onStart: (String) -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val canStart = draft.isNotBlank()

    fun submit() {
        if (!canStart) return
        focusManager.clearFocus()
        onStart(draft.trim())
    }

    Column(Modifier.fillMaxWidth()) {
        Text(
            text = "WHAT ARE YOU WORKING ON",
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = FocusColors.Muted,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            BasicTextField(
                value = draft,
                onValueChange = { if (it.length <= 80) onDraftChange(it) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    color = FocusColors.Ink,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(FocusColors.Accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                decorationBox = { innerTextField ->
                    Box(Modifier.padding(vertical = 12.dp)) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Thesis chapter 3",
                                style = MaterialTheme.typography.titleMedium,
                                color = FocusColors.MutedStrong,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            Spacer(Modifier.width(16.dp))
            StartSessionButton(enabled = canStart, onClick = ::submit)
        }
        HorizontalDivider(color = FocusColors.Hairline)
    }
}

@Composable
private fun StartSessionButton(enabled: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 900f),
        label = "startScale",
    )

    Box(
        modifier = Modifier
            .size(56.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(CircleShape)
            .background(if (enabled) FocusColors.Accent else FocusColors.Hairline)
            .clickable(
                enabled = enabled,
                interactionSource = interactionSource,
                indication = ripple(color = FocusColors.OnAccent),
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = "Start session",
            tint = if (enabled) FocusColors.OnAccent else FocusColors.Muted,
            modifier = Modifier.size(30.dp),
        )
    }
}

@Composable
private fun RunningSession(
    running: Session,
    posture: PhonePosture?,
    zone: ZoneId,
    onFinish: () -> Unit,
    onDiscard: () -> Unit,
) {
    var confirmDiscard by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(FocusColors.AccentSoft)
            .padding(20.dp),
    ) {
        Text(
            text = running.title,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
            ),
            color = FocusColors.Ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LiveDot()
            Spacer(Modifier.width(7.dp))
            Text(
                text = "Started at ${TimeFormatter.time(running.start, zone)}",
                style = MaterialTheme.typography.bodySmall,
                color = FocusColors.MutedStrong,
            )
        }
        if (posture != null) {
            PostureStatus(posture = posture, pickups = running.pickups)
        }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            ActionPill(text = "Finish", onClick = onFinish)
            Spacer(Modifier.width(6.dp))
            TextButton(
                onClick = { confirmDiscard = true },
                colors = ButtonDefaults.textButtonColors(contentColor = FocusColors.MutedStrong),
            ) {
                Text("Discard", style = MaterialTheme.typography.labelLarge)
            }
        }
    }

    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            containerColor = FocusColors.Raised,
            titleContentColor = FocusColors.Ink,
            textContentColor = FocusColors.Muted,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Discard this session?") },
            text = { Text("The tracked time will be deleted. Finish the session to keep it.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDiscard = false
                        onDiscard()
                    },
                ) {
                    Text("Discard", color = FocusColors.AccentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) {
                    Text("Keep tracking", color = FocusColors.Muted)
                }
            },
        )
    }
}

@Composable
private fun PostureStatus(posture: PhonePosture, pickups: Int) {
    Column {
        Spacer(Modifier.height(16.dp))
        HorizontalDivider(color = FocusColors.Accent.copy(alpha = 0.16f))
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedContent(
                targetState = posture,
                modifier = Modifier.weight(1f),
                transitionSpec = { fadeIn(tween(220, easing = FocusEaseOut)) togetherWith fadeOut(tween(140)) },
                label = "posture",
            ) { value ->
                Text(
                    text = postureMessage(value),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (value == PhonePosture.PICKED_UP) FocusColors.AccentText else FocusColors.Ink,
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = pickupLabel(pickups),
                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                color = FocusColors.MutedStrong,
            )
        }
    }
}

@Composable
private fun LiveDot() {
    val transition = rememberInfiniteTransition(label = "live")
    val alpha by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "liveAlpha",
    )
    Box(
        Modifier
            .size(7.dp)
            .clip(CircleShape)
            .background(FocusColors.Accent.copy(alpha = alpha)),
    )
}

@Composable
private fun ActionPill(text: String, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "pillScale",
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(50))
            .background(FocusColors.Accent)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = FocusColors.OnAccent),
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = 48.dp)
            .padding(horizontal = 22.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = FocusColors.OnAccent,
        )
    }
}

@Composable
private fun DemoDataAction(onSeed: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }

    TextButton(
        onClick = { confirm = true },
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp),
    ) {
        Text(
            text = "Load 3 months of demo data",
            style = MaterialTheme.typography.labelMedium,
            color = FocusColors.AccentText,
        )
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            containerColor = FocusColors.Raised,
            titleContentColor = FocusColors.Ink,
            textContentColor = FocusColors.Muted,
            shape = RoundedCornerShape(24.dp),
            title = { Text("Load demo data?") },
            text = {
                Text(
                    "This replaces every saved session with three months of generated sessions. " +
                        "The action only exists in debug builds.",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirm = false
                        onSeed()
                    },
                ) {
                    Text("Load", color = FocusColors.AccentText)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) {
                    Text("Cancel", color = FocusColors.Muted)
                }
            },
        )
    }
}

@Composable
private fun WeekSection(uiState: TrackUiState) {
    val locale = LocalConfiguration.current.locales[0]
    val bars = uiState.lastSevenDays.map { day ->
        ChartBar(
            label = day.date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale),
            value = day.duration,
            highlighted = day.date == uiState.today,
        )
    }
    val total = uiState.lastSevenDays.fold(Duration.ZERO) { acc, day -> acc + day.duration }

    SectionHeader(title = "Last 7 days", trailing = "${TimeFormatter.duration(total)} total")
    Spacer(Modifier.height(16.dp))
    if (total.isZero) {
        Text(
            text = "Finish a session and the last seven days will appear here.",
            style = MaterialTheme.typography.bodyMedium,
            color = FocusColors.Muted,
        )
    } else {
        BarChart(bars = bars, modifier = Modifier.fillMaxWidth().height(132.dp))
    }
}

@Composable
private fun RecentHeader(uiState: TrackUiState) {
    Column {
        Spacer(Modifier.height(36.dp))
        SectionHeader(
            title = "Recent",
            trailing = if (uiState.history.isEmpty()) null else "Past 7 days",
        )
        Spacer(Modifier.height(8.dp))
        if (uiState.history.isEmpty()) {
            Text(
                text = "Finish a session and it will show up here, day by day.",
                style = MaterialTheme.typography.bodyMedium,
                color = FocusColors.Muted,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun DayHeader(day: DayHistory, today: LocalDate, showDivider: Boolean) {
    Column {
        if (showDivider) {
            HorizontalDivider(
                color = FocusColors.Hairline,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Row(
            modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = TimeFormatter.dayLabel(day.date, today),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = FocusColors.Ink,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = TimeFormatter.duration(day.total),
                style = MaterialTheme.typography.labelLarge,
                color = FocusColors.Muted,
            )
        }
    }
}

@Composable
private fun HistoryRow(entry: HistoryEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.session.title,
                style = MaterialTheme.typography.bodyLarge,
                color = FocusColors.Ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.session.isRunning) {
                Text(
                    text = "In progress",
                    style = MaterialTheme.typography.labelSmall,
                    color = FocusColors.AccentText,
                )
            } else if (entry.session.pickups > 0) {
                Text(
                    text = pickupLabel(entry.session.pickups),
                    style = MaterialTheme.typography.labelSmall,
                    color = FocusColors.MutedStrong,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text = TimeFormatter.duration(entry.duration),
            style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
            color = FocusColors.Muted,
        )
    }
}

@Preview(name = "History rows", showBackground = true, backgroundColor = 0xFFF4EFE6, widthDp = 360)
@Composable
private fun HistoryRowPreview() {
    val start = Instant.parse("2026-12-14T02:00:00Z")
    FocusTheme {
        Column(Modifier.padding(horizontal = 24.dp)) {
            HistoryRow(
                HistoryEntry(
                    session = Session(1, "PAM final project", start, start.plusSeconds(5_700), pickups = 2),
                    duration = Duration.ofMinutes(95),
                ),
            )
            HistoryRow(
                HistoryEntry(
                    session = Session(2, "Thesis chapter 3", start.plusSeconds(7_200), start.plusSeconds(9_000)),
                    duration = Duration.ofMinutes(30),
                ),
            )
            HistoryRow(
                HistoryEntry(
                    session = Session(3, "Database lab", start.plusSeconds(10_800), null),
                    duration = Duration.ofMinutes(12),
                ),
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, trailing: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = FocusColors.Ink,
        )
        Spacer(Modifier.weight(1f))
        if (trailing != null) {
            Text(
                text = trailing,
                style = MaterialTheme.typography.labelMedium,
                color = FocusColors.Muted,
            )
        }
    }
}

private fun postureMessage(posture: PhonePosture): String = when (posture) {
    PhonePosture.WAITING -> "Put your phone face down"
    PhonePosture.FACE_DOWN -> "Face down, focus mode on"
    PhonePosture.PICKED_UP -> "Picked up. Put it back face down"
}

private fun pickupLabel(pickups: Int): String = when (pickups) {
    0 -> "No pickups"
    1 -> "1 pickup"
    else -> "$pickups pickups"
}

private fun todaySummary(uiState: TrackUiState): String = when {
    uiState.todayCount == 0 -> "Nothing tracked yet today"
    uiState.todayCount == 1 -> "${TimeFormatter.duration(uiState.todayTotal)} today  ·  1 session"
    else -> "${TimeFormatter.duration(uiState.todayTotal)} today  ·  ${uiState.todayCount} sessions"
}
