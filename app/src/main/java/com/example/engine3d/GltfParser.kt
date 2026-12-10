package com.example.engine3d

import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.sqrt

object GltfParser {
    private const val GLB_MAGIC = 0x46546C67 // "glTF"
    private const val CHUNK_JSON = 0x4E4F534A // "JSON"
    private const val CHUNK_BIN = 0x004E4942  // "BIN\0"

    private const val COMP_BYTE = 5120
    private const val COMP_UBYTE = 5121
    private const val COMP_SHORT = 5122
    private const val COMP_USHORT = 5123
    private const val COMP_UINT = 5125
    private const val COMP_FLOAT = 5126

    fun parseGlb(
        id: String,
        name: String,
        inputStream: InputStream,
        fileSizeBytes: Long,
        onProgress: (Float) -> Unit = {}
    ): MeshAsset {
        onProgress(0.1f)
        val bytes = inputStream.readBytes()
        if (bytes.size < 20) {
            throw IllegalArgumentException("GLB file is too small or corrupted.")
        }

        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val magic = buf.int
        val version = buf.int
        val totalLength = buf.int
        if (magic != GLB_MAGIC || version != 2) {
            throw IllegalArgumentException("Invalid GLB header (expected glTF 2.0 binary).")
        }
        if (totalLength > bytes.size) {
            throw IllegalArgumentException("Truncated GLB file.")
        }

        var jsonText: String? = null
        var binChunk: ByteArray? = null

        while (buf.position() + 8 <= totalLength) {
            val chunkLen = buf.int
            val chunkType = buf.int
            if (chunkLen < 0 || buf.position() + chunkLen > bytes.size) {
                throw IllegalArgumentException("Malformed GLB chunk length.")
            }
            val chunkData = ByteArray(chunkLen)
            buf.get(chunkData)
            when (chunkType) {
                CHUNK_JSON -> jsonText = String(chunkData, Charsets.UTF_8)
                CHUNK_BIN -> binChunk = chunkData
            }
        }

        if (jsonText == null) {
            throw IllegalArgumentException("GLB does not contain a JSON scene chunk.")
        }
        onProgress(0.35f)
        return parseGltfJson(
            id = id,
            name = name,
            format = ModelFormat.GLB,
            jsonText = jsonText,
            primaryBin = binChunk,
            fileSizeBytes = fileSizeBytes,
            onProgress = onProgress
        )
    }

    fun parseGltf(
        id: String,
        name: String,
        inputStream: InputStream,
        fileSizeBytes: Long,
        onProgress: (Float) -> Unit = {}
    ): MeshAsset {
        onProgress(0.15f)
        val jsonText = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        if (!jsonText.trimStart().startsWith("{")) {
            throw IllegalArgumentException("Invalid GLTF JSON file.")
        }
        onProgress(0.35f)
        return parseGltfJson(
            id = id,
            name = name,
            format = ModelFormat.GLTF,
            jsonText = jsonText,
            primaryBin = null,
            fileSizeBytes = fileSizeBytes,
            onProgress = onProgress
        )
    }

