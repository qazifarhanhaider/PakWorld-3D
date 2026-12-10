package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiModelAgentRepository
import com.example.ai.AiModelAnalysis
import com.example.data.GameDatabase
import com.example.data.GameProjectEntity
import com.example.data.GameRepository
import com.example.data.ImportedModelEntity
import com.example.engine3d.AxisLock
import com.example.engine3d.CameraMode
import com.example.engine3d.CameraState
import com.example.engine3d.ImportedModelResult
import com.example.engine3d.MeshAsset
import com.example.engine3d.ModelFormat
import com.example.engine3d.ModelImporter
import com.example.engine3d.PakistaniBuiltInAssets
import com.example.engine3d.PlayerState
import com.example.engine3d.RenderObjectInstance
import com.example.engine3d.SkyPreset
import com.example.engine3d.TransformTool
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
import kotlin.math.sin
import kotlin.math.sqrt

enum class AppScreen {
    DASHBOARD,
    IMPORT_MAP_PREVIEW,
    AI_INSPECTOR,
    MAP_EDITOR,
    GAME_MODE,
    MODEL_LIBRARY
}

sealed interface ImportUiState {
    data object Idle : ImportUiState
    data class Loading(val progress: Float, val message: String) : ImportUiState
    data class Error(val message: String) : ImportUiState
}

sealed interface AiInspectorUiState {
    data object Idle : AiInspectorUiState
    data object Loading : AiInspectorUiState
    data class Success(val analysis: AiModelAnalysis) : AiInspectorUiState
    data class Error(val message: String) : AiInspectorUiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    companion object {
        private const val TAG = "MainViewModel"
    }

    private val db = GameDatabase.getInstance(application)
    private val repository = GameRepository(db.projectDao(), db.modelDao(), db.placedObjectDao())
    private val aiAgent = AiModelAgentRepository()

    val allProjects: StateFlow<List<GameProjectEntity>> = repository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val importedModels: StateFlow<List<ImportedModelEntity>> = repository.importedModels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _activeProject = MutableStateFlow<GameProjectEntity?>(null)
    val activeProject: StateFlow<GameProjectEntity?> = _activeProject.asStateFlow()

    private val _loadedAssets = MutableStateFlow<Map<String, MeshAsset>>(emptyMap())
    val loadedAssets: StateFlow<Map<String, MeshAsset>> = _loadedAssets.asStateFlow()

    private val _activeMapAsset = MutableStateFlow<MeshAsset?>(null)
    val activeMapAsset: StateFlow<MeshAsset?> = _activeMapAsset.asStateFlow()

    private val _placedObjects = MutableStateFlow<List<RenderObjectInstance>>(emptyList())
    val placedObjects: StateFlow<List<RenderObjectInstance>> = _placedObjects.asStateFlow()

    private val _selectedObjectId = MutableStateFlow<String?>(null)
    val selectedObjectId: StateFlow<String?> = _selectedObjectId.asStateFlow()

    private val _cameraState = MutableStateFlow(CameraState())
    val cameraState: StateFlow<CameraState> = _cameraState.asStateFlow()

    private val _cameraMode = MutableStateFlow(CameraMode.ORBIT_EDITOR)
    val cameraMode: StateFlow<CameraMode> = _cameraMode.asStateFlow()

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _skyPreset = MutableStateFlow(SkyPreset.LAHORE_GOLDEN_HOUR)
    val skyPreset: StateFlow<SkyPreset> = _skyPreset.asStateFlow()

    private val _gridSnapEnabled = MutableStateFlow(true)
    val gridSnapEnabled: StateFlow<Boolean> = _gridSnapEnabled.asStateFlow()

    private val _gridSize = MutableStateFlow(1.0f)
    val gridSize: StateFlow<Float> = _gridSize.asStateFlow()

    private val _activeTransformTool = MutableStateFlow(TransformTool.MOVE)
    val activeTransformTool: StateFlow<TransformTool> = _activeTransformTool.asStateFlow()

