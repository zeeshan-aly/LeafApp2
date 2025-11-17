package com.example.leefapp2.ui.screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.leefapp2.ui.navigation.NavigationRoutes
import com.example.leefapp2.viewmodel.LeafUiState
import com.example.leefapp2.viewmodel.LeafViewModel
import org.koin.core.context.GlobalContext

@Composable
fun ResultsScreen(
    navController: NavController
) {
    val viewModel: LeafViewModel = remember { GlobalContext.get().get<LeafViewModel>() }
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    Log.d("ResultsScreen", "🌀 Collected uiState: $uiState")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when (uiState) {
            is LeafUiState.Loading -> {
                Log.d("ResultsScreen", "⌛ State: Loading")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            is LeafUiState.Success -> {
                val state = uiState as LeafUiState.Success
                Log.d("ResultsScreen", "✅ State: Success")
                Log.d("ResultsScreen", "📸 Image size: ${state.image.width}x${state.image.height}")
                Log.d("ResultsScreen", "📊 Prediction label: ${state.prediction.label}")
                Log.d("ResultsScreen", "📈 Confidence: ${state.prediction.confidence}")
                Log.d("ResultsScreen", "📋 All Probabilities: ${state.prediction.allProbabilities}")

                Card(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        bitmap = state.image.asImageBitmap(),
                        contentDescription = "Captured leaf",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    )
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Prediction Results",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Most Likely:", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = state.prediction.label,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Confidence: ${String.format("%.1f", state.prediction.confidence * 100)}%",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }

                        Text(
                            text = "All Probabilities:",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 8.dp)
                        )

                        state.prediction.allProbabilities.forEach { (label, probability) ->
                            Log.d("ResultsScreen", "🔹 $label: ${String.format("%.1f", probability * 100)}%")
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${String.format("%.1f", probability * 100)}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
            is LeafUiState.Error -> {
                Log.e("ResultsScreen", "❌ State: Error - ${(uiState as LeafUiState.Error).message}")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Error",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = (uiState as LeafUiState.Error).message,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            LeafUiState.Idle -> {
                Log.d("ResultsScreen", "🛑 State: Idle")
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No image selected")
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    Log.d("ResultsScreen", "🔄 Resetting and navigating to HOME")
                    viewModel.resetState()
                    navController.navigate(NavigationRoutes.HOME) {
                        popUpTo(NavigationRoutes.HOME) { inclusive = true }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Try Another Leaf")
            }

            Button(
                onClick = {
                    Log.d("ResultsScreen", "📸 Retaking photo")
                    viewModel.resetState()
                    navController.navigate(NavigationRoutes.CAMERA)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Take New Photo")
            }
        }
    }
}
