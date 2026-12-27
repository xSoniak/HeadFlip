package app.headflip

import android.content.Context
import app.headflip.audio.HapticsEngine
import app.headflip.audio.SoundEffectsEngine
import app.headflip.data.DeckRepository
import app.headflip.data.SettingsRepository
import app.headflip.domain.SessionWordTracker
import app.headflip.domain.model.RoundSummary
import app.headflip.sensor.OrientationTiltController

class AppContainer(context: Context) {
    val deckRepository = DeckRepository(context)
    val settingsRepository = SettingsRepository(context)
    val sessionWordTracker = SessionWordTracker()
    val tiltController = OrientationTiltController(context)
    val soundEffectsEngine = SoundEffectsEngine()
    val hapticsEngine = HapticsEngine(context)

    @Volatile
    var lastRoundSummary: RoundSummary? = null
}
