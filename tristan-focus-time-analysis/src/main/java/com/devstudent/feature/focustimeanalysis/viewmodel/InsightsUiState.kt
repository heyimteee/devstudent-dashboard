package com.devstudent.feature.focustimeanalysis.viewmodel

import com.devstudent.feature.focustimeanalysis.model.analysis.AnalysisPeriod
import com.devstudent.feature.focustimeanalysis.model.analysis.InsightsReport
import java.time.LocalDate

data class InsightsUiState(
    val period: AnalysisPeriod = AnalysisPeriod.WEEK,
    val today: LocalDate = LocalDate.now(),
    val report: InsightsReport? = null,
    val loaded: Boolean = false,
)
