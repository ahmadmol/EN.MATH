package com.ahmadmol.enmath.l3.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Colors
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.Sp
import com.ahmadmol.enmath.l3.core.mix
import kotlin.math.PI
import kotlin.math.hypot

/* ═══════════ basics ═══════════ */

val Pill = RoundedCornerShape(50)
fun r(d: Dp) = RoundedCornerShape(d)

@Composable fun Gap(h: Dp) = Spacer(Modifier.height(h))
@Composable fun RowScope.GapW(w: Dp) = Spacer(Modifier.width(w))
@Composable fun RowScope.Grow() = Spacer(Modifier.weight(1f))

/** provide ink + text style to a subtree (CSS inheritance) */
@Composable
fun Ink(color: Color, style: TextStyle? = null, content: @Composable () -> Unit) {
    if (style != null) CompositionLocalProvider(LocalInk provides color, LocalTs provides style, content = content)
    else CompositionLocalProvider(LocalInk provides color, content = content)
}

/** the two elevation tokens + the sheet/dialog one; dark themes use their own (stronger, black) shadows */
fun Modifier.elev(level: Int, shape: Shape, c: L3Colors, glow: Color? = null): Modifier {
    val ink = Color(16, 20, 30)
    return when (level) {
        1 -> if (c.dark) this else this
            .dropShadow(shape, Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = ink.copy(alpha = .05f)))
            .dropShadow(shape, Shadow(radius = 10.dp, spread = (-4).dp, offset = DpOffset(0.dp, 3.dp), color = ink.copy(alpha = .08f)))
        2 -> if (c.dark) this.dropShadow(shape, Shadow(radius = 30.dp, spread = (-8).dp, offset = DpOffset(0.dp, 10.dp), color = Color.Black.copy(alpha = .62f)))
        else this
            .dropShadow(shape, Shadow(radius = 24.dp, spread = (-6).dp, offset = DpOffset(0.dp, 8.dp), color = (glow ?: ink).copy(alpha = .16f)))
            .dropShadow(shape, Shadow(radius = 6.dp, offset = DpOffset(0.dp, 2.dp), color = ink.copy(alpha = .06f)))
        3 -> if (c.dark) this.dropShadow(shape, Shadow(radius = 60.dp, spread = (-10).dp, offset = DpOffset(0.dp, 24.dp), color = Color.Black.copy(alpha = .72f)))
        else this.dropShadow(shape, Shadow(radius = 48.dp, spread = (-12).dp, offset = DpOffset(0.dp, 24.dp), color = ink.copy(alpha = .28f)))
        else -> this
    }
}

/** --hl: the 1px top highlight that makes surfaces read as raised clay */
fun Modifier.hl(shape: Shape, c: L3Colors): Modifier =
    innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = if (c.dark) .05f else .7f)))

/** a pressable area: no ripple (the prototype has none), press physics as in the premium layer */
@Composable
fun Modifier.press(
    enabled: Boolean = true, scale: Float = .975f, dy: Dp = 0.dp, label: String? = null, onClick: () -> Unit,
): Modifier {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed && enabled) scale else 1f, tween(if (pressed) 80 else Mo.md, easing = if (pressed) Mo.std else Mo.spring2), label = "press")
    val y by animateDpAsState(if (pressed && enabled) dy else 0.dp, tween(if (pressed) 80 else Mo.md), label = "pressY")
    return this
        .graphicsLayer { scaleX = s; scaleY = s; translationY = y.toPx() }
        .clickable(interactionSource = src, indication = null, enabled = enabled, onClickLabel = label) { EM.buzz(6); onClick() }
}

/* ═══════════ Buttons ═══════════ */

/**
 * ui.btn: kinds pri ton out txt ok bad danger ink; sizes "" (52) lg (56) sm (40); block = full width.
 * [onPri] = the hero variant (.next .btn: on-pri background, pri text).
 */
@Composable
fun Btn(
    label: String?,
    modifier: Modifier = Modifier,
    kind: String = "pri",
    size: String = "",
    block: Boolean = false,
    icon: String? = null,
    iconEnd: String? = null,
    disabled: Boolean = false,
    loading: Boolean = false,
    bg: Color? = null,
    fg: Color? = null,
    onClick: () -> Unit = {},
) {
    val c = L3.c; val t = L3.t
    val h = when (size) { "lg" -> 56.dp; "sm" -> 40.dp; else -> 52.dp }
    val padH = when { kind == "txt" -> 12.dp; size == "sm" -> 16.dp; else -> 24.dp }
    val (bgC, fgC) = when {
        disabled -> c.surface3 to c.ink3
        else -> when (kind) {
            "ton" -> c.priCont to c.onPriCont
            "out" -> Color.Transparent to c.ink
            "txt" -> Color.Transparent to c.pri
            "ok" -> c.ok to c.surface
            "bad" -> c.bad to c.surface
            "danger" -> Color.Transparent to c.bad
            "ink" -> c.ink to c.inkInv
            else -> c.pri to c.onPri
        }.let { (b, f) -> (bg ?: b) to (fg ?: f) }
    }
    val clay = !disabled && kind in setOf("pri", "ok", "bad", "ink")
    val glow = when (kind) { "ok" -> c.ok; "bad" -> c.bad; else -> bg ?: c.pri }
    val style = (if (size == "lg") t.label.copy(fontSize = t.sz(16f)) else if (size == "sm") t.labelS.copy(fontWeight = FontWeight.W600) else t.label).copy(lineHeight = 1.2.em)
    var m = modifier
    if (clay) m = m.dropShadow(Pill, Shadow(radius = 18.dp, spread = (-10).dp, offset = DpOffset(0.dp, 8.dp), color = mix(glow, .75f)))
    m = m.then(if (block) Modifier.fillMaxWidth() else Modifier).heightIn(min = h).clip(Pill).background(bgC)
    if (clay) m = m.background(Brush.verticalGradient(0f to Color.White.copy(alpha = .16f), .55f to Color.White.copy(alpha = 0f)))
        .innerShadow(Pill, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .14f)))
    if (kind == "ton" && !disabled) m = m.innerShadow(Pill, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1.5).dp), color = Color.Black.copy(alpha = .07f)))
    if (kind == "out" && !disabled) m = m.border(1.5.dp, c.line2, Pill)
    if (kind == "danger" && !disabled) m = m.border(1.5.dp, c.bad, Pill)
    Box(
        Modifier.then(if (block) Modifier.fillMaxWidth() else Modifier)
            .press(enabled = !disabled && !loading, scale = .975f, dy = 1.dp, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(m.padding(horizontal = padH), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            val ink = if (loading) Color.Transparent else fgC
            if (icon != null) Ic(icon, size = 20.dp, color = ink)
            if (!label.isNullOrEmpty()) Tx(label, style = style, color = ink, maxLines = 1, softWrap = false)
            if (iconEnd != null) Ic(iconEnd, size = 20.dp, color = ink)
        }
        if (loading) Spinner(20.dp, 2.5.dp, if (kind == "ton" || kind == "out") c.pri else c.onPri, Color.Transparent)
    }
}

