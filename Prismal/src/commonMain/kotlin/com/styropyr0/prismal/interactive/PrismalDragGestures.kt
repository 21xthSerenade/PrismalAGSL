package com.styropyr0.prismal.interactive

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.util.fastFirstOrNull

/**
 * Low-level drag gesture inspector used by [PrismalPressRipple] and [PrismalSpringMotion].
 *
 * Fires [onDragStart] on pointer down, streams [onDrag] with position deltas, and ends
 * with [onDragEnd] or [onDragCancel].
 */
suspend fun PointerInputScope.inspectPrismalDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit
) {
    awaitEachGesture {
        val down = awaitFirstDown(false)
        down.consume()
        println("PRISMAL_DRAG start")
        onDragStart(down)
        onDrag(down, Offset.Zero)
        var pointer = down.id
        while (true) {
            val event = awaitPointerEvent()
            val change = event.changes.fastFirstOrNull { it.id == pointer } ?: break
            if (change.changedToUpIgnoreConsumed()) {
                println("PRISMAL_DRAG end")
                onDragEnd(change)
                break
            }
            if (change.previousPosition != change.position) {
                change.consume()
                println("PRISMAL_DRAG move " + change.positionChange())
                onDrag(change, change.positionChange())
            }
            pointer = change.id
        }
    }
}

