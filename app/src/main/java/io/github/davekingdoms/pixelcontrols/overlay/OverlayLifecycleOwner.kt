package io.github.davekingdoms.pixelcontrols.overlay

import android.animation.ValueAnimator
import androidx.compose.runtime.Recomposer
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.platform.AndroidUiDispatcher
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

/**
 * What Compose looks for in the view tree and a Service does not provide: the
 * owners, and the recomposer that keeps the content up to date. Main thread only.
 *
 * By default a recomposer belongs to a window and is cancelled when the window is
 * removed, so every appearance would compose the panel again from scratch. This
 * one lives as long as the service: the composition and its state are kept.
 *
 * It stays RESUMED while the service is connected, also when the panels are
 * hidden: a hidden panel has no work in progress to pause (ENGINEERING.md §1.B.5).
 */
class OverlayLifecycleOwner : SavedStateRegistryOwner {
    private val registry = LifecycleRegistry(this)
    private val motionScale = object : MotionDurationScale {
        // Follows the "remove animations" setting of Android.
        override val scaleFactor: Float
            get() = ValueAnimator.getDurationScale()
    }
    private val uiContext = AndroidUiDispatcher.CurrentThread + motionScale
    private val recomposer = Recomposer(uiContext)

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
        // Ends when the recomposer is cancelled.
        CoroutineScope(uiContext).launch(start = CoroutineStart.UNDISPATCHED) {
            recomposer.runRecomposeAndApplyChanges()
        }
    }

    /** Call it on the root view of a window, before the window is added. */
    fun attachTo(view: ComposeView) {
        view.setViewTreeLifecycleOwner(this)
        view.setViewTreeSavedStateRegistryOwner(this)
        view.setParentCompositionContext(recomposer)
    }

    /** Disposes the compositions too. Remove the windows first. */
    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
        recomposer.cancel()
    }
}
