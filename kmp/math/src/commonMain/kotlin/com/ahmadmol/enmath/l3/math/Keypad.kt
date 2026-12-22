package com.ahmadmol.enmath.l3.math

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl

/* ═══════════ The structured field (EM.mfield) ═══════════ */

/** a structure node of the field: frac (a / b), sqrt, pow, par (a only) */
internal class MNode(val t: String) {
    val a = mutableListOf<Any>()
    val b = mutableListOf<Any>()
}

private class Cur(val arr: MutableList<Any>, var i: Int)
private class PathE(val arr: MutableList<Any>, val i: Int, val node: MNode)

internal val KEYMAP = mapOf(
    "÷" to ("\\div " to "/"), "×" to ("\\times " to "*"), "−" to ("-" to "-"), "+" to ("+" to "+"),
    "π" to ("\\pi " to "pi"), "∞" to ("\\infty " to "inf"), "→" to ("\\to " to "->"), "≤" to ("\\le " to "<="),
    "≥" to ("\\ge " to ">="), "≠" to ("\\ne " to "!="), "Δ" to ("\\Delta " to "D"),
)
private val KTEX = mapOf(
    "eˣ" to "e^{x}", "xⁿ" to "x^{n}", "|x|" to "|x|", "f′" to "f'", "uₙ" to "u_{n}", "lim" to "\\lim ", "ln" to "\\ln ",
    "sin" to "\\sin ", "cos" to "\\cos ", "tan" to "\\tan ", "∫" to "\\int ", "dx" to "\\,dx",
)
private val PULL = Regex("[0-9.x]")

/**
 * EM.mfield: the structured maths answer. Keys are the keypad's data-k / data-kp values: digits and symbols as they
 * are printed on the keys ("7", "÷", "sin", "eˣ" …) and the structure / navigation keys "frac" "pow" "sqrt" "par"
 * "√" "del" "left" "right" "ent". [tex] is the TeX for display, [lin] the linear form for [evalLin] / [equiv].
 * The field is Compose state: views and `empty` readers recompose after every change.
 */
class MField(val placeholder: String? = null) {
    private val root = mutableListOf<Any>()
    private var cur = Cur(root, 0)
    private val path = ArrayList<PathE>()
    internal val ver = mutableIntStateOf(0)
    private var markState by mutableStateOf<Boolean?>(null)
    /** bumps on every mark(false): restarts the shake */
    internal var shakes by mutableIntStateOf(0)

    /** o.onChange: after every key that changes the field */
    var onChange: ((MField) -> Unit)? = null
    /** o.onEnter: the ent key */
    var onEnter: ((MField) -> Unit)? = null

    private fun touch() = ver.intValue

    internal fun toTex(arr: List<Any>, withCaret: Boolean): String {
        val s = StringBuilder()
        fun caretHere(a: List<Any>, i: Int) = if (withCaret && cur.arr === a && cur.i == i) "\\caret " else ""
        arr.forEachIndexed { i, n ->
            s.append(caretHere(arr, i))
            if (n is String) s.append(KEYMAP[n]?.first ?: KTEX[n] ?: n)
            else if (n is MNode) when (n.t) {
                "frac" -> {
                    val a = toTex(n.a, withCaret).ifEmpty { if (withCaret && cur.arr === n.a) "" else "\\box" }
                    val b = toTex(n.b, withCaret).ifEmpty { if (withCaret && cur.arr === n.b) "" else "\\box" }
                    s.append("\\frac{").append(a).append("}{").append(b).append("}")
                }
                "sqrt" -> s.append("\\sqrt{").append(toTex(n.a, withCaret).ifEmpty { "\\box" }).append("}")
                "pow" -> s.append("^{").append(toTex(n.a, withCaret).ifEmpty { "\\box" }).append("}")
                "par" -> s.append("\\left(").append(toTex(n.a, withCaret).ifEmpty { "\\box" }).append("\\right)")
            }
        }
        s.append(caretHere(arr, arr.size))
        return s.toString()
    }

