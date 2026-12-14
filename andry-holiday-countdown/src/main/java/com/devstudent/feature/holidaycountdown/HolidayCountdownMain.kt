package com.devstudent.feature.holidaycountdown

import android.content.pm.ApplicationInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.holidaycountdown.model.HolidayCountdownRepository
import com.devstudent.feature.holidaycountdown.model.HolidayRetrofitClient
import com.devstudent.feature.holidaycountdown.model.HolidayRoute
import com.devstudent.feature.holidaycountdown.model.ShakeSensorManager
import com.devstudent.feature.holidaycountdown.view.HolidayCountdownScreen
import com.devstudent.feature.holidaycountdown.view.HolidayDetailScreen
import com.devstudent.feature.holidaycountdown.viewmodel.HolidayCountdownViewModel

@Composable
fun HolidayCountdownMain(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val isDebugBuild = remember(appContext) {
        (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    }

    val repository = remember(isDebugBuild) {
        HolidayCountdownRepository(
            apiService = HolidayRetrofitClient.createApiService(isDebug = isDebugBuild)
        )
    }

    val viewModel: HolidayCountdownViewModel = viewModel(
        factory = remember(repository) { HolidayCountdownViewModel.Factory(repository) }
    )

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val shakeSensorManager = remember(appContext, viewModel) {
        ShakeSensorManager(
            context = appContext,
            onAccelerationUpdated = { gForce -> viewModel.onAccelerationUpdated(gForce) },
            onShakeDetected = { viewModel.onShakeDetected() }
        )
    }

    LaunchedEffect(shakeSensorManager) {
        viewModel.onSensorAvailabilityUpdated(shakeSensorManager.isAvailable)
    }

    // Registers accelerometer only while resumed; stops immediately on ON_PAUSE or disposal
    LifecycleResumeEffect(shakeSensorManager) {
        shakeSensorManager.start()
        onPauseOrDispose {
            shakeSensorManager.stop()
        }
    }

    HolidayCountdownScreen(
        uiState = uiState,
        accelerationFlow = viewModel.currentAccelerationG,
        onCountrySelected = viewModel::onCountrySelected,
        onYearSelected = viewModel::onYearSelected,
        onSearchQueryChanged = viewModel::onSearchQueryChanged,
        onToggleShowPast = viewModel::onToggleShowPastHolidays,
        onRefresh = { viewModel.loadHolidays(triggeredByShake = false) },
        onHolidayClicked = viewModel::onHolidayClicked,
        onDismissShakeFeedback = viewModel::onDismissShakeFeedback,
        modifier = modifier
    )

    // Full-screen Dialog handles Android system Back natively without needing activity-compose
    val detailHoliday = uiState.selectedDetailHoliday
    if (uiState.route is HolidayRoute.Detail && detailHoliday != null) {
        Dialog(
            onDismissRequest = viewModel::onNavigateBack,
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HolidayDetailScreen(
                holiday = detailHoliday,
                isPinned = uiState.pinnedHolidayId == detailHoliday.id,
                onNavigateBack = viewModel::onNavigateBack,
                onTogglePin = { viewModel.onTogglePinHoliday(detailHoliday.id) }
            )
        }
    }
}