/** ui.ibtn: 48 round icon button; cls "filled" (surface-2) or "ton" (pri-cont) */
@Composable
fun IBtn(icon: String, modifier: Modifier = Modifier, cls: String = "", badge: String? = null, label: String? = null, color: Color? = null, size: Dp = 48.dp, iconSize: Dp = 24.dp, noflip: Boolean = false, onClick: () -> Unit) {
    val c = L3.c
    val bg = when (cls) { "filled" -> c.surface2; "ton" -> c.priCont; else -> Color.Transparent }
    val fg = color ?: if (cls == "ton") c.onPriCont else c.ink
    Box(modifier.size(size).press(scale = .92f, label = label, onClick = onClick).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Ic(icon, size = iconSize, color = fg, noflip = noflip)
        if (badge != null) Badge(badge, Modifier.align(Alignment.TopEnd).padding(top = 6.dp, end = 6.dp))
    }
}

/** ui.backBtn */
@Composable
fun BackBtn(close: Boolean = false, onClick: (() -> Unit)? = null) =
    IBtn(if (close) "close" else "arrow", label = if (close) EM.t("إغلاق", "Close") else EM.t("رجوع", "Back")) { (onClick ?: { EM.back() })() }

/* ═══════════ Page (top bar + scroll body + optional foot) ═══════════ */

/** the device insets the prototype draws (status bar 28, gesture bar 18); real insets on a phone */
class Insets(val top: Dp, val bottom: Dp)
val LocalInsets = androidx.compose.runtime.staticCompositionLocalOf { Insets(28.dp, 18.dp) }

/**
 * ui.page: the standard page. [acts] are trailing icon buttons (or any composable).
 * [large] puts the title as a big h1 in the body (with [sub]). [foot] is pinned below the scroll body.
 */
@Composable
fun Page(
    title: String = "",
    back: Boolean = true,
    close: Boolean = false,
    onBack: (() -> Unit)? = null,
    acts: @Composable RowScope.() -> Unit = {},
    large: Boolean = false,
    sub: String? = null,
    noTop: Boolean = false,
    foot: (@Composable ColumnScope.() -> Unit)? = null,
    footSep: Boolean = false,
    bodyPad: PaddingValues = PaddingValues(0.dp),
    scroll: Boolean = true,
    body: @Composable ColumnScope.() -> Unit,
) {
    val scr = rememberScrollState()
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (!noTop) TopBar(if (large) "" else title, back = back, close = close, onBack = onBack, scrolled = scr.value > 4, acts = acts)
            ScrBody(Modifier.weight(1f), scr = if (scroll) scr else null, top = noTop, pad = bodyPad) {
                if (large) BigTitle(title, sub)
                body()
            }
            if (foot != null) Foot(sep = footSep, content = foot)
        }
        // no top bar: once the page scrolls, the status bar gets the page's background, so content never runs under the clock
        if (noTop) {
            val a by androidx.compose.animation.core.animateFloatAsState(if (scr.value > 0) 1f else 0f, tween(Mo.sm), label = "sbar")
            Box(Modifier.fillMaxWidth().height(LocalInsets.current.top).graphicsLayer { alpha = a }.background(L3.c.bg))
        }
    }
}

