package com.ahmadmol.enmath.l3.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlin.coroutines.cancellation.CancellationException
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.Entry
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Theme
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.Overlay
import com.ahmadmol.enmath.l3.core.Sp
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** the stack entry a screen is drawn for (BackGuard) */
val LocalEntryKey = androidx.compose.runtime.compositionLocalOf { -1 }

/** the system back gesture on this screen runs [onBack] instead of leaving (e.g. the same exit dialog as the ✕) */
@Composable
fun BackGuard(onBack: () -> Unit) {
    val k = LocalEntryKey.current
    val cb = androidx.compose.runtime.rememberUpdatedState(onBack)
    androidx.compose.runtime.DisposableEffect(k) {
        if (k >= 0) EM.backGuards[k] = { cb.value() }
        onDispose { EM.backGuards.remove(k) }
    }
}

/** the platform's back gesture (Android); no-op elsewhere */
@Composable
expect fun PlatformBack(enabled: Boolean, onBack: () -> Unit)

/** status/navigation bar icons: light icons over dark screens (splash, focus) and the dark theme */
@Composable
expect fun SystemBarIcons(lightIcons: Boolean)

/** real system-bar insets on a device; the prototype's drawn chrome (28 / 18) on desktop renders */
@Composable
expect fun platformInsets(): Insets

/**
 * EN.MATH Level 03: the app frame (screens must be registered first). Starts at the splash like the prototype;
 * [start] lets visual QA open any screen.
 */
@Composable
fun L3Root(start: String = "splash") {
    remember { if (EM.stack.isEmpty()) EM.boot(start); 0 }
    SaveOnChange()
    L3Theme {
        val rtl = EM.st.lang == "ar"
        CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr, LocalInsets provides platformInsets()) {
            PlatformBack(enabled = EM.stack.size > 1 || EM.overlays.isNotEmpty() || EM.stack.lastOrNull()?.id != "home") {
                // a screen with a BackGuard (quiz, lesson) asks first, the way its ✕ does; an open dialog or sheet just closes
                val guard = if (EM.overlays.isEmpty()) EM.stack.lastOrNull()?.let { EM.backGuards[it.key] } else null
                if (guard != null) guard() else EM.back()
            }
            AppFrame()
        }
    }
}

/**
 * Saves the student's choices whenever they change (specs/profile-persistence.md). The write runs off the main
 * thread; a failed write is reported and the app goes on. No store (desktop renders) → nothing is written.
 */
@Composable
private fun SaveOnChange() {
    val store = EM.store ?: return
    if (EM.st.static) return
    LaunchedEffect(store) {
        snapshotFlow { EM.saved() }.distinctUntilChanged().drop(1).conflate().collect { s ->
            try {
                withContext(Dispatchers.Default) { store.save(s) }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (e: Exception) {
                println("L3 save failed: ${e.message}")
            }
        }
    }
    // the alarm follows the reminder's switch, its time and the permission
    LaunchedEffect(store) {
        snapshotFlow { if (EM.st.onboarded && EM.reminding) EM.st.reminder else null }.distinctUntilChanged().collect { EM.device?.remind(it) }
    }
    // finished activities, one by one; a write that started is completed even if the activity is recreated meanwhile
    LaunchedEffect(store) {
        for (s in EM.unsaved) try {
            withContext(NonCancellable + Dispatchers.Default) { if (s == null) store.clear() else store.add(s) }
        } catch (e: Exception) {
            println("L3 progress save failed: ${e.message}")
        }
    }
}

/** phone: full screen. Tablet (≥ 600 dp): the phone column centred on a calm backdrop, as wide as reads well. */
@Composable
private fun AppFrame() {
    val c = L3.c
    BoxWithConstraints(Modifier.fillMaxSize().background(c.bg)) {
        val wide = maxWidth >= 600.dp
        val colW: Dp = if (wide) minOf(maxWidth * .72f, 720.dp) else maxWidth
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            if (wide) Box(Modifier.fillMaxSize().background(c.surface2))
            Box(
                Modifier.fillMaxHeight().widthIn(max = colW).fillMaxWidth()
                    .then(if (wide) Modifier.elev(2, RoundedCornerShape(0.dp), c) else Modifier).background(c.bg).clip(RoundedCornerShape(0.dp)),
            ) {
                // .scrim { backdrop-filter: blur(2px) }: the screen under a sheet or dialog is frosted
                Box(Modifier.fillMaxSize().then(if (EM.overlays.isNotEmpty()) Modifier.blur(2.dp) else Modifier)) { ScreenStack() }
                Overlays()
                ToastHost()
                ConfettiHost()
            }
        }
    }
}

