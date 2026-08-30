package com.creatix.man.share

import org.junit.Assert.assertEquals
import org.junit.Test

class ShareLinkBuilderTest {
    @Test
    fun `builds stable share link`() {
        assertEquals(
            "https://example.test/man/fall",
            ShareLinkBuilder.build("fall", "https://example.test/man/"),
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `rejects invalid id`() {
        ShareLinkBuilder.build("../bad", "https://example.test/man")
    }
}
