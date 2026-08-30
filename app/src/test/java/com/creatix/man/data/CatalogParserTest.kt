package com.creatix.man.data

import com.creatix.man.engine.EffectType
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogParserTest {
    private val parser = CatalogParser(appVersionCode = 2)

    @Test
    fun `parses a controlled animation`() {
        val snapshot = parser.parse(validCatalog(), CatalogSource.LOCAL)

        assertEquals(1, snapshot.catalogVersion)
        assertEquals("safe-test", snapshot.items.single().sketch.id)
        assertEquals(30_401L, snapshot.items.single().sketch.durationMs)
        assertEquals(EffectType.ICON_GRID, snapshot.items.single().sketch.sceneEffects.single().type)
        assertTrue(snapshot.items.single().available)
    }

    @Test(expected = CatalogException::class)
    fun `rejects arbitrary action type`() {
        parser.parse(validCatalog().replace("\"despawn\"", "\"run_kotlin\""), CatalogSource.REMOTE)
    }

    @Test
    fun `marks animation requiring a newer app unavailable`() {
        val snapshot = parser.parse(validCatalog().replace("\"minAppVersion\": 2", "\"minAppVersion\": 99"), CatalogSource.REMOTE)
        assertFalse(snapshot.items.single().available)
    }

    @Test(expected = CatalogException::class)
    fun `rejects animations shorter than thirty seconds`() {
        parser.parse(validCatalog().replace("\"durationMs\": 30000", "\"durationMs\": 0"), CatalogSource.REMOTE)
    }

    @Test
    fun `official catalog exposes six long controlled sketches`() {
        val catalogFile = listOf(
            File("catalog/animations.json"),
            File("../catalog/animations.json"),
        ).firstOrNull(File::isFile)

        requireNotNull(catalogFile) { "Le catalogue officiel est introuvable depuis ${File(".").canonicalPath}" }
        val snapshot = parser.parse(catalogFile.readText(), CatalogSource.LOCAL)

        assertEquals(2, snapshot.catalogVersion)
        assertEquals(6, snapshot.items.size)
        assertTrue(snapshot.items.all { it.available })
        assertTrue(snapshot.items.all { it.sketch.durationMs >= 30_000L })
        assertTrue(snapshot.items.all { it.sketch.sceneEffects.isNotEmpty() })
    }

    private fun validCatalog() = """
        {
          "schemaVersion": 1,
          "catalogVersion": 1,
          "animations": [
            {
              "id": "safe-test",
              "name": "SAFE TEST",
              "version": 1,
              "description": "Animation sûre de test.",
              "category": "Tests",
              "available": true,
              "minAppVersion": 2,
              "accentColor": "#00E5FF",
              "sceneEffects": [
                { "effect": "ICON_GRID", "startMs": 1000, "durationMs": 2000 }
              ],
              "tracks": [
                {
                  "actorId": "creatix",
                  "actions": [
                    { "type": "spawn", "x": 0.1, "y": 0.7 },
                    { "type": "delay", "durationMs": 30000 },
                    { "type": "despawn", "toX": 1.1, "toY": 0.7, "durationMs": 400 }
                  ]
                }
              ]
            }
          ]
        }
    """.trimIndent()
}