/** .top */
@Composable
fun TopBar(
    title: String, back: Boolean = true, close: Boolean = false, onBack: (() -> Unit)? = null, scrolled: Boolean = false,
    bg: Color = L3.c.bg, acts: @Composable RowScope.() -> Unit = {},
) {
    val c = L3.c
    Row(
        Modifier.fillMaxWidth().background(bg)
            .then(if (scrolled) Modifier.drawBehind { drawLine(c.line, Offset(0f, size.height), Offset(size.width, size.height), 1.dp.toPx()) } else Modifier)
            .heightIn(min = 56.dp).padding(top = LocalInsets.current.top, start = 8.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (back) BackBtn(close, onBack) else Spacer(Modifier.width(8.dp))
        Tx(title, Modifier.weight(1f).padding(horizontal = 8.dp), style = L3.t.h3.copy(fontFamily = L3.f.display, lineHeight = 1.3.em), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically, content = acts)
    }
}

/** .scr-body: the scrolling column (padding-bottom 32; top inset when it is the first child); its first blocks cascade in */
@Composable
fun ScrBody(modifier: Modifier = Modifier, scr: androidx.compose.foundation.ScrollState? = rememberScrollState(), top: Boolean = false, pad: PaddingValues = PaddingValues(0.dp), content: @Composable ColumnScope.() -> Unit) {
    val m = modifier.fillMaxWidth().then(if (scr != null) Modifier.verticalScroll(scr) else Modifier)
        .padding(top = if (top) LocalInsets.current.top else 0.dp, bottom = 32.dp + LocalNavPad.current).padding(pad)
    Ink(L3.c.ink, L3.t.base) {
        if (scr != null) CascCol(m, content = content) else Column(m, content = content)
    }
}

/** extra bottom padding of a scroll body when the bottom nav is shown (.scr.has-nav: +8) */
val LocalNavPad = androidx.compose.runtime.compositionLocalOf { 0.dp }

/** .scr-foot */
@Composable
fun Foot(sep: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    Column(
        Modifier.fillMaxWidth().background(if (sep) c.surface else c.bg)
            .then(if (sep) Modifier.drawBehind { drawLine(c.line, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) } else Modifier)
            .padding(start = Sp.gutter, end = Sp.gutter, top = 12.dp, bottom = LocalInsets.current.bottom + 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { Ink(c.ink, L3.t.base) { content() } }
}

/** .big-title */
@Composable
fun BigTitle(title: String, sub: String? = null) {
    Column(Modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, top = 8.dp, bottom = 16.dp)) {
        Tx(title, style = L3.t.h1)
        if (sub != null) { Gap(4.dp); Tx(sub, style = L3.t.bodyS, color = L3.c.ink2) }
    }
}

/** ui.sec: a section header with an optional link */
@Composable
fun Sec(title: String, link: String? = null, modifier: Modifier = Modifier, onLink: () -> Unit = {}) {
    Row(
        modifier.fillMaxWidth().padding(start = Sp.gutter, end = Sp.gutter, top = 24.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Tx(title, Modifier.weight(1f).alignByBaseline(), style = L3.t.h2)
        if (link != null) Box(Modifier.alignByBaseline().heightIn(min = 48.dp).press(onClick = onLink), contentAlignment = Alignment.Center) {
            Tx(link, style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = L3.c.pri)
        }
    }
}

/* ═══════════ Cards & lists ═══════════ */

/** .card: kinds "" (surface + line + hl/e1), flat (surface-2), tint (pri-soft), lift (e2) */
@Composable
fun Card(
    modifier: Modifier = Modifier, kind: String = "", pad: PaddingValues = PaddingValues(16.dp), radius: Dp = 16.dp,
    bg: Color? = null, border: Color? = null, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit,
) {
    val c = L3.c
    val sh = r(radius)
    val bgc = bg ?: when (kind) { "flat" -> c.surface2; "tint" -> c.priSoft; else -> c.surface }
    var m = modifier
    if (onClick != null) m = m.press(scale = .985f, onClick = onClick)
    m = when (kind) {
        "flat", "tint" -> m
        "lift" -> m.elev(2, sh, c).hl(sh, c)
        else -> m.elev(1, sh, c).hl(sh, c)
    }
    m = m.clip(sh).background(bgc)
    if (kind == "" || kind == "tap") m = m.border(1.dp, border ?: c.line, sh)
    Column(m.padding(pad)) { Ink(c.ink, L3.t.base) { content() } }
}

/** .list: a surface list with hairline dividers (bare = edge to edge, transparent) */
@Composable
fun LiList(modifier: Modifier = Modifier, bare: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    val sh = r(16.dp)
    CompositionLocalProvider(LocalLiBare provides bare, LocalLiFirst provides LiCounter()) {
        Column(
            if (bare) modifier.fillMaxWidth()
            else modifier.padding(horizontal = Sp.gutter).fillMaxWidth().clip(sh).background(c.surface).border(1.dp, c.line, sh),
            content = content,
        )
    }
}

class LiCounter { var n = 0 }
val LocalLiBare = androidx.compose.runtime.compositionLocalOf { false }
val LocalLiFirst = androidx.compose.runtime.compositionLocalOf<LiCounter?> { null }

/**
 * ui.li: list row. [icon] draws an .itile (tone [tile], [sm]); [lead] replaces it. [end] is trailing content before the chevron.
 * [chev] = false hides the chevron; [locked] dims the row and shows a lock.
 */
@Composable
fun Li(
    title: String,
    modifier: Modifier = Modifier,
    sub: String? = null,
    icon: String? = null,
    tile: String = "",
    sm: Boolean = false,
    lead: (@Composable () -> Unit)? = null,
    end: (@Composable RowScope.() -> Unit)? = null,
    chev: Boolean = true,
    locked: Boolean = false,
    first: Boolean? = null,
    titleStyle: TextStyle? = null,
    onClick: (() -> Unit)? = null,
) {
    val c = L3.c
    val counter = LocalLiFirst.current
    val isFirst = first ?: (counter == null || remember { counter.n++ } == 0)
    val bare = LocalLiBare.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Row(
        modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(remember { MutableInteractionSource() }, null) { onClick() } else Modifier)
            .drawBehind {
                if (!isFirst) {
                    val inset = 16.dp.toPx()
                    if (rtl) drawLine(c.line, Offset(0f, 0f), Offset(size.width - inset, 0f), 1.dp.toPx())
                    else drawLine(c.line, Offset(inset, 0f), Offset(size.width, 0f), 1.dp.toPx())
                }
            }
            .heightIn(min = 64.dp)
            .padding(horizontal = if (bare) Sp.gutter else 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (lead != null) lead() else if (icon != null) ITile(icon, tone = tile, size = if (sm) "sm" else "")
        Column(Modifier.weight(1f)) {
            Tx(title, style = titleStyle ?: L3.t.bodyS.copy(fontWeight = FontWeight.W600, lineHeight = 1.4.em), color = if (locked) c.ink2 else c.ink)
            if (sub != null) { Gap(2.dp); Tx(sub, style = L3.t.labelS.copy(fontWeight = FontWeight.W400, lineHeight = 1.45.em), color = c.ink2) }
        }
        Ink(c.ink3, L3.t.labelS.copy(fontWeight = FontWeight.W400)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (locked) Ic("lock", size = 18.dp, color = c.ink3)
                end?.invoke(this)
                if (chev && !locked) Ic("chevF", size = 20.dp, color = c.ink3)
            }
        }
    }
}

/** .itile: 44 rounded square holding an icon; tones ok bad hint gold gem acc mute; sizes sm (36) lg (52) */
@Composable
fun ITile(icon: String, modifier: Modifier = Modifier, tone: String = "", size: String = "", iconSize: Dp? = null) {
    val c = L3.c
    val (bg, fg) = toneColors(tone, c)
    val (s, rr) = when (size) { "lg" -> 52.dp to 14.dp; "sm" -> 36.dp to 10.dp; else -> 44.dp to 12.dp }
    Box(modifier.size(s).clip(r(rr)).background(bg), contentAlignment = Alignment.Center) {
        Ic(icon, size = iconSize ?: if (size == "sm") 20.dp else if (size == "lg") 28.dp else 24.dp, color = fg)
    }
}

fun toneColors(tone: String, c: L3Colors): Pair<Color, Color> = when (tone) {
    "ok" -> c.okCont to c.ok; "bad" -> c.badCont to c.bad; "hint" -> c.hintCont to c.hint; "gold" -> c.goldCont to c.gold
    "gem" -> c.gemCont to c.gem; "acc" -> c.accCont to c.acc; "mute" -> c.surface2 to c.ink2
    else -> c.priSoft to c.pri
}

/* ═══════════ Chips, tags, badges, counters ═══════════ */

@Composable
fun Chip(label: String, on: Boolean = false, icon: String? = null, count: Int? = null, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    val c = L3.c
    val bg by animateColorAsState(if (on) c.priCont else Color.Transparent, tween(Mo.sm), label = "chip")
    Row(
        modifier.press(scale = .95f, onClick = onClick).heightIn(min = 36.dp).clip(Pill).background(bg)
            .then(if (on) Modifier else Modifier.border(1.dp, c.line2, Pill)).padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        val fg = if (on) c.onPriCont else c.ink2
        if (icon != null) Ic(icon, size = 18.dp, color = fg)
        Tx(label, style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = fg, maxLines = 1, softWrap = false)
        if (count != null) Tx("`$count`", style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = c.ink3)
    }
}

class ChipItem(val k: String, val label: String, val icon: String? = null, val count: Int? = null)

/** a horizontal row that scrolls fades at an edge while more chips hide past it (put it before horizontalScroll) */
fun Modifier.fadeEdges(s: androidx.compose.foundation.ScrollState, w: androidx.compose.ui.unit.Dp = 28.dp): Modifier = this
    .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        val f = w.toPx().coerceAtMost(size.width / 3)
        val rtl = layoutDirection == LayoutDirection.Rtl
        fun edge(left: Boolean) {
            val b = if (left) Brush.horizontalGradient(0f to Color.Transparent, 1f to Color.Black, startX = 0f, endX = f)
            else Brush.horizontalGradient(0f to Color.Black, 1f to Color.Transparent, startX = size.width - f, endX = size.width)
            drawRect(b, topLeft = Offset(if (left) 0f else size.width - f, 0f), size = androidx.compose.ui.geometry.Size(f, size.height), blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
        }
        // RTL: the start is on the right and the chips continue to the left
        if (s.value > 0) edge(left = !rtl)           // the start side has scrolled away
        if (s.value < s.maxValue) edge(left = rtl)   // more chips past the end
    }

/** ui.chips: a horizontally scrolling chip row */
@Composable
fun Chips(items: List<ChipItem>, active: String?, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    val s = rememberScrollState()
    Row(
        modifier.fillMaxWidth().fadeEdges(s).horizontalScroll(s).padding(horizontal = Sp.gutter, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) { items.forEach { Chip(it.label, it.k == active, it.icon, it.count) { onPick(it.k) } } }
}

/** .tag: tones pri ok bad gold hint acc line */
@Composable
fun Tag(txt: String, cls: String = "", icon: String? = null, modifier: Modifier = Modifier) {
    val c = L3.c
    val (bg, fg) = when (cls) {
        "pri" -> c.priCont to c.onPriCont; "ok" -> c.okCont to c.onOkCont; "bad" -> c.badCont to c.onBadCont
        "gold" -> c.goldCont to c.ink; "hint" -> c.hintCont to c.onHintCont; "acc" -> c.accCont to c.onAccCont
        "line" -> Color.Transparent to c.ink2
        else -> c.surface2 to c.ink2
    }
    Row(
        modifier.height(24.dp).clip(r(8.dp)).background(bg).then(if (cls == "line") Modifier.border(1.dp, c.line2, r(8.dp)) else Modifier).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Ic(icon, size = 14.dp, color = fg, sw = 2.2f)
        Tx(txt, style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = fg, maxLines = 1, softWrap = false)
    }
}

/** .badge: the red count */
@Composable
fun Badge(txt: String, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(modifier.heightIn(min = 18.dp).widthIn(min = 18.dp).clip(r(9.dp)).background(c.bad).padding(horizontal = 5.dp), contentAlignment = Alignment.Center) {
        Tx(txt, style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W700, fontSize = 11.sp, lineHeight = 18.sp), color = c.surface)
    }
}

/** ui.counter: streak gem xp rhythm energy */
@Composable
fun Counter(kind: String, v: String, modifier: Modifier = Modifier, label: String? = null, onClick: (() -> Unit)? = null) {
    val c = L3.c
    val icon = mapOf("streak" to "flame", "gem" to "gem", "xp" to "star", "rhythm" to "calendar", "energy" to "energy")[kind] ?: "star"
    val ic = when (kind) { "streak" -> c.acc; "gem" -> c.gem; "xp" -> c.gold; else -> c.ink }
    Row(
        modifier.then(if (onClick != null) Modifier.press(onClick = onClick, label = label) else Modifier).height(36.dp).clip(Pill).background(c.surface)
            .border(1.dp, c.line, Pill).absolutePadding(left = 10.dp, right = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 18.dp, color = ic)
        Tx(v, style = L3.t.num(13f, 600, 1f), color = c.ink)
    }
}

/* ═══════════ Progress ═══════════ */

/** ui.bar: 8 (thin 4) rounded track; cls ok gold acc bad */
@Composable
fun Bar(pct: Float, modifier: Modifier = Modifier, cls: String = "", thin: Boolean = false, track: Color? = null, fill: Color? = null) {
    val c = L3.c
    val f = fill ?: when (cls) { "ok" -> c.ok; "gold" -> c.gold; "acc" -> c.acc; "bad" -> c.bad; else -> c.pri }
    val v by animateFloatAsState(pct.coerceIn(0f, 1f), tween(Mo.xl, easing = Mo.std), label = "bar")
    val h = if (thin) 4.dp else 8.dp
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Canvas(modifier.fillMaxWidth().height(h)) {
        val rr = CornerRadius(size.height / 2, size.height / 2)
        drawRoundRect(track ?: c.surface3, cornerRadius = rr)
        val w = size.width * v
        if (w > 0f) drawRoundRect(f, Offset(if (rtl) size.width - w else 0f, 0f), Size(w, size.height), rr)
    }
}

/** .seg: segmented progress (done ok fix now / empty) */
@Composable
fun SegBar(items: List<String>, modifier: Modifier = Modifier) {
    val c = L3.c
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { s ->
            val col = when (s) { "done" -> c.pri; "ok" -> c.ok; "fix" -> c.acc; "now" -> c.pri.copy(alpha = c.pri.alpha * .45f); else -> c.surface3 }
            Box(Modifier.weight(1f).height(8.dp).clip(r(4.dp)).background(col))
        }
    }
}

/** ui.ring: circular progress; cls on-pri gold ok acc; [inner] is centred */
@Composable
fun Ring(pct: Float, size: Dp = 48.dp, sw: Dp = 5.dp, cls: String = "", modifier: Modifier = Modifier, track: Color? = null, value: Color? = null, inner: @Composable BoxScope.() -> Unit = {}) {
    val c = L3.c
    val trk = track ?: if (cls == "on-pri") mix(c.onPri, .25f) else c.surface3
    val v = value ?: when (cls) { "on-pri" -> c.onPri; "gold" -> c.gold; "ok" -> c.ok; "acc" -> c.acc; else -> c.pri }
    val a = remember { Animatable(if (Mo.reward == 0) pct else 0f) }
    LaunchedEffect(pct) { a.animateTo(pct.coerceIn(0f, 1f), tween(Mo.reward, easing = Mo.std)) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val w = sw.toPx(); val d = this.size.width - w
            drawArc(trk, 0f, 360f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
            val sweep = 360f * a.value
            if (sweep > 0f) drawArc(v, -90f, if (rtl) -sweep else sweep, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w, cap = StrokeCap.Round))
        }
        Box(contentAlignment = Alignment.Center, content = inner)
    }
}

