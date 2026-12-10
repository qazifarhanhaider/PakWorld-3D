package com.example.ui

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ai.AiModelAnalysis
import com.example.engine3d.CameraMode
import com.example.engine3d.CameraState
import com.example.engine3d.Engine3DViewport
import com.example.engine3d.ImportedModelResult
import com.example.engine3d.MeshAsset
import com.example.engine3d.SkyPreset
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
fun ImportMapPreviewScreen(
    pendingMap: ImportedModelResult?,
    onBack: () -> Unit,
    onSaveMap: (mapName: String, createSeparateWorld: Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    var mapName by remember(pendingMap) {
        mutableStateOf(pendingMap?.meshAsset?.name ?: "Custom Pakistan World")
    }
    var createSeparateWorld by remember { mutableStateOf(true) }
    var previewCam by remember {
        mutableStateOf(CameraState(targetY = 1.0f, yawDeg = 35f, pitchDeg = 28f, distance = 11f))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("import_map_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
            }
            Column {
                Text("IMPORT 3D MAP PREVIEW", style = MaterialTheme.typography.labelMedium, color = SandstoneGold)
                Text("Configure Imported Environment", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
        ) {
            Engine3DViewport(
                modifier = Modifier.fillMaxSize(),
                isPreviewOnly = true,
                previewAsset = pendingMap?.meshAsset,
                skyPreset = SkyPreset.KARAKORAM_DAY,
                cameraMode = CameraMode.ORBIT_EDITOR,
                cameraState = previewCam,
                onOrbitDelta = { dx, dy ->
                    previewCam = previewCam.copy(
                        yawDeg = previewCam.yawDeg - dx * 0.4f,
                        pitchDeg = (previewCam.pitchDeg + dy * 0.3f).coerceIn(5f, 82f)
                    )
                },
                onZoomScale = { s ->
                    previewCam = previewCam.copy(distance = (previewCam.distance / s).coerceIn(3f, 40f))
                }
            )
            pendingMap?.meshAsset?.let { asset ->
                Surface(
                    color = ObsidianBg.copy(alpha = 0.8f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${asset.format.name} • ${asset.triangleCount} tris • %.1f×%.1f×%.1f".format(
                            asset.width, asset.height, asset.depth
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = PakEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = mapName,
            onValueChange = { mapName = it },
            label = { Text("Map / World Name") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PakEmerald,
                unfocusedBorderColor = SlateBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("map_name_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Save as Separate Game World", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    Text(
                        "Creates an independent saved world project using this 3D map as the main environment.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Switch(
                    checked = createSeparateWorld,
                    onCheckedChange = { createSeparateWorld = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = PakEmerald)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onSaveMap(mapName, createSeparateWorld) },
            colors = ButtonDefaults.buttonColors(containerColor = PakEmerald, contentColor = ObsidianBg),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("save_imported_map_button")
        ) {
            Icon(Icons.Rounded.Public, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Map & Set Active Environment", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AiInspectorScreen(
    asset: MeshAsset?,
    aiState: AiInspectorUiState,
    onBack: () -> Unit,
    onRegisterSnapshotRequester: (((Bitmap?) -> Unit) -> Unit) -> Unit,
    onAnalyzeModel: () -> Unit,
    onAddToGame: (modelId: String, applyAiScale: Boolean) -> Unit
) {
    BackHandler(onBack = onBack)

    var previewYaw by remember { mutableFloatStateOf(38f) }
    var previewPitch by remember { mutableFloatStateOf(24f) }
    var previewDist by remember { mutableFloatStateOf(9.5f) }
    var applyRecommendedScale by remember { mutableStateOf(true) }

    LaunchedEffect(asset?.id) {
        previewYaw = 38f
        previewPitch = 24f
        previewDist = 9.5f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("ai_inspector_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text("AI 3D MODEL AGENT", style = MaterialTheme.typography.labelMedium, color = GizmoCyan)
                    Text(
                        text = asset?.name ?: "Model Inspector",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                }
            }
            if (asset != null) {
                Surface(
                    color = SlateSurfaceVariant,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = asset.format.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = SandstoneGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Live 3D Model Preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.5.dp, SlateBorder, RoundedCornerShape(20.dp))
                .testTag("ai_model_preview_viewport")
        ) {
            Engine3DViewport(
                modifier = Modifier.fillMaxSize(),
                isPreviewOnly = true,
                previewAsset = asset,
                skyPreset = SkyPreset.KARAKORAM_DAY,
                cameraMode = CameraMode.ORBIT_EDITOR,
                cameraState = CameraState(
                    targetX = 0f,
                    targetY = 1.6f,
                    targetZ = 0f,
                    yawDeg = previewYaw,
                    pitchDeg = previewPitch,
                    distance = previewDist
                ),
                onOrbitDelta = { dx, dy ->
                    previewYaw -= dx * 0.45f
                    previewPitch = (previewPitch + dy * 0.35f).coerceIn(5f, 82f)
                },
                onZoomScale = { s ->
                    previewDist = (previewDist / s).coerceIn(3f, 25f)
                },
                onSnapshotRequesterReady = onRegisterSnapshotRequester
            )

            if (asset != null) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "${asset.vertexCount} verts • ${asset.triangleCount} tris • ${asset.subMeshes.size} parts",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Geometry Telemetry Row
        if (asset != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryChip(
                    modifier = Modifier.weight(1f),
                    label = "RAW BOUNDS",
                    value = "%.2f×%.2f×%.2f".format(asset.width, asset.height, asset.depth)
                )
                TelemetryChip(
                    modifier = Modifier.weight(1f),
                    label = "MATERIALS",
                    value = "${asset.materialNames.size.coerceAtLeast(1)} mats"
                )
                TelemetryChip(
                    modifier = Modifier.weight(1f),
                    label = "TEXTURES",
                    value = if (asset.textureCount > 0) "${asset.textureCount} img" else "Vertex/PBR"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Action Buttons: Analyze Model & Add to Game
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onAnalyzeModel,
                enabled = asset != null && aiState !is AiInspectorUiState.Loading,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SandstoneGold,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("analyze_model_button")
            ) {
                if (aiState is AiInspectorUiState.Loading) {
                    CircularProgressIndicator(
                        color = ObsidianBg,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Inspecting...", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Analyze Model", fontWeight = FontWeight.Bold)
                }
            }

            Button(
                onClick = { asset?.let { onAddToGame(it.id, applyRecommendedScale) } },
                enabled = asset != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PakEmerald,
                    contentColor = ObsidianBg
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("inspector_add_to_game_button")
            ) {
                Icon(Icons.Rounded.AddCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add to Game", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // AI Inspection Result Card
        when (aiState) {
            is AiInspectorUiState.Idle -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Ready for AI Inspection",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap 'Analyze Model' to let the AI Agent inspect the actual 3D geometry, preview render, dimensions, orientation, collider settings, and materials—or click 'Add to Game' immediately.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }

            is AiInspectorUiState.Loading -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GizmoCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(color = GizmoCyan, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("Analyzing 3D Mesh & Preview...", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(
                                "Inspecting bounding dimensions, node hierarchy, and visual silhouette.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            is AiInspectorUiState.Error -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, ErrorCrimson, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("AI Analysis Error", style = MaterialTheme.typography.titleSmall, color = ErrorCrimson)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(aiState.message, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(onClick = onAnalyzeModel) {
                            Text("Retry Analysis", color = PakEmerald)
                        }
                    }
                }
            }

            is AiInspectorUiState.Success -> {
                AiReportView(
                    analysis = aiState.analysis,
                    applyScale = applyRecommendedScale,
                    onToggleApplyScale = { applyRecommendedScale = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun TelemetryChip(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, SlateBorder, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
        }
    }
}

@Composable
private fun AiReportView(
    analysis: AiModelAnalysis,
    applyScale: Boolean,
    onToggleApplyScale: (Boolean) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, PakEmerald.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = PakEmerald)
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(analysis.identifiedObject, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(
                        "${analysis.assetType} • ${analysis.gameCategory}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PakEmerald
                    )
                }
            }

            ReportRow("Dimensions & Scale", "${analysis.estimatedDimensionsMeters} (Rec scale: ${analysis.recommendedScale}x)")
            ReportRow("Orientation", analysis.orientationAnalysis)
            ReportRow("Placement & Collision (${analysis.colliderType})", analysis.placementAndCollision)
            ReportRow("Materials & Textures", analysis.materialAndTextureAdvice)
            ReportRow("Inspector Notes", analysis.summaryNotes)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SlateSurfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Apply AI scale (${analysis.recommendedScale}x) on Add",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                Switch(
                    checked = applyScale,
                    onCheckedChange = onToggleApplyScale,
                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = PakEmerald)
                )
            }
        }
    }
}

@Composable
private fun ReportRow(title: String, body: String) {
    Column {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = SandstoneGold)
        Spacer(modifier = Modifier.height(2.dp))
        Text(body, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
    }
}
