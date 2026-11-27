package com.first72

import android.app.Application
import android.util.Log
import com.first72.data.DemoSampleSeeder
import com.first72.data.UserPreferencesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class First72Application : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        instance = this
        // Bootstrap sync locale (device locale if supported, else en) before UI.
        LocaleManager.getLanguageCode(this)
        initializeFirebase(this)
        appScope.launch {
            try {
                UserPreferencesStore(this@First72Application).ensureLanguageInitialized()
                val seeder = DemoSampleSeeder(this@First72Application)
                seeder.seedIfEmpty()
                seeder.replaceRetiredSamplePhones()
            } catch (error: Exception) {
                Log.w("First72Application", "Startup preferences failed (non-fatal)", error)
            }
        }
        // Non-blocking: official guidance is to prepare the on-device model early so it may
        // be ready before users hit AI. Never blocks UI; never fakes readiness.
        appScope.launch {
            try {
                OnDeviceReadiness.refreshAndPrepare(reason = "app_start")
            } catch (error: Exception) {
                Log.w("First72Application", "On-device readiness prep failed (non-fatal)", error)
            }
        }
    }

    companion object {
        @Volatile
        lateinit var instance: First72Application
            private set
    }
}
