package io.github.davekingdoms.pixelcontrols

import android.app.Application

class PixelControlsApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
