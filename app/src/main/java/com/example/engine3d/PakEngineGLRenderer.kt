package com.example.engine3d

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.IntBuffer
import java.util.concurrent.ConcurrentHashMap
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class PakEngineGLRenderer(
    private val isPreviewOnly: Boolean = false
) : GLSurfaceView.Renderer {

    private class GpuSubMesh(
        val vboPos: Int,
        val vboNorm: Int,
        val vboUv: Int,
        val ibo: Int,
        val indexCount: Int,
        val baseColor: FloatArray,
        val textureId: Int
    )

    private class GpuModel(
        val asset: MeshAsset,
        val subMeshes: List<GpuSubMesh>
    )

    private var litProgram = 0
    private var lineProgram = 0
    private var skyProgram = 0

    // Lit shader uniform locations
    private var uMvpLoc = 0
    private var uModelLoc = 0
    private var uNormalMatLoc = 0
    private var uBaseColorLoc = 0
    private var uUseTexLoc = 0
    private var uTexLoc = 0
    private var uSunDirLoc = 0
    private var uSunColorLoc = 0
    private var uSkyColorLoc = 0
    private var uHorizonColorLoc = 0
    private var uAmbientLoc = 0
    private var uCamPosLoc = 0
    private var uFogLoc = 0
    private var uHighlightLoc = 0

    // Line shader uniforms
    private var uLineMvpLoc = 0
    private var uLineColorLoc = 0

    // Sky uniforms
    private var uSkyZenithLoc = 0
    private var uSkyHorizonLoc = 0

    private var skyVbo = 0
    private var gridVbo = 0
    private var gridVertexCount = 0
    private var dynamicLineVbo = 0

    private val gpuModels = ConcurrentHashMap<String, GpuModel>()
    private val pendingAssets = ConcurrentHashMap<String, MeshAsset>()

    @Volatile var activeMapAsset: MeshAsset? = null
    @Volatile var previewModelAsset: MeshAsset? = null
    @Volatile var instances: List<RenderObjectInstance> = emptyList()
    @Volatile var selectedObjectId: String? = null
    @Volatile var skyPreset: SkyPreset = SkyPreset.LAHORE_GOLDEN_HOUR
    @Volatile var fogDensity: Float = 0.0045f
    @Volatile var showGrid: Boolean = true
    @Volatile var isEditMode: Boolean = true
    @Volatile var cameraMode: CameraMode = CameraMode.ORBIT_EDITOR
    @Volatile var cameraState: CameraState = CameraState()
    @Volatile var playerState: PlayerState = PlayerState()
    @Volatile var activeTransformTool: TransformTool = TransformTool.MOVE
    @Volatile var activeAxisLock: AxisLock = AxisLock.NONE

    @Volatile private var snapshotCallback: ((Bitmap?) -> Unit)? = null

    private var viewportWidth = 1
    private var viewportHeight = 1
    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val currentCamPos = FloatArray(3)

    private var avatarAsset: MeshAsset? = null

    fun registerMeshAsset(asset: MeshAsset) {
        pendingAssets[asset.id] = asset
    }

    fun requestSnapshot(onCaptured: (Bitmap?) -> Unit) {
        snapshotCallback = onCaptured
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.05f, 0.08f, 0.12f, 1f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        GLES30.glEnable(GLES30.GL_BLEND)
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA)

        litProgram = GlShaderUtils.createProgram(GlShaderUtils.LIT_VERTEX_SHADER, GlShaderUtils.LIT_FRAGMENT_SHADER)
        lineProgram = GlShaderUtils.createProgram(GlShaderUtils.LINE_VERTEX_SHADER, GlShaderUtils.LINE_FRAGMENT_SHADER)
        skyProgram = GlShaderUtils.createProgram(GlShaderUtils.SKY_VERTEX_SHADER, GlShaderUtils.SKY_FRAGMENT_SHADER)

        uMvpLoc = GLES30.glGetUniformLocation(litProgram, "uMvpMatrix")
        uModelLoc = GLES30.glGetUniformLocation(litProgram, "uModelMatrix")
        uNormalMatLoc = GLES30.glGetUniformLocation(litProgram, "uNormalMatrix")
        uBaseColorLoc = GLES30.glGetUniformLocation(litProgram, "uBaseColor")
        uUseTexLoc = GLES30.glGetUniformLocation(litProgram, "uUseTexture")
        uTexLoc = GLES30.glGetUniformLocation(litProgram, "uTexture")
        uSunDirLoc = GLES30.glGetUniformLocation(litProgram, "uSunDir")
        uSunColorLoc = GLES30.glGetUniformLocation(litProgram, "uSunColor")
        uSkyColorLoc = GLES30.glGetUniformLocation(litProgram, "uSkyColor")
        uHorizonColorLoc = GLES30.glGetUniformLocation(litProgram, "uHorizonColor")
        uAmbientLoc = GLES30.glGetUniformLocation(litProgram, "uAmbient")
        uCamPosLoc = GLES30.glGetUniformLocation(litProgram, "uCameraPos")
        uFogLoc = GLES30.glGetUniformLocation(litProgram, "uFogDensity")
        uHighlightLoc = GLES30.glGetUniformLocation(litProgram, "uHighlight")

        uLineMvpLoc = GLES30.glGetUniformLocation(lineProgram, "uMvpMatrix")
        uLineColorLoc = GLES30.glGetUniformLocation(lineProgram, "uColor")

        uSkyZenithLoc = GLES30.glGetUniformLocation(skyProgram, "uZenithColor")
        uSkyHorizonLoc = GLES30.glGetUniformLocation(skyProgram, "uHorizonColor")

        initStaticBuffers()
        avatarAsset = buildPlayerAvatarAsset()
        gpuModels.clear()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = max(1, width)
        viewportHeight = max(1, height)
        GLES30.glViewport(0, 0, viewportWidth, viewportHeight)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)

        flushPendingUploads()

        val aspect = viewportWidth.toFloat() / max(1, viewportHeight).toFloat()
        Matrix.perspectiveM(projMatrix, 0, cameraState.fovDeg, aspect, 0.15f, 450f)
        computeCameraViewMatrix()
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        drawSkyGradient()

        if (isPreviewOnly) {
            previewModelAsset?.let { asset ->
                if (showGrid) drawEditorGrid()
                drawPreviewAssetCentered(asset)
            }
        } else {
            // 1. Render Active 3D Map Environment (if any)
            activeMapAsset?.let { mapAsset ->
                val modelMat = FloatArray(16).also { Matrix.setIdentityM(it, 0) }
                // Align map bottom near y = 0 if it floats way below/above
                val yOffset = if (mapAsset.format != ModelFormat.BUILTIN) -mapAsset.minBounds[1] else 0f
                Matrix.translateM(modelMat, 0, 0f, yOffset, 0f)
                drawMeshAsset(mapAsset, modelMat, highlight = 0f)
            }

            // 2. Editor Grid overlay
            if (showGrid && (isEditMode || cameraMode == CameraMode.ORBIT_EDITOR || cameraMode == CameraMode.FREE_FLY)) {
                drawEditorGrid()
            }

            // 3. Render Placed 3D Objects
            val selId = selectedObjectId
            for (inst in instances) {
                val asset = pendingAssets[inst.modelId] ?: gpuModels[inst.modelId]?.asset ?: continue
                val modelMat = buildModelMatrix(inst)
                val hl = if (isEditMode && inst.id == selId) 1f else 0f
                drawMeshAsset(asset, modelMat, highlight = hl)

                if (isEditMode && inst.id == selId) {
                    drawSelectionBoxAndGizmo(asset, inst)
                }
            }

            // 4. Third-Person Player Character
            if (cameraMode == CameraMode.THIRD_PERSON_GAME) {
                avatarAsset?.let { av ->
                    val avMat = FloatArray(16).also { Matrix.setIdentityM(it, 0) }
                    Matrix.translateM(avMat, 0, playerState.x, playerState.y, playerState.z)
                    Matrix.rotateM(avMat, 0, playerState.yawDeg, 0f, 1f, 0f)
                    drawMeshAsset(av, avMat, highlight = 0f)
                }
            }
        }

        // Capture bitmap snapshot if requested (for AI Model Agent visual inspection)
        val cb = snapshotCallback
        if (cb != null) {
            snapshotCallback = null
            cb(captureCurrentFramebuffer())
        }
    }

    private fun flushPendingUploads() {
        if (pendingAssets.isEmpty()) return
        val keys = pendingAssets.keys.toList()
        for (key in keys) {
            val asset = pendingAssets.remove(key) ?: continue
            uploadModelToGpu(asset)
        }
        activeMapAsset?.let {
            if (!gpuModels.containsKey(it.id)) uploadModelToGpu(it)
        }
        previewModelAsset?.let {
            if (!gpuModels.containsKey(it.id)) uploadModelToGpu(it)
        }
        avatarAsset?.let {
            if (!gpuModels.containsKey(it.id)) uploadModelToGpu(it)
        }
    }

    private fun uploadModelToGpu(asset: MeshAsset) {
        if (gpuModels.containsKey(asset.id)) return
        val gpuSubMeshes = asset.subMeshes.map { sm ->
            val buffers = IntArray(4)
            GLES30.glGenBuffers(4, buffers, 0)

            val posBuf = toFloatBuffer(sm.positions)
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, buffers[0])
            GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, sm.positions.size * 4, posBuf, GLES30.GL_STATIC_DRAW)

            val normBuf = toFloatBuffer(sm.normals)
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, buffers[1])
            GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, sm.normals.size * 4, normBuf, GLES30.GL_STATIC_DRAW)

            val uvBuf = toFloatBuffer(sm.uvs)
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, buffers[2])
            GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, sm.uvs.size * 4, uvBuf, GLES30.GL_STATIC_DRAW)

            val idxBuf = toIntBuffer(sm.indices)
            GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, buffers[3])
            GLES30.glBufferData(GLES30.GL_ELEMENT_ARRAY_BUFFER, sm.indices.size * 4, idxBuf, GLES30.GL_STATIC_DRAW)

            var texId = 0
            if (sm.textureBytes != null) {
                val bmp = BitmapFactory.decodeByteArray(sm.textureBytes, 0, sm.textureBytes.size)
                if (bmp != null) {
                    val texArr = IntArray(1)
                    GLES30.glGenTextures(1, texArr, 0)
                    texId = texArr[0]
                    GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texId)
                    GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
                    GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
                    GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bmp, 0)
                    GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
                    bmp.recycle()
                }
            }

            GpuSubMesh(
                vboPos = buffers[0],
                vboNorm = buffers[1],
                vboUv = buffers[2],
                ibo = buffers[3],
                indexCount = sm.indices.size,
                baseColor = sm.baseColor,
                textureId = texId
            )
        }
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, 0)
        gpuModels[asset.id] = GpuModel(asset, gpuSubMeshes)
    }

    private fun drawPreviewAssetCentered(asset: MeshAsset) {
        if (!gpuModels.containsKey(asset.id)) uploadModelToGpu(asset)
        val maxDim = max(asset.width, max(asset.height, asset.depth)).coerceAtLeast(0.01f)
        val normScale = 5.0f / maxDim
        val modelMat = FloatArray(16).also { Matrix.setIdentityM(it, 0) }
        Matrix.scaleM(modelMat, 0, normScale, normScale, normScale)
        Matrix.translateM(modelMat, 0, -asset.centerX, -asset.minBounds[1], -asset.centerZ)
        drawMeshAsset(asset, modelMat, highlight = 0f)
    }

    private fun drawMeshAsset(asset: MeshAsset, modelMatrix: FloatArray, highlight: Float) {
        val gpuModel = gpuModels[asset.id] ?: run {
            uploadModelToGpu(asset)
            gpuModels[asset.id]
        } ?: return

        val mvp = FloatArray(16)
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMatrix, 0)

        val invMat = FloatArray(16)
        val invT = FloatArray(16)
        if (Matrix.invertM(invMat, 0, modelMatrix, 0)) {
            Matrix.transposeM(invT, 0, invMat, 0)
        } else {
            Matrix.setIdentityM(invT, 0)
        }
        val normMat3 = floatArrayOf(
            invT[0], invT[1], invT[2],
            invT[4], invT[5], invT[6],
            invT[8], invT[9], invT[10]
        )

        GLES30.glUseProgram(litProgram)
        GLES30.glUniformMatrix4fv(uMvpLoc, 1, false, mvp, 0)
        GLES30.glUniformMatrix4fv(uModelLoc, 1, false, modelMatrix, 0)
        GLES30.glUniformMatrix3fv(uNormalMatLoc, 1, false, normMat3, 0)

        val sky = skyPreset
        GLES30.glUniform3fv(uSunDirLoc, 1, sky.sunDir, 0)
        GLES30.glUniform3fv(uSunColorLoc, 1, sky.sunColor, 0)
        GLES30.glUniform3fv(uSkyColorLoc, 1, sky.zenithRgb, 0)
        GLES30.glUniform3fv(uHorizonColorLoc, 1, sky.horizonRgb, 0)
        GLES30.glUniform1f(uAmbientLoc, sky.ambientStrength)
        GLES30.glUniform3fv(uCamPosLoc, 1, currentCamPos, 0)
        GLES30.glUniform1f(uFogLoc, if (isPreviewOnly) 0.001f else fogDensity)
        GLES30.glUniform1f(uHighlightLoc, highlight)

        for (sm in gpuModel.subMeshes) {
            GLES30.glUniform4fv(uBaseColorLoc, 1, sm.baseColor, 0)
            if (sm.textureId != 0) {
                GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
                GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, sm.textureId)
                GLES30.glUniform1i(uTexLoc, 0)
                GLES30.glUniform1i(uUseTexLoc, 1)
            } else {
                GLES30.glUniform1i(uUseTexLoc, 0)
            }

            GLES30.glEnableVertexAttribArray(0)
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, sm.vboPos)
            GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0)

            GLES30.glEnableVertexAttribArray(1)
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, sm.vboNorm)
            GLES30.glVertexAttribPointer(1, 3, GLES30.GL_FLOAT, false, 0, 0)

            GLES30.glEnableVertexAttribArray(2)
            GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, sm.vboUv)
            GLES30.glVertexAttribPointer(2, 2, GLES30.GL_FLOAT, false, 0, 0)

            GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, sm.ibo)
            GLES30.glDrawElements(GLES30.GL_TRIANGLES, sm.indexCount, GLES30.GL_UNSIGNED_INT, 0)
        }

        GLES30.glDisableVertexAttribArray(0)
        GLES30.glDisableVertexAttribArray(1)
        GLES30.glDisableVertexAttribArray(2)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        GLES30.glBindBuffer(GLES30.GL_ELEMENT_ARRAY_BUFFER, 0)
    }

    private fun drawSkyGradient() {
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        GLES30.glUseProgram(skyProgram)
        GLES30.glUniform3fv(uSkyZenithLoc, 1, skyPreset.zenithRgb, 0)
        GLES30.glUniform3fv(uSkyHorizonLoc, 1, skyPreset.horizonRgb, 0)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, skyVbo)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 0, 0)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
    }

    private fun drawEditorGrid() {
        GLES30.glUseProgram(lineProgram)
        GLES30.glUniformMatrix4fv(uLineMvpLoc, 1, false, vpMatrix, 0)
        GLES30.glUniform4f(uLineColorLoc, 0.25f, 0.40f, 0.48f, 0.45f)

        GLES30.glEnableVertexAttribArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, gridVbo)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0)
        GLES30.glDrawArrays(GLES30.GL_LINES, 0, gridVertexCount)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    private fun drawSelectionBoxAndGizmo(asset: MeshAsset, inst: RenderObjectInstance) {
        val modelMat = buildModelMatrix(inst)
        val mvp = FloatArray(16)
        Matrix.multiplyMM(mvp, 0, vpMatrix, 0, modelMat, 0)

        val x0 = asset.minBounds[0]; val y0 = asset.minBounds[1]; val z0 = asset.minBounds[2]
        val x1 = asset.maxBounds[0]; val y1 = asset.maxBounds[1]; val z1 = asset.maxBounds[2]

        val boxLines = floatArrayOf(
            x0, y0, z0, x1, y0, z0, x1, y0, z0, x1, y0, z1, x1, y0, z1, x0, y0, z1, x0, y0, z1, x0, y0, z0,
            x0, y1, z0, x1, y1, z0, x1, y1, z0, x1, y1, z1, x1, y1, z1, x0, y1, z1, x0, y1, z1, x0, y1, z0,
            x0, y0, z0, x0, y1, z0, x1, y0, z0, x1, y1, z0, x1, y0, z1, x1, y1, z1, x0, y0, z1, x0, y1, z1
        )
        drawLineArray(boxLines, mvp, floatArrayOf(0.06f, 0.90f, 0.72f, 1f))

        // World-aligned 3D transformation gizmo handles at object pivot
        GLES30.glDisable(GLES30.GL_DEPTH_TEST)
        val gizmoLen = (max(asset.width * inst.scaleX, asset.height * inst.scaleY) * 0.65f).coerceIn(2.2f, 8f)
        val px = inst.posX
        val py = inst.posY + (asset.height * inst.scaleY * 0.5f)
        val pz = inst.posZ

        // X Axis (Red)
        val xColor = if (activeAxisLock == AxisLock.X) floatArrayOf(1f, 0.9f, 0.2f, 1f) else floatArrayOf(0.95f, 0.28f, 0.28f, 1f)
        drawLineArray(floatArrayOf(px, py, pz, px + gizmoLen, py, pz), vpMatrix, xColor)
        // Y Axis (Green)
        val yColor = if (activeAxisLock == AxisLock.Y) floatArrayOf(1f, 0.9f, 0.2f, 1f) else floatArrayOf(0.20f, 0.90f, 0.42f, 1f)
        drawLineArray(floatArrayOf(px, py, pz, px, py + gizmoLen, pz), vpMatrix, yColor)
        // Z Axis (Blue)
        val zColor = if (activeAxisLock == AxisLock.Z) floatArrayOf(1f, 0.9f, 0.2f, 1f) else floatArrayOf(0.26f, 0.58f, 1.0f, 1f)
        drawLineArray(floatArrayOf(px, py, pz, px, py, pz + gizmoLen), vpMatrix, zColor)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
    }

    private fun drawLineArray(verts: FloatArray, mvp: FloatArray, color: FloatArray) {
        GLES30.glUseProgram(lineProgram)
        GLES30.glUniformMatrix4fv(uLineMvpLoc, 1, false, mvp, 0)
        GLES30.glUniform4fv(uLineColorLoc, 1, color, 0)

        val buf = toFloatBuffer(verts)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, dynamicLineVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, verts.size * 4, buf, GLES30.GL_DYNAMIC_DRAW)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 0, 0)
        GLES30.glLineWidth(3f)
        GLES30.glDrawArrays(GLES30.GL_LINES, 0, verts.size / 3)
        GLES30.glDisableVertexAttribArray(0)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    private fun computeCameraViewMatrix() {
        when (cameraMode) {
            CameraMode.ORBIT_EDITOR, CameraMode.FREE_FLY -> {
                val yawRad = Math.toRadians(cameraState.yawDeg.toDouble())
                val pitchRad = Math.toRadians(cameraState.pitchDeg.toDouble())
                val cosP = cos(pitchRad)
                val cx = cameraState.targetX + (cameraState.distance * cosP * sin(yawRad)).toFloat()
                val cy = cameraState.targetY + (cameraState.distance * sin(pitchRad)).toFloat()
                val cz = cameraState.targetZ + (cameraState.distance * cosP * cos(yawRad)).toFloat()
                currentCamPos[0] = cx; currentCamPos[1] = cy; currentCamPos[2] = cz
                Matrix.setLookAtM(
                    viewMatrix, 0,
                    cx, cy, cz,
                    cameraState.targetX, cameraState.targetY, cameraState.targetZ,
                    0f, 1f, 0f
                )
            }
            CameraMode.THIRD_PERSON_GAME -> {
                val yawRad = Math.toRadians(playerState.yawDeg.toDouble())
                val pitchRad = Math.toRadians(playerState.pitchDeg.toDouble())
                val chaseDist = 8.5f
                val cosP = cos(pitchRad)
                val cx = playerState.x - (chaseDist * cosP * sin(yawRad)).toFloat()
                val cy = playerState.y + 2.2f + (chaseDist * sin(pitchRad)).toFloat()
                val cz = playerState.z - (chaseDist * cosP * cos(yawRad)).toFloat()
                currentCamPos[0] = cx; currentCamPos[1] = cy; currentCamPos[2] = cz
                Matrix.setLookAtM(
                    viewMatrix, 0,
                    cx, cy.coerceAtLeast(playerState.y + 0.6f), cz,
                    playerState.x, playerState.y + 1.5f, playerState.z,
                    0f, 1f, 0f
                )
            }
            CameraMode.FIRST_PERSON_GAME -> {
                val yawRad = Math.toRadians(playerState.yawDeg.toDouble())
                val pitchRad = Math.toRadians(playerState.pitchDeg.toDouble())
                val eyeX = playerState.x
                val eyeY = playerState.y + 1.72f
                val eyeZ = playerState.z
                currentCamPos[0] = eyeX; currentCamPos[1] = eyeY; currentCamPos[2] = eyeZ
                val lookX = eyeX + (cos(pitchRad) * sin(yawRad)).toFloat()
                val lookY = eyeY - sin(pitchRad).toFloat()
                val lookZ = eyeZ + (cos(pitchRad) * cos(yawRad)).toFloat()
                Matrix.setLookAtM(
                    viewMatrix, 0,
                    eyeX, eyeY, eyeZ,
                    lookX, lookY, lookZ,
                    0f, 1f, 0f
                )
            }
        }
    }

    fun pickObjectAt(screenX: Float, screenY: Float): String? {
        if (viewportWidth <= 0 || viewportHeight <= 0) return null
        val ndcX = (2f * screenX) / viewportWidth - 1f
        val ndcY = 1f - (2f * screenY) / viewportHeight

        val invVp = FloatArray(16)
        if (!Matrix.invertM(invVp, 0, vpMatrix, 0)) return null

        val nearNdc = floatArrayOf(ndcX, ndcY, -1f, 1f)
        val farNdc = floatArrayOf(ndcX, ndcY, 1f, 1f)
        val nearWorld = FloatArray(4)
        val farWorld = FloatArray(4)

        Matrix.multiplyMV(nearWorld, 0, invVp, 0, nearNdc, 0)
        Matrix.multiplyMV(farWorld, 0, invVp, 0, farNdc, 0)
        if (nearWorld[3] == 0f || farWorld[3] == 0f) return null

        val ox = nearWorld[0] / nearWorld[3]
        val oy = nearWorld[1] / nearWorld[3]
        val oz = nearWorld[2] / nearWorld[3]

        val fx = farWorld[0] / farWorld[3] - ox
        val fy = farWorld[1] / farWorld[3] - oy
        val fz = farWorld[2] / farWorld[3] - oz
        val len = sqrt(fx * fx + fy * fy + fz * fz).coerceAtLeast(1e-6f)
        val dx = fx / len; val dy = fy / len; val dz = fz / len

        var closestId: String? = null
        var closestT = Float.POSITIVE_INFINITY

        for (inst in instances) {
            val asset = gpuModels[inst.modelId]?.asset ?: pendingAssets[inst.modelId] ?: continue
            val halfW = (asset.width * inst.scaleX) * 0.55f
            val halfH = (asset.height * inst.scaleY) * 0.55f
            val halfD = (asset.depth * inst.scaleZ) * 0.55f

            val minX = inst.posX - halfW; val maxX = inst.posX + halfW
            val minY = inst.posY; val maxY = inst.posY + halfH * 2f
            val minZ = inst.posZ - halfD; val maxZ = inst.posZ + halfD

            val hitT = intersectRayAabb(ox, oy, oz, dx, dy, dz, minX, minY, minZ, maxX, maxY, maxZ)
            if (hitT != null && hitT < closestT) {
                closestT = hitT
                closestId = inst.id
            }
        }
        return closestId
    }

    private fun intersectRayAabb(
        ox: Float, oy: Float, oz: Float,
        dx: Float, dy: Float, dz: Float,
        minX: Float, minY: Float, minZ: Float,
        maxX: Float, maxY: Float, maxZ: Float
    ): Float? {
        var tmin = 0.05f
        var tmax = 1000f

        val axes = arrayOf(
            Triple(ox, dx, minX to maxX),
            Triple(oy, dy, minY to maxY),
            Triple(oz, dz, minZ to maxZ)
        )
        for ((o, d, bounds) in axes) {
            if (kotlin.math.abs(d) < 1e-6f) {
                if (o < bounds.first || o > bounds.second) return null
            } else {
                var t1 = (bounds.first - o) / d
                var t2 = (bounds.second - o) / d
                if (t1 > t2) { val tmp = t1; t1 = t2; t2 = tmp }
                tmin = max(tmin, t1)
                tmax = min(tmax, t2)
                if (tmin > tmax) return null
            }
        }
        return tmin
    }

    private fun captureCurrentFramebuffer(): Bitmap? {
        return try {
            val w = viewportWidth
            val h = viewportHeight
            val pixelBuf = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder())
            GLES30.glReadPixels(0, 0, w, h, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, pixelBuf)
            pixelBuf.rewind()
            val rawBmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            rawBmp.copyPixelsFromBuffer(pixelBuf)
            val flipMatrix = android.graphics.Matrix().apply { preScale(1f, -1f) }
            val flipped = Bitmap.createBitmap(rawBmp, 0, 0, w, h, flipMatrix, false)
            rawBmp.recycle()
            val targetW = 512
            val targetH = ((512f / w) * h).toInt().coerceIn(256, 512)
            val scaled = Bitmap.createScaledBitmap(flipped, targetW, targetH, true)
            flipped.recycle()
            scaled
        } catch (_: Exception) {
            null
        }
    }

    private fun buildModelMatrix(inst: RenderObjectInstance): FloatArray {
        val m = FloatArray(16)
        Matrix.setIdentityM(m, 0)
        Matrix.translateM(m, 0, inst.posX, inst.posY, inst.posZ)
        Matrix.rotateM(m, 0, inst.rotY, 0f, 1f, 0f)
        Matrix.rotateM(m, 0, inst.rotX, 1f, 0f, 0f)
        Matrix.rotateM(m, 0, inst.rotZ, 0f, 0f, 1f)
        Matrix.scaleM(m, 0, inst.scaleX, inst.scaleY, inst.scaleZ)
        return m
    }

    private fun initStaticBuffers() {
        val bufs = IntArray(3)
        GLES30.glGenBuffers(3, bufs, 0)
        skyVbo = bufs[0]
        gridVbo = bufs[1]
        dynamicLineVbo = bufs[2]

        val quad = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, skyVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, quad.size * 4, toFloatBuffer(quad), GLES30.GL_STATIC_DRAW)

        val gridLines = ArrayList<Float>()
        val extent = 60
        val step = 4
        for (i in -extent..extent step step) {
            val f = i.toFloat()
            gridLines.addAll(listOf(-extent.toFloat(), 0.03f, f, extent.toFloat(), 0.03f, f))
            gridLines.addAll(listOf(f, 0.03f, -extent.toFloat(), f, 0.03f, extent.toFloat()))
        }
        val gArr = gridLines.toFloatArray()
        gridVertexCount = gArr.size / 3
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, gridVbo)
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, gArr.size * 4, toFloatBuffer(gArr), GLES30.GL_STATIC_DRAW)
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, 0)
    }

    private fun buildPlayerAvatarAsset(): MeshAsset {
        // Stylized Explorer Character
        val parts = listOf(
            SubMesh(
                name = "torso",
                materialName = "pak_jacket",
                baseColor = floatArrayOf(0.08f, 0.65f, 0.44f, 1f),
                positions = floatArrayOf(
                    -0.3f, 0.7f, 0.2f, 0.3f, 0.7f, 0.2f, 0.3f, 1.45f, 0.2f, -0.3f, 1.45f, 0.2f,
                    0.3f, 0.7f, -0.2f, -0.3f, 0.7f, -0.2f, -0.3f, 1.45f, -0.2f, 0.3f, 1.45f, -0.2f,
                    -0.3f, 0.7f, -0.2f, -0.3f, 0.7f, 0.2f, -0.3f, 1.45f, 0.2f, -0.3f, 1.45f, -0.2f,
                    0.3f, 0.7f, 0.2f, 0.3f, 0.7f, -0.2f, 0.3f, 1.45f, -0.2f, 0.3f, 1.45f, 0.2f,
                    -0.3f, 1.45f, 0.2f, 0.3f, 1.45f, 0.2f, 0.3f, 1.45f, -0.2f, -0.3f, 1.45f, -0.2f
                ),
                normals = floatArrayOf(
                    0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f,
                    0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,
                    -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f,
                    1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f,
                    0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f
                ),
                uvs = FloatArray(40),
                indices = intArrayOf(
                    0, 1, 2, 0, 2, 3, 4, 5, 6, 4, 6, 7, 8, 9, 10, 8, 10, 11,
                    12, 13, 14, 12, 14, 15, 16, 17, 18, 16, 18, 19
                )
            ),
            SubMesh(
                name = "head",
                materialName = "head_cap",
                baseColor = floatArrayOf(0.92f, 0.78f, 0.62f, 1f),
                positions = floatArrayOf(
                    -0.2f, 1.48f, 0.2f, 0.2f, 1.48f, 0.2f, 0.2f, 1.88f, 0.2f, -0.2f, 1.88f, 0.2f,
                    0.2f, 1.48f, -0.2f, -0.2f, 1.48f, -0.2f, -0.2f, 1.88f, -0.2f, 0.2f, 1.88f, -0.2f,
                    -0.2f, 1.88f, 0.2f, 0.2f, 1.88f, 0.2f, 0.2f, 1.88f, -0.2f, -0.2f, 1.88f, -0.2f
                ),
                normals = floatArrayOf(
                    0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f,
                    0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,
                    0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f
                ),
                uvs = FloatArray(24),
                indices = intArrayOf(0, 1, 2, 0, 2, 3, 4, 5, 6, 4, 6, 7, 8, 9, 10, 8, 10, 11)
            ),
            SubMesh(
                name = "legs",
                materialName = "denim",
                baseColor = floatArrayOf(0.18f, 0.24f, 0.34f, 1f),
                positions = floatArrayOf(
                    -0.26f, 0f, 0.16f, 0.26f, 0f, 0.16f, 0.26f, 0.7f, 0.16f, -0.26f, 0.7f, 0.16f,
                    0.26f, 0f, -0.16f, -0.26f, 0f, -0.16f, -0.26f, 0.7f, -0.16f, 0.26f, 0.7f, -0.16f
                ),
                normals = floatArrayOf(
                    0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f,
                    0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f
                ),
                uvs = FloatArray(16),
                indices = intArrayOf(0, 1, 2, 0, 2, 3, 4, 5, 6, 4, 6, 7)
            )
        )
        return MeshAsset(
            id = "__player_avatar__",
            name = "Explorer",
            format = ModelFormat.BUILTIN,
            subMeshes = parts,
            minBounds = floatArrayOf(-0.3f, 0f, -0.2f),
            maxBounds = floatArrayOf(0.3f, 1.9f, 0.2f),
            materialNames = listOf("pak_jacket", "head_cap", "denim"),
            nodeNames = listOf("torso", "head", "legs"),
            hasNormals = true,
            hasUVs = false,
            textureCount = 0,
            fileSizeBytes = 0
        )
    }

    private fun toFloatBuffer(arr: FloatArray): FloatBuffer =
        ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(arr)
            .apply { position(0) }

    private fun toIntBuffer(arr: IntArray): IntBuffer =
        ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asIntBuffer()
            .put(arr)
            .apply { position(0) }
}
