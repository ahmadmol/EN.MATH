package com.ahmadmol.enmath.l3.sec.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.M
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.SegC
import com.ahmadmol.enmath.l3.ui.SegItem
import com.ahmadmol.enmath.l3.ui.TopBar
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.plainTex
import com.ahmadmol.enmath.l3.ui.press
import com.ahmadmol.enmath.l3.ui.r
import kotlin.math.E
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.cos
import kotlin.math.sqrt
import kotlin.math.tan

/* ═══════════ 2 · calculator (SCR-TLS-02) ═══════════ */

private val CK = listOf(listOf("(", ")", "√", "π", "AC"), listOf("7", "8", "9", "÷", "⌫"), listOf("4", "5", "6", "×", "xʸ"), listOf("1", "2", "3", "−", "S⇔D"), listOf("0", ".", "%", "+", "="))
private val CMAP = mapOf("√" to "sqrt(", "π" to "pi", "÷" to "/", "×" to "*", "−" to "-", "xʸ" to "^")
private val FNKEYS = listOf("sin" to "sin(", "cos" to "cos(", "tan" to "tan(", "ln" to "ln(", "e" to "e", "x²" to "^2", "x⁻¹" to "^(-1)", "√" to "sqrt(")
private val PRETTY = mapOf("sqrt(" to "√(", "pi" to "π", "*" to "×", "/" to "÷", "-" to "−", "^2" to "²", "^(-1)" to "⁻¹", "^" to "^")
private fun isNum(x: String) = x.length == 1 && (x[0].isDigit() || x[0] == '.')
private fun openCount(toks: List<String>) = toks.sumOf { x -> x.count { it == '(' } - x.count { it == ')' } }
private fun prettyToks(toks: List<String>) = toks.joinToString("") { PRETTY[it] ?: it }
private fun closedToks(toks: List<String>) = prettyToks(toks) + ")".repeat(max(0, openCount(toks)))

/** the calculator's evaluation: the token list becomes the prototype's JS expression (implicit ×, unary minus as (−1)×), then is read with JS precedence */
private fun calcEval(toks: List<String>, deg: Boolean): Double {
    if (toks.isEmpty()) return Double.NaN
    val all = toks + List(max(0, openCount(toks))) { ")" }
    fun ends(x: String) = isNum(x) || x == ")" || x == "pi" || x == "e" || x == "%" || x == "^2" || x == "^(-1)"
    fun starts(x: String) = isNum(x) || x == "(" || x == "pi" || x == "e" || x.endsWith("(")
    val js = StringBuilder()
    var prev: String? = null
    for (x in all) {
        if (prev != null && ends(prev) && starts(x) && !(isNum(prev) && isNum(x))) js.append('*')
        if (x == "-" && (prev == null || prev.last() in "(+-*/^")) js.append("(-1)*")
        else js.append(
            when (x) {
                "sqrt(" -> "q("; "sin(" -> "s("; "cos(" -> "c("; "tan(" -> "t("; "ln(" -> "l("; "pi" -> "P"; "e" -> "E"
                "^" -> "**"; "^2" -> "**2"; "^(-1)" -> "**(-1)"; "%" -> "/100"; else -> x
            },
        )
        prev = x
    }
    val k = if (deg) PI / 180 else 1.0
    val v = try { JsExpr(js.toString(), k).parse() } catch (_: Exception) { Double.NaN }
    return if (abs(v) < 1e-12) 0.0 else if (abs(v) > 1e15 && deg) Double.POSITIVE_INFINITY else v
}

/** a small reader of the generated expression: + − (left), × ÷ (left), ** (right, above unary), calls and constants */
private class JsExpr(val s: String, val k: Double) {
    var i = 0
    fun parse(): Double { val v = add(); if (i != s.length) error("trailing"); return v }
    private fun at(p: String) = s.startsWith(p, i)
    private fun add(): Double {
        var v = mul()
        while (i < s.length) { if (at("+")) { i++; v += mul() } else if (at("-")) { i++; v -= mul() } else break }
        return v
    }
    private fun mul(): Double {
        var v = unary()
        while (i < s.length && !at("**")) { if (at("*")) { i++; v *= unary() } else if (at("/")) { i++; v /= unary() } else break }
        return v
    }
    private fun unary(): Double = if (at("-")) { i++; -unary() } else if (at("+")) { i++; unary() } else pow()
    private fun pow(): Double { val b = primary(); if (at("**")) { i += 2; return b.pow(unary()) }; return b }
    private fun group(): Double { if (!at("(")) error("("); i++; val v = add(); if (!at(")")) error(")"); i++; return v }
    private fun primary(): Double {
        if (i >= s.length) error("end")
        val ch = s[i]
        return when {
            ch == '(' -> group()
            ch in "qsctl" && i + 1 < s.length && s[i + 1] == '(' -> {
                i++; val a = group()
                when (ch) { 'q' -> sqrt(a); 's' -> sin(a * k); 'c' -> cos(a * k); 't' -> tan(a * k); else -> ln(a) }
            }
            ch == 'P' -> { i++; PI }
            ch == 'E' -> { i++; E }
            ch.isDigit() || ch == '.' -> {
                val st = i
                while (i < s.length && (s[i].isDigit() || s[i] == '.')) i++
                val num = s.substring(st, i)
                if (num == "." || num.count { it == '.' } > 1) error("num")
                num.toDouble()
            }
            else -> error("token")
        }
    }
}