@Composable
fun Spinner(size: Dp = 28.dp, sw: Dp = 3.dp, color: Color = L3.c.pri, track: Color = L3.c.surface3) {
    val inf = rememberInfiniteTransition(label = "spin")
    val rot by inf.animateFloat(0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "rot")
    Canvas(Modifier.size(size).graphicsLayer { rotationZ = if (Mo.still) 0f else rot }) {
        val w = sw.toPx(); val d = this.size.width - w
        drawArc(track, 0f, 360f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
        drawArc(color, -135f, 270f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
    }
}

/* ═══════════ Inputs ═══════════ */

class SegItem(val k: String, val label: String)

/** ui.seg: segmented control */
@Composable
fun SegC(items: List<SegItem>, active: String, modifier: Modifier = Modifier, onPick: (String) -> Unit) {
    val c = L3.c
    Row(modifier.fillMaxWidth().clip(Pill).background(c.surface2).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        items.forEach { it2 ->
            val on = it2.k == active
            val sel = if (c.dark) c.surface3 else c.surface
            Box(
                Modifier.weight(1f).heightIn(min = 40.dp).then(if (on) Modifier.elev(1, Pill, c) else Modifier).clip(Pill)
                    .background(if (on) sel else Color.Transparent).clickable(remember { MutableInteractionSource() }, null) { onPick(it2.k) }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Tx(it2.label, style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = if (on) c.ink else c.ink2, maxLines = 1, softWrap = false) }
        }
    }
}

/** ui.sw: the switch */
@Composable
fun Switch(on: Boolean, modifier: Modifier = Modifier, label: String = "", onToggle: () -> Unit) {
    val c = L3.c
    val bg by animateColorAsState(if (on) c.pri else c.surface3, tween(Mo.md), label = "swbg")
    val bd by animateColorAsState(if (on) c.pri else c.line2, tween(Mo.md), label = "swbd")
    val k by animateFloatAsState(if (on) 1f else 0f, tween(Mo.md, easing = Mo.spring), label = "swk")
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Box(modifier.size(52.dp, 32.dp).clip(r(16.dp)).background(bg).border(2.dp, bd, r(16.dp)).clickable(remember { MutableInteractionSource() }, null, onClickLabel = label) { onToggle() }) {
        Canvas(Modifier.fillMaxSize()) {
            val d = (16f + 8f * k).dp.toPx()
            val top = (6f - 4f * k).dp.toPx() - 2.dp.toPx()
            val startX = (6f + 16f * k).dp.toPx() - 2.dp.toPx()
            val x = if (rtl) size.width - startX - d else startX
            drawCircle(if (k > .5f) c.onPri else c.ink3, d / 2, Offset(x + d / 2, top + d / 2))
        }
    }
}

/** .radio */
@Composable
fun Radio(on: Boolean, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(modifier.size(22.dp).border(2.dp, if (on) c.pri else c.line2, CircleShape), contentAlignment = Alignment.Center) {
        if (on) Box(Modifier.size(10.dp).clip(CircleShape).background(c.pri))
    }
}

/** .check */
@Composable
fun Check(on: Boolean, modifier: Modifier = Modifier) {
    val c = L3.c
    Box(modifier.size(22.dp).clip(r(7.dp)).background(if (on) c.pri else Color.Transparent).border(2.dp, if (on) c.pri else c.line2, r(7.dp)), contentAlignment = Alignment.Center) {
        if (on) Ic("check", size = 16.dp, color = c.onPri, sw = 2.6f)
    }
}

/** .field: label + text input + help */
@Composable
fun Field(
    value: String, onValue: (String) -> Unit, modifier: Modifier = Modifier, label: String? = null, help: String? = null,
    err: Boolean = false, placeholder: String? = null, singleLine: Boolean = true,
) {
    val c = L3.c
    var focus by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) Tx(label, style = L3.t.labelS.copy(fontWeight = FontWeight.W600), color = c.ink2)
        val bd = if (err) c.bad else if (focus) c.pri else c.line2
        BasicTextField(
            value, onValue, singleLine = singleLine,
            textStyle = L3.t.body.copy(color = c.ink, lineHeight = 1.4.em),
            cursorBrush = SolidColor(c.pri),
            modifier = Modifier.fillMaxWidth()
                .then(if (focus && !err) Modifier.drawBehind { drawRoundRect(c.priSoft, Offset(-4.dp.toPx(), -4.dp.toPx()), Size(size.width + 8.dp.toPx(), size.height + 8.dp.toPx()), CornerRadius(16.dp.toPx())) } else Modifier)
                .heightIn(min = 52.dp).clip(r(12.dp)).background(c.surface).border(1.5.dp, bd, r(12.dp))
                .onFocusChanged { focus = it.isFocused },
            decorationBox = { inner ->
                Box(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), contentAlignment = Alignment.CenterStart) {
                    if (value.isEmpty() && placeholder != null) Tx(placeholder, style = L3.t.body, color = c.ink3)
                    inner()
                }
            },
        )
        if (help != null) Tx(help, style = L3.t.labelS.copy(fontWeight = FontWeight.W400), color = if (err) c.bad else c.ink3)
    }
}

