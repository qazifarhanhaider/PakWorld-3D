package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine3d.AxisLock
import com.example.engine3d.CameraMode
import com.example.engine3d.CameraState
import com.example.engine3d.Engine3DViewport
import com.example.engine3d.MeshAsset
import com.example.engine3d.RenderObjectInstance
import com.example.engine3d.SkyPreset
import com.example.engine3d.TransformTool
import com.example.ui.theme.AxisBlue
import com.example.ui.theme.AxisGreen
import com.example.ui.theme.AxisRed
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.GizmoCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PakEmerald
import com.example.ui.theme.SandstoneGold
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MapEditorScreen(
    activeMapAsset: MeshAsset?,
    loadedAssets: Map<String, MeshAsset>,
    placedObjects: List<RenderObjectInstance>,
    selectedObject: RenderObjectInstance?,
    cameraState: CameraState,
    cameraMode: CameraMode,
    skyPreset: SkyPreset,
    gridSnapEnabled: Boolean,
    activeTool: TransformTool,
    activeAxisLock: AxisLock,
    onBack: () -> Unit,
    onOrbitDelta: (Float, Float) -> Unit,
    onPanDelta: (Float, Float) -> Unit,
    onZoomScale: (Float) -> Unit,
    onObjectTapped: (String?) -> Unit,
    onResetCamera: () -> Unit,
    onToggleCameraMode: () -> Unit,
    onMoveFreeCam: (Float, Float, Float) -> Unit,
    onToggleGridSnap: () -> Unit,
    onOpenMiniMap: () -> Unit,
    onImportModelIntoScene: () -> Unit,
    onOpenLibraryToAdd: () -> Unit,
    onSetTransformTool: (TransformTool) -> Unit,
    onSetAxisLock: (AxisLock) -> Unit,
    onMoveSelected: (Float, Float, Float) -> Unit,
    onRotateSelected: (Float, Float, Float) -> Unit,
    onScaleSelected: (Float) -> Unit,
    onGroundAlign: () -> Unit,
    onDuplicateSelected: () -> Unit,
    onDeleteSelected: () -> Unit,
    onInspectSelectedWithAi: (String) -> Unit,
    onSaveMap: () -> Unit,
    onPlayGame: () -> Unit
) {
    BackHandler(onBack = onBack)

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        // Full-Screen Real-Time 3D Editor Viewport
        Engine3DViewport(
            modifier = Modifier.fillMaxSize().testTag("editor_3d_viewport"),
            isPreviewOnly = false,
            activeMapAsset = activeMapAsset,
            loadedAssets = loadedAssets,
            instances = placedObjects,
            selectedObjectId = selectedObject?.id,
            skyPreset = skyPreset,
            showGrid = true,
            isEditMode = true,
            cameraMode = cameraMode,
            cameraState = cameraState,
            activeTool = activeTool,
            activeAxisLock = activeAxisLock,
            onOrbitDelta = onOrbitDelta,
            onPanDelta = onPanDelta,
            onZoomScale = onZoomScale,
            onObjectTapped = onObjectTapped
        )

        // Top Studio Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.82f))
                        .border(1.dp, SlateBorder, CircleShape)
                        .testTag("editor_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Dashboard", tint = TextPrimary)
                }

                FilterChip(
                    selected = cameraMode == CameraMode.FREE_FLY,
                    onClick = onToggleCameraMode,
                    label = { Text(cameraMode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GizmoCyan,
                        selectedLabelColor = ObsidianBg,
                        containerColor = ObsidianBg.copy(alpha = 0.82f),
                        labelColor = TextPrimary
                    ),
                    modifier = Modifier.testTag("editor_camera_mode_chip")
                )

                IconButton(
                    onClick = onResetCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.82f))
                        .border(1.dp, SlateBorder, CircleShape)
                        .testTag("editor_reset_cam")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset camera", tint = TextPrimary)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleGridSnap,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (gridSnapEnabled) PakEmerald.copy(alpha = 0.25f) else ObsidianBg.copy(alpha = 0.82f))
                        .border(1.dp, if (gridSnapEnabled) PakEmerald else SlateBorder, CircleShape)
                        .testTag("editor_grid_snap_toggle")
                ) {
                    Icon(
                        Icons.Rounded.GridOn,
                        contentDescription = "Toggle grid snapping",
                        tint = if (gridSnapEnabled) PakEmerald else TextSecondary
                    )
                }

                IconButton(
                    onClick = onSaveMap,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.82f))
                        .border(1.dp, SandstoneGold.copy(alpha = 0.7f), CircleShape)
                        .testTag("editor_save_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = "Save map", tint = SandstoneGold)
                }

                IconButton(
                    onClick = onOpenMiniMap,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.82f))
                        .border(1.dp, PakEmerald.copy(alpha = 0.7f), CircleShape)
                        .testTag("editor_minimap_icon")
                ) {
                    Icon(Icons.Rounded.Map, contentDescription = "Mini map", tint = PakEmerald)
                }

                Button(
                    onClick = onPlayGame,
                    colors = ButtonDefaults.buttonColors(containerColor = PakEmerald, contentColor = ObsidianBg),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.height(44.dp).testTag("editor_play_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Free-Camera Movement Controls when FREE_FLY is enabled
        if (cameraMode == CameraMode.FREE_FLY) {
            Surface(
                color = ObsidianBg.copy(alpha = 0.78f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 12.dp)
                    .border(1.dp, GizmoCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("FREE CAM", style = MaterialTheme.typography.labelSmall, color = GizmoCyan)
                    IconButton(onClick = { onMoveFreeCam(3.5f, 0f, 0f) }) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Fly forward", tint = TextPrimary)
                    }
                    Row {
                        IconButton(onClick = { onMoveFreeCam(0f, -3.5f, 0f) }) {
                            Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "Fly left", tint = TextPrimary)
                        }
                        IconButton(onClick = { onMoveFreeCam(0f, 3.5f, 0f) }) {
                            Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "Fly right", tint = TextPrimary)
                        }
                    }
                    IconButton(onClick = { onMoveFreeCam(-3.5f, 0f, 0f) }) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Fly back", tint = TextPrimary)
                    }
                    Row {
                        OutlinedButton(
                            onClick = { onMoveFreeCam(0f, 0f, 2f) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(34.dp)
                        ) { Text("+Y", style = MaterialTheme.typography.labelSmall, color = PakEmerald) }
                        Spacer(modifier = Modifier.width(4.dp))
                        OutlinedButton(
                            onClick = { onMoveFreeCam(0f, 0f, -2f) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(34.dp)
                        ) { Text("-Y", style = MaterialTheme.typography.labelSmall, color = SandstoneGold) }
                    }
                }
            }
        }

        // Bottom Controls: either Selected Object Transform Dock OR Add Object Prompt + "+" Import FAB
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (selectedObject == null) {
                            "Tap any 3D object to select & transform"
                        } else {
                            "${selectedObject.label} • Pos(%.1f, %.1f, %.1f)".format(
                                selectedObject.posX, selectedObject.posY, selectedObject.posZ
                            )
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selectedObject == null) TextSecondary else GizmoCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenLibraryToAdd,
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = SlateSurface.copy(alpha = 0.92f),
                            contentColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp).testTag("editor_library_add_button")
                    ) {
                        Text("Asset Kit", fontWeight = FontWeight.SemiBold)
                    }

                    FloatingActionButton(
                        onClick = onImportModelIntoScene,
                        containerColor = SandstoneGold,
                        contentColor = ObsidianBg,
                        modifier = Modifier.size(52.dp).testTag("editor_plus_import_fab")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Import OBJ/GLB/GLTF into scene")
                    }
                }
            }

            if (selectedObject != null) {
                Spacer(modifier = Modifier.height(8.dp))
                SelectedTransformDock(
                    selected = selectedObject,
                    activeTool = activeTool,
                    activeAxisLock = activeAxisLock,
                    onSetTool = onSetToolSafe(onSetTransformTool),
                    onSetAxisLock = onSetAxisLock,
                    onMove = onMoveSelected,
                    onRotate = onRotateSelected,
                    onScale = onScaleSelected,
                    onGroundAlign = onGroundAlign,
                    onDuplicate = onDuplicateSelected,
                    onDelete = onDeleteSelected,
                    onInspectAi = { onInspectSelectedWithAi(selectedObject.modelId) }
                )
            }
        }
    }
}