/** the calculator's state lives with the app, like the prototype's CALC */
private object CalcS {
    var tokens by mutableStateOf(listOf("3", "/", "8"))
    var done by mutableStateOf(true)
    var exact by mutableStateOf(true)
    var deg by mutableStateOf(true)
    /** a failed «=»: the error shows (with « =») until the next key */
    var failed by mutableStateOf(false)
    val tape = mutableStateListOf(listOf("sqrt(", "8", ")"), listOf("2", "/", "3", "+", "1", "/", "4"))
    var pop by mutableIntStateOf(0)
    var shake by mutableIntStateOf(0)
    var tapeGen by mutableIntStateOf(0)
    /** parameter objects already applied (p._used) */
    val used = ArrayList<Any>()

    fun push(v: String) {
        failed = false
        if (done) {
            val op = Regex("^[+\\-*/^%]$|^\\^").containsMatchIn(v)
            tokens = if (op) calcEval(tokens, deg).let { r -> if (r.isFinite()) jsStr(roundSig(r, 12)).map { it.toString() } else emptyList() } else emptyList()
            done = false
        }
        tokens = tokens + v
    }

    fun commit() {
        val v = calcEval(tokens, deg)
        if (!v.isFinite()) { failed = true; done = false; shake++; return }
        tape.add(tokens); done = true; failed = false; tapeGen++; pop++
    }

    fun key(k: String) {
        EM.buzz(4)
        when (k) {
            "AC" -> { tokens = emptyList(); done = false; failed = false }
            "⌫" -> { done = false; failed = false; tokens = tokens.dropLast(1) }
            "S⇔D" -> { exact = !exact; failed = false; tapeGen++; pop++ }
            "=" -> commit()
            else -> push(CMAP[k] ?: k)
        }
    }
}

private fun resTex(v: Double, exact: Boolean): String? = if (exact) exactTex(v) else null

internal fun regCalc() = EM.reg(ScreenDef("calc", "tools", "الآلة الحاسبة", "Calculator", tab = "tools") { p, _ -> Calc(p) })

@Composable
private fun Calc(p: P) {
    val S = CalcS
    remember(p) {
        val e = p["expr"]
        if (e is List<*> && S.used.none { it === p }) { S.tokens = e.map { it.toString() }; S.done = true; S.failed = false; S.used.add(p) }
        0
    }
    Column(Modifier.fillMaxSize()) {
        TopBar(t("الآلة الحاسبة", "Calculator"), acts = { IBtn("history", label = t("السجل", "History")) { EM.go("tool-history") } })
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val h = maxHeight
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = h).padding(bottom = 8.dp)) {
                Modes()
                Spacer(Modifier.weight(1f))
                Screen()
            }
        }
        Pad()
    }
}

/** .tl-calc-modes: exact / decimal and the angle unit */
@Composable
private fun Modes() {
    val S = CalcS
    val c = L3.c
    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        SegC(listOf(SegItem("ex", t("دقيق", "Exact")), SegItem("dec", t("عشري", "Decimal"))), if (S.exact) "ex" else "dec", Modifier.width(184.dp)) {
            EM.buzz(4); S.exact = it == "ex"; S.failed = false; S.tapeGen++; S.pop++
        }
        Box(
            Modifier.press(label = t("وحدة الزوايا", "Angle unit")) { EM.buzz(4); S.deg = !S.deg; S.failed = false; S.tapeGen++ }
                .heightIn(min = 40.dp).clip(Pill).border(1.dp, c.line2, Pill).padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center,
        ) { Txt(if (S.deg) "DEG" else "RAD", TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = L3.t.sz(12f) / EM.st.fs, letterSpacing = .04.em), color = c.ink2) }
    }
}