    private fun parseGltfJson(
        id: String,
        name: String,
        format: ModelFormat,
        jsonText: String,
        primaryBin: ByteArray?,
        fileSizeBytes: Long,
        onProgress: (Float) -> Unit
    ): MeshAsset {
        val root = JSONObject(jsonText)
        val buffersJson = root.optJSONArray("buffers") ?: JSONArray()
        val bufferBytes = ArrayList<ByteArray>(buffersJson.length())

        for (i in 0 until buffersJson.length()) {
            val bObj = buffersJson.getJSONObject(i)
            val uri = bObj.optString("uri", "")
            when {
                uri.isEmpty() && i == 0 && primaryBin != null -> bufferBytes.add(primaryBin)
                uri.startsWith("data:") -> {
                    val commaIdx = uri.indexOf(',')
                    if (commaIdx >= 0) {
                        bufferBytes.add(decodeBase64(uri.substring(commaIdx + 1)))
                    } else {
                        throw IllegalArgumentException("Unsupported embedded data URI in glTF buffer $i.")
                    }
                }
                uri.isNotEmpty() -> {
                    throw IllegalArgumentException(
                        "External .bin buffer ('$uri') is not bundled. Export as self-contained .GLB or embedded .GLTF."
                    )
                }
                else -> bufferBytes.add(primaryBin ?: ByteArray(0))
            }
        }

        val bufferViews = root.optJSONArray("bufferViews") ?: JSONArray()
        val accessors = root.optJSONArray("accessors") ?: JSONArray()
        val materials = root.optJSONArray("materials") ?: JSONArray()
        val textures = root.optJSONArray("textures") ?: JSONArray()
        val images = root.optJSONArray("images") ?: JSONArray()
        val meshes = root.optJSONArray("meshes") ?: JSONArray()
        val nodes = root.optJSONArray("nodes") ?: JSONArray()
        val scenes = root.optJSONArray("scenes") ?: JSONArray()

        val decodedImages = HashMap<Int, ByteArray>()
        fun getImageBytes(imageIdx: Int): ByteArray? {
            if (imageIdx < 0 || imageIdx >= images.length()) return null
            decodedImages[imageIdx]?.let { return it }
            val imgObj = images.getJSONObject(imageIdx)
            val bvIdx = imgObj.optInt("bufferView", -1)
            val result: ByteArray? = when {
                bvIdx in 0 until bufferViews.length() -> {
                    val bv = bufferViews.getJSONObject(bvIdx)
                    val bufIdx = bv.optInt("buffer", 0)
                    val offset = bv.optInt("byteOffset", 0)
                    val len = bv.optInt("byteLength", 0)
                    val src = bufferBytes.getOrNull(bufIdx)
                    if (src != null && offset + len <= src.size) {
                        src.copyOfRange(offset, offset + len)
                    } else null
                }
                imgObj.has("uri") -> {
                    val uri = imgObj.optString("uri")
                    if (uri.startsWith("data:")) {
                        val comma = uri.indexOf(',')
                        if (comma >= 0) decodeBase64(uri.substring(comma + 1)) else null
                    } else null
                }
                else -> null
            }
            if (result != null) decodedImages[imageIdx] = result
            return result
        }

        val nodeNames = LinkedHashSet<String>()
        val materialNames = LinkedHashSet<String>()
        val subMeshes = ArrayList<SubMesh>()
        var hasNormals = false
        var hasUVs = false
        var textureCount = 0

        fun processMesh(meshIdx: Int, worldMatrix: FloatArray, nodeName: String) {
            if (meshIdx !in 0 until meshes.length()) return
            val meshObj = meshes.getJSONObject(meshIdx)
            val meshName = meshObj.optString("name", nodeName)
            val primitives = meshObj.optJSONArray("primitives") ?: return

            val normalMatrix = FloatArray(16)
            val invMat = FloatArray(16)
            if (invertMat4(invMat, worldMatrix)) {
                transposeMat4(normalMatrix, invMat)
            } else {
                setIdentityMat4(normalMatrix)
            }

            for (p in 0 until primitives.length()) {
                val prim = primitives.getJSONObject(p)
                val mode = prim.optInt("mode", 4)
                if (mode != 4 && mode != 5) continue // Triangles or Triangle Strip

                val attrs = prim.optJSONObject("attributes") ?: continue
                val posAccIdx = attrs.optInt("POSITION", -1)
                if (posAccIdx < 0) continue

                val rawPositions = readFloatAccessor(posAccIdx, 3, accessors, bufferViews, bufferBytes)
                val vCount = rawPositions.size / 3
                if (vCount == 0) continue

                val transformedPos = FloatArray(rawPositions.size)
                val inVec = FloatArray(4)
                val outVec = FloatArray(4)
                for (vi in 0 until vCount) {
                    inVec[0] = rawPositions[vi * 3]
                    inVec[1] = rawPositions[vi * 3 + 1]
                    inVec[2] = rawPositions[vi * 3 + 2]
                    inVec[3] = 1f
                    mulMat4Vec(outVec, worldMatrix, inVec)
                    transformedPos[vi * 3] = outVec[0]
                    transformedPos[vi * 3 + 1] = outVec[1]
                    transformedPos[vi * 3 + 2] = outVec[2]
                }

                val normAccIdx = attrs.optInt("NORMAL", -1)
                val transformedNormals: FloatArray? = if (normAccIdx >= 0) {
                    hasNormals = true
                    val rawNorms = readFloatAccessor(normAccIdx, 3, accessors, bufferViews, bufferBytes)
                    val outN = FloatArray(vCount * 3)
                    for (vi in 0 until vCount) {
                        inVec[0] = rawNorms.getOrElse(vi * 3) { 0f }
                        inVec[1] = rawNorms.getOrElse(vi * 3 + 1) { 1f }
                        inVec[2] = rawNorms.getOrElse(vi * 3 + 2) { 0f }
                        inVec[3] = 0f
                        mulMat4Vec(outVec, normalMatrix, inVec)
                        val len = sqrt(outVec[0] * outVec[0] + outVec[1] * outVec[1] + outVec[2] * outVec[2])
                        if (len > 1e-6f) {
                            outN[vi * 3] = outVec[0] / len
                            outN[vi * 3 + 1] = outVec[1] / len
                            outN[vi * 3 + 2] = outVec[2] / len
                        } else {
                            outN[vi * 3] = 0f; outN[vi * 3 + 1] = 1f; outN[vi * 3 + 2] = 0f
                        }
                    }
                    outN
                } else null

                val uvAccIdx = attrs.optInt("TEXCOORD_0", -1)
                val uvs = if (uvAccIdx >= 0) {
                    hasUVs = true
                    readFloatAccessor(uvAccIdx, 2, accessors, bufferViews, bufferBytes)
                } else FloatArray(vCount * 2)

                val idxAccIdx = prim.optInt("indices", -1)
                var indices = if (idxAccIdx >= 0) {
                    readIntAccessor(idxAccIdx, accessors, bufferViews, bufferBytes)
                } else {
                    IntArray(vCount) { it }
                }

                if (mode == 5 && indices.size >= 3) {
                    // Convert triangle strip to triangle list
                    val triList = IntArray((indices.size - 2) * 3)
                    for (s in 0 until indices.size - 2) {
                        if (s % 2 == 0) {
                            triList[s * 3] = indices[s]
                            triList[s * 3 + 1] = indices[s + 1]
                            triList[s * 3 + 2] = indices[s + 2]
                        } else {
                            triList[s * 3] = indices[s + 1]
                            triList[s * 3 + 1] = indices[s]
                            triList[s * 3 + 2] = indices[s + 2]
                        }
                    }
                    indices = triList
                }

                val finalNormals = transformedNormals ?: MeshGeometryUtils.computeSmoothNormals(transformedPos, indices)

                // Material & optional baseColorTexture
                var matName = "material_$p"
                val baseColor = floatArrayOf(0.82f, 0.82f, 0.84f, 1f)
                var metallic = 0.05f
                var roughness = 0.7f
                var texBytes: ByteArray? = null

                val matIdx = prim.optInt("material", -1)
                if (matIdx in 0 until materials.length()) {
                    val matObj = materials.getJSONObject(matIdx)
                    matName = matObj.optString("name", "material_$matIdx")
                    materialNames.add(matName)
                    val pbr = matObj.optJSONObject("pbrMetallicRoughness")
                    if (pbr != null) {
                        val factor = pbr.optJSONArray("baseColorFactor")
                        if (factor != null && factor.length() >= 4) {
                            for (c in 0..3) baseColor[c] = factor.optDouble(c, 1.0).toFloat()
                        }
                        metallic = pbr.optDouble("metallicFactor", 0.05).toFloat()
                        roughness = pbr.optDouble("roughnessFactor", 0.7).toFloat()
                        val texRef = pbr.optJSONObject("baseColorTexture")
                        if (texRef != null) {
                            val texIdx = texRef.optInt("index", -1)
                            if (texIdx in 0 until textures.length()) {
                                val srcImgIdx = textures.getJSONObject(texIdx).optInt("source", -1)
                                texBytes = getImageBytes(srcImgIdx)
                                if (texBytes != null) textureCount++
                            }
                        }
                    }
                }

                subMeshes.add(
                    SubMesh(
                        name = "$meshName#$p",
                        materialName = matName,
                        baseColor = baseColor,
                        metallic = metallic,
                        roughness = roughness,
                        textureBytes = texBytes,
                        positions = transformedPos,
                        normals = finalNormals,
                        uvs = uvs,
                        indices = indices
                    )
                )
            }
        }

        fun traverseNode(nodeIdx: Int, parentMatrix: FloatArray) {
            if (nodeIdx !in 0 until nodes.length()) return
            val node = nodes.getJSONObject(nodeIdx)
            val nodeName = node.optString("name", "node_$nodeIdx")
            nodeNames.add(nodeName)

            val localMatrix = FloatArray(16)
            val matrixArr = node.optJSONArray("matrix")
            if (matrixArr != null && matrixArr.length() == 16) {
                for (i in 0..15) localMatrix[i] = matrixArr.optDouble(i, 0.0).toFloat()
            } else {
                setIdentityMat4(localMatrix)
                val t = node.optJSONArray("translation")
                if (t != null && t.length() >= 3) {
                    localMatrix[12] = t.optDouble(0, 0.0).toFloat()
                    localMatrix[13] = t.optDouble(1, 0.0).toFloat()
                    localMatrix[14] = t.optDouble(2, 0.0).toFloat()
                }
                val r = node.optJSONArray("rotation")
                if (r != null && r.length() >= 4) {
                    val rotMat = quaternionToMatrix(
                        r.optDouble(0, 0.0).toFloat(),
                        r.optDouble(1, 0.0).toFloat(),
                        r.optDouble(2, 0.0).toFloat(),
                        r.optDouble(3, 1.0).toFloat()
                    )
                    val temp = FloatArray(16)
                    mulMat4(temp, localMatrix, rotMat)
                    System.arraycopy(temp, 0, localMatrix, 0, 16)
                }
                val s = node.optJSONArray("scale")
                if (s != null && s.length() >= 3) {
                    val sx = s.optDouble(0, 1.0).toFloat()
                    val sy = s.optDouble(1, 1.0).toFloat()
                    val sz = s.optDouble(2, 1.0).toFloat()
                    for (row in 0..3) {
                        localMatrix[row] *= sx
                        localMatrix[4 + row] *= sy
                        localMatrix[8 + row] *= sz
                    }
                }
            }

            val worldMatrix = FloatArray(16)
            mulMat4(worldMatrix, parentMatrix, localMatrix)

            val meshIdx = node.optInt("mesh", -1)
            if (meshIdx >= 0) {
                processMesh(meshIdx, worldMatrix, nodeName)
            }

            val children = node.optJSONArray("children")
            if (children != null) {
                for (c in 0 until children.length()) {
                    traverseNode(children.optInt(c, -1), worldMatrix)
                }
            }
        }

        val identity = FloatArray(16).also { setIdentityMat4(it) }
        if (scenes.length() > 0 && nodes.length() > 0) {
            val sceneIdx = root.optInt("scene", 0).coerceIn(0, scenes.length() - 1)
            val sceneNodes = scenes.getJSONObject(sceneIdx).optJSONArray("nodes")
            if (sceneNodes != null) {
                for (i in 0 until sceneNodes.length()) {
                    traverseNode(sceneNodes.optInt(i, -1), identity)
                }
            }
        }
        if (subMeshes.isEmpty()) {
            // Fallback: iterate meshes directly if scene hierarchy omitted
            for (m in 0 until meshes.length()) {
                processMesh(m, identity, "mesh_$m")
            }
        }

        if (subMeshes.isEmpty()) {
            throw IllegalArgumentException("No renderable triangle meshes found in ${format.name} file.")
        }

        onProgress(0.95f)
        val (minB, maxB) = MeshGeometryUtils.computeBounds(subMeshes)
        onProgress(1f)

        return MeshAsset(
            id = id,
            name = name,
            format = format,
            subMeshes = subMeshes,
            minBounds = minB,
            maxBounds = maxB,
            materialNames = materialNames.toList(),
            nodeNames = nodeNames.toList(),
            hasNormals = hasNormals,
            hasUVs = hasUVs,
            textureCount = textureCount,
            fileSizeBytes = fileSizeBytes
        )
    }

