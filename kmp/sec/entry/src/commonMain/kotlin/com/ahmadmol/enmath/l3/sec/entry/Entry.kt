package com.ahmadmol.enmath.l3.sec.entry

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.max
import androidx.compose.ui.unit.min
import com.ahmadmol.enmath.l3.core.Ctx
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.Chars
import com.ahmadmol.enmath.l3.ui.Field
import com.ahmadmol.enmath.l3.ui.Foot
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.Ill
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.Li
import com.ahmadmol.enmath.l3.ui.LiList
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Switch
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.LocalTs
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.hypot

/* ═══════════ the first-run draft (EM.data.entry), kept on EM.st.extra ═══════════ */

internal class Draft(val stage: String, name: String, char: String) {
    var name by mutableStateOf(name)
    var char by mutableStateOf(char)
}

/** snapshot state: a tap redraws only what reads it (EM.refresh() would rebuild the screen and replay its enter animations) */
internal class EnState {
    var draft: Draft? = null
    /* saved with the profile (specs/profile-persistence.md): kept in EM.st, read here under their old names */
    val goal get() = EM.st.goal
    var remind: Boolean get() = EM.st.remind; set(v) { EM.st.remind = v }
    var exM: Int get() = EM.st.examM; set(v) { EM.st.examM = v }
    var exD: Int get() = EM.st.examD; set(v) { EM.st.examD = v }
    var exUnknown: Boolean get() = EM.st.examUnknown; set(v) { EM.st.examUnknown = v }
    var plI by mutableIntStateOf(-1)
    val plA = mutableStateListOf<Int>()
    var legacy by mutableStateOf("merge")
    /** the backup the student picked, read and checked; null = the demo's sample */
    var backup: com.ahmadmol.enmath.l3.core.Backup? = null
    var ob by mutableIntStateOf(0)
}

internal val E: EnState get() = (EM.st.extra["entry"] as? EnState) ?: EnState().also { EM.st.extra["entry"] = it }

internal fun draft(): Draft {
    val d = E.draft
    if (d != null && d.stage == EM.st.stage) return d
    // a new student types their own name: the demo name stays only in static renders (site comparison)
    return Draft(EM.st.stage, if (EM.st.static) EM.T(EM.me()["name"]) else "", mine()).also { E.draft = it }
}

internal fun t(ar: String, en: String) = EM.t(ar, en)

/**
 * Onboarding ends: the profile is kept on the device and a relaunch goes from the splash to Home
 * (specs/profile-persistence.md). [name] is the typed name, or null for a demo profile (the demo name shows).
 */
internal fun finishEntry(anim: String, name: String?) {
    EM.st.name = name?.trim()?.takeIf { it.isNotEmpty() }
    EM.st.onboarded = true
    EM.reset("home", anim = anim)
}
internal fun flowN() = if (EM.isBac) 5 else 4

