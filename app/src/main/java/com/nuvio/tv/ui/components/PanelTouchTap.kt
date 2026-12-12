package com.nuvio.tv.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput

/** Adds pointer activation to remote-only controls without adding a focus target. */
@Composable
fun Modifier.panelTouchTap(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val currentClick = rememberUpdatedState(onClick)
    return if (!enabled) this else pointerInput(Unit) {
        detectTapGestures(onTap = { currentClick.value.invoke() })
    }
}