@Composable
private fun ScreenStack() {
    val top = EM.stack.lastOrNull() ?: return
    SystemBarIcons(lightIcons = L3.c.dark || EM.resolve(top).dark())
    val anim = EM.anim
    val dirx = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1 else 1
    AnimatedContent(
        targetState = top,
        transitionSpec = { transition(anim, dirx) },
        contentKey = { it.key },
        label = "screens",
        modifier = Modifier.fillMaxSize(),
    ) { e ->
        Box(Modifier.fillMaxSize()) {
            ScreenView(e, play = anim == "fwd" || anim == "up")
            // the screen that is leaving takes no taps: a fast second tap cannot start a second navigation from it.
            // The arriving screen is never blocked (kmp-ai-kit: guard at the navigation boundary, never block taps on entry)
            if (e.key != EM.stack.lastOrNull()?.key) Box(Modifier.fillMaxSize().pointerInput(Unit) {
                awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } }
            })
        }
    }
}

private fun transition(anim: String, dirx: Int): ContentTransform {
    // a bottom-bar tab swaps the screen at once: the bar stays put and nothing fades out and back in (owner, 2026-12-21)
    if (EM.st.static || anim == "none" || anim == "tab") return EnterTransition.None togetherWith ExitTransition.None
    val lg = Mo.lg; val md = Mo.md; val sm = Mo.sm
    // fade-through: the old screen is gone (xs) before the new one fades in, so two half-clear screens never overlap
    val out = Mo.xs
    val fadeInAfter = fadeIn(tween((lg - out).coerceAtLeast(0), delayMillis = out, easing = Mo.dec))
    return when (anim) {
        "fwd" -> (slideInHorizontally(tween(lg, easing = Mo.dec)) { (dirx * .12f * it).toInt() } + fadeInAfter) togetherWith
            (slideOutHorizontally(tween(out, easing = Mo.acc)) { (dirx * -.06f * it).toInt() } + fadeOut(tween(out, easing = Mo.acc)))
        "back" -> (slideInHorizontally(tween(lg, easing = Mo.dec)) { (dirx * -.12f * it).toInt() } + fadeInAfter) togetherWith
            (slideOutHorizontally(tween(out, easing = Mo.acc)) { (dirx * .06f * it).toInt() } + fadeOut(tween(out, easing = Mo.acc)))
        "up" -> (slideInVertically(tween(lg, easing = Mo.dec)) { it }) togetherWith fadeOut(tween(sm, easing = Mo.acc))
        "down" -> ContentTransform(
            fadeIn(tween(md, easing = Mo.dec)) + scaleIn(tween(md, easing = Mo.dec), initialScale = .985f),
            slideOutVertically(tween(md, easing = Mo.acc)) { it },
            targetContentZIndex = -1f,
        )
        else -> (fadeIn(tween((md - out).coerceAtLeast(0), delayMillis = out, easing = Mo.dec)) + scaleIn(tween(md, easing = Mo.dec), initialScale = .985f)) togetherWith fadeOut(tween(out, easing = Mo.acc))
    }
}

