package com.example.ui.components

import android.view.ActionMode
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import java.lang.ref.WeakReference

object ActionModeCoordinator {
    private var toolbarRef: WeakReference<SafeTextToolbar>? = null
    private var currentFloatingMode: WeakReference<ActionMode>? = null

    fun attachToolbar(toolbar: SafeTextToolbar) {
        toolbarRef = WeakReference(toolbar)
    }

    fun onActionModeStarted(mode: ActionMode?) {
        if (mode?.type == ActionMode.TYPE_FLOATING) {
            currentFloatingMode = WeakReference(mode)
            toolbarRef?.get()?.markShown()
        }
    }

    fun onActionModeFinished(mode: ActionMode?) {
        if (mode == null || mode.type == ActionMode.TYPE_FLOATING) {
            if (currentFloatingMode?.get() === mode || mode == null) {
                currentFloatingMode = null
            }
            toolbarRef?.get()?.markExternallyHidden()
        }
    }
}

/**
 * Prevents Compose's AndroidTextToolbar from calling ActionMode.finish() twice or
 * after DecorView has already destroyed the floating ActionMode.
 */
class SafeTextToolbar(
    private val delegate: TextToolbar,
) : TextToolbar {

    override var status: TextToolbarStatus = TextToolbarStatus.Hidden
        private set

    fun markShown() {
        status = TextToolbarStatus.Shown
    }

    fun markExternallyHidden() {
        status = TextToolbarStatus.Hidden
    }

    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?,
    ) {
        if (status == TextToolbarStatus.Shown) {
            hide()
        }
        status = TextToolbarStatus.Shown
        delegate.showMenu(
            rect = rect,
            onCopyRequested = onCopyRequested,
            onPasteRequested = onPasteRequested,
            onCutRequested = onCutRequested,
            onSelectAllRequested = onSelectAllRequested,
        )
    }

    override fun hide() {
        if (status == TextToolbarStatus.Shown) {
            status = TextToolbarStatus.Hidden
            runCatching { delegate.hide() }
        }
    }
}

@Composable
fun rememberSafeTextToolbar(): SafeTextToolbar {
    val delegate = LocalTextToolbar.current
    val safe = remember(delegate) {
        if (delegate is SafeTextToolbar) delegate else SafeTextToolbar(delegate)
    }
    DisposableEffect(safe) {
        ActionModeCoordinator.attachToolbar(safe)
        onDispose {
            safe.hide()
        }
    }
    return safe
}

@Composable
fun rememberInputDismissHandler(): () -> Unit {
    val focusManager: FocusManager = LocalFocusManager.current
    val keyboard: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current
    val textToolbar: TextToolbar = LocalTextToolbar.current
    return remember(focusManager, keyboard, textToolbar) {
        {
            runCatching { textToolbar.hide() }
            focusManager.clearFocus(force = true)
            keyboard?.hide()
        }
    }
}
