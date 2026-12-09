package com.devstudent.feature.focustimeanalysis

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.devstudent.feature.focustimeanalysis.view.FocusTimeAnalysisScreen
import com.devstudent.feature.focustimeanalysis.view.theme.FocusTheme

@Composable
fun FocusTimeAnalysisMain(modifier: Modifier = Modifier) {
    FocusTheme {
        FocusTimeAnalysisScreen(modifier = modifier)
    }
}
