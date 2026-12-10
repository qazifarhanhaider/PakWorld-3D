package com.example.engine3d

enum class SkyPreset(
    val displayName: String,
    val zenithRgb: FloatArray,
    val horizonRgb: FloatArray,
    val sunDir: FloatArray,
    val sunColor: FloatArray,
    val ambientStrength: Float
) {
    LAHORE_GOLDEN_HOUR(
        displayName = "Lahore Golden Hour",
        zenithRgb = floatArrayOf(0.11f, 0.22f, 0.38f),
        horizonRgb = floatArrayOf(0.82f, 0.56f, 0.34f),
        sunDir = floatArrayOf(0.6f, 0.55f, 0.5f),
        sunColor = floatArrayOf(1.0f, 0.86f, 0.65f),
        ambientStrength = 0.42f
    ),
    KARAKORAM_DAY(
        displayName = "Karakoram Crisp Day",
        zenithRgb = floatArrayOf(0.10f, 0.36f, 0.68f),
        horizonRgb = floatArrayOf(0.62f, 0.80f, 0.94f),
        sunDir = floatArrayOf(0.45f, 0.80f, 0.38f),
        sunColor = floatArrayOf(1.0f, 0.98f, 0.93f),
        ambientStrength = 0.48f
    ),
    MARGALLA_DUSK(
        displayName = "Margalla Dusk",
        zenithRgb = floatArrayOf(0.08f, 0.11f, 0.24f),
        horizonRgb = floatArrayOf(0.55f, 0.32f, 0.42f),
        sunDir = floatArrayOf(-0.5f, 0.35f, 0.7f),
        sunColor = floatArrayOf(0.95f, 0.62f, 0.48f),
        ambientStrength = 0.36f
    ),
    KARACHI_NIGHT(
        displayName = "Karachi Starlight",
        zenithRgb = floatArrayOf(0.02f, 0.04f, 0.09f),
        horizonRgb = floatArrayOf(0.07f, 0.13f, 0.22f),
        sunDir = floatArrayOf(0.3f, 0.75f, -0.4f),
        sunColor = floatArrayOf(0.55f, 0.68f, 0.92f),
        ambientStrength = 0.30f
    )
}

enum class CameraMode(val label: String) {
    ORBIT_EDITOR("Orbit Cam"),
    FREE_FLY("Free Cam"),
    THIRD_PERSON_GAME("3rd Person"),
    FIRST_PERSON_GAME("1st Person")
}

enum class TransformTool(val label: String) {
    MOVE("Move"),
    ROTATE("Rotate"),
    SCALE("Scale")
}

enum class AxisLock(val label: String) {
    NONE("Free XZ"),
    X("X Axis"),
    Y("Y Axis"),
    Z("Z Axis")
}

data class CameraState(
    val targetX: Float = 0f,
    val targetY: Float = 1.5f,
    val targetZ: Float = 0f,
    val yawDeg: Float = 38f,
    val pitchDeg: Float = 26f,
    val distance: Float = 26f,
    val fovDeg: Float = 54f
)

data class PlayerState(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 14f,
    val yawDeg: Float = 180f,
    val pitchDeg: Float = 14f,
    val velocityY: Float = 0f
)

data class RenderObjectInstance(
    val id: String,
    val modelId: String,
    val label: String,
    val posX: Float = 0f,
    val posY: Float = 0f,
    val posZ: Float = 0f,
    val rotX: Float = 0f,
    val rotY: Float = 0f,
    val rotZ: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val scaleZ: Float = 1f,
    val colliderType: String = "Box Collider"
)