    private val _activeAxisLock = MutableStateFlow(AxisLock.NONE)
    val activeAxisLock: StateFlow<AxisLock> = _activeAxisLock.asStateFlow()

    private val _importState = MutableStateFlow<ImportUiState>(ImportUiState.Idle)
    val importState: StateFlow<ImportUiState> = _importState.asStateFlow()

    private val _pendingMapImport = MutableStateFlow<ImportedModelResult?>(null)
    val pendingMapImport: StateFlow<ImportedModelResult?> = _pendingMapImport.asStateFlow()

    private val _inspectedAsset = MutableStateFlow<MeshAsset?>(null)
    val inspectedAsset: StateFlow<MeshAsset?> = _inspectedAsset.asStateFlow()

    private val _inspectedEntity = MutableStateFlow<ImportedModelEntity?>(null)
    val inspectedEntity: StateFlow<ImportedModelEntity?> = _inspectedEntity.asStateFlow()

    private val _aiState = MutableStateFlow<AiInspectorUiState>(AiInspectorUiState.Idle)
    val aiState: StateFlow<AiInspectorUiState> = _aiState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _showMiniMapModal = MutableStateFlow(false)
    val showMiniMapModal: StateFlow<Boolean> = _showMiniMapModal.asStateFlow()

    private val _gameViewMode = MutableStateFlow(CameraMode.THIRD_PERSON_GAME)
    val gameViewMode: StateFlow<CameraMode> = _gameViewMode.asStateFlow()

    private var previewSnapshotRequester: (((Bitmap?) -> Unit) -> Unit)? = null
    private var gameLoopJob: Job? = null

    // Live joystick input values (-1f..1f)
    @Volatile var joystickX: Float = 0f
    @Volatile var joystickY: Float = 0f
    @Volatile var isSprinting: Boolean = false

    init {
        initializeWorkspace()
    }

    private fun initializeWorkspace() {
        viewModelScope.launch {
            val builtInMap = HashMap<String, MeshAsset>()
            PakistaniBuiltInAssets.catalog.forEach { item ->
                builtInMap[item.id] = PakistaniBuiltInAssets.getAssetById(item.id)
            }
            _loadedAssets.value = builtInMap

            val project = repository.ensureStarterProject()
            loadProjectIntoScene(project)
        }
    }

    fun loadProjectById(projectId: String) {
        viewModelScope.launch {
            val proj = repository.getProjectById(projectId) ?: return@launch
            loadProjectIntoScene(proj)
            _statusMessage.value = "Loaded world: ${proj.name}"
        }
    }

    private suspend fun loadProjectIntoScene(project: GameProjectEntity) {
        _activeProject.value = project
        _skyPreset.value = runCatching { SkyPreset.valueOf(project.skyPresetName) }
            .getOrDefault(SkyPreset.LAHORE_GOLDEN_HOUR)
        _gridSnapEnabled.value = project.gridSnapEnabled
        _gridSize.value = project.gridSize
        _gameViewMode.value = runCatching { CameraMode.valueOf(project.preferredCameraMode) }
            .getOrDefault(CameraMode.THIRD_PERSON_GAME)
        _playerState.value = PlayerState(
            x = project.playerSpawnX,
            y = project.playerSpawnY,
            z = project.playerSpawnZ,
            yawDeg = project.playerYawDeg
        )

        // Load active map asset
        val mapAsset = ensureAssetLoaded(project.activeMapId)
        _activeMapAsset.value = mapAsset

        // Load placed objects & ensure their models are parsed/cached
        val entities = repository.getPlacedObjectsOnce(project.id)
        for (obj in entities) {
            ensureAssetLoaded(obj.modelId)
        }
        _placedObjects.value = entities.map { e ->
            RenderObjectInstance(
                id = e.id,
                modelId = e.modelId,
                label = e.label,
                posX = e.posX, posY = e.posY, posZ = e.posZ,
                rotX = e.rotX, rotY = e.rotY, rotZ = e.rotZ,
                scaleX = e.scaleX, scaleY = e.scaleY, scaleZ = e.scaleZ,
                colliderType = e.colliderType
            )
        }
        _selectedObjectId.value = null
        resetCamera()
    }