/* the reference day: 163 days before Thu 20 May 2027 */
internal val REF = epochDay(2026, 12, 8)
internal val MONTHS_AR = listOf("كانون الثاني", "شباط", "آذار", "نيسان", "أيار", "حزيران", "تموز", "آب", "أيلول", "تشرين الأول", "تشرين الثاني", "كانون الأول")
internal val MONTHS_EN = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
private val WD_AR = listOf("السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
private val WD_EN = listOf("Saturday", "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
internal fun daysTo(m0: Int, d: Int): Int = (epochDay(2027, m0 + 1, d) - REF).toInt()
internal fun examLabel(): String {
    val m = E.exM; val d = E.exD
    val wd = (utcDay(2027, m, d) + 1) % 7
    return t("${WD_AR[wd]} $d ${MONTHS_AR[m]} 2027", "${WD_EN[wd]} $d ${MONTHS_EN[m]} 2027")
}

/** registers the screens of js/screens/entry.js (SCR-ENT-01..12) */
fun registerEntry() {
    if (EM.st.extra["entry"] !is EnState) EM.st.extra["entry"] = EnState()
    EM.reg(ScreenDef("splash", "entry", "شاشة البدء", "Splash", dark = { true }) { _, _ -> Splash() })
    EM.reg(ScreenDef("onboarding", "entry", "التعريف بالتطبيق", "Onboarding") { _, _ -> Onboarding() })
    EM.reg(ScreenDef("stage", "entry", "اختيار الصف", "Choose your year") { _, _ -> StageScr() })
    EM.reg(ScreenDef("profile-new", "entry", "ملف جديد", "New profile", states = listOf("default", "invalid-name")) { _, c -> ProfileNew(c) })
    EM.reg(ScreenDef("profile-pick", "entry", "اختيار الملف", "Choose a profile") { _, _ -> ProfilePick() })
    EM.reg(ScreenDef("guest", "entry", "متابعة كضيف", "Continue as guest") { _, _ -> Guest() })
    EM.reg(ScreenDef("goal", "entry", "الهدف اليومي", "Daily goal") { _, _ -> Goal() })
    EM.reg(ScreenDef("exam-date", "entry", "موعد الامتحان", "Exam date", stages = listOf("bac"), alt = "goal") { _, _ -> ExamDate() })
    EM.reg(ScreenDef("placement", "entry", "تحديد المستوى", "Placement", states = listOf("default", "success")) { _, c -> Placement(c) })
    EM.reg(ScreenDef("ready", "entry", "كل شيء جاهز", "All set") { _, _ -> Ready() })
    EM.reg(ScreenDef("legacy-import", "entry", "استيراد نسخة قديمة", "Import an old backup", states = listOf("default", "error"), ownError = true) { p, c -> LegacyImport(p, c) })
    EM.reg(ScreenDef("migrating", "entry", "نقل البيانات", "Migrating data", modal = true, states = listOf("default", "success", "error"), ownError = true) { _, c -> Migrating(c) })
}

/* ═══════════ splash ═══════════ */

private class Piece(val n: String, val pos: String, val s: Int, val d: Int)

@Composable
private fun Splash() {
    val c = L3.c
    val bac = EM.isBac
    val ins = LocalInsets.current
    // a returning student (onboarding finished on this device) goes straight to Home
    val next = { if (EM.st.onboarded) EM.reset("home", anim = "tab") else EM.go("onboarding", replace = true, anim = "tab") }
    LaunchedEffect(Unit) {
        if (!EM.st.static) { delay(2600); if (EM.cur().id == "splash") next() }
    }
    // two pieces orbit the mark, two float beside the student on the horizon; BAC: three calm pieces
    val orbit = if (bac) listOf(Piece("function", "top:-34px;left:-104px", 80, 300), Piece("integral", "top:-22px;right:-100px", 72, 420))
    else listOf(Piece("fractions", "top:-36px;left:-106px", 84, 280), Piece("geoset", "top:-26px;right:-106px", 82, 380))
    val side = if (bac) listOf(Piece("derivative", "top:6%;right:7%", 64, 560))
    else listOf(Piece("calculator", "top:22%;left:7%", 70, 480), Piece("star", "top:14%;right:9%", 56, 600))
    @Composable fun pop(pc: Piece) = Box(Modifier.enter(delay = pc.d, dur = if (bac) 900 else 600, easing = if (bac) Mo.dec else Mo.spring2, s0 = .55f, dy = 10.dp)) {
        IllS(pc.n, pc.s.dp, dy = 10.dp, blur = 14.dp, a = .16f)
    }
    BoxWithConstraints(
        Modifier.fillMaxSize().clipToBounds().background(c.pri)
            .clickable(remember { MutableInteractionSource() }, null, onClickLabel = t("ابدأ", "Start")) { next() },
    ) {
        val H = maxHeight; val W = maxWidth
        // ::before: the identity pattern, masked away around the mark
        Canvas(Modifier.fillMaxSize().enter(dur = 1200, easing = Mo.dec).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
            val o = 40.dp.toPx()
            val area = Size(size.width + 2 * o, size.height + 2 * o)
            translate(-o, -o) {
                pattern(Color.White, 64.dp.toPx(), .1f, area = area)
                val ctr = Offset(area.width * .5f, area.height * .3f)
                val r = maxOf(hypot(ctr.x, ctr.y), hypot(area.width - ctr.x, ctr.y), hypot(ctr.x, area.height - ctr.y), hypot(area.width - ctr.x, area.height - ctr.y))
                drawRect(
                    Brush.radialGradient(0f to Color.Transparent, .18f to Color.Transparent, .62f to Color.Black, 1f to Color.Black, center = ctr, radius = r),
                    size = area, blendMode = BlendMode.DstIn,
                )
            }
        }
        // ::after: the soft light behind the mark
        Canvas(Modifier.fillMaxSize()) {
            val g = mix(c.onPri, .16f)
            ellipseRadial(size.width * .5f, size.height * .27f, size.width * .55f, size.height * .32f, 0f to g, .72f to g.copy(alpha = 0f), 1f to g.copy(alpha = 0f))
        }
        // the horizon: a wide hill with two soft rings, the pieces, the student rising
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(H * .46f)) {
            Canvas(Modifier.matchParentSize().enter(delay = 250, dur = 900, easing = Mo.dec)) {
                val hh = size.height; val ww = size.width
                val bottom = hh + .62f * hh
                val ell = Rect(-.3f * ww, bottom - 1.18f * hh, 1.3f * ww, bottom)
                val path = Path().apply { addOval(ell) }
                clipPath(path, ClipOp.Difference) {
                    val r56 = ell.inflate(56.dp.toPx()); val r26 = ell.inflate(26.dp.toPx())
                    drawOval(mix(c.onPri, .03f), r56.topLeft, r56.size)
                    drawOval(mix(c.onPri, .05f), r26.topLeft, r26.size)
                }
                drawOval(mix(c.onPri, .13f), ell.topLeft, ell.size)
            }
            AbsLayer(side.map { it.pos }, Modifier.matchParentSize()) { side.forEach { pop(it) } }
            val who = min(290.dp, W * .74f)
            Box(Modifier.align(Alignment.BottomCenter).width(who).enter(delay = 420, dur = 800, easing = Mo.dec, dyFrac = .34f)) {
                Char(mine(), if (bac) "idle" else "welcome", who)
            }
        }
        Column(Modifier.fillMaxWidth().padding(top = ins.top + max(40.dp, H * .14f)), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(96.dp)) {
                Canvas(Modifier.align(Alignment.Center).requiredSize(136.dp).enter(delay = 120, dur = 900, easing = Mo.dec, s0 = .4f)) {
                    val r = size.width / 2
                    drawCircle(mix(c.onPri, .07f), r + 8.dp.toPx(), style = androidx.compose.ui.graphics.drawscope.Stroke(16.dp.toPx()))
                    drawCircle(mix(c.onPri, .3f), r - .75.dp.toPx(), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                }
                Brand(96.dp, anim = true, fill = c.onPri, dot = c.pri, shadow = true)
                AbsLayer(orbit.map { it.pos }, Modifier.matchParentSize()) { orbit.forEach { pop(it) } }
            }
            val fade = Modifier
            BasicText(
                buildAnnotatedString { append("EN"); withStyle(SpanStyle(color = c.onPri.copy(alpha = .55f))) { append(".") }; append("MATH") },
                fade.padding(top = 32.dp).lineBox(32f).enter(delay = 450, dur = 480, easing = Mo.dec, dy = 10.dp),
                style = ts(32f, 600, 1f, L3.f.latin).copy(letterSpacing = .04.em, color = c.onPri),
            )
            Tx(
                t("رياضيات تفهمها، خطوة بخطوة", "Maths you understand, step by step"),
                Modifier.padding(top = 8.dp).enter(delay = 580, dur = 480, easing = Mo.dec, dy = 10.dp),
                style = ts(14f), color = c.onPri.copy(alpha = .86f), align = TextAlign.Center,
            )
            Column(
                Modifier.padding(top = 20.dp).enter(delay = 720, dur = 480, easing = Mo.dec, dy = 10.dp).graphicsLayer { alpha = .8f },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Loader(c.onPri)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Ic("offline", size = 16.dp, color = c.onPri)
                    Tx(t("يعمل دون إنترنت", "Works offline"), style = ts(12f), color = c.onPri)
                }
            }
        }
    }
}

