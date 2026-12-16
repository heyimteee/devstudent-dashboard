package com.devstudent.feature.weatherconditions.view

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devstudent.feature.weatherconditions.model.WeatherSlot
import com.devstudent.feature.weatherconditions.viewmodel.CommuteAdvice
import com.devstudent.feature.weatherconditions.viewmodel.RideSafety
import com.devstudent.feature.weatherconditions.viewmodel.WeatherConditionsUiState

private val PopularCities = listOf("Malang", "Surabaya", "Jakarta", "Bandung", "Yogyakarta")

// --- Color Palette matching reference image ---
private val BgCanvasColor = Color(0xFFFAF5EF)
private val HeaderBgColor = Color(0xFF332219)
private val TextPrimaryColor = Color(0xFF2B1D16)
private val TextSecondaryColor = Color(0xFF7A685A)
private val CardInputBgColor = Color(0xFFEFE5DA)
private val AccentRustColor = Color(0xFF8B3A24)
private val LineTimelineColor = Color(0xFFE4D6C8)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WeatherConditionsScreen(
    uiState: WeatherConditionsUiState,
    modifier: Modifier = Modifier,
    onCityChange: (String) -> Unit = {},
    onCheck: () -> Unit = {},
) {
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BgCanvasColor)
    ) {
        // --- Dark Header Banner ---
        HeaderBanner()

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            // --- Lokasi Perjalanan Section ---
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Lokasi Perjalanan",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryColor
                    )

                    // Input Box with accessibility label
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(CardInputBgColor)
                            .padding(horizontal = 14.dp)
                            .semantics { contentDescription = "City name" },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = AccentRustColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (uiState.city.isEmpty()) {
                                Text(
                                    text = "Masukkan nama kota...",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                    color = TextPrimaryColor.copy(alpha = 0.6f)
                                )
                            }
                            BasicTextField(
                                value = uiState.city,
                                onValueChange = onCityChange,
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimaryColor
                                ),
                                cursorBrush = SolidColor(TextPrimaryColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    focusManager.clearFocus()
                                    onCheck()
                                }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (uiState.city.isNotEmpty()) {
                            IconButton(
                                onClick = { onCityChange("") },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Hapus",
                                    tint = TextSecondaryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Popular Cities Chips with 48dp min height
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PopularCities.forEach { city ->
                            val isSelected = uiState.city.equals(city, ignoreCase = true)
                            val chipBg by animateColorAsState(
                                targetValue = if (isSelected) HeaderBgColor else Color.Transparent,
                                label = "chipBg"
                            )
                            val chipTextClr by animateColorAsState(
                                targetValue = if (isSelected) Color.White else TextSecondaryColor,
                                label = "chipText"
                            )

                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(chipBg)
                                    .clickable {
                                        onCityChange(city)
                                        onCheck()
                                    }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = city,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = chipTextClr
                                )
                            }
                        }
                    }

                    // Cek Kondisi Button with Arrow Icon
                    Button(
                        onClick = {
                            focusManager.clearFocus()
                            onCheck()
                        },
                        enabled = !uiState.isLoading,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HeaderBgColor
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Cek Kondisi Perjalanan",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = HeaderBgColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // --- Loading Indicator ---
            if (uiState.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = HeaderBgColor,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "Memuat data cuaca...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = TextSecondaryColor
                            )
                        }
                    }
                }
            }

            // --- Error Banner ---
            uiState.errorMessage?.let { errorMsg ->
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFFFCE6E6)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFB71C1C),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = Color(0xFFB71C1C),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // --- Advice Hero Banner ---
            uiState.advice?.let { advice ->
                item {
                    AdviceCard(
                        advice = advice,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // --- Hourly Forecast Title ---
            if (uiState.slots.isNotEmpty()) {
                item {
                    Text(
                        text = "Prakiraan 12 Jam Ke Depan",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp),
                        fontWeight = FontWeight.Bold,
                        color = TextPrimaryColor,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp)
                    )
                }

                // --- Timeline Weather Items ---
                itemsIndexed(
                    items = uiState.slots,
                    key = { _, slot -> slot.time }
                ) { index, slot ->
                    TimelineWeatherRow(
                        index = index,
                        totalCount = uiState.slots.size,
                        slot = slot,
                        modifier = Modifier
                            .animateItem()
                            .padding(horizontal = 20.dp)
                    )
                }
            }

            // --- Empty Initial State ---
            if (uiState.slots.isEmpty() && !uiState.isLoading && uiState.errorMessage == null) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        color = CardInputBgColor.copy(alpha = 0.5f)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CardInputBgColor,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        tint = AccentRustColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "Siap untuk Berangkat?",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                fontWeight = FontWeight.Bold,
                                color = TextPrimaryColor,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Pilih kota atau masukkan nama kota untuk melihat rekomendasi keselamatan berkendara motor.",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = TextSecondaryColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}

// --- Dark Header with Wave Lines ---
@Composable
private fun HeaderBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(HeaderBgColor)
            .heightIn(min = 100.dp, max = 150.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val strokeWidth = 1.2.dp.toPx()
            val waveColor = Color(0xFF4D372A).copy(alpha = 0.5f)

            for (i in 0..14) {
                val offset = i * 12.dp.toPx()
                val path = Path().apply {
                    moveTo(width * 0.35f + offset, 0f)
                    cubicTo(
                        width * 0.55f + offset, height * 0.3f,
                        width * 0.45f + offset, height * 0.7f,
                        width * 0.85f + offset, height
                    )
                }
                drawPath(
                    path = path,
                    color = waveColor,
                    style = Stroke(width = strokeWidth)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .align(Alignment.BottomStart)
        ) {
            Text(
                text = "PERJALANAN & CUACA",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 1.2.sp,
                    fontSize = 11.sp
                ),
                fontWeight = FontWeight.Bold,
                color = Color(0xFFC7A792)
            )
        }
    }
}

