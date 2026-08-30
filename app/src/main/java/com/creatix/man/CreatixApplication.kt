package com.creatix.man

import android.app.Application
import com.creatix.man.data.CatalogParser
import com.creatix.man.data.CatalogRepository
import com.creatix.man.data.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CreatixApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.applicationScope.launch {
            container.catalogRepository.initialize()
            container.catalogRepository.refreshIfStale()
        }
    }
}

class AppContainer(application: Application) {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val settingsRepository = SettingsRepository(application)
    val catalogRepository = CatalogRepository(
        context = application,
        parser = CatalogParser(BuildConfig.VERSION_CODE),
    )
}
