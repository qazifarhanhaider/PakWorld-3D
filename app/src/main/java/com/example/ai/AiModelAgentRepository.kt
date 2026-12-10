package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.engine3d.MeshAsset
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class AiModelAnalysis(
    val identifiedObject: String,
    val assetType: String,
    val gameCategory: String,
    val estimatedDimensionsMeters: String,
    val recommendedScale: Float,
    val orientationAnalysis: String,
    val placementAndCollision: String,
    val colliderType: String,
    val materialAndTextureAdvice: String,
    val summaryNotes: String
)

class AiModelAgentRepository {
    companion object {
        private const val TAG = "AiModelAgent"
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
        private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
        private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
            "unavailable",
            "overloaded",
            "high demand",
            "resource exhausted",
            "resource_exhausted",
            "quota",
            "rate limit",
            "too many requests",
            "deadline exceeded"
        )
    }

    private val analysisSchema = Schema.obj(
        properties = mapOf(
            "identifiedObject" to Schema.string(
                description = "Specific name/description of what the imported 3D model represents based strictly on observed mesh geometry and preview."
            ),
            "assetType" to Schema.enumeration(
                values = listOf("Building", "Tree", "Vehicle", "Road Object", "Furniture", "Terrain / Map", "Prop / Other"),
                description = "Primary 3D asset classification."
            ),
            "gameCategory" to Schema.string(
                description = "Open-world Pakistan game category (e.g. Pakistani Village Architecture, City Transport, Nature & Foliage, Road Infrastructure)."
            ),
            "estimatedDimensionsMeters" to Schema.string(
                description = "Estimated real-world dimensions in meters based on inspected bounding box."
            ),
            "recommendedScale" to Schema.double(
                description = "Recommended uniform scale multiplier (e.g., 1.0, 0.01 if centimeter export, 2.5 if miniature) to match human-scale meters."
            ),
            "orientationAnalysis" to Schema.string(
                description = "Observed orientation, dominant axis, and up-axis / forward-facing guidance."
            ),
            "placementAndCollision" to Schema.string(
                description = "Recommended placement rules, ground snap behavior, and collision setup."
            ),
            "colliderType" to Schema.enumeration(
                values = listOf("Box Collider", "Cylinder Collider", "Mesh / Walkable", "Pass-through"),
                description = "Optimal physics collider type for this asset."
            ),
            "materialAndTextureAdvice" to Schema.string(
                description = "Evaluation of current materials/textures/UVs and concrete improvements if needed."
            ),
            "summaryNotes" to Schema.string(
                description = "Concise engineering summary referencing actual inspected geometry and visual features without inventing missing geometry."
            )
        )
    )

    private val agentInstruction = content {
        text(
            "You are the AI 3D Model Inspector Agent inside PakWorld 3D (Pakistan Open World 3D Game Builder). " +
                "Inspect the imported 3D model using ONLY its actual parsed geometry telemetry (bounding box, vertex/triangle counts, node/material names, normals/UVs) " +
                "and the rendered 3D preview image if supplied. " +
                "CRITICAL RULE: Never invent or hallucinate missing geometry, unseen rooms, or missing textures. " +
                "Provide practical game-engine placement, scale-to-meters calibration, orientation, collider, and material guidance."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = analysisSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = agentInstruction
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = agentInstruction
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun analyzeModel(
        asset: MeshAsset,
        previewBitmap: Bitmap?
    ): AiModelAnalysis {
        val telemetry = asset.buildInspectionSummary()
        val promptContent = content {
            if (previewBitmap != null) {
                image(previewBitmap)
            }
            text(
                "Inspect this imported 3D model and return structured JSON classification, dimensions, orientation, collider, and material advice.\n\n" +
                    "ACTUAL MODEL GEOMETRY TELEMETRY:\n$telemetry"
            )
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(promptContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI Model Agent returned an empty response.")
        }

        val obj = JSONObject(jsonText)
        val scale = obj.optDouble("recommendedScale", 1.0).toFloat().coerceIn(0.001f, 100f)
        return AiModelAnalysis(
            identifiedObject = obj.optString("identifiedObject", asset.name),
            assetType = obj.optString("assetType", "Prop / Other"),
            gameCategory = obj.optString("gameCategory", "Open World Prop"),
            estimatedDimensionsMeters = obj.optString(
                "estimatedDimensionsMeters",
                "%.2fm x %.2fm x %.2fm".format(asset.width, asset.height, asset.depth)
            ),
            recommendedScale = scale,
            orientationAnalysis = obj.optString("orientationAnalysis", "Y-up standard alignment."),
            placementAndCollision = obj.optString("placementAndCollision", "Snap bottom bounds to terrain floor."),
            colliderType = obj.optString("colliderType", "Box Collider"),
            materialAndTextureAdvice = obj.optString("materialAndTextureAdvice", "Materials loaded from source file."),
            summaryNotes = obj.optString("summaryNotes", "Ready for placement in PakWorld 3D.")
        )
    }
}
