package com.devstudent.feature.focustimeanalysis.view

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devstudent.feature.focustimeanalysis.view.theme.FocusColors
import com.devstudent.feature.focustimeanalysis.view.theme.FocusEaseOut

enum class FocusTab(val label: String) {
    TRACK("Track"),
    INSIGHTS("Insights"),
}

@Composable
fun FocusTimeAnalysisScreen(modifier: Modifier = Modifier) {
    var selectedIndex by rememberSaveable { mutableIntStateOf(0) }
    val selected = FocusTab.entries[selectedIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(FocusColors.Paper),
    ) {
        FocusTabRow(selected = selected, onSelect = { selectedIndex = it.ordinal })
        AnimatedContent(
            targetState = selected,
            modifier = Modifier.weight(1f),
            transitionSpec = {
                (
                    fadeIn(tween(220, easing = FocusEaseOut)) +
                        slideInVertically(tween(220, easing = FocusEaseOut)) { height -> height / 30 }
                    ) togetherWith fadeOut(tween(140))
            },
            label = "tabContent",
        ) { tab ->
            when (tab) {
                FocusTab.TRACK -> TrackRoute(Modifier.fillMaxSize())
                FocusTab.INSIGHTS -> InsightsRoute(
                    modifier = Modifier.fillMaxSize(),
                    onOpenTrack = { selectedIndex = FocusTab.TRACK.ordinal },
                )
            }
        }
    }
}

@Composable
private fun FocusTabRow(selected: FocusTab, onSelect: (FocusTab) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            FocusTab.entries.forEach { tab ->
                FocusTabItem(
                    label = tab.label,
                    selected = tab == selected,
                    onClick = { onSelect(tab) },
                )
            }
        }
        HorizontalDivider(color = FocusColors.Hairline)
    }
}

@Composable
private fun FocusTabItem(label: String, selected: Boolean, onClick: () -> Unit) {
    val color by animateColorAsState(
        targetValue = if (selected) FocusColors.Ink else FocusColors.Muted,
        animationSpec = tween(180),
        label = "tabColor",
    )
    val barAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(180),
        label = "tabBar",
    )

    Column(
        modifier = Modifier
            .width(IntrinsicSize.Max)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(top = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.sp,
            ),
            color = color,
        )
        Spacer(Modifier.height(12.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .alpha(barAlpha)
                .background(FocusColors.Accent),
        )
    }
}
