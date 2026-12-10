package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_projects")
data class GameProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val activeMapId: String,
    val skyPresetName: String,
    val fogDensity: Float,
    val gridSnapEnabled: Boolean,
    val gridSize: Float,
    val playerSpawnX: Float,
    val playerSpawnY: Float,
    val playerSpawnZ: Float,
    val playerYawDeg: Float,
    val preferredCameraMode: String,
    val updatedAt: Long
)

@Entity(tableName = "imported_models")
data class ImportedModelEntity(
    @PrimaryKey val id: String,
    val name: String,
    val formatName: String,
    val localSourcePath: String,
    val cachedMeshPath: String,
    val isMapEnvironment: Boolean,
    val vertexCount: Int,
    val triangleCount: Int,
    val width: Float,
    val height: Float,
    val depth: Float,
    val aiAnalyzed: Boolean = false,
    val aiIdentifiedObject: String = "",
    val aiAssetType: String = "",
    val aiGameCategory: String = "",
    val aiOrientationNotes: String = "",
    val aiColliderType: String = "Box Collider",
    val aiRecommendedScale: Float = 1.0f,
    val aiPlacementNotes: String = "",
    val aiMaterialNotes: String = "",
    val aiSummary: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "placed_objects")
data class PlacedObjectEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val modelId: String,
    val label: String,
    val posX: Float,
    val posY: Float,
    val posZ: Float,
    val rotX: Float,
    val rotY: Float,
    val rotZ: Float,
    val scaleX: Float,
    val scaleY: Float,
    val scaleZ: Float,
    val colliderType: String,
    val createdAt: Long = System.currentTimeMillis()
)
