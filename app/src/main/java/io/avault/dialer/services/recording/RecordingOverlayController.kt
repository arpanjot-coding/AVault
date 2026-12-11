/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * This software is licensed under the GNU General Public License v3 or later,
 * The full license text is available in the LICENSE file at the root of this project.
 * This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services.recording

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import io.avault.dialer.data.AppPreferences
import io.avault.dialer.system.permissions.PermissionChecks
import io.avault.dialer.ui.common.RecordingOverlay
import io.avault.dialer.ui.theme.AVaultTheme
import io.avault.dialer.utils.AppLogger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.max

/**
 * Controller that hosts a single ComposeView inside WindowManager for the optional recording overlay popup.
 */
class RecordingOverlayController(context: Context) {

    private val appContext = context.applicationContext

    private val overlayContext: Context by lazy {
        val windowContext = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val display = appContext.getSystemService(DisplayManager::class.java)
                ?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display != null) {
                appContext.createDisplayContext(display)
                    .createWindowContext(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
            } else {
                appContext
            }
        } else {
            appContext
        }
        androidx.core.content.ContextCompat.getContextForLanguage(windowContext)
    }

    private val windowManager: WindowManager? by lazy {
        overlayContext.getSystemService(WindowManager::class.java)
    }
    private val appPreferences = AppPreferences.getInstance(appContext)
    private val overlayStateFlow = MutableStateFlow<RecordingServiceState>(RecordingServiceState.Standby(null))

    private var composeView: ComposeView? = null
    private var windowParams: WindowManager.LayoutParams? = null
    private var lifecycleOwner: ComposeWindowLifecycleOwner? = null

    /**
     * Displays or updates the recording overlay with the current state.
     */
    fun showOverlay(state: RecordingServiceState) {
        overlayStateFlow.value = state
        if (state.metadata == null || state.isStarting || state is RecordingServiceState.Finalizing ||
            !appPreferences.isOverlayEnabled() || !PermissionChecks.hasOverlayPermission(appContext)
        ) {
            hideOverlay()
            return
        }

        if (composeView == null) {
            initOverlayView()
        }
    }

    private fun computeDragBoundsPx(): Pair<Int, Int> {
        val wm = windowManager ?: return 0 to 0
        val metrics = wm.currentWindowMetrics
        val screenHeight = metrics.bounds.height()
        val insets = metrics.windowInsets.getInsetsIgnoringVisibility(
            WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
        )
        val density = overlayContext.resources.displayMetrics.density
        val overlayHeightPx = (80 * density).toInt()
        val marginPx = (8 * density).toInt()
        val minY = insets.top + marginPx
        val maxY = max(minY, screenHeight - insets.bottom - overlayHeightPx - marginPx)
        return minY to maxY
    }

    private fun initOverlayView() {
        val wm = windowManager ?: return
        val savedY = appPreferences.getOverlayYPosition()
        val (minY, maxY) = computeDragBoundsPx()
        val safeY = if (savedY == -1) {
            (minY + maxY) / 2
        } else {
            savedY.coerceIn(minY, maxY)
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                @Suppress("DEPRECATION")
                WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 0
            y = safeY
        }

        val owner = ComposeWindowLifecycleOwner()
        val view = ComposeView(overlayContext).also { cv ->
            owner.attachToView(cv)
            cv.setContent {
                val currentState by overlayStateFlow.collectAsState()
                val themeSettings by appPreferences.themeSettingsFlow.collectAsState()
                val darkTheme = when (themeSettings.themeMode) {
                    AppPreferences.ThemeMode.LIGHT -> false
                    AppPreferences.ThemeMode.DARK -> true
                    AppPreferences.ThemeMode.SYSTEM -> isSystemInDarkTheme()
                }
                val isVisible = remember { MutableTransitionState(false).apply { targetState = true } }

                AVaultTheme(
                    darkTheme = darkTheme,
                    dynamicColor = themeSettings.dynamicColorEnabled
                ) {
                    AnimatedVisibility(
                        visibleState = isVisible,
                        enter = slideInHorizontally(
                            animationSpec = tween(durationMillis = 400),
                            initialOffsetX = { fullWidth -> fullWidth }
                        ) + fadeIn(animationSpec = tween(durationMillis = 400))
                    ) {
                        RecordingOverlay(
                            isRecordingActive = currentState.isRecordingActive,
                            isRecordingPaused = currentState.isRecordingPaused,
                            onActionClick = { sendServiceAction(currentState) },
                            onDragY = { deltaY -> updateOverlayY(deltaY) },
                            onDragEnd = { saveOverlayY() }
                        )
                    }
                }
            }
        }

        try {
            wm.addView(view, params)
            composeView = view
            windowParams = params
            lifecycleOwner = owner
        } catch (e: Exception) {
            AppLogger.w("Could not add recording overlay view", e)
            owner.destroy()
        }
    }

    private fun updateOverlayY(deltaY: Float) {
        val wm = windowManager ?: return
        val params = windowParams ?: return
        val view = composeView ?: return
        val (minY, maxY) = computeDragBoundsPx()
        val newY = params.y + deltaY.toInt()
        params.y = newY.coerceIn(minY, maxY)
        runCatching { wm.updateViewLayout(view, params) }
    }

    private fun saveOverlayY() {
        windowParams?.let { appPreferences.setOverlayYPosition(it.y) }
    }

    /**
     * Hides the overlay and cleans up resources.
     */
    fun hideOverlay() {
        composeView?.let { view ->
            runCatching { windowManager?.removeView(view) }
            lifecycleOwner?.destroy()
            lifecycleOwner = null
            composeView = null
            windowParams = null
        }
    }

    private fun sendServiceAction(state: RecordingServiceState) {
        val intentAction = when {
            !state.isRecordingActive -> RecordingForegroundService.ACTION_MANUAL_START
            state.isRecordingPaused -> RecordingForegroundService.ACTION_RESUME_RECORDING
            else -> RecordingForegroundService.ACTION_PAUSE_RECORDING
        }
        val intent = Intent(appContext, RecordingForegroundService::class.java).apply {
            action = intentAction
            identifier = state.actionId
            if (!state.isRecordingActive) {
                putExtra(RecordingForegroundService.EXTRA_USER_INITIATED, true)
            }
        }
        runCatching { appContext.startService(intent) }
    }

    private class ComposeWindowLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
        private val lifecycleRegistry = LifecycleRegistry(this)
        private val savedStateRegistryController = SavedStateRegistryController.create(this)
        private val store = ViewModelStore()

        override val lifecycle: Lifecycle get() = lifecycleRegistry
        override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry
        override val viewModelStore: ViewModelStore get() = store

        init {
            savedStateRegistryController.performRestore(Bundle())
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
        }

        fun attachToView(view: View) {
            view.setViewTreeLifecycleOwner(this)
            view.setViewTreeViewModelStoreOwner(this)
            view.setViewTreeSavedStateRegistryOwner(this)
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }

        fun destroy() {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
            store.clear()
        }
    }
}
