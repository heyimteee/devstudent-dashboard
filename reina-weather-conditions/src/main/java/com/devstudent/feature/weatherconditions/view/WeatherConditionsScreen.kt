package com.devstudent.feature.weatherconditions.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devstudent.feature.weatherconditions.viewmodel.RideSafety
import com.devstudent.feature.weatherconditions.viewmodel.WeatherConditionsUiState

@Composable
fun WeatherConditionsScreen(
    uiState: WeatherConditionsUiState,
    modifier: Modifier = Modifier,
    onCityChange: (String) -> Unit = {},
    onCheck: () -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        OutlinedTextField(
            value = uiState.city,
            onValueChange = onCityChange,
            label = { Text("Kota") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = onCheck,
            enabled = !uiState.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Cek Kondisi Perjalanan")
        }

        if (uiState.isLoading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        uiState.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error)
        }

        uiState.advice?.let { advice ->
            val cardColor = when (advice.safety) {
                RideSafety.SAFE -> Color(0xFFC8E6C9)
                RideSafety.CAUTION -> Color(0xFFFFF59D)
                RideSafety.DANGEROUS -> Color(0xFFFFCDD2)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = cardColor),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        advice.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.Black,
                    )
                    Spacer(Modifier.height(8.dp))
                    advice.tips.forEach { Text("• $it", color = Color.Black) }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(uiState.slots, key = { it.time }) { s ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("${s.time}  ${s.tempC}°C  ${s.description}")
                    Text("Hujan ${s.rainChancePercent}% • ${s.windKmh} km/j")
                }
                HorizontalDivider()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeatherConditionsScreenPreview() {
    MaterialTheme {
        WeatherConditionsScreen(uiState = WeatherConditionsUiState())
    }
}