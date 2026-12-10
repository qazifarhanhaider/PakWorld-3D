package com.example

import com.example.engine3d.GltfParser
import com.example.engine3d.MeshBinaryCache
import com.example.engine3d.ModelFormat
import com.example.engine3d.ObjParser
import com.example.engine3d.PakistaniBuiltInAssets
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File

class ModelParsersUnitTest {
    @Test
    fun objParser_parsesQuadsAndNormals() {
        val obj = """
            o TestHouse
            usemtl mud_brick
            v 0 0 0
            v 4 0 0
            v 4 3 0
            v 0 3 0
            f 1 2 3 4
        """.trimIndent()
        val mesh = ObjParser.parse(
            id = "test_obj",
            name = "Test House",
            inputStream = ByteArrayInputStream(obj.toByteArray()),
            fileSizeBytes = obj.length.toLong()
        )
        assertEquals(ModelFormat.OBJ, mesh.format)
        assertEquals(2, mesh.triangleCount)
        assertEquals(4f, mesh.width, 0.01f)
        assertEquals(3f, mesh.height, 0.01f)
    }

    @Test(expected = IllegalArgumentException::class)
    fun glbParser_rejectsCorruptedHeader() {
        val badBytes = ByteArray(24) { 0x01 }
        GltfParser.parseGlb(
            id = "bad_glb",
            name = "Bad GLB",
            inputStream = ByteArrayInputStream(badBytes),
            fileSizeBytes = badBytes.size.toLong()
        )
    }

    @Test
    fun builtInAssetsAndBinaryCache_roundTrip() {
        val truck = PakistaniBuiltInAssets.getAssetById("builtin_jingle_truck")
        assertTrue(truck.triangleCount > 20)
        val lahoreMap = PakistaniBuiltInAssets.getAssetById("map_lahore_city")
        assertTrue(lahoreMap.width > 100f)

        val tmp = File.createTempFile("pak_test", ".pmesh")
        try {
            MeshBinaryCache.write(truck, tmp)
            val restored = MeshBinaryCache.read(tmp)
            assertNotNull(restored)
            assertEquals(truck.triangleCount, restored!!.triangleCount)
            assertEquals(truck.subMeshes.size, restored.subMeshes.size)
        } finally {
            tmp.delete()
        }
    }
}
