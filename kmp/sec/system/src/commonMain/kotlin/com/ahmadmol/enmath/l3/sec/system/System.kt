package com.ahmadmol.enmath.l3.sec.system

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.DlgAction
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Bar
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.ChipItem
import com.ahmadmol.enmath.l3.ui.Chips
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.ITile
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Ring
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.Skel
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import kotlinx.coroutines.delay

/* EN.MATH L3 · system states (SCR-SYS-01..07): cold start, unexpected error, newer-version data (read-only),
   corrupt data recovery, notification rationale, content update, permission denied. Each state is led by one clay
   illustration on a soft glow (tone = what kind of moment it is), never by an alarm icon. */

private fun t(ar: String, en: String) = EM.t(ar, en)

/** registers the screens of js/screens/system.js */
fun registerSystem() {
    if (EM.st.extra["syRec"] == null) EM.st.extra["syRec"] = "restore"
    EM.reg(ScreenDef("sys-loading", "system", "التحميل الأول", "Cold start") { _, _ -> SysLoading() })
    EM.reg(ScreenDef("sys-error", "system", "خطأ غير متوقع", "Unexpected error") { _, _ -> SysError() })
    EM.reg(ScreenDef("sys-newer", "system", "بيانات من إصدار أحدث", "Data from a newer version") { _, _ -> SysNewer() })
    EM.reg(ScreenDef("sys-corrupt", "system", "استعادة البيانات", "Data recovery") { _, _ -> SysCorrupt() })
    EM.reg(ScreenDef("sys-notify", "system", "إذن الإشعارات", "Notification permission") { _, _ -> SysNotify() })
    EM.reg(ScreenDef("sys-update", "system", "تحديث المحتوى", "Content update", modal = true, states = listOf("default", "success")) { _, c -> SysUpdate(c) })
    EM.reg(ScreenDef("sys-denied", "system", "إذن مرفوض", "Permission denied") { p, _ -> SysDenied(p) })
}

/* ═══════════ shared pieces ═══════════ */

@Composable
private fun ts(px: Float, w: Int = 400, lh: Float = 1.55f, fam: FontFamily? = null): TextStyle =
    L3.t.base.copy(fontSize = L3.t.sz(px), fontWeight = FontWeight(w), lineHeight = lh.em, fontFamily = fam ?: L3.t.bodyFam)

private fun ch(n: Float, px: Float): Dp = (n * .6f * px * EM.st.fs).dp

/** an entrance (sy-pop, fade-up, rise) */
@Composable
private fun Modifier.enter(delay: Int = 0, dur: Int = 480, easing: androidx.compose.animation.core.Easing = Mo.dec, s0: Float = 1f, dy: Dp = 0.dp, dyFrac: Float = 0f): Modifier {
    if (Mo.still) return this
    val a = remember { Animatable(0f) }
    LaunchedEffect(Unit) { delay(delay.toLong()); a.animateTo(1f, tween(dur, easing = easing)) }
    return this.graphicsLayer {
        val v = a.value
        alpha = v.coerceIn(0f, 1f)
        if (s0 != 1f) { val s = s0 + (1f - s0) * v; scaleX = s; scaleY = s }
        translationY = (1f - v) * (dy.toPx() + dyFrac * size.height)
    }
}

/** .stagger > *: fade-up 320 ms, 40 ms apart */
@Composable
private fun Modifier.stg(i: Int): Modifier = enter(delay = minOf(i, 5) * 40, dur = 320, dy = 10.dp)

/** CSS radial-gradient with an elliptical shape over [w]×[h] at (cx, cy) */
private fun DrawScope.ellipseRadial(cx: Float, cy: Float, rx: Float, ry: Float, vararg stops: Pair<Float, Color>) {
    if (rx <= 0f || ry <= 0f) return
    val k = ry / rx
    withTransform({ scale(1f, k, Offset(cx, cy)) }) {
        drawCircle(Brush.radialGradient(*stops, center = Offset(cx, cy), radius = rx), rx, Offset(cx, cy))
    }
}

/** the brand mark (ui.brand without the entrance): two rounded squares and the dot */
@Composable
private fun Brand(size: Dp, modifier: Modifier = Modifier, fill: Color, dot: Color) {
    Canvas(modifier.size(size)) {
        val k = this.size.width / 100f
        val c = Offset(50 * k, 50 * k)
        val r = CornerRadius(10 * k)
        drawRoundRect(fill, Offset(18 * k, 18 * k), Size(64 * k, 64 * k), r)
        rotate(45f, c) { drawRoundRect(fill, Offset(18 * k, 18 * k), Size(64 * k, 64 * k), r) }
        drawCircle(dot, 12 * k, c)
    }
}