/** one screen: its content, the bottom nav when the screen has one, the demo state fallbacks */
@Composable
fun ScreenView(e: Entry, play: Boolean = false) {
    val def = EM.resolve(e)
    val c = L3.c
    @Suppress("UNUSED_VARIABLE") val tick = EM.tick
    val st = EM.st.state.let { if (it in def.states) it else "default" }
    val ctx = com.ahmadmol.enmath.l3.core.Ctx(st, EM.st.stage)
    CompositionLocalProvider(LocalCascade provides (play && !Mo.still), LocalNavPad provides if (def.nav) 8.dp else 0.dp, LocalEntryKey provides e.key) {
        Column(Modifier.fillMaxSize().background(c.bg).clickable(remember { MutableInteractionSource() }, null, enabled = false) {}) {
            Box(Modifier.weight(1f).fillMaxWidth()) {
                Ink(c.ink, L3.t.base) {
                    when {
                        st == "loading" && !def.ownLoading -> Page(EM.t(def.ar, def.en)) { Skel() }
                        st == "error" && !def.ownError -> Page(EM.t(def.ar, def.en)) { ErrorState() }
                        else -> key(EM.tick) { def.render(e.p, ctx) }
                    }
                }
            }
            if (def.nav) NavBar(def.tab)
        }
    }
}

/* ═══════════ Overlays ═══════════ */

@Composable
private fun Overlays() {
    val list = EM.overlays.toList()
    list.forEach { ov -> key(ov.key) { OverlayView(ov) } }
}

@Composable
private fun OverlayView(ov: Overlay) {
    val c = L3.c
    val vis = remember { MutableTransitionState(EM.st.static) }.apply { targetState = true }
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(vis, enter = fadeIn(tween(Mo.md, easing = Mo.std)), exit = fadeOut(tween(Mo.sm))) {
            Box(
                Modifier.fillMaxSize().background(c.scrim)
                    .clickable(remember { MutableInteractionSource() }, null) { if (!(ov is Overlay.Dialog && ov.modal)) EM.closeTop(ov) },
            )
        }
        when (ov) {
            is Overlay.Sheet -> AnimatedVisibility(
                vis, Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(tween(Mo.d(460, 120), easing = if (Mo.still) Mo.std else SHEET_IN)) { it },
                exit = slideOutVertically(tween(Mo.md, easing = Mo.acc)) { it },
            ) { SheetView(ov) }
            is Overlay.Dialog -> AnimatedVisibility(
                vis, Modifier.align(Alignment.Center),
                enter = fadeIn(tween(Mo.d(380, 120), easing = Mo.dec)) + scaleIn(  // opacity never overshoots; the pop stays on scale and rise
                    tween(Mo.d(380, 120), easing = Mo.spring2), initialScale = .92f) +
                    slideInVertically(tween(Mo.d(380, 120), easing = Mo.spring2)) { (14 * 2.5f).toInt() },
                exit = fadeOut(tween(Mo.sm)) + scaleOut(tween(Mo.sm), targetScale = .96f),
            ) { DialogView(ov) }
        }
    }
}

/** sheet-in: rises with a 1.2 % overshoot at 72 % */
private val SHEET_IN = androidx.compose.animation.core.Easing { t -> if (t < .72f) 1.012f * Mo.std.transform(t / .72f) else 1.012f - .012f * Mo.std.transform((t - .72f) / .28f) }

/** .sheet: rounded top, grab handle, max 88 % height, scrolls */
@Composable
private fun SheetView(ov: Overlay.Sheet) {
    val c = L3.c
    val sh = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = maxHeight * .88f).elev(3, sh, c).hl(sh, c).clip(sh).background(c.surface)
                .clickable(remember { MutableInteractionSource() }, null) {}
                .verticalScroll(rememberScrollState())
                .padding(start = Sp.gutter, end = Sp.gutter, top = 8.dp, bottom = LocalInsets.current.bottom + 16.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 16.dp).size(40.dp, 5.dp).clip(RoundedCornerShape(3.dp)).background(c.line2))
            Ink(c.ink, L3.t.base) {
                val def = ov.def
                if (def != null) def.render(ov.p, EM.ctx()) else ov.content?.invoke()
            }
        }
    }
}

