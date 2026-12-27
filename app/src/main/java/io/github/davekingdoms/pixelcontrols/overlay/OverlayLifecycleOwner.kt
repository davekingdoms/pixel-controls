package io.github.davekingdoms.pixelcontrols.overlay

import android.view.View
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/**
 * The owners Compose looks for in the view tree, which a Service does not provide.
 *
 * It stays RESUMED while the service is connected, also when the panels are
 * hidden: a hidden panel has no work in progress to pause (ENGINEERING.md §1.B.5).
 */
class OverlayLifecycleOwner : SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = registry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    init {
        savedStateController.performAttach()
        // Nothing to restore: the service is never recreated the way an activity is.
        savedStateController.performRestore(null)
        registry.currentState = Lifecycle.State.RESUMED
    }

    /** Call it on the root view of a window, before the window is added. */
    fun attachTo(view: View) {
        view.setViewTreeLifecycleOwner(this)
        view.setViewTreeSavedStateRegistryOwner(this)
    }

    /** Disposes the compositions too. Remove the windows first. */
    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}