@Composable
private fun tone(t: String): Color {
    val c = L3.c
    return when (t) { "bad" -> c.bad; "ok" -> c.ok; "acc" -> c.acc; "hint" -> c.hint; "mute" -> c.ink3; else -> c.pri }
}

/**
 * art(): the illustration stage (176 × 156): a glow in a tone, a thin ring, the art centred on them, an optional
 * status badge (bottom, inline end).
 */
@Composable
private fun SyArt(tn: String, badge: Pair<String, String>? = null, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val c = L3.c
    val col = tone(tn)
    val bacDim = if (EM.isBac) .75f else 1f
    Box(modifier.padding(bottom = 4.dp).size(176.dp, 156.dp).enter(dur = 600, easing = Mo.spring2, s0 = .7f, dy = 12.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            // ::before: inset 4% 0 0, closest-side glow
            val top = size.height * .04f
            val w = size.width; val h = size.height - top
            val a = mix(col, .22f); val b = mix(col, .06f)
            ellipseRadial(w / 2, top + h / 2, w / 2, h / 2, 0f to a.copy(alpha = a.alpha * bacDim), .7f to b.copy(alpha = b.alpha * bacDim), 1f to b.copy(alpha = 0f))
            // ::after: the 150 ring, nudged down 2%
            val r = 75.dp.toPx()
            val cy = size.height / 2 + 150.dp.toPx() * .02f
            drawCircle(mix(col, .16f), r - .75.dp.toPx(), Offset(w / 2, cy), style = Stroke(1.5.dp.toPx()))
        }
        content()
        if (badge != null) {
            val (bg, fg) = when (badge.second) { "ok" -> c.ok to c.surface; "bad" -> c.bad to c.surface; "mute" -> c.surface3 to c.ink2; else -> c.surface to c.ink2 }
            Box(
                Modifier.align(Alignment.BottomEnd).padding(bottom = 10.dp, end = 22.dp).size(36.dp)
                    .elev(2, CircleShape, c).dropShadow(CircleShape, Shadow(radius = 0.dp, spread = 4.dp, color = c.bg)).clip(CircleShape).background(bg),
                contentAlignment = Alignment.Center,
            ) { Ic(badge.first, size = 18.dp, color = fg) }
        }
    }
}

/** .sy-pt: the companion in a round portrait (146), feet cropped by the circle */
@Composable
private fun SyPt(tn: String, mood: String) {
    val c = L3.c
    val col = tone(tn)
    Box(
        Modifier.offset(y = 4.dp).size(146.dp).clip(CircleShape).drawBehind {
            val a = mix(col, .16f, c.surface); val b = mix(col, .08f, c.bg)
            val ctr = Offset(size.width / 2, size.height * .38f)
            // circle farthest-corner from (50%, 38%)
            val r = kotlin.math.hypot(size.width / 2, size.height * .62f)
            drawRect(Brush.radialGradient(0f to a, .72f to b, 1f to b, center = ctr, radius = r))
        }.innerShadow(CircleShape, Shadow(radius = 0.dp, spread = 1.5.dp, color = mix(col, .14f))),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(Modifier.requiredWidth(138.dp).offset(y = 2.dp)) { Char(EM.st.avatar[EM.st.stage] ?: "g9f", mood, 138.dp) }
    }
}

/** whether the companion shows (ui.cmp returns nothing when presence is hidden) */
private fun cmpShown() = EM.st.presence[EM.st.stage] != "hidden"

/** .sy-hero: art, title, text (and extra lines), centred */
@Composable
private fun Hero(title: String, body: String?, padBottom: Dp = 16.dp, art: @Composable () -> Unit, more: @Composable ColumnScope.() -> Unit = {}) {
    val c = L3.c
    Column(
        Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = padBottom),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        art()
        Tx(title, Modifier.stg(1), style = ts(24f, 600, 1.25f, L3.f.display).copy(lineBreak = LineBreak.Heading), color = c.ink, align = TextAlign.Center)
        if (body != null) Tx(body, Modifier.widthIn(max = ch(32f, 14f)).stg(2), style = ts(14f, 400, 1.65f).copy(lineBreak = LineBreak.Paragraph), color = c.ink2, align = TextAlign.Center)
        more()
    }
}

/** .sy-la: a 44 tile holding a 40 illustration (list leads) */
@Composable
private fun La(name: String) {
    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(L3.c.surface2), contentAlignment = Alignment.Center) { Ill(name, 40.dp) }
}

