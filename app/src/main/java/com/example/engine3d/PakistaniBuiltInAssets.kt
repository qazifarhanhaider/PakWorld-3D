package com.example.engine3d

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

data class BuiltInCatalogItem(
    val id: String,
    val name: String,
    val category: String,
    val isMapEnvironment: Boolean,
    val defaultCollider: String,
    val description: String
)

object PakistaniBuiltInAssets {
    val catalog: List<BuiltInCatalogItem> = listOf(
        // Open World Map Environments
        BuiltInCatalogItem(
            id = "map_lahore_city",
            name = "Lahore Heritage City",
            category = "Pakistani City",
            isMapEnvironment = true,
            defaultCollider = "Walkable Terrain",
            description = "Expansive urban road network, grand sandstone chowk, green median belts & surrounding foothills."
        ),
        BuiltInCatalogItem(
            id = "map_hunza_valley",
            name = "Hunza Mountain Valley",
            category = "Pakistani Mountains",
            isMapEnvironment = true,
            defaultCollider = "Walkable Terrain",
            description = "Alpine valley terrain with Indus glacial river channel, terraced fields, and Karakoram ridges."
        ),
        BuiltInCatalogItem(
            id = "map_indus_village",
            name = "Indus River Village",
            category = "Pakistani Village",
            isMapEnvironment = true,
            defaultCollider = "Walkable Terrain",
            description = "Warm sunlit plains, village dirt tracks, canal stream, and agricultural plots."
        ),

        // Buildings & Architecture
        BuiltInCatalogItem(
            id = "builtin_pak_house",
            name = "Mud-Brick Courtyard House",
            category = "House",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Traditional flat-roof Pakistani village home with shaded veranda and wooden doorway."
        ),
        BuiltInCatalogItem(
            id = "builtin_city_villa",
            name = "Islamabad Modern Villa",
            category = "House",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Two-story contemporary residence with terracotta trim and balcony."
        ),
        BuiltInCatalogItem(
            id = "builtin_mosque",
            name = "Badshahi Dome Mosque",
            category = "Building",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Red sandstone facade with white marble central dome and twin corner minarets."
        ),
        BuiltInCatalogItem(
            id = "builtin_bazaar_shop",
            name = "Bazaar Chai & Tuck Shop",
            category = "Shop",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Vibrant street-front kiosk with green-gold striped awning and display counter."
        ),
        BuiltInCatalogItem(
            id = "builtin_tower",
            name = "Commercial Plaza Building",
            category = "Building",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Multi-story Pakistani city commercial tower with recessed glass facade."
        ),

        // Roads, Bridges & Infrastructure
        BuiltInCatalogItem(
            id = "builtin_road_straight",
            name = "GT Road Asphalt Segment",
            category = "Road",
            isMapEnvironment = false,
            defaultCollider = "Walkable Surface",
            description = "Two-lane paved highway section with shoulder curbs and center markings."
        ),
        BuiltInCatalogItem(
            id = "builtin_bridge",
            name = "Indus Truss Bridge",
            category = "Bridge",
            isMapEnvironment = false,
            defaultCollider = "Walkable Surface",
            description = "Elevated concrete & emerald steel arch bridge for crossing rivers or canals."
        ),
        BuiltInCatalogItem(
            id = "builtin_street_light",
            name = "Dual-Arm Street Light",
            category = "Street Light",
            isMapEnvironment = false,
            defaultCollider = "Cylinder Collider",
            description = "Tall metallic boulevard light pole with twin glowing LED heads."
        ),

        // Nature & Terrain
        BuiltInCatalogItem(
            id = "builtin_tree_cypress",
            name = "Margalla Cypress Tree",
            category = "Tree",
            isMapEnvironment = false,
            defaultCollider = "Cylinder Collider",
            description = "Layered dark-emerald Himalayan conifer tree."
        ),
        BuiltInCatalogItem(
            id = "builtin_tree_palm",
            name = "Multan Date Palm",
            category = "Tree",
            isMapEnvironment = false,
            defaultCollider = "Cylinder Collider",
            description = "Tall curved palm trunk topped with golden-green desert fronds."
        ),
        BuiltInCatalogItem(
            id = "builtin_mountain",
            name = "Karakoram Snow Peak",
            category = "Mountain",
            isMapEnvironment = false,
            defaultCollider = "Mesh Collider",
            description = "Steep granite mountain ridge capped with alpine snow."
        ),
        BuiltInCatalogItem(
            id = "builtin_river_segment",
            name = "River Channel Segment",
            category = "River",
            isMapEnvironment = false,
            defaultCollider = "Pass-through",
            description = "Reflective teal river water strip with sandy embankments."
        ),
        BuiltInCatalogItem(
            id = "builtin_lake_basin",
            name = "Saif-ul-Malook Lake",
            category = "Lake",
            isMapEnvironment = false,
            defaultCollider = "Pass-through",
            description = "Turquoise alpine lake basin surrounded by rocky shoreline."
        ),
        BuiltInCatalogItem(
            id = "builtin_grass_patch",
            name = "Meadow Grass Patch",
            category = "Grass",
            isMapEnvironment = false,
            defaultCollider = "Pass-through",
            description = "Lush green terrain tuft cluster for parks and village fields."
        ),

        // Vehicles
        BuiltInCatalogItem(
            id = "builtin_jingle_truck",
            name = "Pakistani Truck-Art Bedford",
            category = "Vehicle",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Iconic decorated cargo truck with ornate crown taj, vibrant panels, and heavy tires."
        ),
        BuiltInCatalogItem(
            id = "builtin_metro_bus",
            name = "City Metro Bus",
            category = "Bus",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Articulated red-and-silver urban transit bus."
        ),
        BuiltInCatalogItem(
            id = "builtin_sedan_car",
            name = "Pakistani Sedan Car",
            category = "Car",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Compact 4-door white city sedan with tinted cabin glass."
        ),
        BuiltInCatalogItem(
            id = "builtin_rickshaw",
            name = "Auto Rickshaw (Qingqi)",
            category = "Vehicle",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Three-wheeled green-and-gold Pakistani street rickshaw."
        ),
        BuiltInCatalogItem(
            id = "builtin_motorcycle",
            name = "70cc Commuter Bike",
            category = "Motorcycle",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Lightweight red-and-chrome Pakistani street motorcycle."
        ),
        BuiltInCatalogItem(
            id = "builtin_tractor",
            name = "Punjab Farm Tractor",
            category = "Tractor",
            isMapEnvironment = false,
            defaultCollider = "Box Collider",
            description = "Agricultural green tractor with oversized rear tires and canopy."
        )
    )