/** .en-splash .ld: a 64×3 track with a 40% slider running across (reversed in RTL) */
@Composable
private fun Loader(ink: Color) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val inf = rememberInfiniteTransition(label = "ld")
    val v = inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1100, easing = LinearEasing)), label = "ldv")
    Box(Modifier.size(64.dp, 3.dp).clip(RoundedCornerShape(2.dp)).background(mix(ink, .22f))) {
        Box(
            Modifier.fillMaxHeight().width(25.6.dp).graphicsLayer {
                // static: the slider rests at its own place (the reference frame)
                if (!Mo.still) {
                    val e = Mo.std.transform(if (rtl) 1f - v.value else v.value)
                    translationX = (-1.2f + 3.8f * e) * size.width
                }
            }.clip(RoundedCornerShape(2.dp)).background(ink),
        )
    }
}

/* ═══════════ onboarding (3 pages, each a scene) ═══════════ */

@Composable
private fun PickCell(ok: Boolean, tex: String) {
    val c = L3.c
    val sh = RoundedCornerShape(10.dp)
    Box(
        Modifier.heightIn(min = 40.dp).widthIn(min = 44.dp).clip(sh).background(if (ok) c.okCont else c.surface)
            .border(if (ok) 2.5.dp else 1.5.dp, if (ok) c.ok else c.line2, sh).padding(horizontal = 7.5.dp, vertical = 3.5.dp),
        contentAlignment = Alignment.Center,
    ) { M(tex, size = L3.t.sz(14.08f)) }
}

@Composable
private fun MTag(cls: String, icon: String, tex: String) {
    val c = L3.c
    val (bg, fg) = if (cls == "ok") c.okCont to c.onOkCont else c.badCont to c.onBadCont
    Row(
        Modifier.heightIn(min = 24.dp).clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Ic(icon, size = 14.dp, color = fg, sw = 2.2f)
        M(tex, size = L3.t.sz(13.6f))
    }
}

@Composable
private fun Micro3(s: String) = Tx(s, style = L3.t.micro, color = L3.c.ink3)

@Composable
private fun ObScene(i: Int) {
    val c = L3.c
    val calm = EM.isBac
    when (i) {
        0 -> Scene(c.pri, calm, mine(), "study", fx = listOf(
            Fx("top:4px;left:-6px", fl = true) {
                EnCard {
                    Micro3(t("جرّب أولًا", "Try first"))
                    M("\\frac{6}{8}=\\,?", size = L3.t.sz(17.6f))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { PickCell(false, "\\frac{6}{4}"); PickCell(true, "\\frac{3}{4}") }
                }
            },
            Fx("top:-4px;right:2px") { Ill("lightbulb", 66.dp) },
            Fx("bottom:30px;right:-4px", fl = true) { EnChip(ok = true) { Ic("check", size = 16.dp); Tx(EM.sgn(5, " XP"), style = LocalTs.current.copy(textDirection = TextDirection.Ltr)) } },
        ))
        1 -> Scene(c.acc, calm, mine(), "retry", cw = .8f, charEnter = false, fx = listOf(
            Fx("top:-12px;right:-8px") {
                EnCard(rot = 5f) {
                    Micro3(t("أمس", "Yesterday"))
                    M("\\frac{2}{3}+\\frac{1}{4}", size = L3.t.sz(17.6f))
                    MTag("bad", "close", "\\frac{3}{7}")
                }
            },
            Fx("bottom:8px;left:-8px", fl = true) {
                EnCard {
                    Micro3(t("اليوم · صيغة جديدة", "Today · new variant"))
                    M("\\frac{1}{2}+\\frac{1}{3}", size = L3.t.sz(17.6f))
                    MTag("ok", "check", "\\frac{5}{6}")
                }
            },
        ))
        else -> Scene(c.hint, calm, mine(), "rest", charEnter = false, fx = listOf(
            Fx("top:2px;left:-2px") { Ill("cloud-off", 68.dp) },
            Fx("top:10px;right:0") { Ill("shield", 60.dp) },
            Fx("bottom:44px;left:-10px", fl = true) { EnChip { Ic("book", size = 16.dp, color = c.pri); Tx(t("الدروس", "Lessons")) } },
            Fx("bottom:10px;right:-10px", fl = true) { EnChip { Ic("shieldcheck", size = 16.dp, color = c.ok); Tx(t("على جهازك", "On device")) } },
        ))
    }
}

private val OB_T = listOf("تعلّم بالفعل" to "Learn by doing", "أخطاؤك مجانية" to "Mistakes are free", "يعمل دون إنترنت" to "Works offline")
private val OB_B = listOf(
    "كل فكرة تبدأ بسؤال تجرّبه بنفسك، ثم يأتي الشرح. دقائق قليلة في اليوم تكفي." to "Every idea starts with a question you try yourself, then comes the explanation. A few minutes a day is enough.",
    "لا قلوب ولا عقوبات. الخطأ يعود إليك بصيغة جديدة حتى تُتقنه، والتلميحات لا تكلّف شيئًا." to "No hearts, no penalties. A mistake comes back as a new variant until you master it, and hints never cost anything.",
    "كل الدروس والتمارين على جهازك. لا حسابات ولا إعلانات، وبياناتك لا تغادر هاتفك." to "Every lesson and exercise lives on your phone. No accounts, no ads, and your data never leaves the device.",
)

