package com.example.data

import com.example.engine3d.CameraMode
import com.example.engine3d.RenderObjectInstance
import com.example.engine3d.SkyPreset
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class GameRepository(
    private val projectDao: GameProjectDao,
    private val modelDao: ImportedModelDao,
    private val placedObjectDao: PlacedObjectDao
) {
    val allProjects: Flow<List<GameProjectEntity>> = projectDao.observeAllProjects()
    val importedModels: Flow<List<ImportedModelEntity>> = modelDao.observeAllModels()

    fun observePlacedObjects(projectId: String): Flow<List<PlacedObjectEntity>> =
        placedObjectDao.observeObjectsForProject(projectId)

    suspend fun ensureStarterProject(): GameProjectEntity {
        val existing = projectDao.getLatestProject()
        if (existing != null) return existing

        val defaultId = "proj_pakistan_main"
        val starterProject = GameProjectEntity(
            id = defaultId,
            name = "Lahore Open World",
            activeMapId = "map_lahore_city",
            skyPresetName = SkyPreset.LAHORE_GOLDEN_HOUR.name,
            fogDensity = 0.0042f,
            gridSnapEnabled = true,
            gridSize = 1.0f,
            playerSpawnX = 0f,
            playerSpawnY = 0f,
            playerSpawnZ = 16f,
            playerYawDeg = 180f,
            preferredCameraMode = CameraMode.THIRD_PERSON_GAME.name,
            updatedAt = System.currentTimeMillis()
        )
        projectDao.upsertProject(starterProject)

        val starterObjects = listOf(
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_mosque",
                label = "Badshahi Mosque",
                posX = -16f, posY = 0f, posZ = -18f,
                rotX = 0f, rotY = 25f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_tower",
                label = "Commercial Plaza",
                posX = 18f, posY = 0f, posZ = -18f,
                rotX = 0f, rotY = 0f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_bazaar_shop",
                label = "Chai & Bazaar Shop",
                posX = 12f, posY = 0f, posZ = 12f,
                rotX = 0f, rotY = -90f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_pak_house",
                label = "Courtyard House",
                posX = -16f, posY = 0f, posZ = 14f,
                rotX = 0f, rotY = 90f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_jingle_truck",
                label = "Bedford Truck-Art",
                posX = -2.2f, posY = 0f, posZ = 22f,
                rotX = 0f, rotY = 180f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_rickshaw",
                label = "Auto Rickshaw",
                posX = 2.4f, posY = 0f, posZ = 12f,
                rotX = 0f, rotY = 0f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_metro_bus",
                label = "City Metro Bus",
                posX = 15f, posY = 0f, posZ = -2.2f,
                rotX = 0f, rotY = -90f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Box Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_tree_cypress",
                label = "Margalla Cypress 1",
                posX = -12f, posY = 0f, posZ = -8f,
                rotX = 0f, rotY = 0f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Cylinder Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_tree_palm",
                label = "Multan Palm",
                posX = 12f, posY = 0f, posZ = 22f,
                rotX = 0f, rotY = 45f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Cylinder Collider"
            ),
            PlacedObjectEntity(
                id = "obj_${UUID.randomUUID().toString().take(8)}",
                projectId = defaultId,
                modelId = "builtin_street_light",
                label = "GT Road Street Light",
                posX = -5.5f, posY = 0f, posZ = 10f,
                rotX = 0f, rotY = 0f, rotZ = 0f,
                scaleX = 1f, scaleY = 1f, scaleZ = 1f,
                colliderType = "Cylinder Collider"
            )
        )
        placedObjectDao.upsertAll(starterObjects)
        return starterProject
    }

    suspend fun getPlacedObjectsOnce(projectId: String): List<PlacedObjectEntity> =
        placedObjectDao.getObjectsForProject(projectId)

    suspend fun saveImportedModel(entity: ImportedModelEntity) {
        modelDao.upsertModel(entity)
    }

    suspend fun getImportedModel(id: String): ImportedModelEntity? = modelDao.getById(id)

    suspend fun saveProjectAndObjects(
        project: GameProjectEntity,
        objects: List<RenderObjectInstance>
    ) {
        projectDao.upsertProject(project.copy(updatedAt = System.currentTimeMillis()))
        placedObjectDao.deleteAllForProject(project.id)
        val entities = objects.map { inst ->
            PlacedObjectEntity(
                id = inst.id,
                projectId = project.id,
                modelId = inst.modelId,
                label = inst.label,
                posX = inst.posX,
                posY = inst.posY,
                posZ = inst.posZ,
                rotX = inst.rotX,
                rotY = inst.rotY,
                rotZ = inst.rotZ,
                scaleX = inst.scaleX,
                scaleY = inst.scaleY,
                scaleZ = inst.scaleZ,
                colliderType = inst.colliderType
            )
        }
        placedObjectDao.upsertAll(entities)
    }

    suspend fun createMapWorldProject(
        mapName: String,
        mapModelId: String,
        skyPreset: SkyPreset = SkyPreset.LAHORE_GOLDEN_HOUR
    ): GameProjectEntity {
        val id = "proj_${UUID.randomUUID().toString().take(8)}"
        val proj = GameProjectEntity(
            id = id,
            name = mapName,
            activeMapId = mapModelId,
            skyPresetName = skyPreset.name,
            fogDensity = 0.0042f,
            gridSnapEnabled = true,
            gridSize = 1.0f,
            playerSpawnX = 0f,
            playerSpawnY = 0f,
            playerSpawnZ = 12f,
            playerYawDeg = 180f,
            preferredCameraMode = CameraMode.THIRD_PERSON_GAME.name,
            updatedAt = System.currentTimeMillis()
        )
        projectDao.upsertProject(proj)
        return proj
    }

    suspend fun getProjectById(id: String): GameProjectEntity? = projectDao.getProjectById(id)
}