    private val cache = HashMap<String, MeshAsset>()

    fun getAssetById(id: String): MeshAsset {
        cache[id]?.let { return it }
        val meta = catalog.find { it.id == id }
        val asset = buildMeshForId(id, meta?.name ?: id)
        cache[id] = asset
        return asset
    }

    private fun buildMeshForId(id: String, name: String): MeshAsset {
        val parts = ArrayList<SubMesh>()
        when (id) {
            "map_lahore_city" -> buildLahoreCityMap(parts)
            "map_hunza_valley" -> buildHunzaValleyMap(parts)
            "map_indus_village" -> buildIndusVillageMap(parts)
            "builtin_pak_house" -> buildMudHouse(parts)
            "builtin_city_villa" -> buildCityVilla(parts)
            "builtin_mosque" -> buildMosque(parts)
            "builtin_bazaar_shop" -> buildBazaarShop(parts)
            "builtin_tower" -> buildCommercialTower(parts)
            "builtin_road_straight" -> buildRoadSegment(parts)
            "builtin_bridge" -> buildBridge(parts)
            "builtin_street_light" -> buildStreetLight(parts)
            "builtin_tree_cypress" -> buildCypressTree(parts)
            "builtin_tree_palm" -> buildPalmTree(parts)
            "builtin_mountain" -> buildMountain(parts)
            "builtin_river_segment" -> buildRiver(parts)
            "builtin_lake_basin" -> buildLake(parts)
            "builtin_grass_patch" -> buildGrassPatch(parts)
            "builtin_jingle_truck" -> buildJingleTruck(parts)
            "builtin_metro_bus" -> buildMetroBus(parts)
            "builtin_sedan_car" -> buildSedanCar(parts)
            "builtin_rickshaw" -> buildRickshaw(parts)
            "builtin_motorcycle" -> buildMotorcycle(parts)
            "builtin_tractor" -> buildTractor(parts)
            else -> buildMudHouse(parts)
        }

        val (minB, maxB) = MeshGeometryUtils.computeBounds(parts)
        return MeshAsset(
            id = id,
            name = name,
            format = ModelFormat.BUILTIN,
            subMeshes = parts,
            minBounds = minB,
            maxBounds = maxB,
            materialNames = parts.map { it.materialName }.distinct(),
            nodeNames = parts.map { it.name },
            hasNormals = true,
            hasUVs = true,
            textureCount = 0,
            fileSizeBytes = parts.sumOf { it.positions.size * 4L + it.indices.size * 4L }
        )
    }

