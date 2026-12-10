package com.example.engine3d

import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object MeshBinaryCache {
    private const val MAGIC = 0x504D5348 // "PMSH"
    private const val VERSION = 1

    fun write(asset: MeshAsset, targetFile: File) {
        targetFile.parentFile?.mkdirs()
        DataOutputStream(BufferedOutputStream(FileOutputStream(targetFile), 32 * 1024)).use { out ->
            out.writeInt(MAGIC)
            out.writeInt(VERSION)
            out.writeUTF(asset.id)
            out.writeUTF(asset.name)
            out.writeUTF(asset.format.name)
            out.writeLong(asset.fileSizeBytes)
            out.writeBoolean(asset.hasNormals)
            out.writeBoolean(asset.hasUVs)
            out.writeInt(asset.textureCount)

            for (i in 0..2) out.writeFloat(asset.minBounds[i])
            for (i in 0..2) out.writeFloat(asset.maxBounds[i])

            out.writeInt(asset.materialNames.size)
            for (m in asset.materialNames) out.writeUTF(m)

            out.writeInt(asset.nodeNames.size)
            for (n in asset.nodeNames) out.writeUTF(n)

            out.writeInt(asset.subMeshes.size)
            for (sm in asset.subMeshes) {
                out.writeUTF(sm.name)
                out.writeUTF(sm.materialName)
                for (c in 0..3) out.writeFloat(sm.baseColor.getOrElse(c) { 1f })
                out.writeFloat(sm.metallic)
                out.writeFloat(sm.roughness)

                val tex = sm.textureBytes
                if (tex != null) {
                    out.writeInt(tex.size)
                    out.write(tex)
                } else {
                    out.writeInt(0)
                }

                out.writeInt(sm.positions.size)
                for (f in sm.positions) out.writeFloat(f)

                out.writeInt(sm.normals.size)
                for (f in sm.normals) out.writeFloat(f)

                out.writeInt(sm.uvs.size)
                for (f in sm.uvs) out.writeFloat(f)

                out.writeInt(sm.indices.size)
                for (idx in sm.indices) out.writeInt(idx)
            }
        }
    }

    fun read(file: File): MeshAsset? {
        if (!file.exists()) return null
        return try {
            DataInputStream(BufferedInputStream(FileInputStream(file), 32 * 1024)).use { inp ->
                val magic = inp.readInt()
                val version = inp.readInt()
                if (magic != MAGIC || version != VERSION) return null

                val id = inp.readUTF()
                val name = inp.readUTF()
                val format = ModelFormat.valueOf(inp.readUTF())
                val fileSize = inp.readLong()
                val hasNormals = inp.readBoolean()
                val hasUVs = inp.readBoolean()
                val textureCount = inp.readInt()

                val minBounds = FloatArray(3) { inp.readFloat() }
                val maxBounds = FloatArray(3) { inp.readFloat() }

                val matCount = inp.readInt()
                val materials = List(matCount) { inp.readUTF() }

                val nodeCount = inp.readInt()
                val nodes = List(nodeCount) { inp.readUTF() }

                val smCount = inp.readInt()
                val subMeshes = ArrayList<SubMesh>(smCount)
                repeat(smCount) {
                    val smName = inp.readUTF()
                    val matName = inp.readUTF()
                    val baseColor = FloatArray(4) { inp.readFloat() }
                    val metallic = inp.readFloat()
                    val roughness = inp.readFloat()

                    val texLen = inp.readInt()
                    val texBytes = if (texLen > 0) ByteArray(texLen).also { inp.readFully(it) } else null

                    val posLen = inp.readInt()
                    val positions = FloatArray(posLen) { inp.readFloat() }

                    val normLen = inp.readInt()
                    val normals = FloatArray(normLen) { inp.readFloat() }

                    val uvLen = inp.readInt()
                    val uvs = FloatArray(uvLen) { inp.readFloat() }

                    val idxLen = inp.readInt()
                    val indices = IntArray(idxLen) { inp.readInt() }

                    subMeshes.add(
                        SubMesh(
                            name = smName,
                            materialName = matName,
                            baseColor = baseColor,
                            metallic = metallic,
                            roughness = roughness,
                            textureBytes = texBytes,
                            positions = positions,
                            normals = normals,
                            uvs = uvs,
                            indices = indices
                        )
                    )
                }

                MeshAsset(
                    id = id,
                    name = name,
                    format = format,
                    subMeshes = subMeshes,
                    minBounds = minBounds,
                    maxBounds = maxBounds,
                    materialNames = materials,
                    nodeNames = nodes,
                    hasNormals = hasNormals,
                    hasUVs = hasUVs,
                    textureCount = textureCount,
                    fileSizeBytes = fileSize
                )
            }
        } catch (_: Exception) {
            null
        }
    }
}
