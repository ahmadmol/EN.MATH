package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.zIndex
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.ui.plainTex
import kotlinx.coroutines.launch

/** the places a piece can be dropped on; [over] = the one under the piece now */
internal class Board {
    val zones = HashMap<Any, Rect>()
    /** where each piece rests, by its id (the drag test reads it) */
    val homes = HashMap<String, Rect>()
    var over by mutableStateOf<Any?>(null)
    fun at(p: Offset): Any? = zones.entries.firstOrNull { it.value.contains(p) }?.key
}

internal fun Modifier.zone(b: Board, id: Any): Modifier = onGloballyPositioned { b.zones[id] = Rect(it.positionInRoot(), it.size.toSize()) }

/**
 * Something the student drags to a [Board] zone. [onDrop] says whether it stays there; otherwise it goes back to its place.
 * A tap does nothing. TalkBack, which cannot drag, gets one action per place ([places]: zone → its name).
 */
@Composable
internal fun Token(b: Board, label: String, places: List<Pair<Any, String>>, modifier: Modifier = Modifier, enabled: Boolean = true, id: String = label, onDrop: (Any) -> Boolean, content: @Composable (held: Boolean) -> Unit) {
    val off = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    var held by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val home = remember { arrayOf(Offset.Zero) }
    val drop by rememberUpdatedState(onDrop); val on by rememberUpdatedState(enabled)
    Box(
        modifier.zIndex(if (held) 10f else 0f).onGloballyPositioned { home[0] = it.positionInRoot(); b.homes[id] = Rect(home[0], it.size.toSize()) }
            .semantics(mergeDescendants = true) {
                contentDescription = plainTex(label)
                if (enabled) customActions = places.map { (z, name) -> CustomAccessibilityAction(name) { drop(z); true } }
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val d = awaitFirstDown(); if (!on) return@awaitEachGesture
                    d.consume(); held = true; EM.buzz(6)
                    var move = Offset.Zero; var end = false
                    // the finger hides a small piece: the piece's own centre decides where it lands
                    val centre = { home[0] + Offset(size.width / 2f, size.height / 2f) + move }
                    try {
                        while (true) {
                            val ch = awaitPointerEvent().changes.firstOrNull { it.id == d.id } ?: break
                            if (!ch.pressed) { end = true; ch.consume(); break }
                            move = ch.position - d.position; ch.consume()
                            val m = move; scope.launch { off.snapTo(m) }
                            b.over = b.at(centre())
                        }
                    } finally {
                        val z = if (end) b.at(centre()) else null
                        b.over = null; held = false
                        val stays = z != null && drop(z)
                        scope.launch { if (stays || Mo.still) off.snapTo(Offset.Zero) else off.animateTo(Offset.Zero, tween(Mo.md, easing = Mo.dec)) }
                    }
                }
            },
    ) {
        Box(Modifier.graphicsLayer { translationX = off.value.x; translationY = off.value.y; val s = if (held) 1.08f else 1f; scaleX = s; scaleY = s }) { content(held) }
    }
}

/** follows the finger on this box, from the first touch until it is lifted: its position and the box's size, in pixels */
internal fun Modifier.follow(on: () -> Boolean, at: (Offset, Size) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val d = awaitFirstDown(); if (!on()) return@awaitEachGesture
        d.consume(); at(d.position, size.toSize())
        while (true) {
            val ch = awaitPointerEvent().changes.firstOrNull { it.id == d.id } ?: break
            ch.consume()
            if (!ch.pressed) break
            if (on()) at(ch.position, size.toSize())
        }
    }
}