    // --- Map Environments ---
    private fun buildLahoreCityMap(parts: MutableList<SubMesh>) {
        // Base city ground
        parts += box("city_ground", "urban_sandstone_ground", floatArrayOf(0.24f, 0.27f, 0.25f, 1f), 0f, -0.25f, 0f, 120f, 0.5f, 120f)
        // North-South & East-West Grand Trunk Boulevards
        parts += box("gt_road_ns", "asphalt", floatArrayOf(0.14f, 0.16f, 0.19f, 1f), 0f, 0.02f, 0f, 9f, 0.04f, 118f)
        parts += box("gt_road_ew", "asphalt", floatArrayOf(0.14f, 0.16f, 0.19f, 1f), 0f, 0.025f, 0f, 118f, 0.04f, 9f)
        // Lane dividers
        for (i in -5..5) {
            if (i != 0) {
                parts += box("dash_ns_$i", "road_paint", floatArrayOf(0.95f, 0.85f, 0.35f, 1f), 0f, 0.05f, i * 10f, 0.25f, 0.02f, 4.5f)
                parts += box("dash_ew_$i", "road_paint", floatArrayOf(0.95f, 0.85f, 0.35f, 1f), i * 10f, 0.05f, 0f, 4.5f, 0.02f, 0.25f)
            }
        }
        // Central Chowk Roundabout Plaza
        parts += cylinder("chowk_plaza", "sandstone_plaza", floatArrayOf(0.76f, 0.45f, 0.32f, 1f), 0f, 0.15f, 0f, 8.5f, 0.3f, 20)
        parts += cylinder("chowk_fountain", "marble_white", floatArrayOf(0.92f, 0.92f, 0.90f, 1f), 0f, 0.65f, 0f, 3.2f, 0.8f, 16)
        parts += cylinder("chowk_water", "water", floatArrayOf(0.12f, 0.62f, 0.84f, 0.9f), 0f, 0.95f, 0f, 2.7f, 0.25f, 16)
        // Park lawns in quadrants
        parts += box("park_nw", "park_grass", floatArrayOf(0.18f, 0.48f, 0.24f, 1f), -26f, 0.03f, -26f, 34f, 0.06f, 34f)
        parts += box("park_se", "park_grass", floatArrayOf(0.18f, 0.48f, 0.24f, 1f), 26f, 0.03f, 26f, 34f, 0.06f, 34f)
        // Distant horizon ridges
        parts += cone("ridge_n", "distant_hill", floatArrayOf(0.28f, 0.34f, 0.30f, 1f), -35f, 7f, -56f, 26f, 14f, 7)
        parts += cone("ridge_ne", "distant_hill", floatArrayOf(0.30f, 0.36f, 0.32f, 1f), 32f, 8f, -56f, 30f, 16f, 7)
    }

    private fun buildHunzaValleyMap(parts: MutableList<SubMesh>) {
        // Valley floor
        parts += box("valley_floor", "alpine_meadow", floatArrayOf(0.22f, 0.46f, 0.26f, 1f), 0f, -0.3f, 0f, 130f, 0.6f, 130f)
        // Glacial Indus River channel cutting through valley
        parts += box("river_bed", "river_stone", floatArrayOf(0.45f, 0.43f, 0.38f, 1f), 0f, 0.01f, 0f, 130f, 0.04f, 14f)
        parts += box("glacial_river", "glacial_water", floatArrayOf(0.12f, 0.64f, 0.78f, 0.92f), 0f, 0.05f, 0f, 130f, 0.04f, 10f)
        // Valley road parallel to river
        parts += box("kkh_road", "karakoram_highway", floatArrayOf(0.18f, 0.20f, 0.22f, 1f), 0f, 0.06f, 16f, 126f, 0.05f, 6.5f)
        // Surrounding Karakoram peaks
        val peaks = listOf(
            Triple(-44f, -42f, 22f), Triple(-10f, -48f, 26f), Triple(34f, -44f, 24f),
            Triple(-48f, 44f, 19f), Triple(42f, 46f, 21f)
        )
        peaks.forEachIndexed { idx, (px, pz, h) ->
            parts += cone("karakoram_rock_$idx", "granite", floatArrayOf(0.36f, 0.38f, 0.42f, 1f), px, h * 0.5f, pz, h * 1.15f, h, 7)
            parts += cone("karakoram_snow_$idx", "alpine_snow", floatArrayOf(0.94f, 0.96f, 0.99f, 1f), px, h * 0.82f, pz, h * 0.42f, h * 0.38f, 7)
        }
    }

    private fun buildIndusVillageMap(parts: MutableList<SubMesh>) {
        // Warm alluvial soil plain
        parts += box("village_plain", "alluvial_soil", floatArrayOf(0.58f, 0.48f, 0.32f, 1f), 0f, -0.25f, 0f, 120f, 0.5f, 120f)
        // Lush green crop fields
        parts += box("field_1", "wheat_field", floatArrayOf(0.32f, 0.58f, 0.22f, 1f), -28f, 0.02f, -22f, 38f, 0.04f, 32f)
        parts += box("field_2", "mustard_crop", floatArrayOf(0.68f, 0.64f, 0.18f, 1f), 28f, 0.02f, -22f, 36f, 0.04f, 30f)
        // Village dirt tracks
        parts += box("dirt_track_ew", "dirt_road", floatArrayOf(0.49f, 0.38f, 0.25f, 1f), 0f, 0.03f, 4f, 110f, 0.04f, 5.5f)
        parts += box("dirt_track_ns", "dirt_road", floatArrayOf(0.49f, 0.38f, 0.25f, 1f), 0f, 0.035f, 0f, 5.5f, 0.04f, 110f)
        // Irrigation canal
        parts += box("canal_water", "canal", floatArrayOf(0.16f, 0.56f, 0.68f, 0.92f), 0f, 0.04f, 28f, 116f, 0.04f, 6.5f)
    }