    private fun linOf(arr: List<Any>): String = arr.joinToString("") { n ->
        if (n is String) KEYMAP[n]?.second ?: n
        else (n as MNode).let {
            when (it.t) {
                "frac" -> "(${linOf(it.a)})/(${linOf(it.b)})"
                "sqrt" -> "sqrt(${linOf(it.a)})"
                "pow" -> "^(${linOf(it.a)})"
                else -> "(${linOf(it.a)})"
            }
        }
    }

    private fun render() {
        markState = null
        ver.intValue++
        onChange?.invoke(this)
    }

    private fun exit(): Boolean {
        val p = path.removeLastOrNull() ?: return false
        cur = Cur(p.arr, p.arr.indexOfFirst { it === p.node } + 1)
        return true
    }

    fun press(k: String) {
        when (k) {
            "frac" -> {
                val n = MNode("frac")
                // pull the previous number into the numerator
                while (cur.i > 0 && (cur.arr[cur.i - 1] as? String)?.let { PULL.containsMatchIn(it) } == true) {
                    n.a.add(0, cur.arr.removeAt(cur.i - 1)); cur.i--
                }
                cur.arr.add(cur.i, n); cur.i++
                path += PathE(cur.arr, cur.i, n)
                cur = if (n.a.isNotEmpty()) Cur(n.b, 0) else Cur(n.a, 0)
            }
            "sqrt", "pow", "par", "√" -> {
                val n = MNode(if (k == "√") "sqrt" else k)
                cur.arr.add(cur.i, n); cur.i++
                path += PathE(cur.arr, cur.i, n)
                cur = Cur(n.a, 0)
            }
            "del" -> {
                if (cur.i > 0) { cur.arr.removeAt(cur.i - 1); cur.i-- }
                else if (path.isNotEmpty()) {
                    val node = path.last().node
                    if (node.t == "frac" && cur.arr === node.b) cur = Cur(node.a, node.a.size) else exit()
                }
            }
            "right" -> {
                val p = path.lastOrNull()
                if (cur.i < cur.arr.size) {
                    val n = cur.arr[cur.i]
                    if (n is MNode) { path += PathE(cur.arr, cur.i + 1, n); cur = Cur(n.a, 0) } else cur.i++
                } else if (p != null && p.node.t == "frac" && cur.arr === p.node.a) cur = Cur(p.node.b, 0)
                else exit()
            }
            "left" -> {
                if (cur.i > 0) cur.i--
                else if (path.isNotEmpty()) { val p = path.removeAt(path.size - 1); cur = Cur(p.arr, p.arr.indexOfFirst { it === p.node }) }
            }
            "ent" -> { onEnter?.invoke(this); return }
            else -> { cur.arr.add(cur.i, k); cur.i++ }
        }
        render()
    }

    /** the TeX, without the caret */
    fun tex(): String { touch(); return toTex(root, false) }

    /** the TeX with the caret, as the field shows it */
    fun texWithCaret(): String { touch(); return toTex(root, true) }

    /** the linear form: (a)/(b), sqrt(a), ^(a), (a); keys through KEYMAP.lin */
    fun lin(): String { touch(); return linOf(root) }

    val empty: Boolean get() { touch(); return root.isEmpty() }

    fun clear() { root.clear(); path.clear(); cur = Cur(root, 0); render() }

    fun set(keys: List<String>) { clear(); keys.forEach { press(it) } }

    /** the field as text, for [load]: its keys between spaces, a structure as `{frac … | … }` */
    fun save(): String {
        touch()
        fun of(l: List<Any>): List<String> = l.flatMap { n -> if (n is MNode) listOf("{${n.t}") + of(n.a) + "|" + of(n.b) + "}" else listOf(n as String) }
        return of(root).joinToString(" ")
    }

    /** puts a [save]d field back, the caret at its end */
    fun load(text: String) {
        clear()
        val open = ArrayList<Pair<MNode, Boolean>>()  // the node, and whether its second part is being filled
        for (k in text.split(' ').filter { it.isNotEmpty() }) {
            val to = open.lastOrNull()?.let { (n, b) -> if (b) n.b else n.a } ?: root
            when {
                k.length > 1 && k[0] == '{' -> { val n = MNode(k.drop(1)); to.add(n); open.add(n to false) }
                k == "|" && open.isNotEmpty() -> open[open.lastIndex] = open.last().first to true
                k == "}" && open.isNotEmpty() -> open.removeAt(open.lastIndex)
                else -> to.add(k)
            }
        }
        cur = Cur(root, root.size)
        render()
    }

