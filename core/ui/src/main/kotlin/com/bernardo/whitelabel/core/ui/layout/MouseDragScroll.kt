package com.bernardo.whitelabel.core.ui.layout

import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Lets a scrolling container be dragged with the mouse: hold the left button and move. Compose
 * scrolls by touch and by wheel, but not by mouse drag. This also matters for touch screens on
 * Desktop, where the system commonly delivers a finger as a mouse. Real touch events are left to the
 * container itself.
 *
 * It behaves like a touch scroll: a press that barely moves is still a click on the item under it,
 * a release while moving keeps scrolling and slows down, a press stops that movement without
 * clicking, and parents that react to scrolling (a collapsing top bar) are told about it.
 *
 * Put it on the container itself, before any scroll modifier. Features should use [AppLazyColumn],
 * [AppLazyRow] and [AppScrollColumn], which already include it.
 */
@Composable
fun Modifier.mouseDragScroll(state: ScrollableState, orientation: Orientation): Modifier {
    // Turns a pointer movement into a scroll amount (and back). Dragging towards the start scrolls
    // forward; in right-to-left layouts a row starts at the right, so there it is the other way.
    val mirrored = orientation == Orientation.Horizontal && LocalLayoutDirection.current == LayoutDirection.Rtl
    val sign = if (mirrored) 1f else -1f
    val flingBehavior = ScrollableDefaults.flingBehavior()
    val scope = rememberCoroutineScope()
    val dispatcher = remember { NestedScrollDispatcher() }
    val connection = remember { object : NestedScrollConnection {} }
    return nestedScroll(
        connection = connection,
        dispatcher = dispatcher,
    ).pointerInput(state, orientation, sign, flingBehavior) {
        val scroller = MouseDragScroller(
            state = state,
            orientation = orientation,
            sign = sign,
            dispatcher = dispatcher,
            flingBehavior = flingBehavior,
        )
        var flingJob: Job? = null
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (flingJob?.isActive == true) {
                flingJob?.cancel()
                // Consumed before the items see it, so stopping a moving list does not click.
                down.consume()
            }
            if (down.type == PointerType.Mouse && currentEvent.buttons.isPrimaryPressed) {
                val releaseSpeed = with(scroller) { drag(down) }
                if (releaseSpeed != null) flingJob = scope.launch { scroller.fling(releaseSpeed) }
            }
        }
    }
}

/** The scrolling work of [mouseDragScroll] along one [orientation]. */
private class MouseDragScroller(
    private val state: ScrollableState,
    private val orientation: Orientation,
    private val sign: Float,
    private val dispatcher: NestedScrollDispatcher,
    private val flingBehavior: FlingBehavior,
) {
    private val vertical get() = orientation == Orientation.Vertical

    private fun Offset.along() = if (vertical) y else x

    private fun Velocity.along() = if (vertical) y else x

    private fun offset(value: Float) = if (vertical) Offset(x = 0f, y = value) else Offset(x = value, y = 0f)

    private fun velocity(value: Float) = if (vertical) Velocity(x = 0f, y = value) else Velocity(x = value, y = 0f)

    /**
     * Follows the mouse from [down] until the button is released. Below the touch slop nothing
     * scrolls, so a short press stays a click. Returns the speed to keep scrolling at when the
     * button was released while dragging, or null when there is nothing to fling.
     */
    suspend fun AwaitPointerEventScope.drag(down: PointerInputChange): Float? {
        val tracker = VelocityTracker()
        tracker.addPosition(timeMillis = down.uptimeMillis, position = down.position)
        var dragging = false
        var active = true
        var releaseSpeed: Float? = null
        while (active) {
            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id }
            change?.let { tracker.addPosition(timeMillis = it.uptimeMillis, position = it.position) }
            when {
                change == null -> active = false

                !change.pressed -> {
                    if (dragging) {
                        change.consume()
                        releaseSpeed = tracker.calculateVelocity().along()
                    }
                    active = false
                }

                dragging -> dragBy(change = change, delta = change.positionChange().along())

                // Something inside (another scrollable, a text selection) took the movement.
                change.isConsumed && change.previousPressed -> active = false

                else -> {
                    val total = (change.position - down.position).along()
                    if (abs(total) > viewConfiguration.touchSlop) {
                        dragging = true
                        dragBy(change = change, delta = total)
                    }
                }
            }
        }
        return releaseSpeed
    }

    private fun dragBy(change: PointerInputChange, delta: Float) {
        scrollNested(
            delta = delta,
            source = NestedScrollSource.UserInput,
            scrollBy = state::dispatchRawDelta,
        )
        change.consume()
    }

    // Offers a pointer movement to the parents, the container and the parents again.
    // Returns how much of it was used.
    private fun scrollNested(delta: Float, source: NestedScrollSource, scrollBy: (Float) -> Float): Float {
        val before = dispatcher.dispatchPreScroll(available = offset(delta), source = source).along()
        val remaining = delta - before
        val used = scrollBy(remaining * sign) * sign
        val after = dispatcher.dispatchPostScroll(
            consumed = offset(used),
            available = offset(remaining - used),
            source = source,
        ).along()
        return before + used + after
    }

    suspend fun fling(speed: Float) {
        val available = speed - dispatcher.dispatchPreFling(velocity(speed)).along()
        var left = available
        state.scroll {
            val container = this
            val nested = object : ScrollScope {
                override fun scrollBy(pixels: Float): Float = scrollNested(
                    delta = pixels * sign,
                    source = NestedScrollSource.SideEffect,
                ) { container.scrollBy(it) } * sign
            }
            left = with(flingBehavior) { nested.performFling(available * sign) } * sign
        }
        dispatcher.dispatchPostFling(consumed = velocity(available - left), available = velocity(left))
    }
}
