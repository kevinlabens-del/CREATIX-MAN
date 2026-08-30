package com.creatix.man.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkParserTest {
    @Test
    fun `reads current GitHub Pages link`() {
        assertEquals(
            "fall",
            DeepLinkParser.extract("https://kevinlabens-del.github.io/CREATIX-MAN/man/fall"),
        )
    }

    @Test
    fun `reads future verified app link`() {
        assertEquals("pixel-attack", DeepLinkParser.extract("https://creatix-man.app/man/pixel-attack"))
    }

    @Test
    fun `rejects unknown hosts and unsafe ids`() {
        assertNull(DeepLinkParser.extract("https://example.com/man/fall"))
        assertNull(DeepLinkParser.extract("creatixman://man/../../bad"))
    }
}
