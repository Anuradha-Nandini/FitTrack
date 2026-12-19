package com.example.fittrack

import android.app.Application
import com.example.fittrack.di.AppContainer

class FitTrackApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun onTerminate() {
        super.onTerminate()
        container.foodClassifier.close()
    }
}
