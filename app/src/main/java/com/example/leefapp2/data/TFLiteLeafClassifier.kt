package com.example.leefapp2.data

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.DataType
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.support.image.ImageProcessor
import org.tensorflow.lite.support.image.TensorImage
import org.tensorflow.lite.support.image.ops.ResizeOp
import org.tensorflow.lite.support.common.ops.NormalizeOp
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

interface LeafClassifier {
    fun classify(bitmap: Bitmap): String
    fun close()
}

class TFLiteLeafClassifier(private val context: Context) : LeafClassifier {

    private var interpreter: Interpreter? = null
    private val inputSize = 224
    private val numChannels = 3

    private val imageProcessor = ImageProcessor.Builder()
        .add(ResizeOp(inputSize, inputSize, ResizeOp.ResizeMethod.BILINEAR))
        .add(NormalizeOp(0f, 255f))
        .build()

    private val labels = listOf(
        "Cassava Bacterial Blight",
        "Cassava Brown Streak Disease",
        "Cassava Green Mottle",
        "Cassava Mosaic Disease",
        "Healthy",
        "Unknown"  // Added Unknown class to match model output size
    )

    init {
        Log.d("LeafClassifier", "Initializing TFLiteLeafClassifier")
        loadModel()
    }

    private fun loadModel() {
        try {
            Log.d("LeafClassifier", "Starting model loading process")
            
            // Check if model exists in assets
            val modelExists = try {
                context.assets.open("cassava_model.tflite").use { true }
            } catch (e: Exception) {
                Log.e("LeafClassifier", "Model not found in assets", e)
                false
            }
            
            if (!modelExists) {
                Log.e("LeafClassifier", "Model file not found in assets")
                return
            }
            
            val modelFile = File(context.filesDir, "cassava_model.tflite")
            Log.d("LeafClassifier", "Model file path: ${modelFile.absolutePath}")
            
            // Copy model from assets if it doesn't exist in files directory
            if (!modelFile.exists()) {
                Log.d("LeafClassifier", "Copying model from assets to files directory")
                context.assets.open("cassava_model.tflite").use { input ->
                    FileOutputStream(modelFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Log.d("LeafClassifier", "Model copied successfully")
            } else {
                Log.d("LeafClassifier", "Model already exists in files directory")
            }
            
            // Verify model file exists and has content
            if (!modelFile.exists() || modelFile.length() == 0L) {
                Log.e("LeafClassifier", "Model file is missing or empty")
                return
            }
            
            Log.d("LeafClassifier", "Model file size: ${modelFile.length()} bytes")
            
            // Create interpreter options
            val options = Interpreter.Options().apply {
                setNumThreads(4)
                setAllowFp16PrecisionForFp32(true)
            }
            
            // Create interpreter
            interpreter = Interpreter(modelFile, options)
            
            if (interpreter == null) {
                Log.e("LeafClassifier", "Failed to create interpreter")
                return
            }
            
            // Log tensor details
            val inputTensor = interpreter?.getInputTensor(0)
            val outputTensor = interpreter?.getOutputTensor(0)
            
            Log.d("LeafClassifier", "Model loaded successfully")
            Log.d("LeafClassifier", "Input tensor shape: ${inputTensor?.shape()?.contentToString()}")
            Log.d("LeafClassifier", "Output tensor shape: ${outputTensor?.shape()?.contentToString()}")
            Log.d("LeafClassifier", "Input tensor type: ${inputTensor?.dataType()}")
            Log.d("LeafClassifier", "Output tensor type: ${outputTensor?.dataType()}")
            
        } catch (e: Exception) {
            Log.e("LeafClassifier", "Error loading model", e)
            interpreter = null
        }
    }

    override fun classify(bitmap: Bitmap): String {
        if (interpreter == null) {
            Log.e("LeafClassifier", "Interpreter is null, attempting to reload model")
            loadModel()
            if (interpreter == null) {
                return "Model not loaded"
            }
        }

        try {
            Log.d("LeafClassifier", "Starting classification process")
            
            // Create a resized bitmap
            val resizedBitmap = Bitmap.createScaledBitmap(bitmap, inputSize, inputSize, true)
            Log.d("LeafClassifier", "Resized bitmap to ${resizedBitmap.width}x${resizedBitmap.height}")
            
            // Create input buffer with exact size (224x224x3 = 150528 bytes)
            val inputBuffer = ByteBuffer.allocateDirect(inputSize * inputSize * numChannels)
            inputBuffer.order(ByteOrder.nativeOrder())
            
            // Convert bitmap to byte buffer
            val pixels = IntArray(inputSize * inputSize)
            resizedBitmap.getPixels(pixels, 0, inputSize, 0, 0, inputSize, inputSize)
            
            for (pixel in pixels) {
                // Extract RGB values
                val r = (pixel shr 16 and 0xFF)
                val g = (pixel shr 8 and 0xFF)
                val b = (pixel and 0xFF)
                
                // Add to buffer
                inputBuffer.put(r.toByte())
                inputBuffer.put(g.toByte())
                inputBuffer.put(b.toByte())
            }
            inputBuffer.rewind()
            
            Log.d("LeafClassifier", "Input buffer size: ${inputBuffer.capacity()} bytes")
            
            // Create output buffer for classification (6 classes)
            val outputBuffer = Array(1) { ByteArray(6) }
            
            // Run inference
            interpreter?.let { interpreter ->
                Log.d("LeafClassifier", "Running inference")
                interpreter.run(inputBuffer, outputBuffer)
                Log.d("LeafClassifier", "Inference completed")
                
                // Convert byte output to confidence values
                val confidences = outputBuffer[0].map { it.toInt() and 0xFF }
                Log.d("LeafClassifier", "Raw confidences: ${confidences.joinToString()}")
                
                // Calculate probabilities for all classes
                val totalConfidence = confidences.sum().toFloat()
                val probabilities = confidences.mapIndexed { index, confidence ->
                    val label = if (index < labels.size) labels[index] else "Unknown"
                    label to (confidence.toFloat() / totalConfidence)
                }
                
                val maxIdx = confidences.indices.maxByOrNull { confidences[it] } ?: -1
                val maxConfidence = confidences[maxIdx] / totalConfidence
                
                Log.d("LeafClassifier", "Max confidence index: $maxIdx, value: $maxConfidence")
                
                // Format the result with all probabilities
                val result = StringBuilder()
                val predictedLabel = if (maxIdx < labels.size) labels[maxIdx] else "Unknown"
                result.append("$predictedLabel (Confidence: ${String.format("%.2f", maxConfidence)})")
                result.append("\nAll probabilities:")
                probabilities.forEach { (label, prob) ->
                    result.append("\n$label: ${String.format("%.2f", prob * 100)}%")
                }
                
                return result.toString()
            } ?: return "Interpreter is null"
            
        } catch (e: Exception) {
            Log.e("LeafClassifier", "Error during inference", e)
            return "Error during classification: ${e.message}"
        }
    }

    override fun close() {
        try {
            interpreter?.close()
            interpreter = null
            Log.d("LeafClassifier", "Classifier closed successfully")
        } catch (e: Exception) {
            Log.e("LeafClassifier", "Error closing interpreter", e)
        }
    }
}
