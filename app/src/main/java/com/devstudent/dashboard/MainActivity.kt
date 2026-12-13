package com.devstudent.dashboard

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val DASHBOARD_ROUTE = "dashboard"

private object DashboardColors {
    val Paper = Color(0xFFF4EFE6)
    val Raised = Color(0xFFFBF7F0)
    val Ink = Color(0xFF1A1712)
    val Muted = Color(0xFF6E6659)
    val Hairline = Color(0xFFE1D8C9)
    val Accent = Color(0xFFBF4527)
    val AccentText = Color(0xFF9C361D)
    val AccentSoft = Color(0x14BF4527)
}

private val DashboardEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private val GeistFamily = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
    Font(R.font.geist_bold, FontWeight.Bold),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        setContent {
            MaterialTheme {
                DevStudentApp()
            }
        }
    }
}

/** Navigation graph: the dashboard plus one destination per registered feature. */
@Composable
fun DevStudentApp() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = DASHBOARD_ROUTE) {
        composable(DASHBOARD_ROUTE) {
            DashboardScreen(onOpen = { navController.navigate(it.route) })
        }
        features.forEach { feature ->
            composable(feature.route) {
                FeaturePage(feature = feature, onBack = { navController.popBackStack() })
            }
        }
    }
}

@Composable
fun DashboardScreen(onOpen: (Feature) -> Unit) {
    Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DashboardColors.Paper)
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(28.dp))
            DashboardHeader()
            Spacer(Modifier.height(32.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "FEATURES",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = GeistFamily,
                        letterSpacing = 1.8.sp,
                        fontWeight = FontWeight.Medium,
                    ),
                    color = DashboardColors.Muted,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "Tap to open",
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = GeistFamily),
                    color = DashboardColors.Muted,
                )
            }
            Spacer(Modifier.height(14.dp))
            features.forEachIndexed { index, feature ->
                FeatureRow(
                    feature = feature,
                    index = index,
                    onClick = { onOpen(feature) },
                )
                if (index < features.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(
                text = "Jetpack Compose · MVVM · Material 3",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = GeistFamily),
                color = DashboardColors.Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun DashboardHeader() {
    Column {
        Text(
            text = "FOR CS AND IT STUDENTS",
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GeistFamily,
                letterSpacing = 1.8.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = DashboardColors.Muted,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = "DevStudent\nDashboard",
            style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = GeistFamily,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = (-1.5).sp,
            ),
            color = DashboardColors.Ink,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Seven small tools, one per teammate. Pick a feature to open it.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = GeistFamily,
                lineHeight = 22.sp,
            ),
            color = DashboardColors.Muted,
        )
    }
}

@Composable
private fun FeatureRow(feature: Feature, index: Int, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "rowScale",
    )

    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val progress by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(
            durationMillis = 360,
            delayMillis = index * 55,
            easing = DashboardEaseOut,
        ),
        label = "rowEntrance",
    )
    val rise = with(LocalDensity.current) { 14.dp.toPx() }

    val shape = RoundedCornerShape(20.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = progress
                translationY = (1f - progress) * rise
            }
            .clip(shape)
            .background(DashboardColors.Raised)
            .border(1.dp, DashboardColors.Hairline, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = DashboardColors.Accent.copy(alpha = 0.12f)),
                onClick = onClick,
            )
            .semantics(mergeDescendants = true) {
                contentDescription = "Open ${feature.title} by ${feature.owner}"
            }
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "%02d".format(index + 1),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GeistFamily,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = DashboardColors.Muted,
            modifier = Modifier.width(30.dp),
        )
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = feature.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = GeistFamily,
                    fontSize = 16.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = DashboardColors.Ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "by ${feature.owner}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = GeistFamily),
                color = DashboardColors.Muted,
            )
        }
        Spacer(Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(DashboardColors.AccentSoft),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = DashboardColors.AccentText,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturePage(feature: Feature, onBack: () -> Unit) {
    Scaffold(
        containerColor = DashboardColors.Paper,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = feature.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = GeistFamily,
                                fontSize = 16.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = DashboardColors.Ink,
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = DashboardColors.Ink,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DashboardColors.Paper,
                        scrolledContainerColor = DashboardColors.Paper,
                        navigationIconContentColor = DashboardColors.Ink,
                        titleContentColor = DashboardColors.Ink,
                        actionIconContentColor = DashboardColors.Ink,
                    ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(DashboardColors.Hairline),
                )
            }
        },
    ) { padding ->
        feature.content(Modifier.padding(padding))
    }
}
