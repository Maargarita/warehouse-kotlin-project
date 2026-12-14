package org.example.warehouse

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.example.warehouse.core.di.AppContainer
import org.example.warehouse.data.sync.SyncManager

class WarehouseApp : Application() {

    override fun onCreate() {
        super.onCreate()

        AppContainer.init(this)

        runBlocking { AppContainer.session.load() }

        val syncManager: SyncManager = AppContainer.syncManager
        syncManager.start(CoroutineScope(SupervisorJob() + Dispatchers.IO))
    }
}
