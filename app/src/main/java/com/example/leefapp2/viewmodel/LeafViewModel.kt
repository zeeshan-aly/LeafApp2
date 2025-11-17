package com.example.leefapp2.viewmodel

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.leefapp2.data.LeafClassifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LeafUiState {
    object Idle : LeafUiState()
    object Loading : LeafUiState()
    data class Success(val image: Bitmap, val prediction: PredictionResult) : LeafUiState()
    data class Error(val message: String) : LeafUiState()
}

data class PredictionResult(
    val label: String,
    val confidence: Float,
    val allProbabilities: List<Pair<String, Float>>
)

class LeafViewModel(private val classifier: LeafClassifier) : ViewModel() {

    private val _uiState = MutableStateFlow<LeafUiState>(LeafUiState.Idle)
    val uiState: StateFlow<LeafUiState> = _uiState

    fun classifyLeaf(bitmap: Bitmap, onComplete: (() -> Unit)? = null) {
        Log.d("LeafViewModel", "📸 Starting classification for bitmap: ${bitmap.width}x${bitmap.height}")
        _uiState.value = LeafUiState.Loading

        viewModelScope.launch {
            try {
                Log.d("LeafViewModel", "🧠 Starting classification...")
                val resultText = classifier.classify(bitmap)
                Log.d("LeafViewModel", "✅ Raw model output: \"$resultText\"")

                val (label, conf, allProbs) = extractResult(resultText)
                Log.d("LeafViewModel", "🔍 Parsed result - Label: \"$label\", Confidence: $conf")

                _uiState.value = LeafUiState.Success(
                    image = bitmap,
                    prediction = PredictionResult(
                        label = label,
                        confidence = conf,
                        allProbabilities = allProbs
                    )
                )
                Log.d("LeafViewModel", "✅ Updated UI state with results")

                onComplete?.invoke() // 🔔 Navigate only after this
            } catch (e: Exception) {
                Log.e("LeafViewModel", "❌ Classification failed: ${e.message}", e)
                _uiState.value = LeafUiState.Error("Classification failed: ${e.message}")
            }
        }
    }

    fun resetState() {
        Log.d("LeafViewModel", "🔄 Resetting state to Idle")
        _uiState.value = LeafUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        Log.d("LeafViewModel", "🧹 ViewModel cleared, closing classifier")
        classifier.close()
    }

    private fun extractResult(text: String): Triple<String, Float, List<Pair<String, Float>>> {
        if (text == "Model not loaded") {
            return Triple("Model not loaded", 0f, listOf("Model not loaded" to 0f))
        }

        if (text.startsWith("Error during classification:")) {
            return Triple(text, 0f, listOf(text to 0f))
        }

        try {
            val lines = text.split("\n")
            if (lines.isEmpty()) {
                return Triple("Invalid result format", 0f, listOf("Invalid result format" to 0f))
            }

            // Parse main prediction
            val mainPredictionRegex = Regex("(.+?) \\(Confidence: ([0-9.]+)\\)")
            val mainMatch = mainPredictionRegex.find(lines[0])
            if (mainMatch == null) {
                return Triple("Invalid prediction format", 0f, listOf("Invalid prediction format" to 0f))
            }

            val label = mainMatch.groupValues[1]
            val confidence = mainMatch.groupValues[2].toFloatOrNull() ?: 0f

            // Parse all probabilities
            val probabilities = mutableListOf<Pair<String, Float>>()
            var parsingProbabilities = false

            for (line in lines) {
                if (line == "All probabilities:") {
                    parsingProbabilities = true
                    continue
                }
                if (parsingProbabilities && line.isNotEmpty()) {
                    val parts = line.split(": ")
                    if (parts.size == 2) {
                        val probLabel = parts[0]
                        val probValue = parts[1].removeSuffix("%").toFloatOrNull()?.div(100f) ?: 0f
                        probabilities.add(probLabel to probValue)
                    }
                }
            }

            Log.d("LeafViewModel", "📊 Extracted probabilities: ${probabilities.joinToString { "${it.first}: ${it.second}" }}")
            return Triple(label, confidence, probabilities)
        } catch (e: Exception) {
            Log.e("LeafViewModel", "Error parsing result", e)
            return Triple("Error parsing result", 0f, listOf("Error parsing result" to 0f))
        }
    }
}