    private fun readFloatAccessor(
        accessorIdx: Int,
        numComponents: Int,
        accessors: JSONArray,
        bufferViews: JSONArray,
        buffers: List<ByteArray>
    ): FloatArray {
        val acc = accessors.getJSONObject(accessorIdx)
        val count = acc.optInt("count", 0)
        val compType = acc.optInt("componentType", COMP_FLOAT)
        val accOffset = acc.optInt("byteOffset", 0)
        val bvIdx = acc.optInt("bufferView", -1)
        if (bvIdx !in 0 until bufferViews.length() || count <= 0) {
            return FloatArray(count * numComponents)
        }

        val bv = bufferViews.getJSONObject(bvIdx)
        val buf = buffers.getOrNull(bv.optInt("buffer", 0)) ?: return FloatArray(count * numComponents)
        val baseOffset = bv.optInt("byteOffset", 0) + accOffset
        val compSize = when (compType) {
            COMP_BYTE, COMP_UBYTE -> 1
            COMP_SHORT, COMP_USHORT -> 2
            else -> 4
        }
        val stride = bv.optInt("byteStride", numComponents * compSize).coerceAtLeast(numComponents * compSize)
        val normalized = acc.optBoolean("normalized", false)

        val out = FloatArray(count * numComponents)
        val bb = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN)