/** .stepper */
@Composable
fun Stepper(v: String, onMinus: () -> Unit, onPlus: () -> Unit, minusDisabled: Boolean = false, plusDisabled: Boolean = false) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        IBtn("minus", cls = "filled", color = if (minusDisabled) L3.c.ink3 else null) { if (!minusDisabled) onMinus() }
        Tx(v, Modifier.widthIn(min = 48.dp), style = L3.t.num(20f, 600, 1f), align = TextAlign.Center)
        IBtn("plus", cls = "filled", color = if (plusDisabled) L3.c.ink3 else null) { if (!plusDisabled) onPlus() }
    }
}

/* ═══════════ Blocks ═══════════ */

class Stat(val v: String, val l: String, val icon: String? = null, val cls: String = "cp")

/** ui.stat3: three stat tiles */
@Composable
fun Stat3(items: List<Stat>, modifier: Modifier = Modifier) {
    val c = L3.c
    val large = EM.st.fs >= 1.3f
    @Composable fun one(s: Stat, m: Modifier) {
        Column(
            m.clip(r(16.dp)).background(c.surface).border(1.dp, c.line, r(16.dp)).padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (s.icon != null) Ic(s.icon, size = 20.dp, color = c.cls(s.cls) ?: c.pri)
            Tx(s.v, style = L3.t.h2.copy(lineHeight = 1.1.em, fontFeatureSettings = "tnum"), align = TextAlign.Center)
            // .stat3 small: micro size, weight 500, the body's 1.55 line, no tracking
            Tx(s.l, style = L3.t.micro.copy(lineHeight = 1.55.em, letterSpacing = 0.0.em), color = c.ink2, align = TextAlign.Center)
        }
    }
    if (large) Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) { items.forEach { one(it, Modifier.fillMaxWidth()) } }
    else Row(modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(8.dp)) { items.forEach { one(it, Modifier.weight(1f).fillMaxSize()) } }
}