@Composable
internal fun Dots(n: Int, on: Int, modifier: Modifier = Modifier) {
    val c = L3.c
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(n) { k ->
            val w by animateDpAsState(if (k == on) 24.dp else 8.dp, tween(Mo.md, easing = Mo.std), label = "dw")
            val col by animateColorAsState(if (k == on) c.pri else c.line2, tween(Mo.md, easing = Mo.std), label = "dc")
            Box(Modifier.size(w, 8.dp).clip(RoundedCornerShape(4.dp)).background(col))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Onboarding() {
    val c = L3.c
    val ins = LocalInsets.current
    val pager = rememberPagerState { 3 }
    val scope = rememberCoroutineScope()
    LaunchedEffect(pager) { snapshotFlow { pager.currentPage }.collect { E.ob = it } }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            // the next page is composed ahead, so its student is drawn before the swipe brings it in
            HorizontalPager(pager, Modifier.weight(1f).fillMaxWidth(), beyondViewportPageCount = 1) { i ->
                Column(
                    Modifier.fillMaxSize().clipToBounds().padding(top = ins.top + 40.dp, start = 24.dp, end = 24.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    ObScene(i)
                    Tx(EM.T(OB_T[i]), Modifier.padding(top = 20.dp), style = ts(24f, 600, 1.25f, L3.f.display).copy(lineBreak = LineBreak.Heading), color = c.ink, align = TextAlign.Center)
                    Tx(EM.T(OB_B[i]), Modifier.widthIn(max = ch(30f, 16f)), style = ts(16f, 400, 1.65f).copy(lineBreak = LineBreak.Paragraph), color = c.ink2, align = TextAlign.Center)
                }
            }
            Foot {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Dots(3, pager.currentPage, Modifier.weight(1f))
                    Btn(if (pager.currentPage >= 2) t("لنبدأ", "Let's start") else t("التالي", "Next"), iconEnd = "chevF", size = "lg") {
                        if (E.ob >= 2) EM.go("stage")
                        else scope.launch { if (EM.st.static || EM.st.motion == "reduced") pager.scrollToPage(E.ob + 1) else pager.animateScrollToPage(E.ob + 1) }
                    }
                }
            }
        }
        Box(
            Modifier.align(Alignment.TopEnd).padding(top = ins.top + 4.dp, end = 8.dp).heightIn(min = 48.dp).press { EM.go("stage") }.padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) { Tx(t("تخطَّ", "Skip"), style = ts(14f, 600), color = c.pri) }
    }
}

/* ═══════════ stage choice: each card is its own identity, with its two students ═══════════ */

@Composable
private fun Duo(st: String, on: Boolean, modifier: Modifier = Modifier) {
    val cs = cast(st)
    val m = if (st == "g9") (if (on) listOf("cheer", "welcome") else listOf("idle", "idle")) else (if (on) listOf("welcome", "study") else listOf("idle", "study"))
    Box(modifier.size(230.dp, 128.dp).popOn(on)) {
        Char(cs[0], m[0], 128.dp, modifier = Modifier.align(Alignment.TopStart), anim = on)
        Char(cs[1], m[1], 128.dp, modifier = Modifier.align(Alignment.TopEnd), anim = on)
    }
}

@Composable
private fun StageCard(st: String, modifier: Modifier) {
    val on = EM.st.stage == st
    val g9 = st == "g9"
    StageTheme(st) {
        val c = L3.c
        val sh = RoundedCornerShape(24.dp)
        val bd by animateColorAsState(if (on) c.pri else c.line, tween(Mo.md), label = "scb")
        val dark = EM.st.theme == "dark"
        Box(
            modifier.fillMaxWidth().press(scale = .985f) {
                if (EM.st.stage != st) { E.draft = null; EM.st.stage = st; EM.buzz(8) }
            }.then(
                if (on) Modifier.dropShadow(sh, Shadow(radius = 0.dp, spread = 4.dp, color = mix(c.pri, .2f))).elev(2, sh, c)
                else Modifier.elev(1, sh, c).hl(sh, c),
            ).clip(sh).background(c.surface).border(1.5.dp, bd, sh),
        ) {
            Column(Modifier.padding(1.5.dp)) {
                Box(
                    Modifier.fillMaxWidth().height(150.dp).clipToBounds().drawBehind {
                        val (a, b) = if (g9) mix(c.pri, .26f, c.surface) to mix(c.acc, .18f, c.surface) else mix(c.pri, .2f, c.surface) to mix(c.pri, .06f, c.surface)
                        drawRect(cssLinear(if (g9) 155f else 170f, size, 0f to a, 1f to b))
                        pattern(if (dark) Color.White else Color.Black, 56.dp.toPx(), .04f)
                        val ew = 320.dp.toPx(); val eh = 150.dp.toPx()
                        drawOval(mix(c.pri, .14f), Offset(size.width / 2 - ew / 2, size.height + 78.dp.toPx() - eh), Size(ew, eh))
                    },
                ) {
                    Duo(st, on, Modifier.align(Alignment.BottomCenter))
                    if (g9) AbsLayer(listOf("top:12px;inset-inline-start:12px", "top:70px;inset-inline-end:6px"), Modifier.matchParentSize()) {
                        Ill("star", 40.dp); Ill("gamepad", 46.dp)
                    } else AbsLayer(listOf("top:12px;inset-inline-start:12px", "top:56px;inset-inline-start:10px"), Modifier.matchParentSize()) {
                        Row(
                            Modifier.elev(1, CircleShape, c).hl(CircleShape, c).clip(CircleShape).background(mix(c.surface, .82f)).padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Tx("163", Modifier.alignByBaseline(), style = ts(16f, 700, 1f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.pri)
                            Tx(t("يومًا للامتحان", "days to the exam"), Modifier.alignByBaseline(), style = ts(12f, 600), color = c.ink2)
                        }
                        Ill("calendar", 44.dp)
                    }
                }
                Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 20.dp)) {
                    Tx(if (g9) t("التاسع", "Grade 9") else t("البكالوريا", "Baccalaureate"), style = ts(22f, 600, 1.2f, L3.f.display), color = c.pri)
                    Tx(if (g9) t("شهادة التعليم الأساسي", "Basic education certificate") else t("الفرع العلمي", "Scientific stream"), Modifier.padding(top = 2.dp), style = ts(13f), color = c.ink2)
                    val feats = if (g9) listOf("flame" to t("مسار يومي", "Daily path"), "game" to t("ألعاب", "Games"), "spark" to t("رفيق يشجعك", "A cheering companion"))
                    else listOf("calendar" to t("خطة للامتحان", "Exam plan"), "timer" to t("امتحانات تجريبية", "Mock exams"), "trendup" to t("الجاهزية", "Readiness"))
                    FlowRow(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        feats.forEach { (i, l) -> Tag(l, "line", i) }
                    }
                }
            }
            Tick(on, 30.dp, 18.dp, Modifier.align(Alignment.TopEnd).padding(top = 13.5.dp, end = 13.5.dp), glow = true)
        }
    }
}

