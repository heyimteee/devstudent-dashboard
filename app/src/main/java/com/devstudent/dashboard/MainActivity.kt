package com.devstudent.dashboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

private const val DASHBOARD_ROUTE = "dashboard"

/** Single activity hosting the dashboard and every feature page. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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

/** Home screen with one button per feature. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(onOpen: (Feature) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("DevStudent Dashboard") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(features, key = { it.route }) { feature ->
                Button(onClick = { onOpen(feature) }, modifier = Modifier.fillMaxWidth()) {
                    Text("${feature.title}  ·  ${feature.owner}")
                }
            }
        }
    }
}

/** Wraps a feature with a top bar (title + back) and renders its `<Feature>Main`. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeaturePage(feature: Feature, onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(feature.title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        feature.content(Modifier.padding(padding))
    }
}
