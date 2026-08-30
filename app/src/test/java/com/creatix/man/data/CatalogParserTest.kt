package com.creatix.man.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogParserTest {
    private val parser = CatalogParser(appVersionCode = 1)

    @Test
    fun `parses a controlled animation`() {
        val snapshot = parser.parse(validCatalog(), CatalogSource.LOCAL)

        assertEquals(1, snapshot.catalogVersion)
        assertEquals("safe-test", snapshot.items.single().sketch.id)
        assertEquals(401L, snapshot.items.single().sketch.durationMs)
        assertTrue(snapshot.items.single().available)
    }

    @Test(expected = CatalogException::class)
    fun `rejects arbitrary action type`() {
        parser.parse(validCatalog().replace("\"despawn\"", "\"run_kotlin\""), CatalogSource.REMOTE)
    }

    @Test
    fun `marks animation requiring a newer app unavailable`() {
        val snapshot = parser.parse(validCatalog().replace("\"minAppVersion\": 1", "\"minAppVersion\": 99"), CatalogSource.REMOTE)
        assertFalse(snapshot.items.single().available)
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
              "minAppVersion": 1,
              "accentColor": "#00E5FF",
              "tracks": [
                {
                  "actorId": "creatix",
                  "actions": [
                    { "type": "spawn", "x": 0.1, "y": 0.7 },
                    { "type": "despawn", "toX": 1.1, "toY": 0.7, "durationMs": 400 }
                  ]
                }
              ]
            }
          ]
        }
    """.trimIndent()
}
