package com.example.engine3d

import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader
import kotlin.math.abs

object ObjParser {
    private const val MAX_TRIANGLES = 1_500_000

    private class FloatList(initialCapacity: Int = 256) {
        var data = FloatArray(initialCapacity)
        var size = 0

        fun add(value: Float) {
            if (size >= data.size) {
                data = data.copyOf(data.size * 2)
            }
            data[size++] = value
        }

        fun toFloatArray(): FloatArray = data.copyOf(size)
    }

    private class IntList(initialCapacity: Int = 256) {
        var data = IntArray(initialCapacity)
        var size = 0

        fun add(value: Int) {
            if (size >= data.size) {
                data = data.copyOf(data.size * 2)
            }
            data[size++] = value
        }

        fun toIntArray(): IntArray = data.copyOf(size)
    }

    private class SubMeshAccumulator(
        val name: String,
        val materialName: String
    ) {
        val positions = FloatList(512)
        val normals = FloatList(512)
        val uvs = FloatList(512)
        val indices = IntList(512)
        val vertexMap = HashMap<Long, Int>(512)
        var nextIndex = 0
    }

    fun parse(
        id: String,
        name: String,
        inputStream: InputStream,
        fileSizeBytes: Long,
        onProgress: (Float) -> Unit = {}
    ): MeshAsset {
        val vList = FloatList(2048)
        val vnList = FloatList(2048)
        val vtList = FloatList(2048)

        val groups = LinkedHashMap<String, SubMeshAccumulator>()
        val nodeNames = LinkedHashSet<String>()
        val materialNames = LinkedHashSet<String>()

        var currentObject = "default"
        var currentMaterial = "default_material"
        var hasAnyNormals = false
        var hasAnyUVs = false
        var totalTriangles = 0
        var bytesRead = 0L

        fun currentAcc(): SubMeshAccumulator {
            val key = "$currentObject::$currentMaterial"
            return groups.getOrPut(key) { SubMeshAccumulator(currentObject, currentMaterial) }
        }

        BufferedReader(InputStreamReader(inputStream), 32 * 1024).use { reader ->
            var line: String? = reader.readLine()
            var lineCounter = 0
            while (line != null) {
                bytesRead += line.length + 1
                lineCounter++
                if (lineCounter % 4000 == 0 && fileSizeBytes > 0) {
                    onProgress((bytesRead.toFloat() / fileSizeBytes.toFloat()).coerceIn(0.05f, 0.85f))
                }

                val trimmed = line.trim()
                if (trimmed.isNotEmpty() && !trimmed.startsWith("#")) {
                    when {
                        trimmed.startsWith("v ") || trimmed.startsWith("v\t") -> {
                            val parts = trimmed.split(Regex("\\s+"))
                            if (parts.size >= 4) {
                                vList.add(parts[1].toFloatOrNull() ?: 0f)
                                vList.add(parts[2].toFloatOrNull() ?: 0f)
                                vList.add(parts[3].toFloatOrNull() ?: 0f)
                            }
                        }
                        trimmed.startsWith("vn ") || trimmed.startsWith("vn\t") -> {
                            val parts = trimmed.split(Regex("\\s+"))
                            if (parts.size >= 4) {
                                hasAnyNormals = true
                                vnList.add(parts[1].toFloatOrNull() ?: 0f)
                                vnList.add(parts[2].toFloatOrNull() ?: 1f)
                                vnList.add(parts[3].toFloatOrNull() ?: 0f)
                            }
                        }
                        trimmed.startsWith("vt ") || trimmed.startsWith("vt\t") -> {
                            val parts = trimmed.split(Regex("\\s+"))
                            if (parts.size >= 3) {
                                hasAnyUVs = true
                                vtList.add(parts[1].toFloatOrNull() ?: 0f)
                                vtList.add(1f - (parts[2].toFloatOrNull() ?: 0f))
                            }
                        }
                        trimmed.startsWith("o ") || trimmed.startsWith("g ") -> {
                            val groupName = trimmed.substring(2).trim().ifEmpty { "mesh_part" }
                            currentObject = groupName
                            nodeNames.add(groupName)
                        }
                        trimmed.startsWith("usemtl ") -> {
                            val mat = trimmed.substring(7).trim().ifEmpty { "material" }
                            currentMaterial = mat
                            materialNames.add(mat)
                        }
                        trimmed.startsWith("f ") || trimmed.startsWith("f\t") -> {
                            val parts = trimmed.split(Regex("\\s+"))
                            if (parts.size >= 4) {
                                val acc = currentAcc()
                                val vCount = vList.size / 3
                                val vtCount = vtList.size / 2
                                val vnCount = vnList.size / 3
                                val faceIndices = IntArray(parts.size - 1)

                                for (pIdx in 1 until parts.size) {
                                    val token = parts[pIdx]
                                    val comps = token.split('/')
                                    val viRaw = comps.getOrNull(0)?.toIntOrNull() ?: 0
                                    val tiRaw = comps.getOrNull(1)?.toIntOrNull() ?: 0
                                    val niRaw = comps.getOrNull(2)?.toIntOrNull() ?: 0

                                    val vi = resolveObjIndex(viRaw, vCount)
                                    val ti = if (tiRaw != 0) resolveObjIndex(tiRaw, vtCount) else -1
                                    val ni = if (niRaw != 0) resolveObjIndex(niRaw, vnCount) else -1

                                    val packedKey = ((vi.toLong() and 0x1FFFFFL) shl 42) or
                                        (((ti + 1).toLong() and 0x1FFFFFL) shl 21) or
                                        ((ni + 1).toLong() and 0x1FFFFFL)

                                    val existing = acc.vertexMap[packedKey]
                                    val outIdx = if (existing != null) {
                                        existing
                                    } else {
                                        val idx = acc.nextIndex++
                                        acc.vertexMap[packedKey] = idx

                                        if (vi in 0 until vCount) {
                                            acc.positions.add(vList.data[vi * 3])
                                            acc.positions.add(vList.data[vi * 3 + 1])
                                            acc.positions.add(vList.data[vi * 3 + 2])
                                        } else {
                                            acc.positions.add(0f); acc.positions.add(0f); acc.positions.add(0f)
                                        }

                                        if (ni in 0 until vnCount) {
                                            acc.normals.add(vnList.data[ni * 3])
                                            acc.normals.add(vnList.data[ni * 3 + 1])
                                            acc.normals.add(vnList.data[ni * 3 + 2])
                                        } else {
                                            acc.normals.add(0f); acc.normals.add(1f); acc.normals.add(0f)
                                        }

                                        if (ti in 0 until vtCount) {
                                            acc.uvs.add(vtList.data[ti * 2])
                                            acc.uvs.add(vtList.data[ti * 2 + 1])
                                        } else {
                                            acc.uvs.add(0f); acc.uvs.add(0f)
                                        }
                                        idx
                                    }
                                    faceIndices[pIdx - 1] = outIdx
                                }

                                // Fan triangulate convex polygons (triangles, quads, n-gons)
                                for (k in 1 until faceIndices.size - 1) {
                                    if (totalTriangles >= MAX_TRIANGLES) {
                                        throw IllegalArgumentException(
                                            "Model exceeds mobile limit of $MAX_TRIANGLES triangles."
                                        )
                                    }
                                    acc.indices.add(faceIndices[0])
                                    acc.indices.add(faceIndices[k])
                                    acc.indices.add(faceIndices[k + 1])
                                    totalTriangles++
                                }
                            }
                        }
                    }
                }
                line = reader.readLine()
            }
        }

        if (totalTriangles == 0) {
            throw IllegalArgumentException("No valid 3D faces found in OBJ file.")
        }

        onProgress(0.92f)
        val subMeshes = groups.values
            .filter { it.indices.size >= 3 }
            .map { acc ->
                val pos = acc.positions.toFloatArray()
                val idx = acc.indices.toIntArray()
                val norms = if (hasAnyNormals) {
                    acc.normals.toFloatArray()
                } else {
                    MeshGeometryUtils.computeSmoothNormals(pos, idx)
                }
                SubMesh(
                    name = acc.name,
                    materialName = acc.materialName,
                    baseColor = colorFromMaterialName(acc.materialName),
                    positions = pos,
                    normals = norms,
                    uvs = acc.uvs.toFloatArray(),
                    indices = idx
                )
            }

        val (minB, maxB) = MeshGeometryUtils.computeBounds(subMeshes)
        onProgress(1f)

        return MeshAsset(
            id = id,
            name = name,
            format = ModelFormat.OBJ,
            subMeshes = subMeshes,
            minBounds = minB,
            maxBounds = maxB,
            materialNames = materialNames.toList(),
            nodeNames = nodeNames.toList(),
            hasNormals = hasAnyNormals,
            hasUVs = hasAnyUVs,
            textureCount = 0,
            fileSizeBytes = fileSizeBytes
        )
    }