        for (i in 0 until count) {
            val row = baseOffset + i * stride
            if (row + numComponents * compSize > buf.size) break
            for (c in 0 until numComponents) {
                val pos = row + c * compSize
                out[i * numComponents + c] = when (compType) {
                    COMP_FLOAT -> bb.getFloat(pos)
                    COMP_UBYTE -> {
                        val v = (bb.get(pos).toInt() and 0xFF).toFloat()
                        if (normalized) v / 255f else v
                    }
                    COMP_BYTE -> {
                        val v = bb.get(pos).toFloat()
                        if (normalized) (v / 127f).coerceAtLeast(-1f) else v
                    }
                    COMP_USHORT -> {
                        val v = (bb.getShort(pos).toInt() and 0xFFFF).toFloat()
                        if (normalized) v / 65535f else v
                    }
                    COMP_SHORT -> {
                        val v = bb.getShort(pos).toFloat()
                        if (normalized) (v / 32767f).coerceAtLeast(-1f) else v
                    }
                    else -> 0f
                }
            }
        }
        return out
    }

    private fun readIntAccessor(
        accessorIdx: Int,
        accessors: JSONArray,
        bufferViews: JSONArray,
        buffers: List<ByteArray>
    ): IntArray {
        val acc = accessors.getJSONObject(accessorIdx)
        val count = acc.optInt("count", 0)
        val compType = acc.optInt("componentType", COMP_USHORT)
        val accOffset = acc.optInt("byteOffset", 0)
        val bvIdx = acc.optInt("bufferView", -1)
        if (bvIdx !in 0 until bufferViews.length() || count <= 0) return IntArray(0)

        val bv = bufferViews.getJSONObject(bvIdx)
        val buf = buffers.getOrNull(bv.optInt("buffer", 0)) ?: return IntArray(0)
        val baseOffset = bv.optInt("byteOffset", 0) + accOffset
        val compSize = when (compType) {
            COMP_UBYTE -> 1
            COMP_USHORT -> 2
            else -> 4
        }
        val stride = bv.optInt("byteStride", compSize).coerceAtLeast(compSize)

        val out = IntArray(count)
        val bb = ByteBuffer.wrap(buf).order(ByteOrder.LITTLE_ENDIAN)
        for (i in 0 until count) {
            val pos = baseOffset + i * stride
            if (pos + compSize > buf.size) break
            out[i] = when (compType) {
                COMP_UBYTE -> bb.get(pos).toInt() and 0xFF
                COMP_USHORT -> bb.getShort(pos).toInt() and 0xFFFF
                COMP_UINT -> bb.getInt(pos)
                else -> bb.getShort(pos).toInt() and 0xFFFF
            }
        }
        return out
    }

    private fun quaternionToMatrix(x: Float, y: Float, z: Float, w: Float): FloatArray {
        val m = FloatArray(16)
        val xx = x * x; val yy = y * y; val zz = z * z
        val xy = x * y; val xz = x * z; val yz = y * z
        val wx = w * x; val wy = w * y; val wz = w * z

        m[0] = 1f - 2f * (yy + zz)
        m[1] = 2f * (xy + wz)
        m[2] = 2f * (xz - wy)
        m[3] = 0f

        m[4] = 2f * (xy - wz)
        m[5] = 1f - 2f * (xx + zz)
        m[6] = 2f * (yz + wx)
        m[7] = 0f

        m[8] = 2f * (xz + wy)
        m[9] = 2f * (yz - wx)
        m[10] = 1f - 2f * (xx + yy)
        m[11] = 0f

        m[12] = 0f; m[13] = 0f; m[14] = 0f; m[15] = 1f
        return m
    }

    private fun setIdentityMat4(m: FloatArray) {
        m.fill(0f)
        m[0] = 1f; m[5] = 1f; m[10] = 1f; m[15] = 1f
    }

    private fun mulMat4(out: FloatArray, a: FloatArray, b: FloatArray) {
        for (col in 0..3) {
            val b0 = b[col * 4]
            val b1 = b[col * 4 + 1]
            val b2 = b[col * 4 + 2]
            val b3 = b[col * 4 + 3]
            for (row in 0..3) {
                out[col * 4 + row] =
                    a[row] * b0 + a[4 + row] * b1 + a[8 + row] * b2 + a[12 + row] * b3
            }
        }
    }

    private fun mulMat4Vec(out: FloatArray, m: FloatArray, v: FloatArray) {
        val x = v[0]; val y = v[1]; val z = v[2]; val w = v[3]
        out[0] = m[0] * x + m[4] * y + m[8] * z + m[12] * w
        out[1] = m[1] * x + m[5] * y + m[9] * z + m[13] * w
        out[2] = m[2] * x + m[6] * y + m[10] * z + m[14] * w
        out[3] = m[3] * x + m[7] * y + m[11] * z + m[15] * w
    }

    private fun transposeMat4(out: FloatArray, m: FloatArray) {
        for (r in 0..3) {
            for (c in 0..3) {
                out[c * 4 + r] = m[r * 4 + c]
            }
        }
    }

    private fun invertMat4(invOut: FloatArray, m: FloatArray): Boolean {
        val inv = FloatArray(16)
        inv[0] = m[5]*m[10]*m[15] - m[5]*m[11]*m[14] - m[9]*m[6]*m[15] + m[9]*m[7]*m[14] + m[13]*m[6]*m[11] - m[13]*m[7]*m[10]
        inv[4] = -m[4]*m[10]*m[15] + m[4]*m[11]*m[14] + m[8]*m[6]*m[15] - m[8]*m[7]*m[14] - m[12]*m[6]*m[11] + m[12]*m[7]*m[10]
        inv[8] = m[4]*m[9]*m[15] - m[4]*m[11]*m[13] - m[8]*m[5]*m[15] + m[8]*m[7]*m[13] + m[12]*m[5]*m[11] - m[12]*m[7]*m[9]
        inv[12] = -m[4]*m[9]*m[14] + m[4]*m[10]*m[13] + m[8]*m[5]*m[14] - m[8]*m[6]*m[13] - m[12]*m[5]*m[10] + m[12]*m[6]*m[9]
        inv[1] = -m[1]*m[10]*m[15] + m[1]*m[11]*m[14] + m[9]*m[2]*m[15] - m[9]*m[3]*m[14] - m[13]*m[2]*m[11] + m[13]*m[3]*m[10]
        inv[5] = m[0]*m[10]*m[15] - m[0]*m[11]*m[14] - m[8]*m[2]*m[15] + m[8]*m[3]*m[14] + m[12]*m[2]*m[11] - m[12]*m[3]*m[10]
        inv[9] = -m[0]*m[9]*m[15] + m[0]*m[11]*m[13] + m[8]*m[1]*m[15] - m[8]*m[3]*m[13] - m[12]*m[1]*m[11] + m[12]*m[3]*m[9]
        inv[13] = m[0]*m[9]*m[14] - m[0]*m[10]*m[13] - m[8]*m[1]*m[14] + m[8]*m[2]*m[13] + m[12]*m[1]*m[10] - m[12]*m[2]*m[9]
        inv[2] = m[1]*m[6]*m[15] - m[1]*m[7]*m[14] - m[5]*m[2]*m[15] + m[5]*m[3]*m[14] + m[13]*m[2]*m[7] - m[13]*m[3]*m[6]
        inv[6] = -m[0]*m[6]*m[15] + m[0]*m[7]*m[14] + m[4]*m[2]*m[15] - m[4]*m[3]*m[14] - m[12]*m[2]*m[7] + m[12]*m[3]*m[6]
        inv[10] = m[0]*m[5]*m[15] - m[0]*m[7]*m[13] - m[4]*m[1]*m[15] + m[4]*m[3]*m[13] + m[12]*m[1]*m[7] - m[12]*m[3]*m[5]
        inv[14] = -m[0]*m[5]*m[14] + m[0]*m[6]*m[13] + m[4]*m[1]*m[14] - m[4]*m[2]*m[13] - m[12]*m[1]*m[6] + m[12]*m[2]*m[5]
        inv[3] = -m[1]*m[6]*m[11] + m[1]*m[7]*m[10] + m[5]*m[2]*m[11] - m[5]*m[3]*m[10] - m[9]*m[2]*m[7] + m[9]*m[3]*m[6]
        inv[7] = m[0]*m[6]*m[11] - m[0]*m[7]*m[10] - m[4]*m[2]*m[11] + m[4]*m[3]*m[10] + m[8]*m[2]*m[7] - m[8]*m[3]*m[6]
        inv[11] = -m[0]*m[5]*m[11] + m[0]*m[7]*m[9] + m[4]*m[1]*m[11] - m[4]*m[3]*m[9] - m[8]*m[1]*m[7] + m[8]*m[3]*m[5]
        inv[15] = m[0]*m[5]*m[10] - m[0]*m[6]*m[9] - m[4]*m[1]*m[10] + m[4]*m[2]*m[9] + m[8]*m[1]*m[6] - m[8]*m[2]*m[5]
        val det = m[0] * inv[0] + m[1] * inv[4] + m[2] * inv[8] + m[3] * inv[12]
        if (kotlin.math.abs(det) < 1e-8f) return false
        val invDet = 1f / det
        for (i in 0..15) invOut[i] = inv[i] * invDet
        return true
    }

    private fun decodeBase64(input: String): ByteArray {
        val table = IntArray(256) { -1 }
        val chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
        for (i in chars.indices) table[chars[i].code] = i
        val clean = input.filter { !it.isWhitespace() }
        val out = ByteArray((clean.length * 3) / 4)
        var outLen = 0
        var i = 0
        while (i + 3 < clean.length) {
            val c0 = table[clean[i].code.coerceIn(0, 255)]
            val c1 = table[clean[i + 1].code.coerceIn(0, 255)]
            val c2 = if (clean[i + 2] == '=') -1 else table[clean[i + 2].code.coerceIn(0, 255)]
            val c3 = if (clean[i + 3] == '=') -1 else table[clean[i + 3].code.coerceIn(0, 255)]
            if (c0 < 0 || c1 < 0) break
            out[outLen++] = ((c0 shl 2) or (c1 shr 4)).toByte()
            if (c2 >= 0) {
                out[outLen++] = (((c1 and 0xF) shl 4) or (c2 shr 2)).toByte()
                if (c3 >= 0) {
                    out[outLen++] = (((c2 and 0x3) shl 6) or c3).toByte()
                }
            }
            i += 4
        }
        return out.copyOf(outLen)
    }
}
