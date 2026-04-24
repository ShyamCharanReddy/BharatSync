package com.example.myapplication

import android.app.Application
import android.preference.PreferenceManager
import dagger.hilt.android.HiltAndroidApp
import org.osmdroid.config.Configuration

@HiltAndroidApp
class BharatSyncApp : Application() {
    override fun onCreate() {
        super.onCreate()

        // Initialize OSMDroid configuration globally.
        // This is REQUIRED for tile loading to work — sets up the tile cache
        // directory and HTTP headers that OpenStreetMap tile servers require.
        val osmConfig = Configuration.getInstance()
        osmConfig.load(this, PreferenceManager.getDefaultSharedPreferences(this))
        osmConfig.userAgentValue = packageName
    }
}
