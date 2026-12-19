package com.example.embrya

import android.app.Application
import com.example.embrya.data.AppContainer

class EmbryaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
