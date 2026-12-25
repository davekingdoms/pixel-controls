package io.github.davekingdoms.pixelcontrols.log

import android.util.Log
import io.github.davekingdoms.pixelcontrols.BuildConfig

/**
 * Single entry point for logging, with one tag for the whole app:
 * `adb logcat -s PixelControls:* AndroidRuntime:E`.
 *
 * Debug and info messages exist only in debug builds; the lambda keeps release
 * builds from even building the string.
 */
object Logger {
    const val TAG = "PixelControls"

    inline fun d(message: () -> String) {
        if (BuildConfig.DEBUG) Log.d(TAG, message())
    }

    inline fun i(message: () -> String) {
        if (BuildConfig.DEBUG) Log.i(TAG, message())
    }

    fun w(message: String, error: Throwable? = null) {
        Log.w(TAG, message, error)
    }

    fun e(message: String, error: Throwable? = null) {
        Log.e(TAG, message, error)
    }
}