    // --- Buildings & Props ---
    private fun buildMudHouse(parts: MutableList<SubMesh>) {
        parts += box("mud_walls", "mud_plaster", floatArrayOf(0.76f, 0.62f, 0.45f, 1f), 0f, 1.5f, 0f, 6f, 3f, 5f)
        parts += box("roof_parapet", "mud_plaster_trim", floatArrayOf(0.68f, 0.54f, 0.38f, 1f), 0f, 3.15f, 0f, 6.2f, 0.3f, 5.2f)
        parts += box("wooden_door", "sheesham_wood", floatArrayOf(0.36f, 0.21f, 0.12f, 1f), 0f, 1.1f, 2.53f, 1.2f, 2.1f, 0.12f)
        parts += box("window_l", "wood_shutter", floatArrayOf(0.28f, 0.44f, 0.46f, 1f), -1.7f, 1.7f, 2.53f, 0.9f, 0.8f, 0.1f)
        parts += box("window_r", "wood_shutter", floatArrayOf(0.28f, 0.44f, 0.46f, 1f), 1.7f, 1.7f, 2.53f, 0.9f, 0.8f, 0.1f)
    }

    private fun buildCityVilla(parts: MutableList<SubMesh>) {
        parts += box("base_floor", "cream_stucco", floatArrayOf(0.90f, 0.87f, 0.80f, 1f), 0f, 1.75f, 0f, 8f, 3.5f, 7f)
        parts += box("upper_floor", "cream_stucco", floatArrayOf(0.86f, 0.82f, 0.74f, 1f), -0.6f, 4.75f, -0.4f, 6.2f, 2.5f, 5.5f)
        parts += box("terrace_trim", "terracotta", floatArrayOf(0.72f, 0.34f, 0.24f, 1f), 0f, 3.55f, 0f, 8.3f, 0.25f, 7.3f)
        parts += box("villa_glass", "tinted_glass", floatArrayOf(0.26f, 0.56f, 0.72f, 0.9f), -0.6f, 4.75f, 2.4f, 3.4f, 1.4f, 0.12f)
        parts += box("villa_gate", "dark_steel", floatArrayOf(0.18f, 0.22f, 0.26f, 1f), 1.8f, 1.25f, 3.54f, 2.2f, 2.4f, 0.12f)
    }

    private fun buildMosque(parts: MutableList<SubMesh>) {
        parts += box("plinth", "red_sandstone", floatArrayOf(0.70f, 0.32f, 0.25f, 1f), 0f, 0.35f, 0f, 12f, 0.7f, 10f)
        parts += box("prayer_hall", "red_sandstone", floatArrayOf(0.75f, 0.36f, 0.28f, 1f), 0f, 2.8f, -0.5f, 9.6f, 4.2f, 7.6f)
        parts += box("iwan_arch_frame", "marble_trim", floatArrayOf(0.94f, 0.92f, 0.88f, 1f), 0f, 2.9f, 3.35f, 3.6f, 4.4f, 0.4f)
        parts += box("iwan_portal", "deep_shadow", floatArrayOf(0.14f, 0.10f, 0.10f, 1f), 0f, 2.1f, 3.45f, 2.2f, 3.1f, 0.3f)
        parts += dome("central_dome", "white_marble", floatArrayOf(0.95f, 0.95f, 0.93f, 1f), 0f, 4.9f, -0.5f, 2.4f, 2.5f, 14)
        parts += cone("dome_finial", "brass_gold", floatArrayOf(0.92f, 0.74f, 0.22f, 1f), 0f, 7.8f, -0.5f, 0.18f, 0.9f, 8)
        // Twin minarets
        for (side in listOf(-4.8f, 4.8f)) {
            parts += cylinder("minaret_shaft_$side", "red_sandstone", floatArrayOf(0.74f, 0.35f, 0.27f, 1f), side, 4.2f, 3.5f, 0.65f, 7.2f, 10)
            parts += dome("minaret_cap_$side", "white_marble", floatArrayOf(0.95f, 0.95f, 0.93f, 1f), side, 7.8f, 3.5f, 0.7f, 0.95f, 10)
        }
    }

    private fun buildBazaarShop(parts: MutableList<SubMesh>) {
        parts += box("shop_body", "warm_concrete", floatArrayOf(0.84f, 0.78f, 0.66f, 1f), 0f, 1.5f, 0f, 4.5f, 3f, 3.8f)
        parts += box("shop_counter", "pak_green", floatArrayOf(0.08f, 0.52f, 0.34f, 1f), 0f, 0.55f, 2.15f, 4.2f, 1.1f, 0.7f)
        parts += box("awning", "bazaar_gold", floatArrayOf(0.94f, 0.68f, 0.16f, 1f), 0f, 2.4f, 2.35f, 4.6f, 0.22f, 1.4f)
        parts += box("sign_board", "emerald_sign", floatArrayOf(0.06f, 0.46f, 0.32f, 1f), 0f, 3.35f, 1.92f, 4.2f, 0.75f, 0.15f)
    }

    private fun buildCommercialTower(parts: MutableList<SubMesh>) {
        parts += box("tower_core", "modern_concrete", floatArrayOf(0.32f, 0.36f, 0.42f, 1f), 0f, 6.5f, 0f, 8f, 13f, 8f)
        for (floor in 0..3) {
            val y = 2.4f + floor * 2.8f
            parts += box("glass_band_$floor", "curtain_glass", floatArrayOf(0.22f, 0.56f, 0.74f, 0.9f), 0f, y, 0f, 8.15f, 1.4f, 8.15f)
        }
        parts += box("rooftop_crown", "emerald_accent", floatArrayOf(0.08f, 0.65f, 0.45f, 1f), 0f, 13.3f, 0f, 7.6f, 0.6f, 7.6f)
    }

