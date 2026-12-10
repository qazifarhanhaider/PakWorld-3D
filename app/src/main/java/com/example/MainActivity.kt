package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.engine3d.CameraMode
import com.example.ui.AiInspectorScreen
import com.example.ui.AppScreen
import com.example.ui.DashboardScreen
import com.example.ui.GameModeScreen
import com.example.ui.ImportMapPreviewScreen
import com.example.ui.ImportStatusOverlay
import com.example.ui.MainViewModel
import com.example.ui.MapEditorScreen
import com.example.ui.ModelLibraryScreen
import com.example.ui.WorldMiniMapModal
import com.example.ui.theme.PakWorldTheme

class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check BEFORE any UI or Firebase AI operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            PakWorldTheme {
                PakWorldApp(viewModel = mainViewModel)
            }
        }
    }
}

@Composable
fun PakWorldApp(viewModel: MainViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activeProject by viewModel.activeProject.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val importedModels by viewModel.importedModels.collectAsStateWithLifecycle()
    val loadedAssets by viewModel.loadedAssets.collectAsStateWithLifecycle()
    val activeMapAsset by viewModel.activeMapAsset.collectAsStateWithLifecycle()
    val placedObjects by viewModel.placedObjects.collectAsStateWithLifecycle()
    val selectedObjectId by viewModel.selectedObjectId.collectAsStateWithLifecycle()
    val cameraState by viewModel.cameraState.collectAsStateWithLifecycle()
    val cameraMode by viewModel.cameraMode.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val skyPreset by viewModel.skyPreset.collectAsStateWithLifecycle()
    val gridSnapEnabled by viewModel.gridSnapEnabled.collectAsStateWithLifecycle()
    val activeTransformTool by viewModel.activeTransformTool.collectAsStateWithLifecycle()
    val activeAxisLock by viewModel.activeAxisLock.collectAsStateWithLifecycle()
    val importState by viewModel.importState.collectAsStateWithLifecycle()
    val pendingMapImport by viewModel.pendingMapImport.collectAsStateWithLifecycle()
    val inspectedAsset by viewModel.inspectedAsset.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val showMiniMapModal by viewModel.showMiniMapModal.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    // Android Storage Access Framework (zero storage permissions needed) for .obj, .glb, .gltf
    val mapPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importMapFile(uri)
    }

    val modelPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importModelFile(uri)
    }

    val launchMapPicker = {
        mapPickerLauncher.launch(arrayOf("*/*"))
    }
    val launchModelPicker = {
        modelPickerLauncher.launch(arrayOf("*/*"))
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (currentScreen == AppScreen.DASHBOARD) innerPadding.calculateBottomPadding() else 0.dp)
        ) {
            when (currentScreen) {
                AppScreen.DASHBOARD -> {
                    DashboardScreen(
                        activeProject = activeProject,
                        allProjects = allProjects,
                        activeMapAsset = activeMapAsset,
                        loadedAssets = loadedAssets,
                        placedObjects = placedObjects,
                        cameraState = cameraState,
                        skyPreset = skyPreset,
                        onOrbitDelta = viewModel::onViewportOrbitDelta,
                        onPanDelta = viewModel::onViewportPanDelta,
                        onZoomScale = viewModel::onViewportZoomScale,
                        onResetCamera = viewModel::resetCamera,
                        onImportMapClick = launchMapPicker,
                        onImportModelClick = launchModelPicker,
                        onOpenAiAnalyzer = {
                            val targetId = importedModels.firstOrNull { !it.isMapEnvironment }?.id
                                ?: placedObjects.firstOrNull()?.modelId
                                ?: "builtin_jingle_truck"
                            viewModel.openAiInspectorForModel(targetId)
                        },
                        onAddToGameClick = { viewModel.navigateTo(AppScreen.MODEL_LIBRARY) },
                        onOpenMapEditor = { viewModel.navigateTo(AppScreen.MAP_EDITOR) },
                        onSaveProject = viewModel::saveProjectNow,
                        onPlayGame = { viewModel.navigateTo(AppScreen.GAME_MODE) },
                        onOpenModelLibrary = { viewModel.navigateTo(AppScreen.MODEL_LIBRARY) },
                        onOpenMiniMap = { viewModel.toggleMiniMapModal(true) },
                        onSelectProject = viewModel::loadProjectById,
                        onSelectSkyPreset = viewModel::setSkyPreset,
                        onQuickAddBuiltIn = { id ->
                            viewModel.addModelToActiveWorld(id, applyAiScale = true, openEditorAfter = true)
                        },
                        onSwitchMapPreset = viewModel::switchBuiltInOrImportedMap
                    )
                }

                AppScreen.IMPORT_MAP_PREVIEW -> {
                    ImportMapPreviewScreen(
                        pendingMap = pendingMapImport,
                        onBack = viewModel::navigateBack,
                        onSaveMap = viewModel::saveImportedMapAsWorld
                    )
                }

                AppScreen.AI_INSPECTOR -> {
                    AiInspectorScreen(
                        asset = inspectedAsset,
                        aiState = aiState,
                        onBack = viewModel::navigateBack,
                        onRegisterSnapshotRequester = viewModel::registerPreviewSnapshotRequester,
                        onAnalyzeModel = viewModel::analyzeInspectedModelWithAi,
                        onAddToGame = { id, applyScale ->
                            viewModel.addModelToActiveWorld(id, applyAiScale = applyScale, openEditorAfter = true)
                        }
                    )
                }

                AppScreen.MAP_EDITOR -> {
                    val selectedObj = placedObjects.find { it.id == selectedObjectId }
                    MapEditorScreen(
                        activeMapAsset = activeMapAsset,
                        loadedAssets = loadedAssets,
                        placedObjects = placedObjects,
                        selectedObject = selectedObj,
                        cameraState = cameraState,
                        cameraMode = cameraMode,
                        skyPreset = skyPreset,
                        gridSnapEnabled = gridSnapEnabled,
                        activeTool = activeTransformTool,
                        activeAxisLock = activeAxisLock,
                        onBack = viewModel::navigateBack,
                        onOrbitDelta = viewModel::onViewportOrbitDelta,
                        onPanDelta = viewModel::onViewportPanDelta,
                        onZoomScale = viewModel::onViewportZoomScale,
                        onObjectTapped = viewModel::selectObject,
                        onResetCamera = viewModel::resetCamera,
                        onToggleCameraMode = {
                            val next = if (cameraMode == CameraMode.ORBIT_EDITOR) {
                                CameraMode.FREE_FLY
                            } else {
                                CameraMode.ORBIT_EDITOR
                            }
                            viewModel.setCameraMode(next)
                        },
                        onMoveFreeCam = viewModel::moveFreeCamera,
                        onToggleGridSnap = viewModel::toggleGridSnap,
                        onOpenMiniMap = { viewModel.toggleMiniMapModal(true) },
                        onImportModelIntoScene = launchModelPicker,
                        onOpenLibraryToAdd = { viewModel.navigateTo(AppScreen.MODEL_LIBRARY) },
                        onSetTransformTool = viewModel::setTransformTool,
                        onSetAxisLock = viewModel::setAxisLock,
                        onMoveSelected = viewModel::moveSelectedObject,
                        onRotateSelected = viewModel::rotateSelectedObject,
                        onScaleSelected = viewModel::scaleSelectedObject,
                        onGroundAlign = viewModel::snapSelectedToGround,
                        onDuplicateSelected = viewModel::duplicateSelectedObject,
                        onDeleteSelected = viewModel::deleteSelectedObject,
                        onInspectSelectedWithAi = viewModel::openAiInspectorForModel,
                        onSaveMap = viewModel::saveProjectNow,
                        onPlayGame = { viewModel.navigateTo(AppScreen.GAME_MODE) }
                    )
                }

                AppScreen.GAME_MODE -> {
                    GameModeScreen(
                        activeMapAsset = activeMapAsset,
                        loadedAssets = loadedAssets,
                        placedObjects = placedObjects,
                        playerState = playerState,
                        cameraMode = cameraMode,
                        skyPreset = skyPreset,
                        onExitPlayMode = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                        onLookOrbitDelta = viewModel::onViewportOrbitDelta,
                        onJoystickMoved = { x, y ->
                            viewModel.joystickX = x
                            viewModel.joystickY = y
                        },
                        onSprintChanged = { sprint -> viewModel.isSprinting = sprint },
                        onJump = viewModel::triggerPlayerJump,
                        onTogglePerspective = viewModel::toggleGamePerspective,
                        onOpenMiniMap = { viewModel.toggleMiniMapModal(true) }
                    )
                }

                AppScreen.MODEL_LIBRARY -> {
                    ModelLibraryScreen(
                        importedModels = importedModels,
                        onBack = viewModel::navigateBack,
                        onImportModelClick = launchModelPicker,
                        onImportMapClick = launchMapPicker,
                        onAddObjectToWorld = { id ->
                            viewModel.addModelToActiveWorld(id, applyAiScale = true, openEditorAfter = true)
                        },
                        onLoadMapEnvironment = { mapId ->
                            viewModel.switchBuiltInOrImportedMap(mapId)
                            viewModel.navigateTo(AppScreen.MAP_EDITOR)
                        },
                        onInspectWithAi = viewModel::openAiInspectorForModel
                    )
                }
            }

            if (showMiniMapModal) {
                val isPlaying = currentScreen == AppScreen.GAME_MODE
                WorldMiniMapModal(
                    projectName = activeProject?.name ?: "Pakistan Open World",
                    objects = placedObjects,
                    selectedObjectId = selectedObjectId,
                    playerX = if (isPlaying) playerState.x else cameraState.targetX,
                    playerZ = if (isPlaying) playerState.z else cameraState.targetZ,
                    playerYawDeg = if (isPlaying) playerState.yawDeg else cameraState.yawDeg,
                    onDismiss = { viewModel.toggleMiniMapModal(false) },
                    onEditMap = { viewModel.navigateTo(AppScreen.MAP_EDITOR) },
                    onAddObject = { viewModel.navigateTo(AppScreen.MODEL_LIBRARY) },
                    onSaveMap = viewModel::saveProjectNow
                )
            }

            ImportStatusOverlay(
                importState = importState,
                onDismissError = viewModel::clearImportError
            )
        }
    }
}