private fun onSetToolSafe(cb: (TransformTool) -> Unit): (TransformTool) -> Unit = cb

@Composable
private fun SelectedTransformDock(
    selected: RenderObjectInstance,
    activeTool: TransformTool,
    activeAxisLock: AxisLock,
    onSetTool: (TransformTool) -> Unit,
    onSetAxisLock: (AxisLock) -> Unit,
    onMove: (Float, Float, Float) -> Unit,
    onRotate: (Float, Float, Float) -> Unit,
    onScale: (Float) -> Unit,
    onGroundAlign: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onInspectAi: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface.copy(alpha = 0.95f)),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            // Mode tabs + Quick object actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TransformToolChip("Move", Icons.Rounded.OpenWith, activeTool == TransformTool.MOVE) {
                        onSetTool(TransformTool.MOVE)
                    }
                    TransformToolChip("Rotate", Icons.Rounded.RotateRight, activeTool == TransformTool.ROTATE) {
                        onSetTool(TransformTool.ROTATE)
                    }
                    TransformToolChip("Scale", Icons.Rounded.ZoomOutMap, activeTool == TransformTool.SCALE) {
                        onSetTool(TransformTool.SCALE)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    IconButton(onClick = onGroundAlign, modifier = Modifier.size(40.dp).testTag("editor_ground_align")) {
                        Icon(Icons.Rounded.VerticalAlignBottom, contentDescription = "Align to ground", tint = PakEmerald)
                    }
                    IconButton(onClick = onDuplicate, modifier = Modifier.size(40.dp).testTag("editor_duplicate_obj")) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Duplicate object", tint = GizmoCyan)
                    }
                    IconButton(onClick = onInspectAi, modifier = Modifier.size(40.dp).testTag("editor_ai_inspect_obj")) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI inspect object", tint = SandstoneGold)
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(40.dp).testTag("editor_delete_obj")) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete object", tint = ErrorCrimson)
                    }
                }
            }

            // Axis Filter Row
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AxisLock.entries.forEach { axis ->
                    val axisColor = when (axis) {
                        AxisLock.X -> AxisRed
                        AxisLock.Y -> AxisGreen
                        AxisLock.Z -> AxisBlue
                        AxisLock.NONE -> GizmoCyan
                    }
                    FilterChip(
                        selected = activeAxisLock == axis,
                        onClick = { onSetAxisLock(axis) },
                        label = { Text(axis.label, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = axisColor.copy(alpha = 0.25f),
                            selectedLabelColor = axisColor,
                            containerColor = SlateSurfaceVariant,
                            labelColor = TextSecondary
                        ),
                        modifier = Modifier.height(34.dp)
                    )
                }
            }

            // Active Transform Controls
            when (activeTool) {
                TransformTool.MOVE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StepButton("Left (-X)", Modifier.weight(1f)) { onMove(-1f, 0f, 0f) }
                        StepButton("Right (+X)", Modifier.weight(1f)) { onMove(1f, 0f, 0f) }
                        StepButton("Fwd (-Z)", Modifier.weight(1f)) { onMove(0f, 0f, -1f) }
                        StepButton("Back (+Z)", Modifier.weight(1f)) { onMove(0f, 0f, 1f) }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StepButton("Up (+Y)", Modifier.weight(1f)) { onMove(0f, 0.5f, 0f) }
                        StepButton("Down (-Y)", Modifier.weight(1f)) { onMove(0f, -0.5f, 0f) }
                    }
                }

                TransformTool.ROTATE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StepButton("Yaw -15°", Modifier.weight(1f)) { onRotate(0f, -15f, 0f) }
                        StepButton("Yaw +15°", Modifier.weight(1f)) { onRotate(0f, 15f, 0f) }
                        StepButton("Pitch +15°", Modifier.weight(1f)) { onRotate(15f, 0f, 0f) }
                        StepButton("Roll +15°", Modifier.weight(1f)) { onRotate(0f, 0f, 15f) }
                    }
                }

                TransformTool.SCALE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StepButton("-20%", Modifier.weight(1f)) { onScale(0.8f) }
                        StepButton("-5%", Modifier.weight(1f)) { onScale(0.95f) }
                        Text(
                            text = "%.2fx".format(selected.scaleX),
                            style = MaterialTheme.typography.labelLarge,
                            color = PakEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        StepButton("+5%", Modifier.weight(1f)) { onScale(1.05f) }
                        StepButton("+20%", Modifier.weight(1f)) { onScale(1.25f) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransformToolChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = PakEmerald,
            selectedLabelColor = ObsidianBg,
            selectedLeadingIconColor = ObsidianBg,
            containerColor = SlateSurfaceVariant,
            labelColor = TextPrimary,
            iconColor = TextSecondary
        )
    )
}

@Composable
private fun StepButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier.height(42.dp)
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
    }
}
