package com.astra.app

import android.app.Application
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.repository.AstraRepository
import com.astra.app.ui.electric.ElectricSoundEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AstraApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AstraDatabase by lazy {
        AstraDatabase.getInstance(this)
    }

    val repository: AstraRepository by lazy {
        AstraRepository(database)
    }

    override fun onCreate() {
        super.onCreate()
        ElectricSoundEngine.getInstance(this)
        appScope.launch {
            repository.ensureSeeded(this@AstraApplication)
        }
    }
}