    private fun buildRoadSegment(parts: MutableList<SubMesh>) {
        parts += box("asphalt_deck", "asphalt", floatArrayOf(0.15f, 0.17f, 0.20f, 1f), 0f, 0.08f, 0f, 8f, 0.16f, 12f)
        parts += box("curb_left", "concrete_curb", floatArrayOf(0.65f, 0.66f, 0.68f, 1f), -4.25f, 0.14f, 0f, 0.5f, 0.28f, 12f)
        parts += box("curb_right", "concrete_curb", floatArrayOf(0.65f, 0.66f, 0.68f, 1f), 4.25f, 0.14f, 0f, 0.5f, 0.28f, 12f)
        parts += box("center_stripe", "road_yellow", floatArrayOf(0.95f, 0.80f, 0.20f, 1f), 0f, 0.17f, 0f, 0.22f, 0.03f, 5f)
    }

    private fun buildBridge(parts: MutableList<SubMesh>) {
        parts += box("bridge_deck", "concrete_deck", floatArrayOf(0.48f, 0.50f, 0.54f, 1f), 0f, 2.2f, 0f, 7.5f, 0.45f, 18f)
        parts += box("bridge_road", "asphalt", floatArrayOf(0.16f, 0.18f, 0.21f, 1f), 0f, 2.45f, 0f, 6.4f, 0.08f, 18f)
        parts += box("pier_north", "concrete_pier", floatArrayOf(0.56f, 0.58f, 0.60f, 1f), 0f, 1.0f, -6f, 6.6f, 2.0f, 1.4f)
        parts += box("pier_south", "concrete_pier", floatArrayOf(0.56f, 0.58f, 0.60f, 1f), 0f, 1.0f, 6f, 6.6f, 2.0f, 1.4f)
        parts += box("rail_left", "emerald_steel", floatArrayOf(0.08f, 0.62f, 0.44f, 1f), -3.55f, 3.0f, 0f, 0.28f, 1.1f, 18f)
        parts += box("rail_right", "emerald_steel", floatArrayOf(0.08f, 0.62f, 0.44f, 1f), 3.55f, 3.0f, 0f, 0.28f, 1.1f, 18f)
    }

    private fun buildStreetLight(parts: MutableList<SubMesh>) {
        parts += cylinder("pole_base", "steel_dark", floatArrayOf(0.28f, 0.32f, 0.36f, 1f), 0f, 2.8f, 0f, 0.14f, 5.6f, 8)
        parts += box("arm_cross", "steel_light", floatArrayOf(0.52f, 0.56f, 0.60f, 1f), 0f, 5.5f, 0f, 2.2f, 0.12f, 0.14f)
        parts += box("lamp_l", "warm_led", floatArrayOf(1.0f, 0.90f, 0.55f, 1f), -1.0f, 5.38f, 0f, 0.45f, 0.14f, 0.28f)
        parts += box("lamp_r", "warm_led", floatArrayOf(1.0f, 0.90f, 0.55f, 1f), 1.0f, 5.38f, 0f, 0.45f, 0.14f, 0.28f)
    }

    private fun buildCypressTree(parts: MutableList<SubMesh>) {
        parts += cylinder("trunk", "cedar_bark", floatArrayOf(0.42f, 0.27f, 0.16f, 1f), 0f, 1.1f, 0f, 0.28f, 2.2f, 8)
        parts += cone("foliage_low", "cypress_green", floatArrayOf(0.12f, 0.42f, 0.22f, 1f), 0f, 3.0f, 0f, 1.6f, 2.8f, 9)
        parts += cone("foliage_mid", "cypress_green", floatArrayOf(0.15f, 0.48f, 0.26f, 1f), 0f, 4.4f, 0f, 1.25f, 2.5f, 9)
        parts += cone("foliage_top", "cypress_bright", floatArrayOf(0.18f, 0.55f, 0.29f, 1f), 0f, 5.6f, 0f, 0.85f, 2.0f, 9)
    }

    private fun buildPalmTree(parts: MutableList<SubMesh>) {
        parts += cylinder("palm_trunk", "palm_bark", floatArrayOf(0.52f, 0.36f, 0.22f, 1f), 0f, 2.6f, 0f, 0.26f, 5.2f, 8)
        for (a in 0 until 6) {
            val angle = a * (PI.toFloat() / 3f)
            val fx = cos(angle) * 1.15f
            val fz = sin(angle) * 1.15f
            parts += box("frond_$a", "palm_leaf", floatArrayOf(0.24f, 0.58f, 0.22f, 1f), fx, 5.25f, fz, 1.6f, 0.16f, 0.65f)
        }
    }

    private fun buildMountain(parts: MutableList<SubMesh>) {
        parts += cone("main_peak", "granite_rock", floatArrayOf(0.38f, 0.40f, 0.44f, 1f), 0f, 7.5f, 0f, 11f, 15f, 7)
        parts += cone("snow_cap", "snow_white", floatArrayOf(0.94f, 0.96f, 1.0f, 1f), 0f, 12.2f, 0f, 4.2f, 5.8f, 7)
        parts += cone("shoulder_peak", "granite_dark", floatArrayOf(0.32f, 0.34f, 0.38f, 1f), 6.2f, 4.5f, 3.0f, 6.5f, 9f, 6)
    }