/** .sy-ver: version pills (LTR) */
@Composable
private fun Ver(vararg parts: String) {
    val c = L3.c
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            parts.forEach { s ->
                if (s == ">") Ic("chevF", size = 18.dp, color = c.ink3, noflip = true)
                else {
                    val n = s.startsWith("n:")
                    Box(Modifier.clip(CircleShape).background(if (n) c.priCont else c.surface2).padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Tx(s.removePrefix("n:"), style = ts(15f, 600, 1.55f, L3.f.latin).copy(lineHeight = TextUnit.Unspecified), color = if (n) c.onPriCont else c.ink)
                    }
                }
            }
        }
    }
}

/** .spinner: a ring with its top quarter in [top] */
@Composable
private fun CssSpinner(size: Dp, sw: Dp, track: Color, top: Color) {
    val inf = rememberInfiniteTransition(label = "sp")
    val rot = inf.animateFloat(0f, 360f, infiniteRepeatable(tween(900, easing = LinearEasing)), label = "spr")
    Canvas(Modifier.size(size).graphicsLayer { rotationZ = if (Mo.still) 0f else rot.value }) {
        val w = sw.toPx(); val d = this.size.width - w
        drawArc(track, 0f, 360f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
        drawArc(top, -135f, 90f, false, Offset(w / 2, w / 2), Size(d, d), style = Stroke(w))
    }
}

/** .radio of an option: aria-pressed fills a 5 px inset ring of [tn] */
@Composable
private fun ORadio(on: Boolean, tn: Color, modifier: Modifier = Modifier) {
    val c = L3.c
    Canvas(modifier.size(22.dp)) {
        val r = size.width / 2
        if (on) drawCircle(tn, r - 3.5.dp.toPx(), style = Stroke(7.dp.toPx()))
        else drawCircle(c.line2, r - 1.dp.toPx(), style = Stroke(2.dp.toPx()))
    }
}

/* ═══════════ cold start ═══════════ */

@Composable
private fun SysLoading() {
    val c = L3.c
    val ins = LocalInsets.current
    val inf = rememberInfiniteTransition(label = "br")
    val br = inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1200, easing = androidx.compose.animation.core.FastOutSlowInEasing), androidx.compose.animation.core.RepeatMode.Reverse), label = "brv")
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Row(
            Modifier.fillMaxWidth().padding(top = ins.top + 18.dp, start = 20.dp, end = 20.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Brand(36.dp, Modifier.graphicsLayer {
                if (!Mo.still) { val v = br.value; translationY = -1.5.dp.toPx() * v; scaleX = 1f + .012f * v; scaleY = 1f - .01f * v }
            }, fill = c.pri, dot = c.bg)
            Tx("EN.MATH", style = ts(17.6f, 600, 1.55f, L3.f.latin), color = c.ink)
        }
        Box(
            Modifier.weight(1f).fillMaxWidth().clipToBounds().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen; alpha = .75f }
                .drawWithContent {
                    drawContent()
                    drawRect(Brush.verticalGradient(0f to Color.Black, .55f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
                },
        ) { Skel("home") }
        val sh = RoundedCornerShape(24.dp)
        Row(
            Modifier.padding(start = 20.dp, end = 20.dp, bottom = ins.bottom + 20.dp).fillMaxWidth().enter(delay = 200, dy = 10.dp)
                .elev(2, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
                .padding(1.dp).padding(vertical = 12.dp).absolutePadding(left = 12.dp, right = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("books", 48.dp)
            Column(Modifier.weight(1f)) {
                Tx(t("نجهّز دروسك…", "Getting your lessons ready…"), style = ts(14f, 600), color = c.ink)
                Tx(t("كل شيء على جهازك، لا حاجة للإنترنت.", "Everything is on your phone, no internet needed."), style = ts(13f), color = c.ink2)
            }
            CssSpinner(22.dp, 2.5.dp, c.surface3, c.pri)
        }
    }
}

/* ═══════════ unexpected error ═══════════ */

@Composable
private fun SysError() {
    val c = L3.c
    var open by remember { mutableStateOf(false) }
    Page(close = true, foot = {
        Btn(t("أعد المحاولة", "Try again"), block = true, size = "lg", icon = "refresh") { EM.reset("home", anim = "tab") }
        Btn(t("احفظ نسخة من بياناتي", "Save a copy of my data"), kind = "txt", block = true) { EM.go("privacy") }
    }) {
        Hero(
            t("حدث خطأ غير متوقع", "Something unexpected happened"),
            t("بياناتك محفوظة ولم يُحذف منها شيء. أعد المحاولة، وإن تكرر الأمر احفظ نسخة من بياناتك.", "Your data is saved and nothing was deleted. Try again; if it repeats, save a copy of your data."),
            art = {
                SyArt("bad") {
                    if (cmpShown()) Box(Modifier.size(176.dp, 156.dp), contentAlignment = Alignment.Center) {
                        SyPt("bad", "think")
                        Box(Modifier.align(Alignment.TopStart).padding(top = 4.dp, start = 6.dp)) { Ill("settings", 46.dp) }
                    } else Ill("settings", 128.dp)
                }
            },
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            val sh = RoundedCornerShape(16.dp)
            val rot by animateFloatAsState(if (open) 90f else 0f, tween(Mo.md, easing = Mo.std), label = "chev")
            Column(Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(17.dp)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 32.dp).clickable(remember { MutableInteractionSource() }, null) { open = !open },
                    horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Ic("info", size = 18.dp, color = c.ink3)
                    Tx(t("تفاصيل تقنية", "Technical details"), Modifier.weight(1f), style = ts(15f, 600, 1.3f), color = c.ink)
                    Ic("chevF", Modifier.rotate(rot), size = 18.dp, color = c.ink3)
                }
                if (open) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Row(
                            Modifier.padding(top = 12.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(c.surface2).padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Tx("E-DB-114 · v0.9.3 · player/answer-save", Modifier.weight(1f), style = ts(12f, 500, 1.55f, L3.f.latin), color = c.ink2)
                            IBtn("copy", label = t("انسخ", "Copy")) { EM.toast(t("نُسخ رمز الخطأ", "Error code copied"), icon = "copy") }
                        }
                    }
                    Tx(t("لا يُرسل شيء تلقائيًا. يمكنك مشاركة هذا الرمز مع من يساعدك.", "Nothing is sent automatically. You can share this code with whoever helps you."), Modifier.padding(top = 8.dp), style = L3.t.micro, color = c.ink3)
                }
            }
        }
    }
}

