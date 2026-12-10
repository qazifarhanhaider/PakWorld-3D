package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLocationAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditLocationAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.engine3d.RenderObjectInstance
import com.example.ui.theme.GizmoCyan
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PakEmerald
import com.example.ui.theme.SandstoneGold
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SlateSurfaceVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.hypot

@Composable
fun MiniMapCanvas(
    modifier: Modifier = Modifier,
    objects: List<RenderObjectInstance>,
    selectedObjectId: String?,
    playerX: Float,
    playerZ: Float,
    playerYawDeg: Float,
    worldRadius: Float = 65f
) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianBg)
            .border(1.dp, SlateBorder, RoundedCornerShape(14.dp))
    ) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val scale = (minOf(w, h) * 0.46f) / worldRadius

        // Grid lines
        val step = 15f * scale
        var gx = cx % step
        while (gx < w) {
            drawLine(Color(0xFF1A2636), Offset(gx, 0f), Offset(gx, h), strokeWidth = 1f)
            gx += step
        }
        var gy = cy % step
        while (gy < h) {
            drawLine(Color(0xFF1A2636), Offset(0f, gy), Offset(w, gy), strokeWidth = 1f)
            gy += step
        }

        // Roads cross reference
        drawLine(Color(0xFF2E3B4E), Offset(cx, 0f), Offset(cx, h), strokeWidth = 6f)
        drawLine(Color(0xFF2E3B4E), Offset(0f, cy), Offset(w, cy), strokeWidth = 6f)

        // Placed objects
        for (obj in objects) {
            val ox = cx + obj.posX * scale
            val oz = cy + obj.posZ * scale
            val dotColor = when {
                obj.id == selectedObjectId -> GizmoCyan
                "tree" in obj.modelId || "grass" in obj.modelId -> Color(0xFF22C55E)
                "truck" in obj.modelId || "bus" in obj.modelId || "car" in obj.modelId || "rickshaw" in obj.modelId -> SandstoneGold
                "river" in obj.modelId || "lake" in obj.modelId -> Color(0xFF38BDF8)
                else -> PakEmerald
            }
            val markerSize = if (obj.id == selectedObjectId) 11f else 7.5f
            drawRect(
                color = dotColor,
                topLeft = Offset(ox - markerSize * 0.5f, oz - markerSize * 0.5f),
                size = Size(markerSize, markerSize)
            )
        }

        // Player / Camera heading arrow
        val px = cx + playerX * scale
        val pz = cy + playerZ * scale
        rotate(degrees = -playerYawDeg + 180f, pivot = Offset(px, pz)) {
            val conePath = Path().apply {
                moveTo(px, pz - 16f)
                lineTo(px - 8f, pz + 7f)
                lineTo(px + 8f, pz + 7f)
                close()
            }
            drawPath(conePath, color = Color(0xFFFACC15))
        }
        drawCircle(color = Color.White, radius = 5f, center = Offset(px, pz))
    }
}

@Composable
fun VirtualJoystick(
    modifier: Modifier = Modifier,
    onJoystickMoved: (Float, Float) -> Unit
) {
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }
    val maxRadiusPx = 95f

    Box(
        modifier = modifier
            .size(144.dp)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobX = 0f
                        knobY = 0f
                        onJoystickMoved(0f, 0f)
                    },
                    onDragCancel = {
                        knobX = 0f
                        knobY = 0f
                        onJoystickMoved(0f, 0f)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val candX = knobX + dragAmount.x
                        val candY = knobY + dragAmount.y
                        val dist = hypot(candX, candY)
                        if (dist > maxRadiusPx) {
                            val ratio = maxRadiusPx / dist
                            knobX = candX * ratio
                            knobY = candY * ratio
                        } else {
                            knobX = candX
                            knobY = candY
                        }
                        onJoystickMoved(knobX / maxRadiusPx, knobY / maxRadiusPx)
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                color = SlateSurface.copy(alpha = 0.65f),
                radius = size.minDimension * 0.44f,
                center = center
            )
            drawCircle(
                color = PakEmerald.copy(alpha = 0.55f),
                radius = size.minDimension * 0.44f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            drawCircle(
                color = PakEmerald,
                radius = 26f,
                center = Offset(center.x + knobX, center.y + knobY)
            )
        }
    }
}

@Composable
fun WorldMiniMapModal(
    projectName: String,
    objects: List<RenderObjectInstance>,
    selectedObjectId: String?,
    playerX: Float,
    playerZ: Float,
    playerYawDeg: Float,
    onDismiss: () -> Unit,
    onEditMap: () -> Unit,
    onAddObject: () -> Unit,
    onSaveMap: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateSurface),
            shape = RoundedCornerShape(22.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, SlateBorder, RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "WORLD MINI-MAP",
                            style = MaterialTheme.typography.labelMedium,
                            color = PakEmerald
                        )
                        Text(
                            text = projectName,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_minimap_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close mini map",
                            tint = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                MiniMapCanvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp),
                    objects = objects,
                    selectedObjectId = selectedObjectId,
                    playerX = playerX,
                    playerZ = playerZ,
                    playerYawDeg = playerYawDeg
                )

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "${objects.size} objects placed • Player/Cam: (%.1f, %.1f)".format(playerX, playerZ),
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            onDismiss()
                            onEditMap()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("minimap_edit_map_button")
                    ) {
                        Icon(Icons.Rounded.EditLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit Map", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onAddObject()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("minimap_add_object_button")
                    ) {
                        Icon(Icons.Rounded.AddLocationAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Object")
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        onSaveMap()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SlateSurfaceVariant,
                        contentColor = SandstoneGold
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("minimap_save_map_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Map & Objects", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun ImportStatusOverlay(
    importState: ImportUiState,
    onDismissError: () -> Unit
) {
    when (importState) {
        is ImportUiState.Idle -> Unit
        is ImportUiState.Loading -> {
            Dialog(onDismissRequest = {}) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.border(1.dp, SlateBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = PakEmerald)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = importState.message,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { importState.progress },
                            color = PakEmerald,
                            trackColor = SlateSurfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
        is ImportUiState.Error -> {
            AlertDialog(
                onDismissRequest = onDismissError,
                containerColor = SlateSurface,
                title = { Text("3D Import Error", color = TextPrimary) },
                text = { Text(importState.message, color = TextSecondary) },
                confirmButton = {
                    TextButton(onClick = onDismissError) {
                        Text("OK", color = PakEmerald)
                    }
                }
            )
        }
    }
}
