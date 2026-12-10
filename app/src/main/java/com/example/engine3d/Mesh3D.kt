package com.example.engine3d

import kotlin.math.sqrt

enum class ModelFormat {
    OBJ,
    GLB,
    GLTF,
    BUILTIN
}

data class SubMesh(
    val name: String,
    val materialName: String,
    val baseColor: FloatArray = floatArrayOf(0.8f, 0.8f, 0.8f, 1f),
    val metallic: Float = 0.05f,
    val roughness: Float = 0.75f,
    val textureBytes: ByteArray? = null,
    val positions: FloatArray,
    val normals: FloatArray,
    val uvs: FloatArray,
    val indices: IntArray
) {
    val vertexCount: Int get() = positions.size / 3
    val triangleCount: Int get() = indices.size / 3
}

data class MeshAsset(
    val id: String,
    val name: String,
    val format: ModelFormat,
    val subMeshes: List<SubMesh>,
    val minBounds: FloatArray,
    val maxBounds: FloatArray,
    val materialNames: List<String>,
    val nodeNames: List<String>,
    val hasNormals: Boolean,
    val hasUVs: Boolean,
    val textureCount: Int,
    val fileSizeBytes: Long
) {
    val vertexCount: Int = subMeshes.sumOf { it.vertexCount }
    val triangleCount: Int = subMeshes.sumOf { it.triangleCount }

    val width: Float get() = (maxBounds[0] - minBounds[0]).coerceAtLeast(0.001f)
    val height: Float get() = (maxBounds[1] - minBounds[1]).coerceAtLeast(0.001f)
    val depth: Float get() = (maxBounds[2] - minBounds[2]).coerceAtLeast(0.001f)

    val centerX: Float get() = (minBounds[0] + maxBounds[0]) * 0.5f
    val centerY: Float get() = (minBounds[1] + maxBounds[1]) * 0.5f
    val centerZ: Float get() = (minBounds[2] + maxBounds[2]) * 0.5f

    val boundingRadius: Float
        get() = sqrt(width * width + height * height + depth * depth) * 0.5f

    fun buildInspectionSummary(): String {
        val dominantAxis = when {
            width >= height && width >= depth -> "X-axis (Width)"
            height >= width && height >= depth -> "Y-axis (Height)"
            else -> "Z-axis (Depth)"
        }
        return buildString {
            appendLine("Model Name: $name")
            appendLine("File Format: ${format.name}")
            appendLine("File Size: $fileSizeBytes bytes")
            appendLine("Total Vertices: $vertexCount")
            appendLine("Total Triangles: $triangleCount")
            appendLine("Submeshes: ${subMeshes.size}")
            appendLine(
                "Raw Bounding Box (W x H x D): %.3f x %.3f x %.3f units".format(
                    width,
                    height,
                    depth
                )
            )
            appendLine(
                "Min Bounds: (%.3f, %.3f, %.3f) | Max Bounds: (%.3f, %.3f, %.3f)".format(
                    minBounds[0], minBounds[1], minBounds[2],
                    maxBounds[0], maxBounds[1], maxBounds[2]
                )
            )
            appendLine("Dominant Axis: $dominantAxis")
            appendLine("Normals Present: $hasNormals | UVs Present: $hasUVs | Embedded Textures: $textureCount")
            if (nodeNames.isNotEmpty()) {
                appendLine("Scene/Node Names: ${nodeNames.take(16).joinToString(", ")}")
            }
            if (materialNames.isNotEmpty()) {
                appendLine("Material Names: ${materialNames.take(16).joinToString(", ")}")
            }
        }
    }
}

object MeshGeometryUtils {
    fun computeBounds(subMeshes: List<SubMesh>): Pair<FloatArray, FloatArray> {
        var minX = Float.POSITIVE_INFINITY
        var minY = Float.POSITIVE_INFINITY
        var minZ = Float.POSITIVE_INFINITY
        var maxX = Float.NEGATIVE_INFINITY
        var maxY = Float.NEGATIVE_INFINITY
        var maxZ = Float.NEGATIVE_INFINITY
        var any = false

        for (sm in subMeshes) {
            val pos = sm.positions
            var i = 0
            while (i + 2 < pos.size) {
                any = true
                val x = pos[i]
                val y = pos[i + 1]
                val z = pos[i + 2]
                if (x < minX) minX = x
                if (y < minY) minY = y
                if (z < minZ) minZ = z
                if (x > maxX) maxX = x
                if (y > maxY) maxY = y
                if (z > maxZ) maxZ = z
                i += 3
            }
        }

        if (!any) {
            return floatArrayOf(-0.5f, 0f, -0.5f) to floatArrayOf(0.5f, 1f, 0.5f)
        }
        return floatArrayOf(minX, minY, minZ) to floatArrayOf(maxX, maxY, maxZ)
    }

    fun computeSmoothNormals(positions: FloatArray, indices: IntArray): FloatArray {
        val normals = FloatArray(positions.size)
        var i = 0
        while (i + 2 < indices.size) {
            val i0 = indices[i] * 3
            val i1 = indices[i + 1] * 3
            val i2 = indices[i + 2] * 3
            if (i0 + 2 < positions.size && i1 + 2 < positions.size && i2 + 2 < positions.size) {
                val ax = positions[i1] - positions[i0]
                val ay = positions[i1 + 1] - positions[i0 + 1]
                val az = positions[i1 + 2] - positions[i0 + 2]
                val bx = positions[i2] - positions[i0]
                val by = positions[i2 + 1] - positions[i0 + 1]
                val bz = positions[i2 + 2] - positions[i0 + 2]

                val nx = ay * bz - az * by
                val ny = az * bx - ax * bz
                val nz = ax * by - ay * bx

                normals[i0] += nx; normals[i0 + 1] += ny; normals[i0 + 2] += nz
                normals[i1] += nx; normals[i1 + 1] += ny; normals[i1 + 2] += nz
                normals[i2] += nx; normals[i2 + 1] += ny; normals[i2 + 2] += nz
            }
            i += 3
        }

        var v = 0
        while (v + 2 < normals.size) {
            val nx = normals[v]
            val ny = normals[v + 1]
            val nz = normals[v + 2]
            val len = sqrt(nx * nx + ny * ny + nz * nz)
            if (len > 1e-6f) {
                normals[v] = nx / len
                normals[v + 1] = ny / len
                normals[v + 2] = nz / len
            } else {
                normals[v] = 0f
                normals[v + 1] = 1f
                normals[v + 2] = 0f
            }
            v += 3
        }
        return normals
    }
}
