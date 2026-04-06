package org.example.lazylistchecklist.samples

import androidx.compose.ui.awt.awtEventOrNull
import androidx.compose.ui.input.pointer.PointerEvent
import java.awt.event.MouseWheelEvent

actual fun pointerEventNativeSummary(event: PointerEvent): String {
    val awtEvent = event.awtEventOrNull ?: return "none"
    val className = awtEvent.javaClass.simpleName
    return if (awtEvent is MouseWheelEvent) {
        val scrollType =
            if (awtEvent.scrollType == MouseWheelEvent.WHEEL_BLOCK_SCROLL) {
                "block"
            } else {
                "unit"
            }
        "$className precise=${awtEvent.preciseWheelRotation} wheel=${awtEvent.wheelRotation} type=$scrollType amount=${awtEvent.scrollAmount}"
    } else {
        className
    }
}
