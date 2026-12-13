package com.astra.app

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import com.astra.app.data.local.AstraDatabase
import com.astra.app.data.repository.AstraRepository
import com.astra.app.data.wellness.ScreenStateReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AstraApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val screenStateReceiver = ScreenStateReceiver()

    val database: AstraDatabase by lazy {
        AstraDatabase.getInstance(this)
    }

    val repository: AstraRepository by lazy {
        AstraRepository(database)
    }

    override fun onCreate() {
        super.onCreate()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(
            this,
            screenStateReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        appScope.launch {
            repository.ensureSeeded(this@AstraApplication)
        }
    }
}
