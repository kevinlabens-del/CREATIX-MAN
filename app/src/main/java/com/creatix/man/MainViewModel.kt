package com.creatix.man

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.creatix.man.data.CatalogRefreshResult
import com.creatix.man.data.CatalogSnapshot
import com.creatix.man.data.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as CreatixApplication).container
    val catalog: StateFlow<CatalogSnapshot> = container.catalogRepository.catalog
    val settings: StateFlow<UserSettings> = container.settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = UserSettings(),
    )
    private val _notice = MutableStateFlow<String?>(null)
    val notice: StateFlow<String?> = _notice.asStateFlow()

    init {
        viewModelScope.launch { container.catalogRepository.initialize() }
    }

    fun refreshCatalog() {
        viewModelScope.launch {
            _notice.value = when (val result = container.catalogRepository.refreshIfStale(force = true)) {
                is CatalogRefreshResult.Updated ->
                    "Catalogue v${result.catalogVersion} à jour · ${result.animationCount} animations"
                CatalogRefreshResult.AlreadyFresh -> "Le catalogue est déjà à jour"
                is CatalogRefreshResult.Failed -> result.message
            }
        }
    }

    fun clearNotice() {
        _notice.value = null
    }

    fun setOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setOverlayEnabled(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setSoundEnabled(enabled) }
    }

    fun setReduceMotion(enabled: Boolean) {
        viewModelScope.launch { container.settingsRepository.setReduceMotion(enabled) }
    }
}