@Composable
private fun StageScr() {
    Page("", foot = { Btn(t("متابعة", "Continue"), block = true, size = "lg") { EM.go("profile-new") } }) {
        // the same step bar as the steps after it (it was a text overline here only)
        StepsBar(1, flowN())
        Head(null, t("في أي صف تدرس؟", "Which year are you in?"), t("نجهّز المنهج والخطة والشكل على مقاسك. يمكنك التغيير لاحقًا من الإعدادات.", "We tailor the curriculum, plan and look to you. You can change it later in Settings."))
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            StageCard("g9", Modifier.stg(0))
            StageCard("bac", Modifier.stg(1))
        }
    }
}

/* ═══════════ new profile: name + character ═══════════ */

private val NAME_RE = Regex("^[\\p{L}\\s]{2,20}$")

@Composable
private fun ChCard(k: String, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = L3.c
    val sh = RoundedCornerShape(24.dp)
    val info = Chars.all[k]
    val bd by animateColorAsState(if (on) c.pri else c.line, tween(Mo.sm), label = "chb")
    val lift by animateDpAsState(if (on) (-2).dp else 0.dp, tween(Mo.md, easing = Mo.spring2), label = "chl")
    Box(
        modifier.graphicsLayer { translationY = lift.toPx() }.press(scale = .97f, onClick = onClick)
            .then(if (on) Modifier.dropShadow(sh, Shadow(radius = 0.dp, spread = 3.dp, color = mix(c.pri, .22f))).elev(2, sh, c) else Modifier.elev(1, sh, c).hl(sh, c))
            .clip(sh).background(c.surface).border(1.5.dp, bd, sh),
    ) {
        Column(Modifier.fillMaxWidth().padding(1.5.dp).padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Box(
                Modifier.padding(bottom = 8.dp).fillMaxWidth().height(158.dp).clipToBounds().drawBehind {
                    val a = mix(c.pri, if (on) .3f else .14f, c.surface); val b = mix(c.pri, if (on) .12f else .05f, c.surface)
                    drawRect(b)
                    ellipseRadial(size.width / 2, size.height * .08f, size.width * 1.1f, size.height * .9f, 0f to a, 1f to b)
                    val ew = 170.dp.toPx(); val eh = 90.dp.toPx()
                    drawOval(mix(c.pri, .12f), Offset(size.width / 2 - ew / 2, size.height + 48.dp.toPx() - eh), Size(ew, eh))
                },
            ) {
                Box(Modifier.align(Alignment.BottomCenter).popOn(on)) { Char(k, if (on) "welcome" else "idle", 150.dp, anim = on) }
            }
            Tx(EM.t(info?.ar ?: "", info?.en), style = ts(17f, 600, 1.3f, L3.f.display), color = c.ink)
            Tx(EM.t(info?.dAr ?: "", info?.dEn), Modifier.padding(horizontal = 8.dp), style = ts(12f, 400, 1.4f), color = c.ink2, align = TextAlign.Center)
        }
        Tick(on, 26.dp, 16.dp, Modifier.align(Alignment.TopEnd).padding(top = 11.5.dp, end = 11.5.dp))
    }
}

