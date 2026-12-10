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
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine3d.CameraMode
import com.example.engine3d.CameraState
import com.example.engine3d.Engine3DViewport
import com.example.engine3d.MeshAsset
import com.example.engine3d.PlayerState
import com.example.engine3d.RenderObjectInstance
import com.example.engine3d.SkyPreset
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PakEmerald
import com.example.ui.theme.SandstoneGold
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.TextPrimary

@Composable
fun GameModeScreen(
    activeMapAsset: MeshAsset?,
    loadedAssets: Map<String, MeshAsset>,
    placedObjects: List<RenderObjectInstance>,
    playerState: PlayerState,
    cameraMode: CameraMode,
    skyPreset: SkyPreset,
    onExitPlayMode: () -> Unit,
    onLookOrbitDelta: (Float, Float) -> Unit,
    onJoystickMoved: (Float, Float) -> Unit,
    onSprintChanged: (Boolean) -> Unit,
    onJump: () -> Unit,
    onTogglePerspective: () -> Unit,
    onOpenMiniMap: () -> Unit
) {
    BackHandler(onBack = onExitPlayMode)
    var sprinting by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        // Full-Screen Playable 3D World (no editing controls or grid!)
        Engine3DViewport(
            modifier = Modifier.fillMaxSize().testTag("game_mode_3d_viewport"),
            isPreviewOnly = false,
            activeMapAsset = activeMapAsset,
            loadedAssets = loadedAssets,
            instances = placedObjects,
            selectedObjectId = null,
            skyPreset = skyPreset,
            showGrid = false,
            isEditMode = false,
            cameraMode = cameraMode,
            cameraState = CameraState(),
            playerState = playerState,
            onOrbitDelta = onLookOrbitDelta
        )

        // Minimalist Game HUD (Top)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onExitPlayMode,
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ObsidianBg.copy(alpha = 0.72f),
                        contentColor = TextPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(44.dp).testTag("exit_game_mode_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Exit Game Mode", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Studio")
                }

                Button(
                    onClick = onTogglePerspective,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ObsidianBg.copy(alpha = 0.75f),
                        contentColor = PakEmerald
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .border(1.dp, PakEmerald.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                        .testTag("toggle_camera_perspective_button")
                ) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (cameraMode == CameraMode.FIRST_PERSON_GAME) "1st Person" else "3rd Person",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Small Map Icon inside the live game
            IconButton(
                onClick = onOpenMiniMap,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ObsidianBg.copy(alpha = 0.78f))
                    .border(1.5.dp, PakEmerald, CircleShape)
                    .testTag("game_minimap_icon")
            ) {
                Icon(Icons.Rounded.Map, contentDescription = "Open mini map", tint = PakEmerald)
            }
        }

        // Bottom Controls: Left Virtual Joystick, Right Sprint & Jump + Swipe Look hint
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 18.dp)
                .align(Alignment.BottomCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            VirtualJoystick(onJoystickMoved = onJoystickMoved)

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    color = ObsidianBg.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Swipe screen to look around",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            sprinting = !sprinting
                            onSprintChanged(sprinting)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sprinting) SandstoneGold else SlateSurface.copy(alpha = 0.85f),
                            contentColor = if (sprinting) ObsidianBg else TextPrimary
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(58.dp)
                            .border(1.dp, SlateBorder, CircleShape)
                            .testTag("game_sprint_button")
                    ) {
                        Icon(Icons.Rounded.DirectionsRun, contentDescription = "Toggle sprint")
                    }

                    Button(
                        onClick = onJump,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PakEmerald,
                            contentColor = ObsidianBg
                        ),
                        shape = CircleShape,
                        modifier = Modifier
                            .size(64.dp)
                            .testTag("game_jump_button")
                    ) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Jump", modifier = Modifier.size(30.dp))
                    }
                }
            }
        }
    }
}