    /**
     * api.mark(ok): true → .ok, false → .bad (and the shake); the field then shows the answer without its caret.
     * Any key clears it (render() removes ok / bad). Null = neither.
     */
    var mark: Boolean?
        get() = markState
        set(v) { markState = v; if (v == false) shakes++; ver.intValue++ }

    fun mark(ok: Boolean) { mark = ok }
}

/** shake: 0 −6 6 −4 3 0 px */
@Composable
internal fun rememberShake(tick: Int, ms: Int): Animatable<Float, *> {
    val a = remember { Animatable(0f) }
    LaunchedEffect(tick) {
        if (tick == 0 || Mo.still) return@LaunchedEffect
        a.snapTo(0f)
        a.animateTo(0f, keyframes {
            durationMillis = ms
            -6f at ms * 20 / 100; 6f at ms * 40 / 100; -4f at ms * 60 / 100; 3f at ms * 80 / 100
        })
    }
    return a
}

/**
 * `.mfield`: the field, with its caret and placeholder. [qArea] is the exercise variant (`.q-area .mfield`: radius 18,
 * min-height 68, an inset shadow); [minHeight] overrides the min-height (`.pl-q.kp .mfield` 54).
 */
@Composable
fun MFieldView(f: MField, modifier: Modifier = Modifier, qArea: Boolean = false, minHeight: Dp? = null) {
    f.ver.intValue
    val c = L3.c
    val mark = f.mark
    val r = if (qArea) 18.dp else 16.dp
    val shape = RoundedCornerShape(r)
    val border = when (mark) { true -> c.ok; false -> c.bad; null -> c.pri }
    val ring = when (mark) { true -> c.okCont; false -> c.badCont; null -> c.priSoft }
    val shake = rememberShake(f.shakes, 320)
    val fs = L3.t.sz(24f)
    val empty = f.empty
    val tex = if (mark != null) f.tex() else f.texWithCaret()
    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer { translationX = shake.value * density }
            .drawBehind {
                val s = 5.dp.toPx()
                drawRoundRect(ring, Offset(-s, -s), Size(size.width + 2 * s, size.height + 2 * s), CornerRadius(r.toPx() + s))
            }
            .background(c.surface, shape)
            .then(if (qArea && mark == null) Modifier.innerShadow(shape, Shadow(radius = 4.dp, offset = DpOffset(0.dp, 2.dp), color = Color.Black.copy(alpha = .05f))) else Modifier)
            .border(2.dp, border, shape)
            .heightIn(min = minHeight ?: if (qArea) 68.dp else 64.dp)
            // border-box: the 2-px border takes room in CSS, a Compose border does not
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (empty && mark == null) {
            val blink = caretBlink(true, f.ver.intValue)
            val px = with(androidx.compose.ui.platform.LocalDensity.current) { fs.toPx() }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.padding(horizontal = 1.dp).width(2.dp).heightIn(min = with(androidx.compose.ui.platform.LocalDensity.current) { (1.15f * px).toDp() })
                    .drawBehind { if (blink.value) drawRect(c.pri) })
                BasicText(
                    f.placeholder ?: EM.t("اكتب إجابتك", "Type your answer"),
                    style = L3.t.bodyS.copy(color = c.ink3, fontFamily = L3.f.body, fontWeight = FontWeight.Normal),
                )
            }
        } else {
            TexM(tex, Modifier, (fs.value * 1.12f).sp, c.mathInk)
        }
    }
}

/* ═══════════ The keypad (ui.keypad) ═══════════ */

internal val KP = mapOf(
    "123" to listOf(listOf("7", "8", "9", "÷"), listOf("4", "5", "6", "×"), listOf("1", "2", "3", "−"), listOf("0", ".", "x", "+")),
    "fx" to listOf(listOf("sin", "cos", "tan", "π"), listOf("ln", "eˣ", "xⁿ", "e"), listOf("|x|", "√", "(", ")"), listOf("y", ",", "<", ">")),
    "lim" to listOf(listOf("lim", "∞", "→", "∫"), listOf("f′", "dx", "Δ", "≤"), listOf("(", ")", "≥", "≠"), listOf("n", "i", "uₙ", "=")),
)
private val TAB_LBL = mapOf("123" to "123", "fx" to "f(x)", "lim" to "lim ∫")
private val OP_RE = Regex("[÷×−+=<>≤≥≠]")
private val FN_RE = Regex("[a-zα-ω]{2,}|ˣ|ⁿ|√|∫|′")