    private suspend fun ensureAssetLoaded(modelId: String): MeshAsset? {
        _loadedAssets.value[modelId]?.let { return it }
        if (modelId.startsWith("map_") || modelId.startsWith("builtin_")) {
            val builtIn = PakistaniBuiltInAssets.getAssetById(modelId)
            _loadedAssets.value = _loadedAssets.value + (modelId to builtIn)
            return builtIn
        }
        val entity = repository.getImportedModel(modelId) ?: return null
        val format = runCatching { ModelFormat.valueOf(entity.formatName) }.getOrDefault(ModelFormat.OBJ)
        val parsed = ModelImporter.loadCachedOrReparse(
            id = entity.id,
            name = entity.name,
            format = format,
            localSourcePath = entity.localSourcePath,
            cachedMeshPath = entity.cachedMeshPath
        ) ?: return null
        _loadedAssets.value = _loadedAssets.value + (modelId to parsed)
        return parsed
    }

    // --- Navigation ---
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
        if (screen == AppScreen.GAME_MODE) {
            _cameraMode.value = _gameViewMode.value
            startGameLoop()
        } else {
            stopGameLoop()
            if (_cameraMode.value == CameraMode.FIRST_PERSON_GAME ||
                _cameraMode.value == CameraMode.THIRD_PERSON_GAME
            ) {
                _cameraMode.value = CameraMode.ORBIT_EDITOR
            }
        }
    }

    fun navigateBack() {
        when (_currentScreen.value) {
            AppScreen.DASHBOARD -> Unit
            AppScreen.GAME_MODE -> navigateTo(AppScreen.DASHBOARD)
            else -> navigateTo(AppScreen.DASHBOARD)
        }
    }

    // --- Imports (OBJ / GLB / GLTF) ---
    fun importMapFile(uri: Uri) {
        viewModelScope.launch {
            _importState.value = ImportUiState.Loading(0.05f, "Reading 3D map file...")
            try {
                val res = ModelImporter.importFromUri(
                    context = getApplication(),
                    uri = uri,
                    isMapEnvironment = true
                ) { p ->
                    _importState.value = ImportUiState.Loading(p, "Parsing 3D map geometry (${(p * 100).toInt()}%)...")
                }
                _loadedAssets.value = _loadedAssets.value + (res.meshAsset.id to res.meshAsset)
                _pendingMapImport.value = res
                _importState.value = ImportUiState.Idle
                navigateTo(AppScreen.IMPORT_MAP_PREVIEW)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Map import failed", e)
                _importState.value = ImportUiState.Error(e.localizedMessage ?: "Failed to import 3D map.")
            }
        }
    }

    fun saveImportedMapAsWorld(mapName: String, createSeparateWorld: Boolean) {
        val pending = _pendingMapImport.value ?: return
        viewModelScope.launch {
            val cleanName = mapName.trim().ifEmpty { pending.meshAsset.name }
            val entity = ImportedModelEntity(
                id = pending.meshAsset.id,
                name = cleanName,
                formatName = pending.meshAsset.format.name,
                localSourcePath = pending.localSourcePath,
                cachedMeshPath = pending.cachedMeshPath,
                isMapEnvironment = true,
                vertexCount = pending.meshAsset.vertexCount,
                triangleCount = pending.meshAsset.triangleCount,
                width = pending.meshAsset.width,
                height = pending.meshAsset.height,
                depth = pending.meshAsset.depth
            )
            repository.saveImportedModel(entity)

            if (createSeparateWorld) {
                val newProj = repository.createMapWorldProject(
                    mapName = cleanName,
                    mapModelId = entity.id,
                    skyPreset = _skyPreset.value
                )
                loadProjectIntoScene(newProj)
            } else {
                val current = _activeProject.value
                if (current != null) {
                    val updated = current.copy(activeMapId = entity.id)
                    repository.saveProjectAndObjects(updated, _placedObjects.value)
                    loadProjectIntoScene(updated)
                }
            }
            _pendingMapImport.value = null
            _statusMessage.value = "Map '$cleanName' saved & set as active environment."
            navigateTo(AppScreen.DASHBOARD)
        }
    }

    fun importModelFile(uri: Uri) {
        viewModelScope.launch {
            _importState.value = ImportUiState.Loading(0.05f, "Importing 3D model...")
            try {
                val res = ModelImporter.importFromUri(
                    context = getApplication(),
                    uri = uri,
                    isMapEnvironment = false
                ) { p ->
                    _importState.value = ImportUiState.Loading(p, "Parsing model (${(p * 100).toInt()}%)...")
                }
                val asset = res.meshAsset
                _loadedAssets.value = _loadedAssets.value + (asset.id to asset)

                val entity = ImportedModelEntity(
                    id = asset.id,
                    name = asset.name,
                    formatName = asset.format.name,
                    localSourcePath = res.localSourcePath,
                    cachedMeshPath = res.cachedMeshPath,
                    isMapEnvironment = false,
                    vertexCount = asset.vertexCount,
                    triangleCount = asset.triangleCount,
                    width = asset.width,
                    height = asset.height,
                    depth = asset.depth
                )
                repository.saveImportedModel(entity)
                _inspectedAsset.value = asset
                _inspectedEntity.value = entity
                _aiState.value = AiInspectorUiState.Idle
                _importState.value = ImportUiState.Idle
                navigateTo(AppScreen.AI_INSPECTOR)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Model import failed", e)
                _importState.value = ImportUiState.Error(e.localizedMessage ?: "Failed to import 3D model.")
            }
        }
    }

    fun openAiInspectorForModel(modelId: String) {
        viewModelScope.launch {
            val asset = ensureAssetLoaded(modelId) ?: return@launch
            val existingEntity = repository.getImportedModel(modelId)
                ?: ImportedModelEntity(
                    id = asset.id,
                    name = asset.name,
                    formatName = asset.format.name,
                    localSourcePath = "",
                    cachedMeshPath = "",
                    isMapEnvironment = false,
                    vertexCount = asset.vertexCount,
                    triangleCount = asset.triangleCount,
                    width = asset.width,
                    height = asset.height,
                    depth = asset.depth
                )
            _inspectedAsset.value = asset
            _inspectedEntity.value = existingEntity
            _aiState.value = if (existingEntity.aiAnalyzed) {
                AiInspectorUiState.Success(
                    AiModelAnalysis(
                        identifiedObject = existingEntity.aiIdentifiedObject,
                        assetType = existingEntity.aiAssetType,
                        gameCategory = existingEntity.aiGameCategory,
                        estimatedDimensionsMeters = "%.2fm x %.2fm x %.2fm".format(
                            existingEntity.width, existingEntity.height, existingEntity.depth
                        ),
                        recommendedScale = existingEntity.aiRecommendedScale,
                        orientationAnalysis = existingEntity.aiOrientationNotes,
                        placementAndCollision = existingEntity.aiPlacementNotes,
                        colliderType = existingEntity.aiColliderType,
                        materialAndTextureAdvice = existingEntity.aiMaterialNotes,
                        summaryNotes = existingEntity.aiSummary
                    )
                )
            } else {
                AiInspectorUiState.Idle
            }
            navigateTo(AppScreen.AI_INSPECTOR)
        }
    }

    fun registerPreviewSnapshotRequester(requester: ((Bitmap?) -> Unit) -> Unit) {
        previewSnapshotRequester = requester
    }

    fun analyzeInspectedModelWithAi() {
        val asset = _inspectedAsset.value ?: return
        _aiState.value = AiInspectorUiState.Loading

        val requester = previewSnapshotRequester
        if (requester != null) {
            requester { bitmap ->
                runAiAnalysisCoroutine(asset, bitmap)
            }
        } else {
            runAiAnalysisCoroutine(asset, null)
        }
    }

    private fun runAiAnalysisCoroutine(asset: MeshAsset, previewBitmap: Bitmap?) {
        viewModelScope.launch {
            try {
                val analysis = aiAgent.analyzeModel(asset, previewBitmap)
                _aiState.value = AiInspectorUiState.Success(analysis)

                val currentEntity = _inspectedEntity.value
                if (currentEntity != null && !currentEntity.id.startsWith("builtin_")) {
                    val updated = currentEntity.copy(
                        aiAnalyzed = true,
                        aiIdentifiedObject = analysis.identifiedObject,
                        aiAssetType = analysis.assetType,
                        aiGameCategory = analysis.gameCategory,
                        aiOrientationNotes = analysis.orientationAnalysis,
                        aiColliderType = analysis.colliderType,
                        aiRecommendedScale = analysis.recommendedScale,
                        aiPlacementNotes = analysis.placementAndCollision,
                        aiMaterialNotes = analysis.materialAndTextureAdvice,
                        aiSummary = analysis.summaryNotes
                    )
                    repository.saveImportedModel(updated)
                    _inspectedEntity.value = updated
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI model inspection failed", e)
                _aiState.value = AiInspectorUiState.Error(
                    e.localizedMessage ?: "AI Model Agent could not complete inspection."
                )
            } finally {
                previewBitmap?.recycle()
            }
        }
    }

    fun clearImportError() {
        _importState.value = ImportUiState.Idle
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    // --- World Editing & Placement ---
    fun addModelToActiveWorld(
        modelId: String,
        applyAiScale: Boolean = true,
        openEditorAfter: Boolean = true
    ) {
        viewModelScope.launch {
            val asset = ensureAssetLoaded(modelId) ?: return@launch
            val entity = repository.getImportedModel(modelId)
            val catalogItem = PakistaniBuiltInAssets.catalog.find { it.id == modelId }

            val recScale = if (applyAiScale && entity?.aiAnalyzed == true) {
                entity.aiRecommendedScale
            } else 1.0f

            val collider = entity?.aiColliderType?.ifBlank { "Box Collider" }
                ?: catalogItem?.defaultCollider
                ?: "Box Collider"

            val cam = _cameraState.value
            val px = snapIfEnabled(cam.targetX)
            val pz = snapIfEnabled(cam.targetZ)
            val groundY = -asset.minBounds[1] * recScale

            val instance = RenderObjectInstance(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                modelId = asset.id,
                label = entity?.aiIdentifiedObject?.ifBlank { asset.name } ?: asset.name,
                posX = px,
                posY = groundY,
                posZ = pz,
                rotX = 0f,
                rotY = 0f,
                rotZ = 0f,
                scaleX = recScale,
                scaleY = recScale,
                scaleZ = recScale,
                colliderType = collider
            )
            _placedObjects.value = _placedObjects.value + instance
            _selectedObjectId.value = instance.id
            _statusMessage.value = "Added '${instance.label}' to map."
            if (openEditorAfter) {
                navigateTo(AppScreen.MAP_EDITOR)
            }
        }
    }

    fun switchBuiltInOrImportedMap(mapId: String) {
        viewModelScope.launch {
            val proj = _activeProject.value ?: return@launch
            val mapAsset = ensureAssetLoaded(mapId) ?: return@launch
            _activeMapAsset.value = mapAsset
            val updated = proj.copy(activeMapId = mapId)
            _activeProject.value = updated
            repository.saveProjectAndObjects(updated, _placedObjects.value)
            _statusMessage.value = "Environment switched to ${mapAsset.name}"
        }
    }

    fun selectObject(id: String?) {
        _selectedObjectId.value = id
    }

    fun setTransformTool(tool: TransformTool) {
        _activeTransformTool.value = tool
    }

    fun setAxisLock(axis: AxisLock) {
        _activeAxisLock.value = axis
    }

    fun toggleGridSnap() {
        _gridSnapEnabled.value = !_gridSnapEnabled.value
    }

    fun setSkyPreset(preset: SkyPreset) {
        _skyPreset.value = preset
    }

    fun moveSelectedObject(dx: Float, dy: Float, dz: Float) {
        val selId = _selectedObjectId.value ?: return
        _placedObjects.value = _placedObjects.value.map { obj ->
            if (obj.id != selId) obj
            else obj.copy(
                posX = snapIfEnabled(obj.posX + dx),
                posY = (obj.posY + dy).coerceIn(-20f, 100f),
                posZ = snapIfEnabled(obj.posZ + dz)
            )
        }
    }

    fun rotateSelectedObject(rx: Float, ry: Float, rz: Float) {
        val selId = _selectedObjectId.value ?: return
        _placedObjects.value = _placedObjects.value.map { obj ->
            if (obj.id != selId) obj
            else obj.copy(
                rotX = (obj.rotX + rx) % 360f,
                rotY = (obj.rotY + ry) % 360f,
                rotZ = (obj.rotZ + rz) % 360f
            )
        }
    }

    fun scaleSelectedObject(factor: Float) {
        val selId = _selectedObjectId.value ?: return
        _placedObjects.value = _placedObjects.value.map { obj ->
            if (obj.id != selId) obj
            else {
                val nx = (obj.scaleX * factor).coerceIn(0.1f, 25f)
                val ny = (obj.scaleY * factor).coerceIn(0.1f, 25f)
                val nz = (obj.scaleZ * factor).coerceIn(0.1f, 25f)
                obj.copy(scaleX = nx, scaleY = ny, scaleZ = nz)
            }
        }
    }

    fun snapSelectedToGround() {
        val selId = _selectedObjectId.value ?: return
        _placedObjects.value = _placedObjects.value.map { obj ->
            if (obj.id != selId) obj
            else {
                val asset = _loadedAssets.value[obj.modelId]
                val floorY = if (asset != null) -asset.minBounds[1] * obj.scaleY else 0f
                obj.copy(posY = floorY)
            }
        }
        _statusMessage.value = "Aligned object to ground."
    }

    fun duplicateSelectedObject() {
        val selId = _selectedObjectId.value ?: return
        val src = _placedObjects.value.find { it.id == selId } ?: return
        val copyObj = src.copy(
            id = "obj_${UUID.randomUUID().toString().take(8)}",
            label = "${src.label} Copy",
            posX = src.posX + 3f,
            posZ = src.posZ + 3f
        )
        _placedObjects.value = _placedObjects.value + copyObj
        _selectedObjectId.value = copyObj.id
        _statusMessage.value = "Duplicated ${src.label}"
    }

    fun deleteSelectedObject() {
        val selId = _selectedObjectId.value ?: return
        _placedObjects.value = _placedObjects.value.filterNot { it.id == selId }
        _selectedObjectId.value = null
        _statusMessage.value = "Removed object from map."
    }

    fun saveProjectNow() {
        viewModelScope.launch {
            val current = _activeProject.value ?: return@launch
            val updated = current.copy(
                skyPresetName = _skyPreset.value.name,
                gridSnapEnabled = _gridSnapEnabled.value,
                gridSize = _gridSize.value,
                playerSpawnX = _playerState.value.x,
                playerSpawnY = _playerState.value.y,
                playerSpawnZ = _playerState.value.z,
                playerYawDeg = _playerState.value.yawDeg,
                preferredCameraMode = _gameViewMode.value.name
            )
            _activeProject.value = updated
            repository.saveProjectAndObjects(updated, _placedObjects.value)
            _statusMessage.value = "Project & ${_placedObjects.value.size} objects saved permanently!"
        }
    }

    // --- Camera Controls ---
    fun setCameraMode(mode: CameraMode) {
        _cameraMode.value = mode
        if (mode == CameraMode.FIRST_PERSON_GAME || mode == CameraMode.THIRD_PERSON_GAME) {
            _gameViewMode.value = mode
        }
    }

    fun toggleGamePerspective() {
        val next = if (_gameViewMode.value == CameraMode.THIRD_PERSON_GAME) {
            CameraMode.FIRST_PERSON_GAME
        } else {
            CameraMode.THIRD_PERSON_GAME
        }
        _gameViewMode.value = next
        _cameraMode.value = next
    }

    fun onViewportOrbitDelta(dx: Float, dy: Float) {
        if (_currentScreen.value == AppScreen.GAME_MODE) {
            val p = _playerState.value
            _playerState.value = p.copy(
                yawDeg = (p.yawDeg - dx * 0.35f) % 360f,
                pitchDeg = (p.pitchDeg + dy * 0.25f).coerceIn(-45f, 55f)
            )
        } else {
            val c = _cameraState.value
            _cameraState.value = c.copy(
                yawDeg = (c.yawDeg - dx * 0.35f) % 360f,
                pitchDeg = (c.pitchDeg + dy * 0.28f).coerceIn(4f, 84f)
            )
        }
    }

    fun onViewportPanDelta(dx: Float, dy: Float) {
        if (_currentScreen.value == AppScreen.GAME_MODE) return
        val c = _cameraState.value
        val yawRad = Math.toRadians(c.yawDeg.toDouble())
        val rightX = cos(yawRad).toFloat()
        val rightZ = -sin(yawRad).toFloat()
        val fwdX = -sin(yawRad).toFloat()
        val fwdZ = -cos(yawRad).toFloat()
        val panSpeed = (c.distance * 0.0022f).coerceIn(0.02f, 0.25f)

        _cameraState.value = c.copy(
            targetX = (c.targetX - rightX * dx * panSpeed + fwdX * dy * panSpeed).coerceIn(-150f, 150f),
            targetZ = (c.targetZ - rightZ * dx * panSpeed + fwdZ * dy * panSpeed).coerceIn(-150f, 150f)
        )
    }

    fun onViewportZoomScale(scaleFactor: Float) {
        if (_currentScreen.value == AppScreen.GAME_MODE) return
        val c = _cameraState.value
        val nextDist = (c.distance / scaleFactor).coerceIn(3f, 140f)
        _cameraState.value = c.copy(distance = nextDist)
    }

    fun moveFreeCamera(forward: Float, strafe: Float, vertical: Float) {
        val c = _cameraState.value
        val yawRad = Math.toRadians(c.yawDeg.toDouble())
        val fwdX = -sin(yawRad).toFloat()
        val fwdZ = -cos(yawRad).toFloat()
        val rightX = cos(yawRad).toFloat()
        val rightZ = -sin(yawRad).toFloat()
        _cameraState.value = c.copy(
            targetX = (c.targetX + fwdX * forward + rightX * strafe).coerceIn(-150f, 150f),
            targetY = (c.targetY + vertical).coerceIn(0.2f, 60f),
            targetZ = (c.targetZ + fwdZ * forward + rightZ * strafe).coerceIn(-150f, 150f)
        )
    }

    fun resetCamera() {
        val map = _activeMapAsset.value
        val dist = if (map != null) {
            max(map.width, map.depth).coerceIn(18f, 85f) * 0.45f
        } else 26f
        _cameraState.value = CameraState(
            targetX = 0f,
            targetY = 1.5f,
            targetZ = 0f,
            yawDeg = 38f,
            pitchDeg = 26f,
            distance = dist
        )
    }

    fun toggleMiniMapModal(show: Boolean) {
        _showMiniMapModal.value = show
    }

    // --- Game Loop & Collision ---
    private fun startGameLoop() {
        if (gameLoopJob?.isActive == true) return
        gameLoopJob = viewModelScope.launch {
            var lastTime = System.currentTimeMillis()
            while (isActive) {
                delay(16L)
                val now = System.currentTimeMillis()
                val dt = ((now - lastTime) / 1000f).coerceIn(0.005f, 0.05f)
                lastTime = now
                stepPlayerPhysics(dt)
            }
        }
    }

    private fun stopGameLoop() {
        gameLoopJob?.cancel()
        gameLoopJob = null
        joystickX = 0f
        joystickY = 0f
    }

    fun triggerPlayerJump() {
        val p = _playerState.value
        if (p.y <= 0.05f) {
            _playerState.value = p.copy(velocityY = 7.8f)
        }
    }

    private fun stepPlayerPhysics(dt: Float) {
        val p = _playerState.value
        val jx = joystickX
        val jy = joystickY

        var nx = p.x
        var nz = p.z
        if (kotlin.math.abs(jx) > 0.05f || kotlin.math.abs(jy) > 0.05f) {
            val speed = if (isSprinting) 13.5f else 7.5f
            val yawRad = Math.toRadians(p.yawDeg.toDouble())
            val fwdX = sin(yawRad).toFloat()
            val fwdZ = cos(yawRad).toFloat()
            val rightX = -cos(yawRad).toFloat()
            val rightZ = sin(yawRad).toFloat()

            // jy up on screen is negative -> forward (+1)
            val moveFwd = -jy
            val moveRight = jx
            val candX = (p.x + (fwdX * moveFwd + rightX * moveRight) * speed * dt).coerceIn(-62f, 62f)
            val candZ = (p.z + (fwdZ * moveFwd + rightZ * moveRight) * speed * dt).coerceIn(-62f, 62f)

            if (!collidesWithWorld(candX, p.y, candZ)) {
                nx = candX
                nz = candZ
            } else {
                // Slide along X or Z independently
                if (!collidesWithWorld(candX, p.y, p.z)) nx = candX
                if (!collidesWithWorld(p.x, p.y, candZ)) nz = candZ
            }
        }

        var ny = p.y + p.velocityY * dt
        var vy = p.velocityY - 20f * dt
        if (ny <= 0f) {
            ny = 0f
            vy = 0f
        }

        if (nx != p.x || ny != p.y || nz != p.z || vy != p.velocityY) {
            _playerState.value = p.copy(x = nx, y = ny, z = nz, velocityY = vy)
        }
    }

    private fun collidesWithWorld(px: Float, py: Float, pz: Float): Boolean {
        if (py > 3.5f) return false
        val playerRadius = 0.55f
        for (obj in _placedObjects.value) {
            if (obj.colliderType.contains("Pass", ignoreCase = true) ||
                obj.colliderType.contains("Walkable", ignoreCase = true)
            ) {
                continue
            }
            val asset = _loadedAssets.value[obj.modelId] ?: continue
            val halfW = (asset.width * obj.scaleX) * 0.45f + playerRadius
            val halfD = (asset.depth * obj.scaleZ) * 0.45f + playerRadius
            if (kotlin.math.abs(px - obj.posX) < halfW && kotlin.math.abs(pz - obj.posZ) < halfD) {
                return true
            }
        }
        return false
    }

    private fun snapIfEnabled(value: Float): Float {
        if (!_gridSnapEnabled.value) return value
        val step = _gridSize.value.coerceAtLeast(0.25f)
        return round(value / step) * step
    }

    override fun onCleared() {
        super.onCleared()
        stopGameLoop()
    }
}
