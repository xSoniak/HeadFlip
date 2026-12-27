package app.headflip

import android.app.Application

class HeadFlipApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.soundEffectsEngine.warmUp()
    }
}