/* ═══════════ data from a newer version → read-only ═══════════ */

@Composable
private fun SysNewer() {
    val c = L3.c
    val bac = EM.isBac
    val how = {
        EM.dialog(
            t("تحديث التطبيق", "Updating the app"),
            t("ثبّت الإصدار 1.4 أو أحدث من المصدر نفسه الذي حصلت منه على التطبيق. بياناتك تبقى على الجهاز وتفتح كاملة بعد التحديث.", "Install version 1.4 or newer from the same source you got the app from. Your data stays on the device and opens fully after updating."),
            icon = "download", actions = listOf(DlgAction(t("فهمت", "Got it"), "pri")),
        )
    }
    Page(
        t("وضع القراءة فقط", "Read-only mode"), back = false,
        acts = { IBtn("help", label = t("كيف أحدّث؟", "How to update?")) { how() } },
        foot = {
            Btn(t("كيف أحدّث التطبيق؟", "How do I update the app?"), block = true, size = "lg", icon = "download") { how() }
            Btn(t("تابع للقراءة فقط", "Continue read-only"), kind = "txt", block = true) {
                EM.reset("home", anim = "tab"); EM.toast(t("وضع القراءة فقط: لن تُحفظ التغييرات", "Read-only: changes are not saved"), icon = "eye", ms = 3200)
            }
        },
    ) {
        val sh = RoundedCornerShape(16.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).clip(sh).background(c.hintCont)
                .padding(vertical = 12.dp).absolutePadding(left = 12.dp, right = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Ill("lock", 56.dp)
            Tx(
                "**" + t("للقراءة فقط", "Read only") + "** · " + t("بياناتك من إصدار أحدث (1.4). نعرضها لك، ولن نحفظ أي تغيير حتى تحدّث التطبيق، كي لا تتلف.", "Your data comes from a newer version (1.4). We show it, but save no change until you update, so nothing gets damaged."),
                Modifier.weight(1f), style = ts(13f, 400, 1.55f), color = c.onHintCont,
            )
        }
        // the dimmed home behind
        Column(Modifier.padding(top = 16.dp).graphicsLayer { alpha = .55f }) {
            Tx(t("مرحبًا", "Hi") + " " + EM.name(), Modifier.padding(horizontal = 20.dp), style = L3.t.h2, color = c.ink)
            val sh2 = RoundedCornerShape(16.dp)
            Row(
                Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).fillMaxWidth().elev(1, sh2, c).hl(sh2, c).clip(sh2).background(c.surface).border(1.dp, c.line, sh2).padding(17.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                val pct = if (bac) .38f else .4f
                Ring(pct, 56.dp, 6.dp) { Tx(if (bac) "38%" else "40%", style = ts(13f, 700, 1.55f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.ink) }
                Column(Modifier.weight(1f)) {
                    Tx(if (bac) t("الجاهزية التقديرية", "Estimated readiness") else t("الوحدة 1 · الأعداد والكسور", "Unit 1 · Numbers & fractions"), style = ts(15f, 600, 24.8f / 15f), color = c.ink)
                    Tx(t("آخر حفظ: أمس 21:40", "Last saved: yesterday 21:40"), style = L3.t.micro, color = c.ink2)
                }
            }
        }
        Sec(t("ما يمكنك فعله الآن", "What you can do now"))
        LiList {
            Li(t("تصفّح تقدّمك وإحصاءاتك", "Browse your progress and stats"), lead = { La("chart") }) { EM.go("stats") }
            Li(t("اقرأ بطاقات الدروس", "Read lesson cards"), lead = { La("book") }) { EM.go("cur") }
            Li(t("احفظ نسخة من بياناتك", "Save a copy of your data"), lead = { La("shield") }) { EM.go("privacy") }
        }
        Tx(
            t("حدث هذا لأن ملف النسخة جاء من هاتف عليه إصدار أحدث من EN.MATH.", "This happened because the backup came from a phone with a newer EN.MATH."),
            Modifier.padding(horizontal = 20.dp).padding(top = 16.dp), style = L3.t.micro, color = c.ink3,
        )
    }
}

/* ═══════════ corrupt data → recovery ═══════════ */

@Composable
private fun SyOpt(on: Boolean, danger: Boolean, icon: String, tile: String, title: String, sub: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = L3.c
    val sh = RoundedCornerShape(16.dp)
    val tn = if (danger) c.bad else c.pri
    Row(
        modifier.fillMaxWidth().press(scale = .98f, onClick = onClick).clip(sh)
            .background(if (on) (if (danger) c.badCont else c.priSoft) else c.surface)
            .border(if (on) 2.5.dp else 1.5.dp, if (on) tn else c.line2, sh).padding(17.5.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top,
    ) {
        ITile(icon, tone = tile, size = "sm", iconSize = 20.dp)
        Column(Modifier.weight(1f)) {
            Tx(title, style = ts(14f, 600), color = c.ink)
            Tx(sub, Modifier.padding(top = 2.dp), style = ts(13f, 400, 1.5f), color = c.ink2)
        }
        ORadio(on, tn, Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun SysCorrupt() {
    val sel = EM.st.extra["syRec"] as? String ?: "restore"
    val opts = listOf(
        listOf("restore", "restore", t("استعد آخر نسخة سليمة", "Restore the last good copy"), t("من أمس 21:40. تفقد تقدّم اليوم فقط (3 إجابات). موصى به.", "From yesterday 21:40. You lose only today (3 answers). Recommended."), ""),
        listOf("export", "download", t("احفظ الملف التالف أولًا", "Save the damaged file first"), t("نسخة للاحتفاظ بها أو لمن يساعدك، ثم تختار.", "A copy to keep or share with whoever helps, then choose."), ""),
        listOf("reset", "trash", t("ابدأ من جديد", "Start over"), t("يحذف كل التقدّم على هذا الجهاز. لا يمكن التراجع.", "Deletes all progress on this device. Cannot be undone."), "danger"),
    )
    fun go() {
        when (EM.st.extra["syRec"] as? String ?: "restore") {
            "restore" -> { EM.toast(t("استُعيدت نسخة أمس 21:40", "Restored yesterday’s 21:40 copy"), icon = "restore"); EM.reset("home", anim = "up") }
            "export" -> { EM.toast(t("حُفظ الملف في التنزيلات", "File saved to Downloads"), icon = "download"); EM.st.extra["syRec"] = "restore"; EM.refresh() }
            else -> EM.dialog(
                t("حذف كل التقدّم؟", "Delete all progress?"),
                t("سيُحذف تقدّم هذا الملف وأخطاؤه وخطته من الجهاز. لا يمكن التراجع.", "This profile's progress, mistakes and plan will be deleted from the device. This can't be undone."),
                icon = "trash", tone = "bad",
                actions = listOf(
                    DlgAction(t("إلغاء", "Cancel")),
                    DlgAction(t("متابعة", "Continue"), "danger", act = {
                        EM.dialog(
                            t("تأكيد أخير", "Final confirmation"), t("لا توجد نسخة أخرى إن لم تحفظ واحدة. هل أنت متأكد؟", "There is no other copy unless you saved one. Are you sure?"),
                            icon = "alert", tone = "bad", modal = true,
                            actions = listOf(DlgAction(t("لا، عودة", "No, go back"), "ton"), DlgAction(t("نعم، احذف كل شيء", "Yes, delete everything"), "danger", act = { EM.reset("stage", anim = "up") })),
                        )
                    }),
                ),
            )
        }
    }
    Page(back = false, foot = {
        Btn(
            if (sel == "reset") t("احذف وابدأ من جديد", "Delete and start over") else if (sel == "export") t("احفظ نسخة", "Save a copy") else t("استعد النسخة", "Restore the copy"),
            block = true, size = "lg", kind = if (sel == "reset") "danger" else "pri",
            icon = if (sel == "reset") "trash" else if (sel == "export") "download" else "restore",
        ) { go() }
    }) {
        Hero(
            t("تعذّرت قراءة بعض البيانات", "Some data couldn't be read"),
            t("قد يحدث هذا إذا انطفأ الهاتف أثناء الحفظ. لدينا نسخة سليمة تلقائية من أمس.", "This can happen if the phone switched off while saving. We have an automatic good copy from yesterday."),
            art = { SyArt("acc", "restore" to "ok") { Ill("shield", 128.dp) } },
        )
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            opts.forEach { (k, i, a, b, cls) ->
                SyOpt(sel == k, cls == "danger", i, if (cls == "danger") "bad" else if (k == "restore") "ok" else "mute", a, b) { EM.st.extra["syRec"] = k; EM.refresh() }
            }
        }
    }
}


/* ═══════════ notification rationale (before the OS prompt) ═══════════ */

private fun allowed() {
    EM.st.remind = true
    EM.back()
    EM.toast(if (EM.progress == null) t("سيصلك التذكير يوميًا ${EM.st.reminder}", "Reminder set daily at ${EM.st.reminder}") else t("سيصلك التذكير ${EM.st.reminder} في أيام الدراسة", "Reminder at ${EM.st.reminder} on study days"), icon = "bell")
}
private fun denied() = EM.go("sys-denied", p("kind" to "notify"), replace = true)

@Composable
private fun SysNotify() {
    val c = L3.c
    val bac = EM.isBac
    val tm = EM.st.reminder
    val note = EM.notePreview()
    var perm by remember { mutableStateOf(false) }
    val ins = LocalInsets.current
    Box(Modifier.fillMaxSize()) {
        Page(close = true, foot = {
            Btn(t("اسمح بالتذكير", "Allow the reminder"), block = true, size = "lg", icon = "bell") {
                // a phone asks with its own prompt; the demo draws one
                val dev = EM.device
                if (dev == null) perm = true else dev.askNotify { ok -> if (ok) allowed() else denied() }
            }
            Btn(t("ليس الآن", "Not now"), kind = "txt", block = true) { EM.back() }
        }) {
            Hero(
                t("تذكير لطيف كل يوم؟", "A gentle daily reminder?"),
                t("مرة واحدة في اليوم، في الوقت الذي تختاره. لا إعلانات ولا رسائل تسويق، وتوقفه متى شئت.", "Once a day, at the time you choose. No ads, no marketing, and you can turn it off any time."),
                padBottom = 20.dp, art = { SyArt("pri") { Ill("bell", 128.dp) } },
            )
            val sh = RoundedCornerShape(20.dp)
            Row(
                Modifier.padding(horizontal = 20.dp).fillMaxWidth().enter(delay = 250, dy = 10.dp).elev(2, sh, c).hl(sh, c).clip(sh).background(c.surface)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top,
            ) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(c.pri), contentAlignment = Alignment.Center) { Brand(22.dp, fill = c.onPri, dot = c.pri) }
                Column(Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth()) {
                        Tx("EN.MATH", Modifier.weight(1f), style = ts(12f), color = c.ink3)
                        Tx(tm, style = ts(12f, 400, 1.55f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.ink3)
                    }
                    Tx(note?.title ?: if (bac) t("باقي 163 يومًا", "163 days to go") else t("محطتك التالية تنتظرك", "Your next station is waiting"), Modifier.padding(top = 2.dp), style = ts(13f, 700), color = c.ink)
                    Tx(
                        note?.text ?: if (bac) t("جلسة تركيز 25 دقيقة اليوم؟ الأولوية: الاشتقاق.", "A 25-minute focus session today? Priority: derivatives.") else t("كسور مختزلة · 10 دقائق. سلسلتك 5 أيام.", "Reduced fractions · 10 minutes. Your streak is 5 days."),
                        Modifier.padding(top = 2.dp), style = ts(13f), color = c.ink2,
                    )
                }
            }
            Sec(t("متى نذكّرك؟", "When should we remind you?"))
            Chips(listOf("16:00", "17:30", "20:00", "21:30").map { ChipItem(it, "`$it`") }, tm) { EM.st.reminder = it }
        }
        if (perm) {
            val sh = RoundedCornerShape(28.dp)
            Column(
                Modifier.align(Alignment.BottomCenter).padding(start = 16.dp, end = 16.dp, bottom = ins.bottom + 16.dp).fillMaxWidth()
                    .enter(dur = 320, dyFrac = 1f, s0 = 1f).elev(3, sh, c).clip(sh).background(c.surface).padding(20.dp),
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Ic("bell", size = 24.dp, color = c.pri)
                    Tx(t("هل تسمح لـ EN.MATH بإرسال الإشعارات؟", "Allow EN.MATH to send you notifications?"), style = ts(16f, 700, 1.65f), color = c.ink, align = TextAlign.Center)
                    Tx(t("نافذة النظام", "System dialog"), style = L3.t.micro, color = c.ink3)
                }
                Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Btn(t("السماح", "Allow"), kind = "ton", block = true) {
                        perm = false
                        allowed()
                    }
                    Btn(t("عدم السماح", "Don't allow"), kind = "txt", block = true) { perm = false; denied() }
                }
            }
        }
    }
}