    private fun resolveObjIndex(raw: Int, count: Int): Int {
        return when {
            raw > 0 -> raw - 1
            raw < 0 -> count + raw
            else -> -1
        }
    }

    private fun colorFromMaterialName(materialName: String): FloatArray {
        val lower = materialName.lowercase()
        return when {
            "grass" in lower || "leaf" in lower || "tree" in lower || "foliage" in lower ->
                floatArrayOf(0.24f, 0.56f, 0.28f, 1f)
            "water" in lower || "river" in lower || "lake" in lower ->
                floatArrayOf(0.14f, 0.52f, 0.78f, 0.9f)
            "road" in lower || "asphalt" in lower || "tire" in lower ->
                floatArrayOf(0.18f, 0.20f, 0.23f, 1f)
            "brick" in lower || "terracotta" in lower || "sand" in lower ->
                floatArrayOf(0.76f, 0.46f, 0.30f, 1f)
            "gold" in lower || "brass" in lower || "yellow" in lower ->
                floatArrayOf(0.88f, 0.68f, 0.22f, 1f)
            "metal" in lower || "steel" in lower || "chrome" in lower ->
                floatArrayOf(0.62f, 0.66f, 0.72f, 1f)
            "glass" in lower || "window" in lower ->
                floatArrayOf(0.45f, 0.75f, 0.88f, 0.85f)
            "wood" in lower || "bark" in lower || "trunk" in lower ->
                floatArrayOf(0.45f, 0.29f, 0.17f, 1f)
            else -> {
                val hash = abs(materialName.hashCode())
                val r = 0.45f + ((hash and 0xFF) / 255f) * 0.4f
                val g = 0.45f + (((hash shr 8) and 0xFF) / 255f) * 0.4f
                val b = 0.45f + (((hash shr 16) and 0xFF) / 255f) * 0.4f
                floatArrayOf(r, g, b, 1f)
            }
        }
    }
}
