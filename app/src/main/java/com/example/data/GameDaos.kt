package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameProjectDao {
    @Query("SELECT * FROM game_projects ORDER BY updatedAt DESC")
    fun observeAllProjects(): Flow<List<GameProjectEntity>>

    @Query("SELECT * FROM game_projects ORDER BY updatedAt DESC LIMIT 1")
    suspend fun getLatestProject(): GameProjectEntity?

    @Query("SELECT * FROM game_projects WHERE id = :id")
    suspend fun getProjectById(id: String): GameProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: GameProjectEntity)
}

@Dao
interface ImportedModelDao {
    @Query("SELECT * FROM imported_models ORDER BY createdAt DESC")
    fun observeAllModels(): Flow<List<ImportedModelEntity>>

    @Query("SELECT * FROM imported_models WHERE isMapEnvironment = 1 ORDER BY createdAt DESC")
    fun observeImportedMaps(): Flow<List<ImportedModelEntity>>

    @Query("SELECT * FROM imported_models WHERE id = :id")
    suspend fun getById(id: String): ImportedModelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModel(model: ImportedModelEntity)

    @Query("DELETE FROM imported_models WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface PlacedObjectDao {
    @Query("SELECT * FROM placed_objects WHERE projectId = :projectId ORDER BY createdAt ASC")
    fun observeObjectsForProject(projectId: String): Flow<List<PlacedObjectEntity>>

    @Query("SELECT * FROM placed_objects WHERE projectId = :projectId ORDER BY createdAt ASC")
    suspend fun getObjectsForProject(projectId: String): List<PlacedObjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(objects: List<PlacedObjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOne(obj: PlacedObjectEntity)

    @Query("DELETE FROM placed_objects WHERE projectId = :projectId")
    suspend fun deleteAllForProject(projectId: String)

    @Query("DELETE FROM placed_objects WHERE id = :id")
    suspend fun deleteById(id: String)
}