/* ═══════════ content update ready ═══════════ */

@Composable
private fun SysUpdate(ctx: Ctx) {
    val c = L3.c
    val bac = EM.isBac
    if (ctx.state == "success") {
        val who = cmpShown()
        Page(close = true, foot = { Btn(t("اكتشف الجديد", "See what's new"), block = true, size = "lg") { EM.tab("learn") } }) {
            Hero(
                t("ثُبّت التحديث", "Update installed"), t("المحتوى الجديد جاهز، وتقدّمك كما هو.", "The new content is ready and your progress is unchanged."),
                art = { SyArt("ok", if (who) null else ("check" to "ok")) { if (who) SyPt("ok", if (bac) "success" else "celebrate") else Ill("sparkle", 120.dp) } },
            ) { Box(Modifier.stg(3)) { Ver("n:1.4") } }
        }
        return
    }
    val items = if (bac) listOf(
        "u-bac-12" to t("وحدة جديدة: تطبيقات العقدية في الهندسة", "New unit: complex numbers in geometry"),
        "exam" to t("دورة 2024 كاملة مع سلّم التصحيح", "The full 2024 session with its mark scheme"),
        "pencil" to t("تصحيح 3 إجابات في وحدة الاشتقاق", "Fixes to 3 answers in the derivatives unit"),
    ) else listOf(
        "u-g9-alg-6" to t("وحدة جديدة: مبادئ الاحتمال والإحصاء", "New unit: probability & statistics"),
        "gamepad" to t("لعبة جديدة: سلسلة الأعداد", "New game: number chain"),
        "pencil" to t("تصحيح 3 إجابات في وحدة الكسور", "Fixes to 3 answers in the fractions unit"),
    )
    var inst by remember { mutableStateOf(false) }
    var v by remember { mutableIntStateOf(0) }
    LaunchedEffect(inst) {
        if (!inst) return@LaunchedEffect
        if (EM.st.static) { EM.st.state = "success"; EM.refresh(); return@LaunchedEffect }
        while (v < 100) { delay(60); v = minOf(100, v + 4) }
        delay(250)
        EM.st.state = "success"; EM.refresh()
    }
    Page(close = true, foot = {
        if (inst) Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Tx(t("يثبّت…", "Installing…"), style = L3.t.labelS, color = c.ink)
                Tx("$v%", style = ts(13f, 500, 1.3f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.ink)
            }
            Bar(v / 100f)
        } else {
            Btn(t("ثبّت الآن", "Install now"), block = true, size = "lg", icon = "download") { inst = true }
            Btn(t("لاحقًا", "Later"), kind = "txt", block = true) { EM.back() }
        }
    }) {
        Hero(t("تحديث محتوى جاهز", "A content update is ready"), null, art = { SyArt("pri") { Ill("update", 128.dp) } }) {
            Box(Modifier.stg(2)) { Ver("1.3", ">", "n:1.4") }
        }
        Sec(t("الجديد", "What's new"))
        LiList { items.forEach { (a, s) -> Li(s, lead = { La(a) }, chev = false) } }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Banner("shieldcheck", t("تقدّمك وأخطاؤك وخطتك لن تتأثر.", "Your progress, mistakes and plan stay untouched."), cls = "ok")
            Tx(t("الحجم 12 MB · يُثبّت من الملف الذي اخترته، دون إنترنت.", "Size 12 MB · installs from the file you picked, offline."), style = L3.t.micro, color = c.ink3)
        }
    }
}