/** .tl-screen: the tape, the expression, the result and its other form */
@Composable
private fun Screen() {
    val S = CalcS
    val c = L3.c
    val sh = r(24.dp)
    val toks = S.tokens
    val dd = S.done || S.failed
    val v = calcEval(toks, S.deg)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(
            Modifier.padding(start = 20.dp, end = 20.dp, bottom = 12.dp).fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh)
                .grad(180f, 0f to c.surface, 1f to mix(c.surface2, .55f, c.surface))
                .innerShadow(sh, Shadow(radius = 28.dp, spread = (-24).dp, offset = DpOffset(0.dp, (-16).dp), color = mix(c.pri, .6f)))
                .border(1.dp, c.line, sh),
        ) {
            if (S.tape.isNotEmpty()) Tape()
            Column(
                Modifier.fillMaxWidth().shake(S.shake).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // the expression, with the brackets it will close in ghost ink
                val open = openCount(toks)
                val exprStyle = mathStyle(24f, line = 1.3f).copy(color = c.ink2, textAlign = TextAlign.Right)
                BasicText(
                    buildAnnotatedString {
                        if (toks.isNotEmpty()) {
                            append(prettyToks(toks))
                            withStyle(SpanStyle(color = c.ink3.copy(alpha = c.ink3.alpha * .6f))) { append(")".repeat(max(0, open))) }
                            if (dd) append(" =")
                        }
                    },
                    Modifier.heightIn(min = 31.dp),
                    style = exprStyle,
                )
                Row(Modifier.fillMaxWidth().heightIn(min = 58.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IBtn("copy", label = t("انسخ الناتج", "Copy result")) { copyResult() }
                    Result(toks, v, dd)
                }
                val exT = if (v.isFinite() && toks.isNotEmpty()) exactTex(v) else null
                Row(Modifier.heightIn(min = 28.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    val st = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W500, fontSize = L3.t.sz(13f), color = c.ink3, textDirection = TextDirection.Ltr)
                    if (exT != null && exT != dec(v).replace("−", "-")) {
                        if (S.exact) Txt("≈ ${dec(v)}", st.copy(fontFeatureSettings = "tnum"))
                        else { Txt("=", st); M(exT, size = L3.t.sz(16.8f), color = c.ink2) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Result(toks: List<String>, v: Double, dd: Boolean) {
    val S = CalcS
    val c = L3.c
    val big = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W500, fontSize = L3.t.sz(44f), lineHeight = 1.1.em, fontFeatureSettings = "tnum")
    when {
        toks.isEmpty() -> Txt("0", big, color = c.ink)
        v.isInfinite() -> Txt(t("غير معرّف: القسمة على صفر", "Undefined: division by zero"), L3.t.bodyS.copy(fontWeight = FontWeight.W500), color = c.bad)
        v.isNaN() -> if (dd) Txt(t("التعبير غير مكتمل", "The expression is incomplete"), L3.t.bodyS.copy(fontWeight = FontWeight.W500), color = c.bad)
        else Txt("…", TextStyle(fontFamily = L3.f.display, fontWeight = FontWeight.W500, fontSize = L3.t.sz(28f), lineHeight = 1.1.em), color = c.ink3)
        else -> {
            val prev = !S.done
            val ex = resTex(v, S.exact)
            Box(Modifier.enter("pop", Mo.md, easing = Mo.spring, key = S.pop)) {
                // the .res line box (2.75rem / 1.1) holds a fraction a little below its centre, as the site's inline maths does
                if (ex != null) M(ex, Modifier.padding(top = if ("\\frac" in ex) 9.dp else 0.dp, bottom = if ("\\frac" in ex) 5.dp else 0.dp), size = L3.t.sz(if (prev) 28f else 36.8f), color = if (prev) c.ink3 else c.ink)
                else Txt(dec(v), big.copy(fontSize = L3.t.sz(if (prev) 28f else 44f)), color = if (prev) c.ink3 else c.ink)
            }
        }
    }
}

/** .tl-tape: the last three results; a tap brings one back */
@Composable
private fun Tape() {
    val S = CalcS
    val c = L3.c
    Column(Modifier.fillMaxWidth().dashLine(c.line, top = false).padding(horizontal = 12.dp, vertical = 4.dp), horizontalAlignment = Alignment.End) {
        val from = max(0, S.tape.size - 3)
        for (i in from until S.tape.size) {
            val toks = S.tape[i]
            val v = calcEval(toks, S.deg)
            val ex = resTex(v, S.exact)
            Row(
                Modifier.enter("fade-up", Mo.md, key = "${S.tapeGen}-$i").press { EM.buzz(4); S.tokens = toks; S.done = true; S.failed = false; S.pop++ }
                    .heightIn(min = 34.dp).clip(r(8.dp)).padding(horizontal = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                Txt("${closedToks(toks)} =", mathStyle(16f, line = 1.2f).copy(textDirection = TextDirection.Ltr), color = c.ink3)
                if (ex != null) M(ex, size = L3.t.sz(16f), color = c.ink3) else Txt(dec(v), L3.t.num(16f, 400, 1.2f), color = c.ink3)
            }
        }
    }
}

private fun copyResult() {
    val S = CalcS
    val r = calcEval(S.tokens, S.deg)
    val ex = exactTex(r)
    val txt = if (S.exact && ex != null) plainTex(ex) else dec(r).replace("−", "-")
    Clip.set?.invoke(txt)
    EM.toast(t("نُسخ الناتج", "Result copied"), icon = "copy")
}

/** the clipboard writer, wired by the screen (the platform clipboard is a composition local) */
private object Clip { var set: ((String) -> Unit)? = null }

/** .tl-pad: function row + the calculator keys */
@Composable
private fun Pad() {
    val c = L3.c
    @Suppress("DEPRECATION") val cb = androidx.compose.ui.platform.LocalClipboardManager.current
    Clip.set = { s -> @Suppress("DEPRECATION") cb.setText(androidx.compose.ui.text.AnnotatedString(s)) }
    val sh = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    Column(
        Modifier.fillMaxWidth()
            .dropShadow(sh, Shadow(radius = 30.dp, spread = (-22).dp, offset = DpOffset(0.dp, (-14).dp), color = Color.Black.copy(alpha = .3f)))
            .dropShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-1).dp), color = c.line))
            .clip(sh).grad(180f, 0f to c.surface2, 1f to mix(c.surface3, .5f, c.surface2)),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(start = 12.dp, end = 12.dp, top = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FNKEYS.forEach { (l, v) ->
                    val ks = r(12.dp)
                    Box(
                        Modifier.press(scale = .96f) { EM.buzz(4); CalcS.push(v) }
                            .widthIn(min = 48.dp).heightIn(min = 40.dp).hl(ks, c).clip(ks).background(c.surface)
                            .innerShadow(ks, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-2).dp), color = mix(c.ink, .07f)))
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center,
                    ) { Txt(l, mathStyle(16.32f, line = 1f), color = c.ink) }
                }
            }
            Column(Modifier.fillMaxWidth().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = bottomInset() + 12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                CK.forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) { row.forEach { k -> CalcKey(k) } } }
            }
        }
    }
}