@Composable
private fun ProfileNew(ctx: Ctx) {
    val c = L3.c
    val d = draft()
    val bad0 = ctx.state == "invalid-name"
    var text by remember { mutableStateOf(if (bad0) "@@" else d.name) }
    var err by remember { mutableStateOf(bad0) }
    fun save() {
        d.name = text.trim()
        if (!NAME_RE.matches(d.name)) { err = true; return }
        EM.st.avatar[EM.st.stage] = d.char
        EM.go(if (EM.isBac) "exam-date" else "goal")
    }
    Page("", foot = { Btn(t("متابعة", "Continue"), block = true, size = "lg") { save() } }) {
        StepsBar(2, flowN())
        Head(null, t("لنتعارف", "Let's meet"), t("اسمك يظهر داخل التطبيق فقط. لا حساب ولا كلمة مرور.", "Your name shows inside the app only. No account, no password."))
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Field(
                text, { v -> val s = v.take(20); text = s; d.name = s; err = false },
                label = t("ماذا نناديك؟", "What should we call you?"),
                placeholder = t("اكتب اسمك", "Your name"),
                help = if (err) t("اكتب اسمًا من حرفين إلى 20 حرفًا، بلا رموز أو أرقام.", "Use 2–20 letters, no symbols or digits.") else t("يمكنك تغييره متى شئت.", "You can change it any time."),
                err = err,
            )
            Column {
                OverlineIn(t("اختر شخصيتك", "Choose your character"))
                Row(Modifier.padding(top = 12.dp).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    cast(EM.st.stage).forEach { k -> ChCard(k, d.char == k, Modifier.weight(1f).fillMaxHeight()) { d.char = k; EM.buzz(6) } }
                }
                Tx(t("ترافقك في الدروس وتتغير حالتها مع تقدّمك. تغيّرها متى شئت من «أنا».", "It joins you in lessons and reacts as you progress. Change it any time in Me."), Modifier.padding(top = 12.dp), style = L3.t.micro, color = c.ink3)
            }
        }
        if (EM.progress != null) Box(Modifier.padding(top = 16.dp)) {
            LiList {
                Li(t("عيد ميلادك", "Your birthday"), sub = EM.birth?.let { (m, d) -> "$d ${EM.t(MONTHS_AR[m - 1], MONTHS_EN[m - 1])}" } ?: t("اختياري، لنهنئك في يومك", "Optional, so we can greet you"), icon = "calendar") { EM.go("birth") }
            }
        }
    }
}

/** an .overline inline in a block: the line box is the parent's (16 × 1.55) */
@Composable
internal fun OverlineIn(s: String, modifier: Modifier = Modifier) {
    Box(modifier.heightIn(min = (24.8f * EM.st.fs).dp), contentAlignment = Alignment.CenterStart) {
        Tx(if (EM.st.lang == "en") s.uppercase() else s, Modifier.padding(top = 2.dp), style = L3.t.overline, color = L3.c.ink3)
    }
}

/* ═══════════ profile pick (shared device) ═══════════ */

private class Prof(val name: Pair<String, String>, val stage: String, val other: Boolean, val sub: Pair<String, String>)

private val PROFILES = listOf(
    Prof("نور" to "Nour", "g9", false, "التاسع · 5 أيام متتالية" to "Grade 9 · 5-day streak"),
    Prof("سامي" to "Sami", "bac", false, "البكالوريا · 163 يومًا للامتحان" to "Baccalaureate · 163 days to the exam"),
    Prof("ليان" to "Layan", "g9", true, "التاسع · آخر دراسة قبل أسبوع" to "Grade 9 · last studied a week ago"),
)

/* each profile shows the character its student picked: Nour and Sami follow the saved choice, Layan the other G9 character */
private fun pchar(pr: Prof): String {
    val m = EM.st.avatar[pr.stage] ?: defChar(pr.stage)
    return if (pr.other) cast(pr.stage).firstOrNull { it != m } ?: m else m
}

@Composable
private fun ProfTile(pr: Prof, modifier: Modifier) {
    StageTheme(pr.stage) {
        val c = L3.c
        val sh = RoundedCornerShape(24.dp)
        Column(
            modifier.press(scale = .97f) {
                EM.st.avatar[pr.stage] = pchar(pr); EM.st.stage = pr.stage; finishEntry("up", name = null)
            }.elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(1.dp).padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Box(
                Modifier.padding(bottom = 8.dp).fillMaxWidth().height(112.dp).clip(RoundedCornerShape(18.dp)).drawBehind {
                    val a = mix(c.pri, .26f, c.surface); val b = mix(c.pri, .09f, c.surface)
                    drawRect(b)
                    ellipseRadial(size.width / 2, size.height * .06f, size.width * 1.1f, size.height * .95f, 0f to a, 1f to b)
                },
            ) {
                Char(pchar(pr), "idle", 116.dp, modifier = Modifier.align(Alignment.BottomCenter), anim = false)
                Tag(if (pr.stage == "bac") t("بكالوريا", "BAC") else t("تاسع", "G9"), "pri", modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
            }
            Tx(EM.T(pr.name), style = ts(16f, 600, 1.3f, L3.f.display), color = c.ink)
            Tx(EM.T(pr.sub), style = ts(12f, 400, 1.4f), color = c.ink2, align = TextAlign.Center)
        }
    }
}

@Composable
private fun AddTile(modifier: Modifier) {
    val c = L3.c
    Column(
        modifier.press(scale = .97f) { EM.go("stage") }.dashed(1.5.dp, c.line2, 24.dp, 6.dp, 4.dp).padding(1.5.dp).padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Box(Modifier.padding(bottom = 8.dp).fillMaxWidth().height(112.dp).clip(RoundedCornerShape(18.dp)).background(c.surface2), contentAlignment = Alignment.Center) {
            Box(Modifier.size(52.dp).elev(1, CircleShape, c).hl(CircleShape, c).clip(CircleShape).background(c.surface), contentAlignment = Alignment.Center) {
                Ic("userplus", size = 24.dp, color = c.pri)
            }
        }
        Tx(t("ملف جديد", "New profile"), style = ts(16f, 600, 1.3f, L3.f.display), color = c.ink)
        Tx(t("لأخ أو أخت على الجهاز نفسه", "For a sibling on the same phone"), style = ts(12f, 400, 1.4f), color = c.ink2, align = TextAlign.Center)
    }
}

@Composable
private fun ProfilePick() {
    val c = L3.c
    Page(noTop = true) {
        Box(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 4.dp), contentAlignment = Alignment.Center) { Brand(52.dp, fill = c.pri) }
        Head(null, t("من يدرس الآن؟", "Who's studying?"), t("الملفات محفوظة على هذا الجهاز فقط، ولكلٍّ تقدّمه وخطته.", "Profiles live on this device only, each with its own progress and plan."))
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfTile(PROFILES[0], Modifier.weight(1f).fillMaxHeight().stg(0))
                ProfTile(PROFILES[1], Modifier.weight(1f).fillMaxHeight().stg(1))
            }
            Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProfTile(PROFILES[2], Modifier.weight(1f).fillMaxHeight().stg(2))
                AddTile(Modifier.weight(1f).fillMaxHeight().stg(3))
            }
        }
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) { Btn(t("تابع دون ملف", "Continue without a profile"), kind = "txt", block = true) { EM.go("guest") } }
    }
}