/* ═══════════ permission denied ═══════════ */

@Composable
private fun SysDenied(p: P) {
    val c = L3.c
    val notify = p.str("kind") == "notify"
    // turned on in the system settings: go on where the student was
    LaunchedEffect(EM.device?.canNotify) { if (notify && EM.device?.canNotify == true) allowed() }
    val path = if (notify) listOf(t("الإعدادات", "Settings"), t("التطبيقات", "Apps"), "EN.MATH", t("الإشعارات", "Notifications"))
    else listOf(t("الإعدادات", "Settings"), t("التطبيقات", "Apps"), "EN.MATH", t("الأذونات", "Permissions"), t("الملفات", "Files"))
    Page(foot = {
        Btn(t("افتح إعدادات النظام", "Open system settings"), block = true, size = "lg", icon = "gear") {
            val dev = EM.device
            if (notify && dev != null) dev.openNotifySettings() else EM.toast(t("يفتح إعدادات النظام…", "Opening system settings…"), icon = "gear")
        }
        if (notify) Btn(t("تابع دون تذكير", "Continue without reminders"), kind = "txt", block = true) { EM.back() }
        else Btn(t("اختر الملف مجددًا", "Choose the file again"), kind = "txt", block = true) { EM.toast(t("يفتح منتقي الملفات في النظام…", "Opening the system file picker…"), icon = "folder") }
    }) {
        Hero(
            if (notify) t("التذكير متوقف", "Reminders are off") else t("لا نستطيع فتح الملف", "We can't open the file"),
            if (notify) t("رفضتَ إذن الإشعارات، وهذا حقك. التطبيق يعمل كاملًا دونه.", "You declined notifications, and that is fine. The app works fully without them.")
            else t("رُفض إذن الوصول إلى الملفات. تحتاجه فقط للنسخ الاحتياطي وتثبيت ملفات المحتوى؛ كل شيء آخر يعمل.", "File access was denied. You only need it for backups and installing content files; everything else works."),
            art = { SyArt("mute", if (notify) ("close" to "mute") else null) { Ill(if (notify) "bell" else "lock", 124.dp) } },
        )
        val sh = RoundedCornerShape(24.dp)
        Column(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
                .padding(1.dp).padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().drawBehind { drawLine(c.line, Offset(0f, size.height - .5.dp.toPx()), Offset(size.width, size.height - .5.dp.toPx()), 1.dp.toPx()) }
                    .padding(bottom = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Ill("settings", 44.dp)
                Tx(t("لتفعيله لاحقًا", "To turn it on later"), style = ts(17f, 600, 1.3f, L3.f.display), color = c.ink)
            }
            Column(Modifier.padding(top = 8.dp)) {
                val steps: List<@Composable () -> Unit> = listOf(
                    {
                        Column {
                            Tx(t("افتح إعدادات الهاتف واتبع المسار:", "Open phone settings and follow:"), style = ts(14f), color = c.ink)
                            FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                path.forEachIndexed { i, x ->
                                    Box(Modifier.align(Alignment.CenterVertically).clip(RoundedCornerShape(6.dp)).background(c.surface2).padding(horizontal = 8.dp, vertical = 1.dp)) {
                                        Tx(x, style = ts(13f, 600), color = c.ink)
                                    }
                                    if (i < path.size - 1) Ic("chevF", Modifier.align(Alignment.CenterVertically), size = 16.dp, color = c.ink3)
                                }
                            }
                        }
                    },
                    { Tx(if (notify) t("فعّل «السماح بالإشعارات».", "Turn on “Allow notifications”.") else t("اختر «السماح» أو «السؤال كل مرة».", "Choose “Allow” or “Ask every time”."), style = ts(14f), color = c.ink) },
                    { Tx(t("عُد إلى EN.MATH، وسنكمل من حيث توقفت.", "Come back to EN.MATH and we continue where you left off."), style = ts(14f), color = c.ink) },
                )
                val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
                steps.forEachIndexed { i, body ->
                    val last = i == steps.size - 1
                    Row(
                        Modifier.fillMaxWidth().drawBehind {
                            if (!last) {
                                // li::after: a 2 px rail from the badge down into the next step
                                val x = if (rtl) size.width - 13.dp.toPx() else 13.dp.toPx()
                                drawLine(c.line, Offset(x, 40.dp.toPx()), Offset(x, size.height + 8.dp.toPx()), 2.dp.toPx())
                            }
                        }.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top,
                    ) {
                        Box(Modifier.size(26.dp).clip(CircleShape).background(c.priSoft), contentAlignment = Alignment.Center) {
                            Tx("${i + 1}", style = ts(12f, 700, 1.55f, L3.f.latin), color = c.pri)
                        }
                        Box(Modifier.weight(1f)) { body() }
                    }
                }
            }
        }
    }
}

