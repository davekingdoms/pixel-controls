package io.github.davekingdoms.pixelcontrols.volume

import android.view.KeyEvent
import io.github.davekingdoms.pixelcontrols.log.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Turns volume key events into volume steps. Main thread only.
 *
 * Key repeats never reach an accessibility service, because the system generates
 * them after the accessibility filter (spike 1.B.2): while a key is held, the
 * steps are repeated here with a timer.
 */
class VolumeKeyHandler(
    private val scope: CoroutineScope,
    private val isScreenOn: () -> Boolean,
    private val onStep: (VolumeDirection) -> Unit,
) {
    /** Keys whose DOWN was consumed: their UP must be consumed too, and only theirs. */
    private val consumedKeys = mutableSetOf<Int>()
    private var repeatingKey: Int? = null
    private var repeatJob: Job? = null

    /** Returns true when the event is consumed, false when the system must handle it. */
    fun onKey(keyCode: Int, action: Int): Boolean {
        val direction = when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> VolumeDirection.RAISE
            KeyEvent.KEYCODE_VOLUME_DOWN -> VolumeDirection.LOWER
            else -> return false
        }
        return when (action) {
            KeyEvent.ACTION_DOWN -> onDown(keyCode, direction)
            KeyEvent.ACTION_UP -> onUp(keyCode)
            else -> false
        }
    }

    /** Stops the repeat and forgets the pressed keys, when the service disconnects. */
    fun stop() {
        cancelRepeat()
        consumedKeys.clear()
    }

    private fun onDown(keyCode: Int, direction: VolumeDirection): Boolean {
        // Screen off: HyperOS keeps handling the key (case 1).
        if (!isScreenOn()) {
            consumedKeys -= keyCode
            return false
        }
        // A DOWN for the key already repeating is a system repeat: our timer covers it.
        if (repeatingKey == keyCode) return true

        consumedKeys += keyCode
        onStep(direction)
        startRepeat(keyCode, direction)
        return true
    }

    private fun onUp(keyCode: Int): Boolean {
        if (repeatingKey == keyCode) cancelRepeat()
        return consumedKeys.remove(keyCode)
    }

    private fun startRepeat(keyCode: Int, direction: VolumeDirection) {
        cancelRepeat()
        repeatingKey = keyCode
        repeatJob = scope.launch {
            delay(REPEAT_DELAY_MS)
            // Bounded, in case the UP never arrives.
            repeat(MAX_REPEATS) {
                if (!isScreenOn()) {
                    repeatingKey = null
                    return@launch
                }
                onStep(direction)
                delay(REPEAT_INTERVAL_MS)
            }
            repeatingKey = null
            Logger.w("Volume key held for too long, repeat stopped")
        }
    }

    private fun cancelRepeat() {
        repeatJob?.cancel()
        repeatJob = null
        repeatingKey = null
    }

    companion object {
        const val REPEAT_DELAY_MS = 400L
        const val REPEAT_INTERVAL_MS = 100L

        /** About 10 s of repeats, enough to cross the whole range several times. */
        const val MAX_REPEATS = 100
    }
}