// --- Advice / Warning Banner Card ---
@Composable
private fun AdviceCard(
    advice: CommuteAdvice,
    modifier: Modifier = Modifier
) {
    val style = when (advice.safety) {
        RideSafety.SAFE -> SafetyStyle(
            backgroundColor = Color(0xFFE7F3E8),
            textColor = Color(0xFF1B5E20),
            icon = Icons.Default.Info,
            label = "AMAN"
        )
        RideSafety.CAUTION -> SafetyStyle(
            backgroundColor = Color(0xFFFBEBD9),
            textColor = Color(0xFF8C4A21),
            icon = Icons.Default.Warning,
            label = "PERINGATAN"
        )
        RideSafety.DANGEROUS -> SafetyStyle(
            backgroundColor = Color(0xFFFCE6E6),
            textColor = Color(0xFFB71C1C),
            icon = Icons.Default.Warning,
            label = "BAHAYA"
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = style.backgroundColor
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = style.icon,
                        contentDescription = null,
                        tint = style.textColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = advice.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                        fontWeight = FontWeight.Bold,
                        color = style.textColor
                    )
                }

                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        letterSpacing = 0.8.sp
                    ),
                    fontWeight = FontWeight.ExtraBold,
                    color = style.textColor
                )
            }

            advice.tips.forEach { tip ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = style.textColor,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tip,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = style.textColor.copy(alpha = 0.9f)
                    )
                }
            }
        }
    }
}

// --- Timeline Weather Row ---
@Composable
private fun TimelineWeatherRow(
    index: Int,
    totalCount: Int,
    slot: WeatherSlot,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // --- Timeline Line & Node ---
        Box(
            modifier = Modifier
                .width(28.dp)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Vertical connecting line
            Canvas(modifier = Modifier.fillMaxSize()) {
                val startY = if (index == 0) size.height / 2f else 0f
                val endY = if (index == totalCount - 1) size.height / 2f else size.height
                drawLine(
                    color = LineTimelineColor,
                    start = androidx.compose.ui.geometry.Offset(size.width / 2f, startY),
                    end = androidx.compose.ui.geometry.Offset(size.width / 2f, endY),
                    strokeWidth = 1.5.dp.toPx()
                )
            }

            // Circle Node
            if (index == 0) {
                // Solid node for first item
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(AccentRustColor)
                )
            } else {
                // Hollow node for remaining items
                Canvas(modifier = Modifier.size(9.dp)) {
                    drawCircle(
                        color = AccentRustColor,
                        radius = size.minDimension / 2f,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
            }
        }

        Spacer(Modifier.width(4.dp))

        // Time Text with scale-safe widthIn
        Text(
            text = slot.time,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
            fontWeight = FontWeight.Bold,
            color = AccentRustColor,
            modifier = Modifier.widthIn(min = 46.dp)
        )

        Spacer(Modifier.width(8.dp))

        // Weather Cloud Icon Graphic
        WeatherConditionGraphic(
            isThunderstorm = slot.isThunderstorm,
            rainPercent = slot.rainChancePercent,
            modifier = Modifier.size(26.dp)
        )

        Spacer(Modifier.width(12.dp))

        // Temp & Description
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${slot.tempC}°C",
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                fontWeight = FontWeight.Bold,
                color = TextPrimaryColor
            )
            Text(
                text = slot.description,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = TextSecondaryColor
            )
        }

        // Metrics (Rain & Wind with threshold emphasis)
        val rainColor = if (slot.rainChancePercent >= 50) AccentRustColor else TextSecondaryColor
        val windColor = if (slot.windKmh >= 30) AccentRustColor else TextSecondaryColor

        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "💧 ${slot.rainChancePercent}%",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                fontWeight = if (slot.rainChancePercent >= 50) FontWeight.Bold else FontWeight.Normal,
                color = rainColor
            )
            Text(
                text = "💨 ${slot.windKmh} km/j",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                fontWeight = if (slot.windKmh >= 30) FontWeight.Bold else FontWeight.Normal,
                color = windColor
            )
        }
    }
}

