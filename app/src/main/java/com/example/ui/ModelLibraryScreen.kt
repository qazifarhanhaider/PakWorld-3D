package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ImportedModelEntity
import com.example.engine3d.PakistaniBuiltInAssets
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
fun ModelLibraryScreen(
    importedModels: List<ImportedModelEntity>,
    onBack: () -> Unit,
    onImportModelClick: () -> Unit,
    onImportMapClick: () -> Unit,
    onAddObjectToWorld: (String) -> Unit,
    onLoadMapEnvironment: (String) -> Unit,
    onInspectWithAi: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filters = listOf(
        "All", "Imported", "Maps", "House", "Building", "Shop",
        "Road", "Bridge", "Tree", "Mountain", "River", "Lake", "Grass",
        "Street Light", "Vehicle", "Bus", "Car", "Motorcycle", "Tractor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("library_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column {
                    Text("3D ASSET & MAP LIBRARY", style = MaterialTheme.typography.labelMedium, color = PakEmerald)
                    Text("Models & Pakistani World Kit", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onImportModelClick,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(44.dp).testTag("library_import_model")
                ) {
                    Icon(Icons.Rounded.FileUpload, contentDescription = null, tint = GizmoCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Model", color = TextPrimary)
                }
                Button(
                    onClick = onImportMapClick,
                    colors = ButtonDefaults.buttonColors(containerColor = SandstoneGold, contentColor = ObsidianBg),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(44.dp).testTag("library_import_map")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Map", fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search houses, trucks, bridges, trees, imported...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PakEmerald,
                unfocusedBorderColor = SlateBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("library_search_field")
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(filters) { filter ->
                val selected = selectedFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PakEmerald,
                        selectedLabelColor = ObsidianBg,
                        containerColor = SlateSurface,
                        labelColor = TextSecondary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val filteredImported = importedModels.filter { mdl ->
            val matchQuery = searchQuery.isBlank() ||
                mdl.name.contains(searchQuery, ignoreCase = true) ||
                mdl.aiIdentifiedObject.contains(searchQuery, ignoreCase = true) ||
                mdl.aiGameCategory.contains(searchQuery, ignoreCase = true)
            val matchFilter = when (selectedFilter) {
                "All", "Imported" -> true
                "Maps" -> mdl.isMapEnvironment
                else -> mdl.aiAssetType.contains(selectedFilter, ignoreCase = true) ||
                    mdl.aiGameCategory.contains(selectedFilter, ignoreCase = true)
            }
            matchQuery && matchFilter
        }

        val filteredBuiltIn = PakistaniBuiltInAssets.catalog.filter { item ->
            if (selectedFilter == "Imported") return@filter false
            val matchQuery = searchQuery.isBlank() ||
                item.name.contains(searchQuery, ignoreCase = true) ||
                item.category.contains(searchQuery, ignoreCase = true) ||
                item.description.contains(searchQuery, ignoreCase = true)
            val matchFilter = when (selectedFilter) {
                "All" -> true
                "Maps" -> item.isMapEnvironment
                else -> !item.isMapEnvironment && item.category.equals(selectedFilter, ignoreCase = true)
            }
            matchQuery && matchFilter
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            if (filteredImported.isNotEmpty()) {
                item {
                    Text(
                        text = "IMPORTED USER MODELS & MAPS (${filteredImported.size})",
                        style = MaterialTheme.typography.labelMedium,
                        color = GizmoCyan
                    )
                }
                items(filteredImported, key = { it.id }) { mdl ->
                    ImportedAssetCard(
                        model = mdl,
                        onInspect = { onInspectWithAi(mdl.id) },
                        onAction = {
                            if (mdl.isMapEnvironment) onLoadMapEnvironment(mdl.id)
                            else onAddObjectToWorld(mdl.id)
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "PAKISTAN OPEN WORLD KIT (${filteredBuiltIn.size})",
                    style = MaterialTheme.typography.labelMedium,
                    color = SandstoneGold
                )
            }

            items(filteredBuiltIn, key = { it.id }) { item ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SlateSurface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SlateBorder, RoundedCornerShape(16.dp))
                        .testTag("library_item_${item.id}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.category.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (item.isMapEnvironment) SandstoneGold else PakEmerald
                                )
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Surface(
                                color = SlateSurfaceVariant,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = item.defaultCollider,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onInspectWithAi(item.id) },
                                modifier = Modifier.height(44.dp)
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SandstoneGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Inspect", color = TextPrimary)
                            }
                            Button(
                                onClick = {
                                    if (item.isMapEnvironment) onLoadMapEnvironment(item.id)
                                    else onAddObjectToWorld(item.id)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PakEmerald, contentColor = ObsidianBg),
                                modifier = Modifier.weight(1f).height(44.dp)
                            ) {
                                Icon(
                                    if (item.isMapEnvironment) Icons.Rounded.Public else Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (item.isMapEnvironment) "Load World Map" else "Add to Game",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ImportedAssetCard(
    model: ImportedModelEntity,
    onInspect: () -> Unit,
    onAction: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GizmoCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${model.formatName} • ${if (model.isMapEnvironment) "3D MAP" else "3D MODEL"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = GizmoCyan
                    )
                    Text(
                        text = model.aiIdentifiedObject.ifBlank { model.name },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                }
                if (model.aiAnalyzed) {
                    Surface(color = PakEmerald.copy(alpha = 0.18f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "AI Verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = PakEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${model.vertexCount} verts • ${model.triangleCount} tris • %.2f×%.2f×%.2f".format(
                    model.width, model.height, model.depth
                ),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onInspect, modifier = Modifier.height(44.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SandstoneGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Agent", color = TextPrimary)
                }
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = PakEmerald, contentColor = ObsidianBg),
                    modifier = Modifier.weight(1f).height(44.dp)
                ) {
                    Text(if (model.isMapEnvironment) "Set Active Map" else "Add to Game", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
