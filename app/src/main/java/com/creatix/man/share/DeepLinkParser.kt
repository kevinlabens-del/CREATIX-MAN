package com.creatix.man.share

import java.net.URI

object DeepLinkParser {
    private val validId = Regex("[a-z0-9][a-z0-9-]{0,47}")

    fun extract(rawUri: String?): String? {
        if (rawUri.isNullOrBlank()) return null
        val uri = runCatching { URI(rawUri) }.getOrNull() ?: return null
        val segments = uri.path.orEmpty().split('/').filter(String::isNotBlank)
        val candidate = when {
            uri.scheme == "creatixman" && uri.host == "man" -> segments.firstOrNull()
            uri.scheme == "https" && uri.host == "creatix-man.app" && segments.firstOrNull() == "man" ->
                segments.getOrNull(1)
            uri.scheme == "https" && uri.host == "kevinlabens-del.github.io" &&
                segments.take(2) == listOf("CREATIX-MAN", "man") -> segments.getOrNull(2)
            else -> null
        }
        return candidate?.takeIf(validId::matches)
    }
}
