package com.creatix.man.data

import com.creatix.man.engine.SketchDefinition

enum class CatalogSource {
    LOCAL,
    CACHE,
    REMOTE,
}

data class AnimationItem(
    val sketch: SketchDefinition,
    val accentColorArgb: Int,
    val available: Boolean,
    val source: CatalogSource,
)

data class CatalogSnapshot(
    val catalogVersion: Int = 0,
    val items: List<AnimationItem> = emptyList(),
    val source: CatalogSource = CatalogSource.LOCAL,
    val errorMessage: String? = null,
) {
    fun find(id: String): AnimationItem? = items.firstOrNull { it.sketch.id == id }
}

sealed interface CatalogRefreshResult {
    data class Updated(val catalogVersion: Int, val animationCount: Int) : CatalogRefreshResult

    data object AlreadyFresh : CatalogRefreshResult

    data class Failed(val message: String) : CatalogRefreshResult
}

class CatalogException(message: String, cause: Throwable? = null) : Exception(message, cause)