    private fun buildRiver(parts: MutableList<SubMesh>) {
        parts += box("bank_l", "river_sand", floatArrayOf(0.68f, 0.58f, 0.42f, 1f), -4.5f, 0.08f, 0f, 2.0f, 0.16f, 14f)
        parts += box("bank_r", "river_sand", floatArrayOf(0.68f, 0.58f, 0.42f, 1f), 4.5f, 0.08f, 0f, 2.0f, 0.16f, 14f)
        parts += box("water_stream", "river_water", floatArrayOf(0.12f, 0.58f, 0.78f, 0.9f), 0f, 0.05f, 0f, 7.2f, 0.10f, 14f)
    }

    private fun buildLake(parts: MutableList<SubMesh>) {
        parts += cylinder("shore_rim", "lake_stone", floatArrayOf(0.55f, 0.52f, 0.45f, 1f), 0f, 0.06f, 0f, 9.2f, 0.12f, 18)
        parts += cylinder("lake_surface", "turquoise_water", floatArrayOf(0.10f, 0.68f, 0.74f, 0.92f), 0f, 0.09f, 0f, 7.8f, 0.08f, 18)
    }

    private fun buildGrassPatch(parts: MutableList<SubMesh>) {
        parts += box("turf_base", "meadow_turf", floatArrayOf(0.20f, 0.52f, 0.22f, 1f), 0f, 0.06f, 0f, 2.8f, 0.12f, 2.8f)
        parts += cone("blade_1", "grass_bright", floatArrayOf(0.26f, 0.68f, 0.28f, 1f), -0.5f, 0.42f, 0.3f, 0.22f, 0.75f, 5)
        parts += cone("blade_2", "grass_bright", floatArrayOf(0.24f, 0.64f, 0.26f, 1f), 0.4f, 0.46f, -0.2f, 0.24f, 0.85f, 5)
        parts += cone("blade_3", "grass_bright", floatArrayOf(0.28f, 0.72f, 0.30f, 1f), 0.1f, 0.38f, 0.5f, 0.20f, 0.65f, 5)
    }

    // --- Vehicles ---
    private fun buildJingleTruck(parts: MutableList<SubMesh>) {
        // Ornate Pakistani Bedford Truck
        parts += box("chassis", "dark_iron", floatArrayOf(0.16f, 0.18f, 0.20f, 1f), 0f, 0.65f, 0f, 2.3f, 0.45f, 6.4f)
        parts += box("cab", "truck_emerald", floatArrayOf(0.08f, 0.62f, 0.42f, 1f), 0f, 1.7f, 2.1f, 2.2f, 1.7f, 1.8f)
        parts += box("taj_crown", "truck_gold", floatArrayOf(0.95f, 0.72f, 0.16f, 1f), 0f, 2.85f, 2.25f, 2.3f, 0.7f, 1.1f)
        parts += box("windshield", "cab_glass", floatArrayOf(0.32f, 0.72f, 0.88f, 0.9f), 0f, 1.95f, 3.02f, 1.85f, 0.65f, 0.08f)
        parts += box("cargo_box", "truck_magenta_art", floatArrayOf(0.84f, 0.22f, 0.42f, 1f), 0f, 2.05f, -1.1f, 2.4f, 2.4f, 4.1f)
        parts += box("cargo_trim", "truck_gold", floatArrayOf(0.95f, 0.75f, 0.20f, 1f), 0f, 3.32f, -1.1f, 2.48f, 0.25f, 4.18f)
        addWheels(parts, 1.18f, 2.0f, -2.0f, 0.52f)
    }

    private fun buildMetroBus(parts: MutableList<SubMesh>) {
        parts += box("bus_body", "metro_red", floatArrayOf(0.78f, 0.16f, 0.20f, 1f), 0f, 1.6f, 0f, 2.5f, 2.4f, 8.8f)
        parts += box("bus_windows", "tinted_glass", floatArrayOf(0.20f, 0.36f, 0.48f, 0.9f), 0f, 2.05f, 0.15f, 2.54f, 0.95f, 8.2f)
        parts += box("bus_roof", "silver_trim", floatArrayOf(0.86f, 0.88f, 0.90f, 1f), 0f, 2.88f, 0f, 2.4f, 0.22f, 8.6f)
        addWheels(parts, 1.24f, 2.8f, -2.8f, 0.50f)
    }

    private fun buildSedanCar(parts: MutableList<SubMesh>) {
        parts += box("car_lower", "pearl_white", floatArrayOf(0.90f, 0.92f, 0.94f, 1f), 0f, 0.68f, 0f, 1.85f, 0.68f, 4.2f)
        parts += box("car_cabin", "pearl_white", floatArrayOf(0.88f, 0.90f, 0.92f, 1f), 0f, 1.28f, -0.25f, 1.62f, 0.58f, 2.1f)
        parts += box("car_glass", "tinted_glass", floatArrayOf(0.22f, 0.42f, 0.54f, 0.9f), 0f, 1.28f, -0.25f, 1.66f, 0.44f, 1.85f)
        addWheels(parts, 0.95f, 1.35f, -1.35f, 0.36f)
    }