/* ═══════════ guest ═══════════ */

@Composable
private fun Guest() {
    val c = L3.c
    val pts = listOf(
        "shieldcheck" to t("تقدّمك يُحفظ على هذا الجهاز كأي ملف آخر.", "Your progress is saved on this device like any profile."),
        "userplus" to t("أنشئ ملفًا لاحقًا بضغطة، ويُنقل إليه كل ما أنجزته.", "Create a profile later in one tap; everything you did moves with you."),
        "offline" to t("لا شيء يُرسل إلى الإنترنت، لا الآن ولا لاحقًا.", "Nothing is sent online, now or later."),
    )
    Page("", foot = {
        Btn(t("ابدأ كضيف", "Start as guest"), block = true, size = "lg") { EM.go("goal") }
        Btn(t("أنشئ ملفًا بدلًا من ذلك", "Create a profile instead"), kind = "txt", block = true) { EM.go("profile-new") }
    }) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Scene(c.pri, EM.isBac, mine(), "welcome", h = 220.dp, fx = listOf(
                Fx("top:8px;left:4px") { Ill("shield", 58.dp) },
                Fx("top:70px;left:-4px") { Ill("sparkle", 34.dp) },
            ))
        }
        Head(null, t("ابدأ دون ملف", "Start without a profile"), t("جرّب التطبيق مباشرة، ثم قرّر.", "Try the app right away, decide later."))
        LiList { pts.forEachIndexed { i, (ic, s) -> Li(s, Modifier.stg(i), icon = ic, chev = false) } }
    }
}

/* ═══════════ daily goal ═══════════ */

private class GOpt(val v: Int, val a: Pair<String, String>, val b: Pair<String, String>)

@Composable
private fun Goal() {
    val c = L3.c
    val bac = EM.isBac
    val cur = E.goal[EM.st.stage]
    val opts = if (bac) listOf(
        GOpt(5, "مراجعة سريعة" to "Quick review", "بطاقات المراجعة المستحقة" to "Due review cards"),
        GOpt(10, "محطة ومراجعة" to "A station and review", "للأيام المزدحمة" to "For busy days"),
        GOpt(15, "منتظم" to "Steady", "محطتان تقريبًا" to "About two stations"),
        GOpt(25, "جلسة تركيز كاملة" to "One full focus session", "الأنسب لخطة الامتحان" to "Best for the exam plan"),
    ) else listOf(
        GOpt(5, "محطة واحدة" to "One station", "خفيف" to "Light"),
        GOpt(10, "محطتان" to "Two stations", "الأكثر اختيارًا" to "Most chosen"),
        GOpt(15, "3 محطات" to "3 stations", "جاد" to "Serious"),
        GOpt(25, "5 محطات" to "5 stations", "مكثف" to "Intense"),
    )
    Page("", foot = { Btn(t("متابعة", "Continue"), block = true, size = "lg") { EM.go("placement") } }) {
        StepsBar(if (bac) 4 else 3, flowN())
        Head(
            null,
            if (bac) t("كم دقيقة تدرس يوميًا؟", "How many minutes a day?") else t("كم محطة في اليوم؟", "How many stations a day?"),
            if (bac) t("هدف صغير ثابت أفضل من جلسة طويلة متقطعة. تُبنى خطتك حتى الامتحان على هذا الرقم.", "A small steady goal beats long irregular sessions. Your plan to the exam is built on it.")
            else t("اختر ما يناسبك. السلسلة تُحسب لأي يوم تنجز فيه هدفك.", "Pick what suits you. Your streak counts any day you meet it."),
        ) { Ill(if (bac) "timer" else "target", 84.dp) }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            opts.forEachIndexed { i, o ->
                EnOpt(o.v == cur, EM.T(o.a), EM.T(o.b), Modifier.stg(i), lead = { on -> OVal("${o.v}", t("دقيقة", "min"), on) }) { E.goal[EM.st.stage] = o.v }
            }
        }
        LiList {
            Li(
                t("تذكير يومي", "Daily reminder"),
                sub = if (E.remind) t("كل يوم الساعة", "Every day at") + " `${EM.st.reminder}`" else t("متوقف", "Off"),
                lead = { Ic("bell", size = 24.dp, color = c.pri) }, chev = false,
                end = { Switch(E.remind, label = t("تذكير يومي", "Daily reminder")) { E.remind = !E.remind } },
            )
            Li(t("لماذا نطلب إذن الإشعارات؟", "Why do we ask for notifications?"), icon = "info", sm = true, tile = "mute") { EM.go("sys-notify") }
        }
    }
}

/* ═══════════ exam date (BAC) ═══════════ */

