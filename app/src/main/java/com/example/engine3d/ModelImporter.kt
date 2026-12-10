package com.example.engine3d

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

data class ImportedModelResult(
    val meshAsset: MeshAsset,
    val localSourcePath: String,
    val cachedMeshPath: String
)

object ModelImporter {
    suspend fun importFromUri(
        context: Context,
        uri: Uri,
        isMapEnvironment: Boolean,
        customName: String? = null,
        onProgress: (Float) -> Unit = {}
    ): ImportedModelResult = withContext(Dispatchers.IO) {
        onProgress(0.05f)
        val resolver = context.contentResolver
        var displayName = "imported_model"
        var fileSize = 0L

        resolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) displayName = cursor.getString(nameIdx) ?: displayName
                if (sizeIdx >= 0) fileSize = cursor.getLong(sizeIdx)
            }
        }

        val ext = displayName.substringAfterLast('.', "").lowercase()
        val format = when (ext) {
            "obj" -> ModelFormat.OBJ
            "glb" -> ModelFormat.GLB
            "gltf" -> ModelFormat.GLTF
            else -> throw IllegalArgumentException(
                "Unsupported file format '.$ext'. Please select an .OBJ, .GLB, or .GLTF 3D file."
            )
        }

        val id = "${if (isMapEnvironment) "map" else "mdl"}_${UUID.randomUUID().toString().take(8)}"
        val assetsDir = File(context.filesDir, "models").apply { mkdirs() }
        val cacheDir = File(context.filesDir, "cache").apply { mkdirs() }
        val localFile = File(assetsDir, "$id.$ext")
        val cacheFile = File(cacheDir, "$id.pmesh")

        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(localFile).use { output ->
                input.copyTo(output, bufferSize = 64 * 1024)
            }
        } ?: throw IllegalStateException("Unable to read selected file from Android storage.")

        val actualSize = localFile.length()
        if (actualSize <= 0L) {
            localFile.delete()
            throw IllegalArgumentException("Selected 3D file is empty.")
        }

        val cleanName = (customName?.takeIf { it.isNotBlank() }
            ?: displayName.substringBeforeLast('.').replace('_', ' ').replace('-', ' '))
            .trim()

        val meshAsset = try {
            FileInputStream(localFile).use { fis ->
                when (format) {
                    ModelFormat.OBJ -> ObjParser.parse(id, cleanName, fis, actualSize, onProgress)
                    ModelFormat.GLB -> GltfParser.parseGlb(id, cleanName, fis, actualSize, onProgress)
                    ModelFormat.GLTF -> GltfParser.parseGltf(id, cleanName, fis, actualSize, onProgress)
                    ModelFormat.BUILTIN -> error("Unexpected format")
                }
            }
        } catch (e: Exception) {
            localFile.delete()
            throw e
        }

        MeshBinaryCache.write(meshAsset, cacheFile)
        onProgress(1f)

        ImportedModelResult(
            meshAsset = meshAsset,
            localSourcePath = localFile.absolutePath,
            cachedMeshPath = cacheFile.absolutePath
        )
    }

    suspend fun loadCachedOrReparse(
        id: String,
        name: String,
        format: ModelFormat,
        localSourcePath: String,
        cachedMeshPath: String
    ): MeshAsset? = withContext(Dispatchers.IO) {
        if (format == ModelFormat.BUILTIN) {
            return@withContext PakistaniBuiltInAssets.getAssetById(id)
        }

        val cacheFile = File(cachedMeshPath)
        MeshBinaryCache.read(cacheFile)?.let { return@withContext it }

        val srcFile = File(localSourcePath)
        if (!srcFile.exists()) return@withContext null

        return@withContext try {
            FileInputStream(srcFile).use { fis ->
                val parsed = when (format) {
                    ModelFormat.OBJ -> ObjParser.parse(id, name, fis, srcFile.length())
                    ModelFormat.GLB -> GltfParser.parseGlb(id, name, fis, srcFile.length())
                    ModelFormat.GLTF -> GltfParser.parseGltf(id, name, fis, srcFile.length())
                    ModelFormat.BUILTIN -> return@withContext null
                }
                MeshBinaryCache.write(parsed, cacheFile)
                parsed
            }
        } catch (_: Exception) {
            null
        }
    }
}