/** ui.banner: icon + text on a tinted strip; cls bad ok hint acc pri */
@Composable
fun Banner(icon: String, modifier: Modifier = Modifier, cls: String = "", content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    val (bg, fg) = when (cls) {
        "bad" -> c.badCont to c.onBadCont; "ok" -> c.okCont to c.onOkCont; "hint" -> c.hintCont to c.onHintCont
        "acc" -> c.accCont to c.onAccCont; "pri" -> c.priSoft to c.ink; else -> c.surface2 to c.ink
    }
    Row(modifier.fillMaxWidth().clip(r(16.dp)).background(bg).padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Ic(icon, Modifier.padding(top = 1.dp), size = 20.dp, color = fg)
        Column(Modifier.weight(1f)) { Ink(fg, L3.t.bodyS) { content() } }
    }
}

@Composable
fun Banner(icon: String, text: String, modifier: Modifier = Modifier, cls: String = "") = Banner(icon, modifier, cls) { Tx(text) }

/** .hr */
@Composable
fun Hr(modifier: Modifier = Modifier) = Box(modifier.fillMaxWidth().height(1.dp).background(L3.c.line))

/** .overline */
@Composable
fun Overline(txt: String, modifier: Modifier = Modifier, color: Color = L3.c.ink3) = Tx(if (EM.st.lang == "en") txt.uppercase() else txt, modifier, style = L3.t.overline, color = color)

/** .cmp-bubble: the companion's speech bubble (tail at the start side) */
@Composable
fun Bubble(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val c = L3.c
    Box(modifier) {
        Canvas(Modifier.size(12.dp).offset(x = (-7).dp, y = 18.dp).align(Alignment.TopStart)) {
            rotate(45f) { drawRect(c.surface); drawRect(c.line, style = Stroke(1.dp.toPx())) }
        }
        Column(Modifier.elev(1, r(18.dp), c).clip(r(18.dp)).background(c.surface).border(1.dp, c.line, r(18.dp)).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Ink(c.ink, L3.t.bodyS.copy(lineHeight = 1.5.em)) { content() }
        }
    }
}

/* ═══════════ States ═══════════ */

/** ui.empty: art (companion or an icon tile), title, body, one or two buttons */
@Composable
fun EmptyState(
    title: String, body: String? = null, mood: String = "idle", cmp: Boolean = true, icon: String = "inbox", tile: String = "mute",
    art: (@Composable () -> Unit)? = null,
    btn: String? = null, btnIcon: String? = null, btnKind: String = "pri", onBtn: () -> Unit = {},
    btn2: String? = null, onBtn2: () -> Unit = {},
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.padding(bottom = 8.dp)) {
            when {
                art != null -> art()
                cmp -> Cmp(mood, 104.dp, force = true)
                else -> ITile(icon, tone = tile, size = "lg", iconSize = 28.dp)
            }
        }
        Tx(title, style = L3.t.h2.copy(lineBreak = androidx.compose.ui.text.style.LineBreak.Heading), align = TextAlign.Center)
        if (body != null) {
            val tm = androidx.compose.ui.text.rememberTextMeasurer()
            val chW = with(androidx.compose.ui.platform.LocalDensity.current) { tm.measure("0".repeat(30), L3.t.bodyS).size.width.toDp() }
            Tx(body, Modifier.widthIn(max = chW), style = L3.t.bodyS.copy(lineBreak = androidx.compose.ui.text.style.LineBreak.Paragraph), color = L3.c.ink2, align = TextAlign.Center)
        }
        if (btn != null) Btn(btn, Modifier.padding(top = 12.dp), kind = btnKind, icon = btnIcon, onClick = onBtn)
        if (btn2 != null) Btn(btn2, Modifier.padding(top = 12.dp), kind = "txt", onClick = onBtn2)  // .state .btn { margin-top: s3 } holds for both buttons
    }
}

/** ui.error */
@Composable
fun ErrorState(
    title: String = EM.t("تعذّر فتح هذه الصفحة", "This page could not open"),
    body: String = EM.t("لم يُحذف شيء من تقدّمك. أعد المحاولة، وإن تكرر الأمر صدّر نسخة من بياناتك من الإعدادات.", "Nothing of your progress was lost. Try again; if it repeats, export a copy of your data from Settings."),
) = EmptyState(title, body, cmp = false, icon = "alert", tile = "bad", btn = EM.t("أعد المحاولة", "Try again"), btnIcon = "refresh", onBtn = { EM.retry() }, btn2 = EM.t("عودة", "Go back"), onBtn2 = { EM.back() })