@Composable
private fun ExamDate() {
    val c = L3.c
    val m = E.exM
    val unknown = E.exUnknown
    val first = (utcDay(2027, m, 1) + 1) % 7
    val nd = daysIn(2027, m)
    val wd = if (EM.st.lang == "ar") listOf("س", "ح", "ن", "ث", "ر", "خ", "ج") else listOf("Sa", "Su", "Mo", "Tu", "We", "Th", "Fr")
    val days = daysTo(m, E.exD)
    Page("", foot = { Btn(t("متابعة", "Continue"), block = true, size = "lg") { EM.go("goal") } }) {
        StepsBar(3, 5)
        Head(null, t("متى امتحانك؟", "When is your exam?"), t("نرتّب خطتك بالعكس من هذا اليوم: ما يجب إنهاؤه كل أسبوع حتى الامتحان.", "We plan backwards from this day: what to finish each week until the exam."))
        // the countdown card
        val sh = RoundedCornerShape(24.dp)
        Row(
            Modifier.padding(horizontal = 20.dp).fillMaxWidth()
                .dropShadow(sh, Shadow(radius = 30.dp, spread = (-18).dp, offset = DpOffset(0.dp, 14.dp), color = mix(c.pri, .8f)))
                .clip(sh).drawBehind {
                    drawRect(cssLinear(150f, size, 0f to c.pri, 1f to c.pri2))
                    pattern(Color.White, 56.dp.toPx(), .1f)
                }.padding(top = 16.dp, bottom = 16.dp).absPad(left = 20.dp, right = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            run {
                Tx(if (unknown) "≈ 160" else "$days", style = ts(44f, 600, 1f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = c.onPri)
                Column(Modifier.weight(1f)) {
                    Tx(t("يومًا متبقيًا", "days left"), style = ts(16f, 700), color = c.onPri)
                    Tx(
                        if (unknown) t("تقدير من موعد العام الماضي، غيّره حين يُعلَن", "Estimated from last year's date; change it once announced") else examLabel(),
                        Modifier.padding(top = 4.dp), style = ts(13f), color = c.onPri.copy(alpha = .82f),
                    )
                }
                Box(Modifier.shrink(top = 8.dp, bottom = 8.dp, right = 4.dp)) { Ill("calendar", 68.dp) }
            }
        }
        // the calendar
        val sh2 = RoundedCornerShape(16.dp)
        Column(
            Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp).fillMaxWidth().elev(1, sh2, c).hl(sh2, c).clip(sh2).background(c.surface).border(1.dp, c.line, sh2).padding(13.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                com.ahmadmol.enmath.l3.ui.IBtn("chevB", label = t("الشهر السابق", "Previous month")) { if (m > 3) monthBy(-1) }
                Tx(
                    (if (EM.st.lang == "ar") MONTHS_AR else MONTHS_EN)[m] + " `2027`", Modifier.weight(1f),
                    style = ts(16f, 600, 1.55f, L3.f.display), color = c.ink, align = TextAlign.Center,
                )
                com.ahmadmol.enmath.l3.ui.IBtn("chevF", label = t("الشهر التالي", "Next month")) { if (m < 6) monthBy(1) }
            }
            val cells = List(first) { 0 } + List(nd) { it + 1 }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    wd.forEach { x -> Tx(x, Modifier.weight(1f).padding(vertical = 4.dp), style = ts(11f, 600), color = c.ink3, align = TextAlign.Center) }
                }
                cells.chunked(7).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (k in 0 until 7) {
                            val d = row.getOrNull(k) ?: 0
                            if (d == 0) Box(Modifier.weight(1f).height(40.dp))
                            else {
                                val sel = !unknown && d == E.exD
                                val fri = (first + d - 1) % 7 == 6
                                Box(
                                    Modifier.weight(1f).height(40.dp).popOn(sel, 400)
                                        .then(if (sel) Modifier.dropShadow(RoundedCornerShape(12.dp), Shadow(radius = 12.dp, spread = (-6).dp, offset = DpOffset(0.dp, 6.dp), color = mix(c.pri, .8f))) else Modifier)
                                        .clip(RoundedCornerShape(12.dp)).background(if (sel) c.pri else Color.Transparent)
                                        .clickable(remember { MutableInteractionSource() }, null) { E.exD = d; E.exUnknown = false },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Tx("$d", style = ts(14f, if (sel) 700 else 500, 1.55f, L3.f.latin).copy(fontFeatureSettings = "tnum"), color = if (sel) c.onPri else if (fri) c.ink3 else c.ink)
                                }
                            }
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
            EnOpt(
                unknown, t("لا أعرف الموعد بعد", "I don't know the date yet"), t("نستخدم تقديرًا ونذكّرك بتحديثه", "We'll use an estimate and remind you to update it"),
                lead = { com.ahmadmol.enmath.l3.ui.ITile("help", tone = "mute", size = "sm", iconSize = 20.dp) },
            ) {
                E.exUnknown = !E.exUnknown
                if (E.exUnknown) { E.exM = 4; E.exD = 17 }
            }
        }
    }
}

private fun monthBy(d: Int) {
    E.exM = (E.exM + d).coerceIn(3, 6)
    E.exD = minOf(E.exD, daysIn(2027, E.exM))
}

/** physical (left/right) padding, as CSS shorthand writes it */
internal fun Modifier.absPad(left: Dp = 0.dp, right: Dp = 0.dp): Modifier = this.absolutePadding(left = left, right = right)

/** negative margins (margin: -8px -4px -8px 0): the box takes less room than it draws */
internal fun Modifier.shrink(top: Dp = 0.dp, bottom: Dp = 0.dp, left: Dp = 0.dp, right: Dp = 0.dp): Modifier = this.layout { m, cs ->
    val pl = m.measure(cs.copy(minWidth = 0, minHeight = 0))
    val t = top.roundToPx(); val b = bottom.roundToPx(); val l = left.roundToPx(); val r = right.roundToPx()
    layout((pl.width - l - r).coerceAtLeast(0), (pl.height - t - b).coerceAtLeast(0)) { pl.place(-l, -t) }
}

