package com.nuvio.tv.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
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

/** Intercept a stationary tap before a nested TV surface consumes it. */
@Composable
fun Modifier.panelDirectTap(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val currentClick = rememberUpdatedState(onClick)
    return if (!enabled) this else pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = true, pass = PointerEventPass.Initial)
            down.consume()
            val start = down.position
            var tapped = false
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                if (event.changes.any { it.id != down.id && it.pressed } ||
                    (change.position - start).getDistance() > viewConfiguration.touchSlop ||
                    change.isConsumed) break
                if (!change.pressed) {
                    change.consume()
                    tapped = true
                    break
                }
            }
            if (tapped) currentClick.value.invoke()
        }
    }
}
