package com.example

import android.app.Application
import com.example.data.local.MasjidDatabase
import com.example.worker.SyncWorker

class MasjidConnectApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Pre-warm Room database (seeding Kahuta mosques, Duas, Deen Essentials, Zikr)
        MasjidDatabase.getInstance(this)
        // Schedule periodic background sync when network is available
        // Note: App Check is NEVER initialized here; it runs in MainActivity.onCreate() with intent extras.
        SyncWorker.schedulePeriodicSync(this)
    }
}