/** ui.skel: shimmering placeholders — kinds home cards player list */
@Composable
fun Skel(kind: String = "list") {
    val c = L3.c
    val inf = rememberInfiniteTransition(label = "skel")
    val x by inf.animateFloat(1.5f, -.5f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "sh")
    @Composable fun L(w: Float, h: Dp, rad: Dp = 12.dp, m: Modifier = Modifier) {
        Box(m.fillMaxWidth(w).height(h).clip(r(rad)).drawBehind {
            val p = if (Mo.still) .5f else x
            drawRect(Brush.horizontalGradient(0f to c.surface2, .25f to c.surface2, .5f to c.surface3, .75f to c.surface2, 1f to c.surface2, startX = size.width * (p - 1f), endX = size.width * (p + 1f)))
        })
    }
    @Composable fun LW(w: Dp, h: Dp, rad: Dp = 12.dp) = Box(Modifier.size(w, h).clip(r(rad)).background(c.surface2))
    when (kind) {
        "home" -> Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            L(.55f, 22.dp); L(1f, 168.dp, 24.dp); L(.4f, 18.dp)
            repeat(3) { Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { LW(64.dp, 64.dp, 20.dp); Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { L(.7f, 14.dp); L(.4f, 12.dp) } } }
        }
        "cards" -> Column(Modifier.padding(horizontal = Sp.gutter), verticalArrangement = Arrangement.spacedBy(12.dp)) { repeat(4) { L(1f, 96.dp, 16.dp) } }
        "player" -> Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            L(.3f, 12.dp); L(.9f, 20.dp); L(1f, 120.dp, 16.dp); repeat(4) { L(1f, 58.dp, 16.dp) }
        }
        else -> Column(Modifier.padding(horizontal = Sp.gutter).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(6) { Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) { LW(44.dp, 44.dp); Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) { L(.65f, 14.dp); L(.35f, 12.dp) } } }
        }
    }
}

/* ═══════════ Identity shapes ═══════════ */

/** the rounded octagon of the identity (ui.OCT), on a 100 box */
val OCT_PATH: String = run {
    val s = 100f; val cut = s * .29f; val rad = 9f
    val pts = listOf(cut to 0f, s - cut to 0f, s to cut, s to s - cut, s - cut to s, cut to s, 0f to s - cut, 0f to cut)
    val sb = StringBuilder()
    for (i in pts.indices) {
        val p0 = pts[(i - 1 + pts.size) % pts.size]; val p1 = pts[i]; val p2 = pts[(i + 1) % pts.size]
        val v1 = (p0.first - p1.first) to (p0.second - p1.second); val v2 = (p2.first - p1.first) to (p2.second - p1.second)
        val l1 = hypot(v1.first, v1.second); val l2 = hypot(v2.first, v2.second)
        val a = (p1.first + v1.first / l1 * rad) to (p1.second + v1.second / l1 * rad)
        val b = (p1.first + v2.first / l2 * rad) to (p1.second + v2.second / l2 * rad)
        sb.append(if (i == 0) "M" else "L").append("${a.first} ${a.second} Q${p1.first} ${p1.second} ${b.first} ${b.second} ")
    }
    sb.append("Z").toString()
}
fun octPath(): Path = PathParser().parsePathString(OCT_PATH).toPath()

val KIND_IC = mapOf("LEARN" to "book", "PRACTICE" to "edit", "CHALLENGE" to "bolt", "FIX" to "wrench", "REVIEW" to "refresh", "QUIZ" to "clipcheck", "UNIT_TEST" to "flag", "GAME" to "game", "MILESTONE" to "crown", "MOCK_EXAM" to "timer")

/**
 * ui.tile: the station tile — a raised clay octagon. state: LOCKED AVAILABLE CURRENT IN_PROGRESS COMPLETED MASTERED REVIEW_DUE.
 * [size] overrides --sz (64, current 84). [progress] draws the ring of a current station.
 */