/** .dlg */
@Composable
private fun DialogView(ov: Overlay.Dialog) {
    val c = L3.c
    val sh = RoundedCornerShape(28.dp)
    Box(Modifier.padding(24.dp)) {
        Column(
            Modifier.widthIn(max = 340.dp).fillMaxWidth().elev(3, sh, c).hl(sh, c).clip(sh).background(c.surface)
                .clickable(remember { MutableInteractionSource() }, null) {}.padding(24.dp),
        ) {
            Ink(c.ink, L3.t.base) {
                if (ov.icon != null) ITile(ov.icon, tone = ov.tone ?: "")
                Tx(ov.title, Modifier.padding(top = if (ov.icon != null) 12.dp else 0.dp), style = L3.t.h2)
                if (ov.body != null) Tx(ov.body, Modifier.padding(top = 8.dp), style = L3.t.bodyS, color = c.ink2)
                ov.extra?.invoke()
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ov.actions.forEach { a ->
                        Btn(a.label, kind = a.kind, size = if (a.kind == "txt") "sm" else "") { EM.dialogAct(ov, a) }
                    }
                }
            }
        }
    }
}

/* ═══════════ Toast ═══════════ */

@Composable
private fun ToastHost() {
    val t = EM.toast ?: return
    val c = L3.c
    LaunchedEffect(t.key) { delay(t.ms.toLong()); EM.dismissToast(t) }
    Box(Modifier.fillMaxSize().padding(start = Sp.gutter, end = Sp.gutter, bottom = LocalInsets.current.bottom + 84.dp), contentAlignment = Alignment.BottomCenter) {
        key(t.key) {
            val vis = remember { MutableTransitionState(EM.st.static) }.apply { targetState = true }
            AnimatedVisibility(vis, enter = fadeIn(tween(Mo.md, easing = Mo.dec)) + slideInVertically(tween(Mo.md, easing = Mo.dec)) { 30 }) {
                Row(
                    Modifier.fillMaxWidth().elev(2, RoundedCornerShape(12.dp), c).clip(RoundedCornerShape(12.dp)).background(c.ink).padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (t.icon != null) Ic(t.icon, size = 20.dp, color = c.inkInv)
                    Tx(t.msg, Modifier.weight(1f), style = L3.t.bodyS, color = c.inkInv)
                    if (t.actionLabel != null) Box(Modifier.heightIn(min = 40.dp).clickable { EM.dismissToast(t); t.action?.invoke() }, contentAlignment = Alignment.Center) {
                        Tx(t.actionLabel, style = L3.t.bodyS.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.W700), color = c.priCont)
                    }
                }
            }
        }
    }
}

/* ═══════════ Confetti (ui.confetti) ═══════════ */

@Composable
private fun ConfettiHost() {
    val n = EM.confettiTick
    if (n == 0) return
    key(n) {
        val c = L3.c
        val cols = listOf(c.pri, c.gold, c.acc, c.gem, c.ok)
        val parts = remember { List(26) { i -> val ang = Random.nextDouble() * 6.2832; val dist = 90 + Random.nextDouble() * 140
            floatArrayOf((cos(ang) * dist).toFloat(), (sin(ang) * dist + 120).toFloat(), (Random.nextDouble() * 720 - 360).toFloat(), (Random.nextDouble() * 120).toFloat(), (i % 3).toFloat()) } }
        val a = remember { Animatable(0f) }
        LaunchedEffect(Unit) { a.animateTo(1f, tween(1600)) }
        if (a.value < 1f) Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2, size.height / 2)
            parts.forEachIndexed { i, p ->
                val t = ((a.value * 1600 - p[3]) / 1200f).coerceIn(0f, 1f)
                val e = 1f - (1f - t) * (1f - t)
                val pos = center + Offset(p[0] * e * density, p[1] * e * density)
                rotate(p[2] * e, pos) {
                    val col = cols[i % cols.size].copy(alpha = 1f - t)
                    if (p[4] == 0f) drawRect(col, pos - Offset(4.dp.toPx(), 5.dp.toPx()), Size(8.dp.toPx(), 10.dp.toPx()))
                    else drawCircle(col, 4.dp.toPx(), pos)
                }
            }
        }
    }
}