@Composable
private fun RowScope.CalcKey(k: String) {
    val c = L3.c
    val sh = r(16.dp)
    val op = Regex("[÷×−+%]").containsMatchIn(k) || k == "xʸ"
    val fn = k == "⌫" || k == "S⇔D" || Regex("[()√π]").containsMatchIn(k)
    val (bg, fg) = when {
        k == "=" -> Color.Transparent to c.onPri
        k == "AC" -> c.badCont to c.bad
        k == "S⇔D" -> c.surface3 to c.pri
        op -> c.priSoft to c.pri
        fn -> c.surface3 to c.ink2
        else -> c.surface to c.ink
    }
    val (px, w) = when {
        k == "=" -> 25.6f to 500
        k == "AC" -> 16f to 700
        k == "S⇔D" -> 13.12f to 700
        op -> 24f to 500
        fn -> 17.92f to 500
        else -> 21.6f to 500
    }
    var m = Modifier.weight(1f).press(scale = .97f, dy = 2.dp, label = if (k == "⌫") t("حذف", "Delete") else if (k == "S⇔D") t("دقيق أو عشري", "Exact or decimal") else k) { CalcS.key(k) }
    m = if (k == "=") m.dropShadow(sh, Shadow(radius = 18.dp, spread = (-10).dp, offset = DpOffset(0.dp, 10.dp), color = mix(c.pri, .85f)))
    else m.dropShadow(sh, Shadow(radius = 2.dp, offset = DpOffset(0.dp, 1.dp), color = Color.Black.copy(alpha = .06f)))
    m = m.hl(sh, c).heightIn(min = 54.dp).clip(sh)
    m = if (k == "=") m.background(Brush.verticalGradient(listOf(mix(c.pri, .8f, Color.White), c.pri))) else m.background(bg)
    m = m.innerShadow(sh, Shadow(radius = 0.dp, offset = DpOffset(0.dp, (-3).dp), color = if (k == "=") Color.Black.copy(alpha = .18f) else mix(c.ink, .08f)))
    Box(m, contentAlignment = Alignment.Center) {
        if (k == "⌫") Ic("backspace", size = 20.dp, color = fg, noflip = true)
        else Txt(k, TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight(w), fontSize = L3.t.sz(px), lineHeight = 1.em), color = fg)
    }
}