    private fun buildRickshaw(parts: MutableList<SubMesh>) {
        parts += box("rickshaw_base", "rickshaw_green", floatArrayOf(0.08f, 0.54f, 0.30f, 1f), 0f, 0.65f, -0.1f, 1.35f, 0.72f, 2.3f)
        parts += box("rickshaw_hood", "rickshaw_gold", floatArrayOf(0.95f, 0.76f, 0.18f, 1f), 0f, 1.42f, -0.25f, 1.32f, 0.9f, 1.9f)
        parts += cylinder("front_wheel", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), 0f, 0.28f, 1.0f, 0.28f, 0.16f, 10)
        parts += box("rear_wheel_l", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), -0.72f, 0.28f, -0.8f, 0.18f, 0.56f, 0.56f)
        parts += box("rear_wheel_r", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), 0.72f, 0.28f, -0.8f, 0.18f, 0.56f, 0.56f)
    }

    private fun buildMotorcycle(parts: MutableList<SubMesh>) {
        parts += box("bike_frame", "bike_red", floatArrayOf(0.82f, 0.14f, 0.16f, 1f), 0f, 0.68f, 0f, 0.32f, 0.42f, 1.35f)
        parts += box("bike_seat", "leather_black", floatArrayOf(0.15f, 0.15f, 0.17f, 1f), 0f, 0.85f, -0.25f, 0.34f, 0.16f, 0.75f)
        parts += box("handlebar", "chrome", floatArrayOf(0.75f, 0.78f, 0.82f, 1f), 0f, 1.05f, 0.58f, 0.72f, 0.08f, 0.10f)
        parts += box("wheel_f", "rubber", floatArrayOf(0.12f, 0.12f, 0.14f, 1f), 0f, 0.32f, 0.72f, 0.14f, 0.64f, 0.64f)
        parts += box("wheel_b", "rubber", floatArrayOf(0.12f, 0.12f, 0.14f, 1f), 0f, 0.32f, -0.72f, 0.14f, 0.64f, 0.64f)
    }

    private fun buildTractor(parts: MutableList<SubMesh>) {
        parts += box("tractor_engine", "tractor_green", floatArrayOf(0.12f, 0.58f, 0.26f, 1f), 0f, 1.05f, 0.55f, 1.05f, 0.9f, 1.9f)
        parts += box("tractor_cab", "tractor_green", floatArrayOf(0.14f, 0.54f, 0.24f, 1f), 0f, 1.55f, -0.85f, 1.25f, 1.4f, 1.1f)
        parts += box("tractor_roof", "canopy_white", floatArrayOf(0.92f, 0.92f, 0.90f, 1f), 0f, 2.32f, -0.85f, 1.4f, 0.15f, 1.35f)
        // Oversized rear wheels
        parts += box("rear_tire_l", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), -0.95f, 0.75f, -0.9f, 0.38f, 1.5f, 1.5f)
        parts += box("rear_tire_r", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), 0.95f, 0.75f, -0.9f, 0.38f, 1.5f, 1.5f)
        // Front wheels
        parts += box("front_tire_l", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), -0.72f, 0.40f, 1.25f, 0.24f, 0.8f, 0.8f)
        parts += box("front_tire_r", "rubber", floatArrayOf(0.14f, 0.14f, 0.16f, 1f), 0.72f, 0.40f, 1.25f, 0.24f, 0.8f, 0.8f)
    }

    private fun addWheels(
        parts: MutableList<SubMesh>,
        xOffset: Float,
        zFront: Float,
        zBack: Float,
        radius: Float
    ) {
        val d = radius * 2f
        val w = radius * 0.55f
        parts += box("wheel_fl", "rubber", floatArrayOf(0.12f, 0.13f, 0.15f, 1f), -xOffset, radius, zFront, w, d, d)
        parts += box("wheel_fr", "rubber", floatArrayOf(0.12f, 0.13f, 0.15f, 1f), xOffset, radius, zFront, w, d, d)
        parts += box("wheel_bl", "rubber", floatArrayOf(0.12f, 0.13f, 0.15f, 1f), -xOffset, radius, zBack, w, d, d)
        parts += box("wheel_br", "rubber", floatArrayOf(0.12f, 0.13f, 0.15f, 1f), xOffset, radius, zBack, w, d, d)
    }

    // --- Primitive Geometry Builders ---
    private fun box(
        name: String,
        mat: String,
        color: FloatArray,
        cx: Float,
        cy: Float,
        cz: Float,
        sx: Float,
        sy: Float,
        sz: Float
    ): SubMesh {
        val hx = sx * 0.5f; val hy = sy * 0.5f; val hz = sz * 0.5f
        val x0 = cx - hx; val x1 = cx + hx
        val y0 = cy - hy; val y1 = cy + hy
        val z0 = cz - hz; val z1 = cz + hz

        val pos = floatArrayOf(
            // Front (+Z)
            x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1,
            // Back (-Z)
            x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0,
            // Left (-X)
            x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0,
            // Right (+X)
            x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1,
            // Top (+Y)
            x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0,
            // Bottom (-Y)
            x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1
        )
        val norm = floatArrayOf(
            0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f,
            0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f,
            -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f,
            1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f,
            0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f, 0f, 1f, 0f,
            0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f
        )
        val uv = FloatArray(48)
        val idx = intArrayOf(
            0, 1, 2, 0, 2, 3,
            4, 5, 6, 4, 6, 7,
            8, 9, 10, 8, 10, 11,
            12, 13, 14, 12, 14, 15,
            16, 17, 18, 16, 18, 19,
            20, 21, 22, 20, 22, 23
        )
        return SubMesh(name, mat, color, positions = pos, normals = norm, uvs = uv, indices = idx)
    }

    private fun cylinder(
        name: String,
        mat: String,
        color: FloatArray,
        cx: Float,
        cy: Float,
        cz: Float,
        radius: Float,
        height: Float,
        segments: Int
    ): SubMesh {
        val hy = height * 0.5f
        val yTop = cy + hy
        val yBot = cy - hy
        val pos = ArrayList<Float>()
        val idx = ArrayList<Int>()

        // Top & bottom center
        val topCenter = 0
        pos.addAll(listOf(cx, yTop, cz))
        val botCenter = 1
        pos.addAll(listOf(cx, yBot, cz))

        for (i in 0..segments) {
            val a = (2f * PI.toFloat() * i) / segments
            val px = cx + cos(a) * radius
            val pz = cz + sin(a) * radius
            pos.addAll(listOf(px, yTop, pz)) // 2 + i*2
            pos.addAll(listOf(px, yBot, pz)) // 3 + i*2
        }

        for (i in 0 until segments) {
            val t0 = 2 + i * 2
            val b0 = 3 + i * 2
            val t1 = 2 + (i + 1) * 2
            val b1 = 3 + (i + 1) * 2

            // Top cap
            idx.addAll(listOf(topCenter, t1, t0))
            // Bottom cap
            idx.addAll(listOf(botCenter, b0, b1))
            // Side quad
            idx.addAll(listOf(t0, t1, b1, t0, b1, b0))
        }

        val pArr = pos.toFloatArray()
        val iArr = idx.toIntArray()
        return SubMesh(
            name = name,
            materialName = mat,
            baseColor = color,
            positions = pArr,
            normals = MeshGeometryUtils.computeSmoothNormals(pArr, iArr),
            uvs = FloatArray((pArr.size / 3) * 2),
            indices = iArr
        )
    }

    private fun cone(
        name: String,
        mat: String,
        color: FloatArray,
        cx: Float,
        cy: Float,
        cz: Float,
        radius: Float,
        height: Float,
        segments: Int
    ): SubMesh {
        val yTop = cy + height * 0.5f
        val yBot = cy - height * 0.5f
        val pos = ArrayList<Float>()
        val idx = ArrayList<Int>()

        pos.addAll(listOf(cx, yTop, cz)) // apex = 0
        pos.addAll(listOf(cx, yBot, cz)) // base center = 1

        for (i in 0..segments) {
            val a = (2f * PI.toFloat() * i) / segments
            pos.addAll(listOf(cx + cos(a) * radius, yBot, cz + sin(a) * radius))
        }

        for (i in 0 until segments) {
            val v0 = 2 + i
            val v1 = 2 + i + 1
            idx.addAll(listOf(0, v1, v0))
            idx.addAll(listOf(1, v0, v1))
        }

        val pArr = pos.toFloatArray()
        val iArr = idx.toIntArray()
        return SubMesh(
            name = name,
            materialName = mat,
            baseColor = color,
            positions = pArr,
            normals = MeshGeometryUtils.computeSmoothNormals(pArr, iArr),
            uvs = FloatArray((pArr.size / 3) * 2),
            indices = iArr
        )
    }

    private fun dome(
        name: String,
        mat: String,
        color: FloatArray,
        cx: Float,
        cy: Float,
        cz: Float,
        radius: Float,
        height: Float,
        segments: Int
    ): SubMesh {
        val rings = 6
        val pos = ArrayList<Float>()
        val idx = ArrayList<Int>()

        for (r in 0..rings) {
            val phi = (r.toFloat() / rings) * (PI.toFloat() * 0.5f)
            val y = cy + sin(phi) * height
            val ringRadius = cos(phi) * radius
            for (s in 0..segments) {
                val theta = (s.toFloat() / segments) * (2f * PI.toFloat())
                pos.addAll(listOf(cx + cos(theta) * ringRadius, y, cz + sin(theta) * ringRadius))
            }
        }

        val rowStride = segments + 1
        for (r in 0 until rings) {
            for (s in 0 until segments) {
                val a = r * rowStride + s
                val b = a + 1
                val c = (r + 1) * rowStride + s
                val d = c + 1
                idx.addAll(listOf(a, b, d, a, d, c))
            }
        }

        val pArr = pos.toFloatArray()
        val iArr = idx.toIntArray()
        return SubMesh(
            name = name,
            materialName = mat,
            baseColor = color,
            positions = pArr,
            normals = MeshGeometryUtils.computeSmoothNormals(pArr, iArr),
            uvs = FloatArray((pArr.size / 3) * 2),
            indices = iArr
        )
    }
}
