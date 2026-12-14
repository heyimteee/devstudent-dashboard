package com.devstudent.feature.holidaycountdown.view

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.devstudent.feature.holidaycountdown.model.CountryOption
import com.devstudent.feature.holidaycountdown.model.HolidayItem
import com.devstudent.feature.holidaycountdown.model.ShakeSensorManager
import com.devstudent.feature.holidaycountdown.model.SupportedCountries
import com.devstudent.feature.holidaycountdown.viewmodel.HolidayCountdownUiState
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

@Composable
fun HolidayCountdownScreen(
    uiState: HolidayCountdownUiState,
    accelerationFlow: StateFlow<Float>,
    onCountrySelected: (CountryOption) -> Unit,
    onYearSelected: (Int) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    onToggleShowPast: () -> Unit,
    onRefresh: () -> Unit,
    onHolidayClicked: (String) -> Unit,
    onDismissShakeFeedback: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Holiday Countdown Engine",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live public holiday tracker • ${uiState.selectedCountry.name} (${uiState.selectedYear})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onRefresh) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh holidays"
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(SupportedCountries.list, key = { it.code }) { country ->
                    FilterChip(
                        selected = uiState.selectedCountry.code == country.code,
                        onClick = { onCountrySelected(country) },
                        label = { Text("${country.code} •${country.name}") }
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.availableYears.forEach { year ->
                        FilterChip(
                            selected = uiState.selectedYear == year,
                            onClick = { onYearSelected(year) },
                            label = { Text(year.toString()) }
                        )
                    }
                }

                FilterChip(
                    selected = uiState.showPastHolidays,
                    onClick = onToggleShowPast,
                    label = { Text("Show Past") }
                )
            }
        }

        item {
            HeroCountdownCard(
                holiday = uiState.activeHeroHoliday,
                isPinned = uiState.isHeroPinned,
                isNextYearFallback = uiState.isHeroFromNextYear,
                isLoading = uiState.isLoading,
                onViewDetails = { holidayId -> onHolidayClicked(holidayId) }
            )
        }

        item {
            SensorStatusBar(
                accelerationFlow = accelerationFlow,
                isSensorAvailable = uiState.isSensorAvailable,
                shakeFeedbackMessage = uiState.shakeFeedbackMessage,
                onDismissShakeFeedback = onDismissShakeFeedback
            )
        }

        if (uiState.errorMessage != null) {
            item {
                ErrorBannerCard(
                    message = uiState.errorMessage,
                    onRetry = onRefresh
                )
            }
        }

        item {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search holidays by name or date...") },
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )
        }

        item {
            val sectionTitle = if (uiState.showPastHolidays) {
                "All Holidays (${uiState.filteredHolidays.size})"
            } else {
                "Upcoming Holidays (${uiState.filteredHolidays.size})"
            }
            Text(
                text = sectionTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        if (uiState.isLoading && uiState.holidays.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Fetching public holidays...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (uiState.filteredHolidays.isEmpty() && uiState.errorMessage == null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.DateRange,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (uiState.searchQuery.isNotBlank()) {
                                "No holidays match \"${uiState.searchQuery}\"."
                            } else {
                                "No remaining upcoming holidays in ${uiState.selectedYear}."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.filteredHolidays, key = { it.id }) { holiday ->
                HolidayItemRow(
                    holiday = holiday,
                    isPinnedTarget = uiState.pinnedHolidayId == holiday.id,
                    onClick = { onHolidayClicked(holiday.id) }
                )
            }
        }
    }
}

@Composable
private fun HeroCountdownCard(
    holiday: HolidayItem?,
    isPinned: Boolean,
    isNextYearFallback: Boolean,
    isLoading: Boolean,
    onViewDetails: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            val badgeLabel = when {
                isPinned -> "PINNED COUNTDOWN TARGET"
                isNextYearFallback -> "NEXT UPCOMING HOLIDAY (${holiday?.date?.year})"
                else -> "CLOSEST UPCOMING HOLIDAY"
            }

            Text(
                text = badgeLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (holiday == null) {
                Text(
                    text = if (isLoading) "Calculating countdown..." else "No upcoming holiday available",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Select another year or refresh to check public holidays.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            } else {
                Text(
                    text = holiday.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "${holiday.localName} •${holiday.formattedFullDate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = when {
                                holiday.isToday -> "TODAY"
                                holiday.daysRemaining == 1L -> "1 Day"
                                holiday.daysRemaining > 1L -> "${holiday.daysRemaining} Days"
                                else -> holiday.countdownBreakdown
                            },
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = holiday.countdownBreakdown,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Button(
                        onClick = { onViewDetails(holiday.id) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("View Details")
                    }
                }
            }
        }
    }
}

@Composable
private fun SensorStatusBar(
    accelerationFlow: StateFlow<Float>,
    isSensorAvailable: Boolean,
    shakeFeedbackMessage: String?,
    onDismissShakeFeedback: () -> Unit
) {
    val currentAccelerationG by accelerationFlow.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            if (isSensorAvailable) {
                Text(
                    text = "Accelerometer Sensor Active (Shake to Refresh)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = String.format(
                        Locale.US,
                        "Current acceleration: %.2f G (Shake threshold: %.2f G)",
                        currentAccelerationG,
                        ShakeSensorManager.SHAKE_THRESHOLD_G
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Accelerometer sensor unavailable on this device",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (shakeFeedbackMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = shakeFeedbackMessage,
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        TextButton(onClick = onDismissShakeFeedback) {
                            Text("Dismiss")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ErrorBannerCard(
    message: String,
    onRetry: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Unable to load holidays",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            ) {
                Text("Retry")
            }
        }
    }
}