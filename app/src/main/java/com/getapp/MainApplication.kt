package com.getapp

import android.app.Application

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Room (et le reste) sont initialisés via AppDatabase.getInstance(...)
    }
}

