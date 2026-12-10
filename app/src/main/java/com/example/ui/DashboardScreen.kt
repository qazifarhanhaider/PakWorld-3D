package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameProjectEntity
import com.example.engine3d.CameraMode
import com.example.engine3d.CameraState
import com.example.engine3d.Engine3DViewport
import com.example.engine3d.MeshAsset
import com.example.engine3d.PakistaniBuiltInAssets
import com.example.engine3d.RenderObjectInstance
import com.example.engine3d.SkyPreset
import com.example.ui.theme.GizmoCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PakEmerald
import com.example.ui.theme.PakEmeraldDim
import com.example.ui.theme.SandstoneGold
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceElevated
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DashboardScreen(
    activeProject: GameProjectEntity?,
    allProjects: List<GameProjectEntity>,
    activeMapAsset: MeshAsset?,
    loadedAssets: Map<String, MeshAsset>,
    placedObjects: List<RenderObjectInstance>,
    cameraState: CameraState,
    skyPreset: SkyPreset,
    onOrbitDelta: (Float, Float) -> Unit,
    onPanDelta: (Float, Float) -> Unit,
    onZoomScale: (Float) -> Unit,
    onResetCamera: () -> Unit,
    onImportMapClick: () -> Unit,
    onImportModelClick: () -> Unit,
    onOpenAiAnalyzer: () -> Unit,
    onAddToGameClick: () -> Unit,
    onOpenMapEditor: () -> Unit,
    onSaveProject: () -> Unit,
    onPlayGame: () -> Unit,
    onOpenModelLibrary: () -> Unit,
    onOpenMiniMap: () -> Unit,
    onSelectProject: (String) -> Unit,
    onSelectSkyPreset: (SkyPreset) -> Unit,
    onQuickAddBuiltIn: (String) -> Unit,
    onSwitchMapPreset: (String) -> Unit
) {
    var showProjectMenu by remember { mutableStateOf(false) }
    var showSkyMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Studio Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "PAKISTAN OPEN WORLD 3D",
                    style = MaterialTheme.typography.labelMedium,
                    color = PakEmerald
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clickable { showProjectMenu = true }
                        .testTag("project_selector_chip")
                ) {
                    Text(
                        text = activeProject?.name ?: "Lahore Open World",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.Public,
                        contentDescription = "Switch saved world",
                        tint = SandstoneGold,
                        modifier = Modifier.size(18.dp)
                    )
                    DropdownMenu(
                        expanded = showProjectMenu,
                        onDismissRequest = { showProjectMenu = false }
                    ) {
                        allProjects.forEach { proj ->
                            DropdownMenuItem(
                                text = { Text("${proj.name} (${proj.activeMapId.take(16)})") },
                                onClick = {
                                    showProjectMenu = false
                                    onSelectProject(proj.id)
                                }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box {
                    IconButton(
                        onClick = { showSkyMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SlateSurfaceVariant)
                            .testTag("sky_preset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WbSunny,
                            contentDescription = "Change sky atmosphere",
                            tint = SandstoneGold
                        )
                    }
                    DropdownMenu(
                        expanded = showSkyMenu,
                        onDismissRequest = { showSkyMenu = false }
                    ) {
                        SkyPreset.entries.forEach { preset ->
                            DropdownMenuItem(
                                text = { Text(preset.displayName) },
                                onClick = {
                                    showSkyMenu = false
                                    onSelectSkyPreset(preset)
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = onPlayGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PakEmerald,
                        contentColor = ObsidianBg
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("play_game_button")
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Play Game", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Large Interactive 3D Map Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, SlateBorder, RoundedCornerShape(22.dp))
                .testTag("dashboard_3d_preview")
        ) {
            Engine3DViewport(
                modifier = Modifier.fillMaxSize(),
                isPreviewOnly = false,
                activeMapAsset = activeMapAsset,
                loadedAssets = loadedAssets,
                instances = placedObjects,
                selectedObjectId = null,
                skyPreset = skyPreset,
                showGrid = true,
                isEditMode = false,
                cameraMode = CameraMode.ORBIT_EDITOR,
                cameraState = cameraState,
                onOrbitDelta = onOrbitDelta,
                onPanDelta = onPanDelta,
                onZoomScale = onZoomScale
            )

            // Top-left live map stats badge
            Surface(
                color = ObsidianBg.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                    Text(
                        text = activeMapAsset?.name ?: "Active World",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Text(
                        text = "${placedObjects.size} objects • ${skyPreset.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PakEmerald
                    )
                }
            }

            // Top-right small Map Icon + Camera Reset
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onResetCamera,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(1.dp, SlateBorder, CircleShape)
                        .testTag("reset_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset camera position",
                        tint = TextPrimary
                    )
                }
                IconButton(
                    onClick = onOpenMiniMap,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ObsidianBg.copy(alpha = 0.78f))
                        .border(1.dp, PakEmerald.copy(alpha = 0.7f), CircleShape)
                        .testTag("dashboard_minimap_icon")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Map,
                        contentDescription = "Open mini map",
                        tint = PakEmerald
                    )
                }
            }

            // Bottom-left touch hint
            Surface(
                color = ObsidianBg.copy(alpha = 0.70f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Drag: Orbit • Pinch: Zoom • 2-Finger: Pan",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }

            // Prominent + Import 3D Map button anchored on viewport corner
            Button(
                onClick = onImportMapClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SandstoneGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .height(48.dp)
                    .testTag("add_import_map_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Import 3D Map", modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Import 3D Map", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Primary Studio Action Grid (all requested dashboard actions)
        Text(
            text = "STUDIO WORKSPACE",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardActionTile(
                modifier = Modifier.weight(1f),
                title = "Import 3D Model",
                subtitle = "OBJ • GLB • GLTF",
                icon = Icons.Rounded.FileUpload,
                accent = GizmoCyan,
                tag = "import_model_button",
                onClick = onImportModelClick
            )
            DashboardActionTile(
                modifier = Modifier.weight(1f),
                title = "AI Model Analyzer",
                subtitle = "Gemini 3D Agent",
                icon = Icons.Rounded.AutoAwesome,
                accent = SandstoneGold,
                tag = "ai_analyzer_button",
                onClick = onOpenAiAnalyzer
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DashboardActionTile(
                modifier = Modifier.weight(1f),
                title = "Map Editor",
                subtitle = "Gizmos & Snap",
                icon = Icons.Rounded.EditLocationAlt,
                accent = PakEmerald,
                tag = "map_editor_button",
                onClick = onOpenMapEditor
            )
            DashboardActionTile(
                modifier = Modifier.weight(1f),
                title = "Add to Game",
                subtitle = "Place 3D Assets",
                icon = Icons.Rounded.AddBox,
                accent = PakEmerald,
                tag = "add_to_game_button",
                onClick = onAddToGameClick
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilledTonalButton(
                onClick = onSaveProject,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = SlateSurfaceElevated,
                    contentColor = TextPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("save_project_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, tint = SandstoneGold)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Project", fontWeight = FontWeight.SemiBold)
            }

            OutlinedButton(
                onClick = onOpenModelLibrary,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("model_library_button")
            ) {
                Icon(Icons.Rounded.CollectionsBookmark, contentDescription = null, tint = PakEmerald)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Model Library", color = TextPrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Pakistani Environments Quick Switcher
        Text(
            text = "PAKISTAN OPEN WORLD ENVIRONMENTS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        val envPresets = remember { PakistaniBuiltInAssets.catalog.filter { it.isMapEnvironment } }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(envPresets, key = { it.id }) { env ->
                val isSelected = activeMapAsset?.id == env.id
                Card(
                    onClick = { onSwitchMapPreset(env.id) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) PakEmeraldDim else SlateSurface
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .width(210.dp)
                        .border(
                            1.dp,
                            if (isSelected) PakEmerald else SlateBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .testTag("env_card_${env.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = env.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) PakEmerald else SandstoneGold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = env.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = env.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Add Open World Props Carousel
        Text(
            text = "QUICK ADD PAKISTANI ASSETS",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(8.dp))

        val quickProps = remember {
            PakistaniBuiltInAssets.catalog.filter { !it.isMapEnvironment }.take(8)
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 8.dp)
        ) {
            items(quickProps, key = { it.id }) { prop ->
                Card(
                    onClick = { onQuickAddBuiltIn(prop.id) },
                    colors = CardDefaults.cardColors(containerColor = SlateSurfaceVariant),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(156.dp)
                        .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
                        .testTag("quick_add_${prop.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = prop.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = GizmoCyan
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = prop.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "+ Place in World",
                            style = MaterialTheme.typography.labelMedium,
                            color = PakEmerald
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun DashboardActionTile(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .height(78.dp)
            .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        listOf(accent.copy(alpha = 0.12f), Color.Transparent)
                    )
                )
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