@Composable
fun Tile(state: String, kind: String = "LEARN", modifier: Modifier = Modifier, size: Dp? = null, progress: Float? = null, halo: Boolean = true, onClick: (() -> Unit)? = null) {
    val c = L3.c
    val st = mapOf("LOCKED" to "locked", "AVAILABLE" to "available", "CURRENT" to "current", "IN_PROGRESS" to "current", "COMPLETED" to "completed", "MASTERED" to "mastered", "REVIEW_DUE" to "review")[state] ?: "available"
    val sz = size ?: if (st == "current") 84.dp else 64.dp
    val glyph = when (st) { "locked" -> "lock"; "completed" -> "check"; "mastered" -> "star"; "review" -> "refresh"; else -> KIND_IC[kind] ?: "book" }
    val fg = when (st) { "locked" -> c.ink3; "current", "completed" -> c.onPri; "mastered" -> c.surface; "review" -> c.acc; else -> c.pri }
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) 5.dp else 0.dp, tween(Mo.d(120, 0), easing = Mo.std), label = "sink")
    val path = remember { octPath() }
    val inf = rememberInfiniteTransition(label = "halo")
    val hv by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1400, easing = Mo.soft), RepeatMode.Reverse), label = "hv")
    Box(
        modifier.size(sz).then(if (onClick != null) Modifier.clickable(src, null) { EM.buzz(6); onClick() } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (st == "current" && halo && size == null) {
            Canvas(Modifier.requiredSize(sz + 32.dp).graphicsLayer {
                val s = if (Mo.still) 1f else .9f + .18f * hv; scaleX = s; scaleY = s; alpha = if (Mo.still) 1f else .6f + .4f * hv
            }) { drawCircle(Brush.radialGradient(listOf(mix(c.pri, .22f), Color.Transparent))) }
        }
        if (st == "current" && progress != null) {
            Canvas(Modifier.requiredSize(sz + 18.dp)) {
                val k = this.size.width / 100f
                drawCircle(c.priCont, 46 * k, style = Stroke(4 * k))
                drawArc(c.pri, -90f, 360f * progress, false, Offset(4 * k, 4 * k), Size(92 * k, 92 * k), style = Stroke(4 * k, cap = StrokeCap.Round))
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val k = this.size.width / 100f
            val base = when (st) {
                "current", "completed" -> mix(c.pri, .62f, Color.Black); "mastered" -> mix(c.gold, .60f, Color.Black)
                "available" -> mix(c.pri, .45f, c.line2); "review" -> mix(c.acc, .45f, c.line2); "locked" -> c.line; else -> c.line2
            }
            scale(k, k, Offset.Zero) {
                translate(0f, 6f) { drawPath(path, base) }
                translate(0f, sink.toPx() / k) {
                    val (fill, stroke, sw, dash) = when (st) {
                        "locked" -> TileStyle(c.bg, c.line2, 2f, floatArrayOf(5f, 5f))
                        "available" -> TileStyle(c.surface, c.pri, 2.5f, null)
                        "current" -> TileStyle(c.pri, null, 0f, null)
                        "completed" -> TileStyle(c.pri.copy(alpha = .92f), null, 0f, null)
                        "mastered" -> TileStyle(c.gold, null, 0f, null)
                        "review" -> TileStyle(c.surface, c.acc, 2.5f, floatArrayOf(9f, 4f))
                        else -> TileStyle(c.surface, c.line2, 2f, null)
                    }
                    drawPath(path, fill)
                    if (stroke != null) drawPath(path, stroke, style = Stroke(sw, pathEffect = dash?.let { PathEffect.dashPathEffect(it) }))
                    drawPath(path, Brush.verticalGradient(0f to Color.White.copy(alpha = .34f), .55f to Color.White.copy(alpha = 0f), 1f to Color.Black.copy(alpha = .08f), startY = 0f, endY = 100f), alpha = if (st == "locked") .4f else 1f)
                    if (st == "current" || st == "completed" || st == "mastered") rotate(-24f, Offset(34f, 26f)) {
                        drawOval(Color.White.copy(alpha = .32f), Offset(20f, 19f), Size(28f, 14f))
                    }
                }
            }
        }
        Box(Modifier.offset(y = sink - 3.dp)) {
            if (st == "mastered") Canvas(Modifier.size(30.dp)) {
                val k = this.size.width / 28f
                scale(k, k, Offset.Zero) { for (a in listOf(0f, 45f)) rotate(a, Offset(14f, 14f)) { drawRoundRect(fg, Offset(7f, 7f), Size(14f, 14f), CornerRadius(2f)) } }
            } else Ic(glyph, size = if (st == "current") 32.dp else 28.dp, color = fg)
        }
    }
}

private data class TileStyle(val fill: Color, val stroke: Color?, val sw: Float, val dash: FloatArray?)

/** ui.mg: the mastery glyph, 0 not started · 1 attempted · 2 familiar · 3 proficient · 4 mastered */
@Composable
fun Mg(level: Int, size: Dp = 28.dp, modifier: Modifier = Modifier) {
    val c = L3.c
    Canvas(modifier.size(size)) {
        val k = this.size.width / 28f
        scale(k, k, Offset.Zero) {
            val sw = Stroke(1.8f, pathEffect = if (level == 0) PathEffect.dashPathEffect(floatArrayOf(3f, 3f)) else null, join = androidx.compose.ui.graphics.StrokeJoin.Round)
            fun sq(fill: Color?, stroke: Color?) {
                if (fill != null) drawRoundRect(fill, Offset(7f, 7f), Size(14f, 14f), CornerRadius(2.2f))
                if (stroke != null) drawRoundRect(stroke, Offset(7f, 7f), Size(14f, 14f), CornerRadius(2.2f), style = sw)
            }
            when (level) {
                0 -> sq(null, c.line2)
                1 -> sq(null, c.pri)
                2 -> sq(c.pri, c.pri)
                3 -> { sq(c.pri, c.pri); rotate(45f, Offset(14f, 14f)) { sq(null, c.pri) } }
                else -> { sq(c.gold, c.gold); rotate(45f, Offset(14f, 14f)) { sq(c.gold, c.gold) } }
            }
        }
    }
}

/* ═══════════ Bottom navigation ═══════════ */

/** ui.nav: Home · Curriculum · Tools · Me */
@Composable
fun NavBar(active: String?, modifier: Modifier = Modifier) {
    val c = L3.c
    val items = listOf(Triple("home", "home", "الرئيسية" to "Home"), Triple("learn", "book", "المنهج" to "Curriculum"), Triple("tools", "tools", "الأدوات" to "Tools"), Triple("me", "me", "أنا" to "Me"))
    Row(
        modifier.fillMaxWidth().background(mix(c.surface, .86f))
            .drawBehind { drawLine(mix(c.line, .7f), Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) }
            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = LocalInsets.current.bottom + 4.dp),
        horizontalArrangement = Arrangement.SpaceAround,
    ) {
        items.forEach { (k, icon, lbl) ->
            val on = k == active
            Column(
                Modifier.weight(1f).heightIn(min = 56.dp).clickable(remember { MutableInteractionSource() }, null) { EM.tab(k) }.padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                val pop = remember { Animatable(if (on && !Mo.still) .6f else 1f) }
                LaunchedEffect(on) { if (on && !Mo.still) { pop.snapTo(.6f); pop.animateTo(1f, tween(Mo.md, easing = Mo.spring)) } }
                Box(
                    Modifier.size(60.dp, 32.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }.clip(Pill).background(if (on) c.priCont else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Ic(icon, size = 22.dp, color = if (on) c.onPriCont else c.ink2)
                    if (k == "me" && D_meDot()) Box(Modifier.align(Alignment.TopEnd).offset(x = (-14).dp, y = 2.dp).size(8.dp).clip(CircleShape).background(c.bad).border(2.dp, c.surface, CircleShape))
                }
                if (EM.st.fs < 1.3f) Tx(EM.t(lbl.first, lbl.second), style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = if (on) c.ink else c.ink2, maxLines = 1)
            }
        }
    }
}

private fun D_meDot(): Boolean = com.ahmadmol.enmath.l3.core.D["meDot"].bool

private val Float.em get() = androidx.compose.ui.unit.TextUnit(this, androidx.compose.ui.unit.TextUnitType.Em)
private val Double.em get() = this.toFloat().em
