package com.ahmadmol.enmath.l3.math

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.TextUnit
import com.ahmadmol.enmath.l3.ui.MathHook

/*
 * :math, the port of js/math.js (the TeX-subset typesetter, plot, sign table, number line) and of the one maths
 * keypad + structured field of js/core.js (ui.keypad, EM.mfield, EM.evalLin, EM.equiv).
 *
 *  TexParse.kt    tokenizer + parse() (the node tree of math.js)
 *  TexLayout.kt   render() as boxes: the `.m` CSS replayed (flex rows, fractions, scripts, radicals, delimiters …)
 *  TexCompose.kt  the hooks behind ui.M / ui.MB / `$…$` in ui.Tx
 *  Graph.kt       Plot, NumberLine (svg → Canvas)
 *  SignTable.kt   SignTable
 *  Keypad.kt      MField, MFieldView, Keypad
 *  Eval.kt        evalLin / equiv
 */

/** installs the typesetter into ui.MathHook (M, MB, `$…$` in Tx) */
fun installMath() {
    MathHook.m = { tex, modifier, size, color -> TexM(tex, modifier, size, color) }
    MathHook.inline = { tex, style, color -> texInline(tex, style, color) }
}

/**
 * EM.M(tex) for code inside :math users that want the typesetter directly: [size] is the `.m` font size
 * (unspecified = 1.12em of the inherited text), [color] defaults to --math-ink.
 */
@Composable
fun Tex(tex: String, modifier: Modifier = Modifier, size: TextUnit = TextUnit.Unspecified, color: Color = Color.Unspecified) =
    TexM(tex, modifier, size, color)

/**
 * EMM.plot(o): an svg graph, as wide as its container, aspect w : h (user units = px of the svg).
 *
 * Keys of [o]:
 *  - `w` (320), `h` (220): the viewBox; `xmin` (−5) `xmax` (5) `ymin` (−4) `ymax` (4)
 *  - `grid` (true): integer grid lines; `labels` (true): tick labels and the x / y names; `stepX`, `stepY` (1, or 2
 *    when the range is over 12): the label steps
 *  - `fns`: list of { `f`: (Double) -> Double, `a`, `b` (the domain, default xmin..xmax), `cls` ("c2" | "ghost"),
 *    `color` ("var(--bad)", "#hex" or a Color), `dash` (Boolean: 5 5) }
 *  - `points`: list of { `x`, `y`, `r` (4.5), `cls` ("solid" | "acc" | "drag"), `open`, `label`, `dx` (8), `dy` (−8) }
 *  - `lines`: list of { `x1`, `y1`, `x2`, `y2`, `cls` ("tan" | "tl-guide") }
 *  - `asym`: list of { `x` } (vertical) or { `y` } (horizontal); `shade`: list of { `a`, `b`, `f` } (area to y = 0)
 *  - `draw` (false): the curves draw in (1.1 s); `alt`: the accessible label; `id`: ignored (DOM only)
 *
 * [onTap] / [onDrag] report pointer positions in viewBox units (map them with [plotMap]); [skin] restyles elements
 * the way a screen's CSS does (see [GStyle]).
 */
@Composable
fun Plot(
    o: Map<String, Any?>,
    modifier: Modifier = Modifier,
    onTap: ((x: Double, y: Double) -> Unit)? = null,
    onDrag: ((x: Double, y: Double) -> Unit)? = null,
    skin: Map<String, GStyle> = emptyMap(),
) = PlotImpl(o, modifier, skin, onTap, onDrag)

/**
 * EMM.signTable(o): the sign / variation table.
 *
 * Keys of [o]:
 *  - `xs`: the x values as TeX ("-\\infty", "-3", …); `xLabel` ("x"): the head label (TeX); `alt`: accessible label
 *  - `rows`: list of { `label` (TeX), `kind` ("var" for a variation row, else a sign row), `cells` }
 *    sign row cells (2n − 1): "+" "-" "0" "||" "" or "?" (a sign button keyed "row:col");
 *    var row cells: at even positions { `v` (TeX), `pos` ("top" | "bot" | "mid") }, "||" or ""; at odd positions
 *    "up" | "down".
 *
 * The "?" buttons: [values] ("r:c" → "+" | "-") paints them set-pos / set-neg, [wrong] marks keys that shake (every
 * change of [shake] replays it), [disabled] locks them, [onPick] receives the key on a tap. [qArea] = the exercise
 * skin (`.q-area .tt`); [extra] draws over a cell (row −1 = the head), e.g. the labels of tools' `tl-dbl`.
 */
@Composable
fun SignTable(
    o: Map<String, Any?>,
    modifier: Modifier = Modifier,
    values: Map<String, String> = emptyMap(),
    wrong: Set<String> = emptySet(),
    shake: Int = 0,
    disabled: Boolean = false,
    onPick: ((String) -> Unit)? = null,
    qArea: Boolean = false,
    extra: (@Composable BoxScope.(row: Int, col: Int) -> Unit)? = null,
) = SignTableImpl(o, modifier, values, wrong, shake, disabled, onPick, qArea, extra)

/**
 * EMM.numberLine(o): a number line, as wide as its container, aspect w : 64.
 *
 * Keys of [o]:
 *  - `w` (320), `min` (−5), `max` (5), `step` (1), `hideLabels` (false), `alt`
 *  - `ranges`: list of { `a`, `b` (±Infinity run to the arrows), `cls` }
 *  - `points`: list of { `x`, `open`, `cls` ("drag" | "ok" | "bad" | any screen class for [skin]), `label` }
 *
 * [onTap] / [onDrag] report viewBox positions (see [numberLineMap]); [skin] as for [Plot] (`nl-pt.gm-c`, `g-pl` …).
 */
@Composable
fun NumberLine(
    o: Map<String, Any?>,
    modifier: Modifier = Modifier,
    onTap: ((x: Double, y: Double) -> Unit)? = null,
    onDrag: ((x: Double, y: Double) -> Unit)? = null,
    skin: Map<String, GStyle> = emptyMap(),
) = NumberLineImpl(o, modifier, skin, onTap, onDrag)

/**
 * EM.evalLin(s, x): the linear form evaluated at x, exactly as the prototype's rewrite + `Function('x', …)` does it:
 * NaN for anything JavaScript would reject.
 */
fun evalLin(s: String, x: Double = 0.0): Double = evalLinImpl(s, x)

/** EM.equiv(a, b): equal (to 1e-9, relative) at x = −2.3, −1.1, 0.7, 1.9, 3.4 and finite everywhere */
fun equiv(a: String, b: String): Boolean = equivImpl(a, b, listOf(-2.3, -1.1, 0.7, 1.9, 3.4))

/** EM.equiv with the sample points given */
fun equiv(a: String, b: String, xs: List<Double>): Boolean = equivImpl(a, b, xs)
