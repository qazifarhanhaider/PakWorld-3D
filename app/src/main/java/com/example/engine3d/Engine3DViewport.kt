package com.example.engine3d

import android.content.Context
import android.graphics.Bitmap
import android.opengl.GLSurfaceView
import android.view.MotionEvent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import kotlin.math.atan2
import kotlin.math.hypot

class PakGLSurfaceView(
    context: Context,
    val renderer: PakEngineGLRenderer
) : GLSurfaceView(context) {

    var onOrbitDelta: (Float, Float) -> Unit = { _, _ -> }
    var onPanDelta: (Float, Float) -> Unit = { _, _ -> }
    var onZoomScale: (Float) -> Unit = {}
    var onTapScreen: (Float, Float) -> Unit = { _, _ -> }

    private var prevX = 0f
    private var prevY = 0f
    private var downX = 0f
    private var downY = 0f
    private var downTime = 0L
    private var prevPinchDist = 0f
    private var prevMidX = 0f
    private var prevMidY = 0f
    private var wasMultiTouch = false

    init {
        setEGLContextClientVersion(3)
        setEGLConfigChooser(8, 8, 8, 8, 24, 0)
        setRenderer(renderer)
        renderMode = RENDERMODE_CONTINUOUSLY
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                prevX = event.x
                prevY = event.y
                downX = event.x
                downY = event.y
                downTime = System.currentTimeMillis()
                wasMultiTouch = false
                parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount >= 2) {
                    wasMultiTouch = true
                    prevPinchDist = fingerDist(event)
                    prevMidX = (event.getX(0) + event.getX(1)) * 0.5f
                    prevMidY = (event.getY(0) + event.getY(1)) * 0.5f
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (event.pointerCount >= 2) {
                    wasMultiTouch = true
                    val dist = fingerDist(event)
                    if (prevPinchDist > 10f && dist > 10f) {
                        val scale = dist / prevPinchDist
                        onZoomScale(scale)
                    }
                    val midX = (event.getX(0) + event.getX(1)) * 0.5f
                    val midY = (event.getY(0) + event.getY(1)) * 0.5f
                    val dx = midX - prevMidX
                    val dy = midY - prevMidY
                    onPanDelta(dx, dy)
                    prevPinchDist = dist
                    prevMidX = midX
                    prevMidY = midY
                } else if (!wasMultiTouch) {
                    val dx = event.x - prevX
                    val dy = event.y - prevY
                    onOrbitDelta(dx, dy)
                    prevX = event.x
                    prevY = event.y
                }
            }
            MotionEvent.ACTION_UP -> {
                val moved = hypot(event.x - downX, event.y - downY)
                val dt = System.currentTimeMillis() - downTime
                if (!wasMultiTouch && moved < 18f && dt < 280L) {
                    onTapScreen(event.x, event.y)
                }
                parent?.requestDisallowInterceptTouchEvent(false)
            }
            MotionEvent.ACTION_CANCEL -> {
                parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        return true
    }

    private fun fingerDist(event: MotionEvent): Float {
        val dx = event.getX(0) - event.getX(1)
        val dy = event.getY(0) - event.getY(1)
        return hypot(dx, dy)
    }
}

@Composable
fun Engine3DViewport(
    modifier: Modifier = Modifier,
    isPreviewOnly: Boolean = false,
    activeMapAsset: MeshAsset? = null,
    previewAsset: MeshAsset? = null,
    loadedAssets: Map<String, MeshAsset> = emptyMap(),
    instances: List<RenderObjectInstance> = emptyList(),
    selectedObjectId: String? = null,
    skyPreset: SkyPreset = SkyPreset.LAHORE_GOLDEN_HOUR,
    fogDensity: Float = 0.0045f,
    showGrid: Boolean = true,
    isEditMode: Boolean = true,
    cameraMode: CameraMode = CameraMode.ORBIT_EDITOR,
    cameraState: CameraState = CameraState(),
    playerState: PlayerState = PlayerState(),
    activeTool: TransformTool = TransformTool.MOVE,
    activeAxisLock: AxisLock = AxisLock.NONE,
    onOrbitDelta: (Float, Float) -> Unit = { _, _ -> },
    onPanDelta: (Float, Float) -> Unit = { _, _ -> },
    onZoomScale: (Float) -> Unit = {},
    onObjectTapped: (String?) -> Unit = {},
    onSnapshotRequesterReady: (((Bitmap?) -> Unit) -> Unit) -> Unit = {}
) {
    val renderer = remember(isPreviewOnly) {
        PakEngineGLRenderer(isPreviewOnly = isPreviewOnly)
    }

    LaunchedEffect(activeMapAsset, previewAsset, loadedAssets) {
        activeMapAsset?.let { renderer.registerMeshAsset(it) }
        previewAsset?.let { renderer.registerMeshAsset(it) }
        loadedAssets.values.forEach { renderer.registerMeshAsset(it) }
        renderer.activeMapAsset = activeMapAsset
        renderer.previewModelAsset = previewAsset
    }

    renderer.instances = instances
    renderer.selectedObjectId = selectedObjectId
    renderer.skyPreset = skyPreset
    renderer.fogDensity = fogDensity
    renderer.showGrid = showGrid
    renderer.isEditMode = isEditMode
    renderer.cameraMode = cameraMode
    renderer.cameraState = cameraState
    renderer.playerState = playerState
    renderer.activeTransformTool = activeTool
    renderer.activeAxisLock = activeAxisLock

    LaunchedEffect(renderer) {
        onSnapshotRequesterReady { cb ->
            renderer.requestSnapshot(cb)
        }
    }

    var surfaceViewRef: PakGLSurfaceView? = remember { null }

    DisposableEffect(Unit) {
        onDispose {
            surfaceViewRef?.onPause()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PakGLSurfaceView(ctx, renderer).also { sv ->
                surfaceViewRef = sv
            }
        },
        update = { sv ->
            sv.onOrbitDelta = onOrbitDelta
            sv.onPanDelta = onPanDelta
            sv.onZoomScale = onZoomScale
            sv.onTapScreen = { x, y ->
                if (!isPreviewOnly && isEditMode) {
                    sv.queueEvent {
                        val hit = renderer.pickObjectAt(x, y)
                        sv.post { onObjectTapped(hit) }
                    }
                }
            }
        }
    )
}