/**
 * ui.keypad + the key handling of EM.mfield. [tabs]: any of "123" "fx" "lim" (a tab row shows when there are two or
 * more). [action]: the label of the enter key (default تحقّق / Check). [style] "pl" = the lesson player's skin
 * (`.pl-kp`: transparent, no top rule, softer 13-px keys); [borderTop] false = `.as-kpbox .kp`. [keyH] / [tabH] are
 * the key and tab heights (48 / 36; the player's short-screen rule uses 42 / 32; under 359 dp keys are 46).
 */
@Composable
fun Keypad(
    field: MField,
    modifier: Modifier = Modifier,
    tabs: List<String> = listOf("123"),
    action: String? = null,
    onEnter: () -> Unit = {},
    style: String = "",
    borderTop: Boolean = true,
    keyH: Dp? = null,
    tabH: Dp = 36.dp,
    narrow: Boolean = false,
) {
    val c = L3.c
    val pl = style == "pl"
    var tab by remember(tabs) { mutableStateOf(tabs.firstOrNull() ?: "123") }
    val gap = if (narrow) 5.dp else 6.dp
    val kh = keyH ?: if (narrow) 46.dp else 48.dp
    val press: (String) -> Unit = { k -> EM.buzz(4); field.press(k); if (k == "ent") onEnter() }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            modifier
                .fillMaxWidth()
                .then(if (pl) Modifier else Modifier.background(c.surface2))
                .drawBehind { if (borderTop && !pl) drawRect(c.line, Offset.Zero, Size(size.width, 1.dp.toPx())) }
                .padding(start = 8.dp, end = 8.dp, top = 8.dp + (if (borderTop && !pl) 1.dp else 0.dp), bottom = LocalInsets.current.bottom + 6.dp),
        ) {
            if (tabs.size > 1) {
                val rtl = EM.st.lang != "en"
                CompositionLocalProvider(LocalLayoutDirection provides if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                    Row(Modifier.fillMaxWidth().padding(start = 2.dp, end = 2.dp, bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        tabs.forEach { t ->
                            val on = t == tab
                            val sh = RoundedCornerShape(10.dp)
                            Box(
                                Modifier.weight(1f).heightIn(min = tabH)
                                    .then(if (on) Modifier.elev(1, sh, c).then(if (pl) Modifier.hl(sh, c) else Modifier).background(c.surface, sh) else Modifier)
                                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { tab = t }
                                    .semantics { contentDescription = TAB_LBL[t] ?: t },
                                contentAlignment = Alignment.Center,
                            ) {
                                BasicText(TAB_LBL[t] ?: t, style = TextStyle(fontFamily = L3.f.body, fontWeight = FontWeight(600), fontSize = L3.t.sz(13f), color = if (on) c.ink else c.ink2))
                            }
                        }
                    }
                }
            }
            // the template row
            KeyRow(gap) {
                listOf("frac" to "\\frac{\\box}{\\box}", "pow" to "x^{\\box}", "sqrt" to "\\sqrt{\\box}", "par" to "(\\box)", "x" to "x").forEach { (k, t) ->
                    Key(Modifier.weight(1f), kh, "fn", pl, k, { press(k) }) {
                        val fs = L3.t.sz(16.8f)
                        TexM(t, Modifier, (fs.value * 1.12f).sp, c.mathInk, FontWeight.Normal)
                    }
                }
            }
            Box(Modifier.heightIn(min = gap))
            val rows = KP[tab] ?: KP.getValue("123")
            val side = listOf("del", "left", "right", "ent")
            rows.forEachIndexed { i, r ->
                if (i > 0) Box(Modifier.heightIn(min = gap))
                KeyRow(gap) {
                    r.forEach { k ->
                        val cls = if (OP_RE.containsMatchIn(k)) "op" else if (FN_RE.containsMatchIn(k)) "fn" else ""
                        Key(Modifier.weight(1f), kh, cls, pl, k, { press(k) }) {
                            val (size, col) = when (cls) { "op" -> 21.6f to c.pri; "fn" -> 16.8f to c.ink; else -> 20f to c.ink }
                            KeyLabel(k, L3.f.math, L3.t.sz(size), FontWeight.Normal, col, lh1 = true)
                        }
                    }
                    val s = side[i]
                    Key(Modifier.weight(1f), kh, if (s == "ent") "ent" else "fn", pl, s, { press(s) }) {
                        when (s) {
                            "del" -> Ic("backspace", size = 20.dp, color = c.ink, noflip = true)
                            "left" -> Ic("arrow", size = 20.dp, color = c.ink, noflip = true)
                            "right" -> Box(Modifier.graphicsLayer { scaleX = -1f }) { Ic("arrow", size = 20.dp, color = c.ink, noflip = true) }
                            else -> KeyLabel(action ?: EM.t("تحقّق", "Check"), L3.f.body, L3.t.sz(15f), FontWeight(600), c.onPri, lh1 = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyRow(gap: Dp, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) =
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(gap), content = content)

@Composable
private fun KeyLabel(s: String, fam: FontFamily, size: TextUnit, w: FontWeight, col: Color, lh1: Boolean) {
    BasicText(
        s,
        style = TextStyle(
            fontFamily = fam, fontSize = size, fontWeight = w, color = col, textAlign = TextAlign.Center,
            lineHeight = if (lh1) 1.em else TextUnit.Unspecified,
            lineHeightStyle = if (lh1) LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None) else null,
        ),
        softWrap = false,
    )
}

/** `.key` (+ .fn / .op / .ent): pressed = translateY(1px) scale(.97), surface-3, no shadow */
@Composable
private fun Key(modifier: Modifier, h: Dp, cls: String, pl: Boolean, label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = L3.c
    val src = remember { MutableInteractionSource() }
    val down by src.collectIsPressedAsState()
    val shape = RoundedCornerShape(if (pl) 13.dp else 12.dp)
    val ent = cls == "ent"
    val bg = when { ent -> c.pri; down -> c.surface3; cls == "fn" -> c.surface3; else -> c.surface }
    var m = modifier.heightIn(min = h)
        .graphicsLayer { if (down) { translationY = 1.dp.toPx(); scaleX = .97f; scaleY = .97f } }
    if (!pl) {
        if (!ent && !down) m = m.drawBehind { drawRoundRect(c.line2, Offset(0f, 1.dp.toPx()), size, CornerRadius(12.dp.toPx())) }
        m = m.background(bg, shape)
    } else {
        // .pl-kp .key: inset 0 −2px 0 rgb(0 0 0/.07), 0 1px 1.5px rgb(16 20 30/.1); ent: the gloss + a pri glow
        m = if (ent) m.then(if (!down) Modifier.dropShadow(shape, Shadow(radius = 12.dp, spread = (-8).dp, offset = DpOffset(0.dp, 6.dp), color = mix(c.pri, .7f))) else Modifier)
            .background(bg, shape)
            .background(Brush.verticalGradient(0f to Color.White.copy(alpha = .16f), .6f to Color.Transparent), shape)
            .then(if (!down) Modifier.innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .18f))) else Modifier)
        else if (down) m.background(bg, shape).innerShadow(shape, Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = Color.Black.copy(alpha = .12f)))
        else if (c.dark) m.background(bg, shape)
            .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, 1.dp), color = Color.White.copy(alpha = .05f)))
            .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .3f)))
        else m.dropShadow(shape, Shadow(radius = 1.5.dp, offset = DpOffset(0.dp, 1.dp), color = Color(16, 20, 30).copy(alpha = .1f)))
            .background(bg, shape)
            .innerShadow(shape, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = Color.Black.copy(alpha = .07f)))
    }
    m = m.clickable(interactionSource = src, indication = null, onClickLabel = label, onClick = onClick).semantics { contentDescription = label }
    Box(m, contentAlignment = Alignment.Center) { content() }
}