// --- Weather Condition Canvas Graphic ---
@Composable
private fun WeatherConditionGraphic(
    isThunderstorm: Boolean,
    rainPercent: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val cloudColor = AccentRustColor.copy(alpha = 0.85f)
        val cloudPath = Path().apply {
            moveTo(w * 0.25f, h * 0.6f)
            cubicTo(w * 0.1f, h * 0.6f, w * 0.1f, h * 0.35f, w * 0.3f, h * 0.35f)
            cubicTo(w * 0.35f, h * 0.15f, w * 0.65f, h * 0.15f, w * 0.7f, h * 0.35f)
            cubicTo(w * 0.9f, h * 0.35f, w * 0.9f, h * 0.6f, w * 0.75f, h * 0.6f)
            close()
        }
        drawPath(
            path = cloudPath,
            color = cloudColor,
            style = Stroke(width = 1.5.dp.toPx())
        )

        if (rainPercent > 20 || isThunderstorm) {
            val dropColor = AccentRustColor
            drawLine(
                color = dropColor,
                start = androidx.compose.ui.geometry.Offset(w * 0.35f, h * 0.7f),
                end = androidx.compose.ui.geometry.Offset(w * 0.3f, h * 0.85f),
                strokeWidth = 1.3.dp.toPx()
            )
            drawLine(
                color = dropColor,
                start = androidx.compose.ui.geometry.Offset(w * 0.55f, h * 0.7f),
                end = androidx.compose.ui.geometry.Offset(w * 0.5f, h * 0.85f),
                strokeWidth = 1.3.dp.toPx()
            )
            if (rainPercent >= 50 || isThunderstorm) {
                drawLine(
                    color = dropColor,
                    start = androidx.compose.ui.geometry.Offset(w * 0.75f, h * 0.7f),
                    end = androidx.compose.ui.geometry.Offset(w * 0.7f, h * 0.85f),
                    strokeWidth = 1.3.dp.toPx()
                )
            }
        }
    }
}

private data class SafetyStyle(
    val backgroundColor: Color,
    val textColor: Color,
    val icon: ImageVector,
    val label: String,
)

@Preview(name = "Empty State", showBackground = true)
@Composable
private fun WeatherConditionsScreenEmptyPreview() {
    MaterialTheme {
        WeatherConditionsScreen(
            uiState = WeatherConditionsUiState(
                city = "Surabaya",
                slots = emptyList()
            )
        )
    }
}

@Preview(name = "Loading State", showBackground = true)
@Composable
private fun WeatherConditionsScreenLoadingPreview() {
    MaterialTheme {
        WeatherConditionsScreen(
            uiState = WeatherConditionsUiState(
                city = "Surabaya",
                isLoading = true
            )
        )
    }
}

@Preview(name = "Error State", showBackground = true)
@Composable
private fun WeatherConditionsScreenErrorPreview() {
    MaterialTheme {
        WeatherConditionsScreen(
            uiState = WeatherConditionsUiState(
                city = "UnknownCity",
                errorMessage = "Kota \"UnknownCity\" tidak ditemukan"
            )
        )
    }
}

@Preview(name = "Result State", showBackground = true)
@Composable
private fun WeatherConditionsScreenResultPreview() {
    MaterialTheme {
        WeatherConditionsScreen(
            uiState = WeatherConditionsUiState(
                city = "Surabaya",
                advice = CommuteAdvice(
                    safety = RideSafety.CAUTION,
                    title = "Hati-hati di jalan",
                    tips = listOf(
                        "Hujan kemungkinan besar (100%), bawa jas hujan dan lindungi laptop.",
                        "Angin cukup kencang (35 km/jam), kurangi kecepatan."
                    )
                ),
                slots = listOf(
                    WeatherSlot("06:00", 33, "Light rain", 20, 7, false),
                    WeatherSlot("09:00", 31, "Light rain", 100, 9, false),
                    WeatherSlot("12:00", 28, "Moderate rain", 100, 6, false),
                    WeatherSlot("15:00", 28, "Moderate rain", 100, 5, false)
                )
            )
        )
    }
}
