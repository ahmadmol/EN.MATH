package com.ahmadmol.enmath.l3.sec.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.core.P
import com.ahmadmol.enmath.l3.core.mix
import com.ahmadmol.enmath.l3.core.p
import com.ahmadmol.enmath.l3.core.str
import com.ahmadmol.enmath.l3.ui.Banner
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.Counter
import com.ahmadmol.enmath.l3.ui.Ic
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.Page
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.ScrBody
import com.ahmadmol.enmath.l3.ui.Sec
import com.ahmadmol.enmath.l3.ui.TopBar
import com.ahmadmol.enmath.l3.ui.Tx
import com.ahmadmol.enmath.l3.ui.elev
import com.ahmadmol.enmath.l3.ui.hl
import com.ahmadmol.enmath.l3.ui.press

private fun goFor(g: String) {
    val G = GAMES.getValue(g)
    if (G.go != null) EM.go(G.go) else EM.go("game-intro", p("g" to g))
}

/* ═══════════ hub (SCR-GAM-01) ═══════════ */

@Composable
internal fun Hub() {
    val feat = featG(); val e = energy()
    Page(
        EM.t("الألعاب", "Games"), large = true,
        sub = if (EM.isBac) EM.t("تدريب قصير على التوابع والاشتقاق.", "Short practice on functions and derivatives.") else EM.t("جولات قصيرة من خمس دقائق.", "Short five-minute rounds."),
        acts = { Counter("energy", "$e/5", label = EM.t("الطاقة", "Energy")) { EM.open("energy") } },
    ) {
        Feat(feat)
        Sec(EM.t("كل الألعاب", "All games"))
        val list = stageGames()
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            list.chunked(2).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { g -> HubCard(g, Modifier.weight(1f).fillMaxHeight()) }
                    if (row.size == 1) Box(Modifier.weight(1f))
                }
            }
        }
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp)) {
            Banner("info", EM.t("الألعاب تدريب ممتع على مهارات درستها. لا ترتيب ولا منافسة، والطاقة تُصرف عند إنهاء الجولة فقط.", "Games are playful practice on skills you studied. No ranks, no competition; energy is spent only when you finish a round."), cls = "hint")
        }
    }
}

/**
 * a cover in a CSS grid cell (`place-items: end center`): width min(cell − [inset], [max]), height .6 × width.
 * When it is taller than the cell it keeps the cell's top and overflows the bottom, as the browser places it.
 */
private fun Modifier.coverCell(max: androidx.compose.ui.unit.Dp, inset: androidx.compose.ui.unit.Dp = 0.dp) = layout { ms, cs ->
    val w = minOf(cs.maxWidth - inset.roundToPx(), max.roundToPx()); val h = (w * .6f).toInt()
    val pl = ms.measure(androidx.compose.ui.unit.Constraints.fixed(w, h))
    layout(w, minOf(h, cs.maxHeight)) { pl.place(0, 0) }
}

/** .gm-feat: today's game as a cartridge — cover window over a deep slab of the game's material */
@Composable
private fun Feat(g: String) {
    val c = L3.c; val gc = remember(g) { GC(g) }; val bac = EM.isBac
    val sh = RoundedCornerShape(24.dp)
    var m = Modifier.padding(horizontal = 20.dp).fillMaxWidth()
    m = if (bac) m.elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
    else m.shadowCss(sh, 0f, 22f, 40f, -24f, gc.gcx).clip(sh).bgLinear(160f, 0f to gc.gcd, 1f to gc.gcx).insetCss(sh, 0f, 1f, 0f, Color.White.a(.2f))
    CompositionLocalProvider(LocalGc provides gc) {
        Column(m.padding(if (bac) 7.dp else 6.dp)) {  // padding 6 (+ the 1 px border on BAC)
            val cv = RoundedCornerShape(18.dp)
            CvBox(g, Modifier.fillMaxWidth().height(172.dp).insetCss(cv, 0f, 1f, 0f, Color.White.a(.35f)), cv) {
                Cover(g, 300.dp, Modifier.coverCell(300.dp, 24.dp))
            }
            Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp)) {
                // .tx is a flex column: the overline is blockified, one 12 × 1.55 line
                val kick = EM.t("لعبة اليوم · من مسارك", "Today's game · from your path")
                Tx(if (EM.st.lang == "en") kick.uppercase() else kick, style = L3.t.overline.copy(lineHeight = 1.55.em), color = if (bac) c.ink3 else Color.White.a(.78f))
                Box(Modifier.padding(top = 4.dp)) {
                    Lockup(g, sub = GAMES.getValue(g).skillT, ctx = "feat", titleColor = if (bac) c.ink else Color.White, subColor = if (bac) c.ink2 else Color.White.a(.86f))
                }
                Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val md = medalTier(g)
                    if (md > 0) Medal(md, g, 26.dp)
                    Row(Modifier.widthIn(max = 150.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val ink = if (bac) c.ink2 else Color.White.a(.92f)
                        Ic("star", size = 16.dp, color = ink)
                        Tx("${EM.t("أفضل", "Best")} ${best(g)}", style = L3.t.num(12f, 600, 1.3f).copy(fontFamily = L3.f.latin), color = ink, maxLines = 1, softWrap = false)
                        GmPrGc(pct(g), g, if (bac) mix(gc.gc, .16f, c.surface2) else Color.White.a(.22f), solid = if (bac) null else Color.White, modifier = Modifier.weight(1f).widthIn(min = 24.dp))
                    }
                    Box(Modifier.weight(1f))
                    // .gm-fr .btn: white with a dark drop (G9); [data-stage=bac]: the primary, flat with its inset edge
                    if (bac) ClayBtn(EM.t("العب", "Play"), "play", "sm", false, c.pri, c.onPri, null, gloss = false, insetA = .14f) { goFor(g) }
                    else ClayBtn(EM.t("العب", "Play"), "play", "sm", false, Color.White, gc.gcx,
                        Shadow(radius = 16.dp, spread = (-8).dp, offset = DpOffset(0.dp, 8.dp), color = Color.Black.a(.45f)), gloss = false, insetA = 0f) { goFor(g) }
                }
            }
        }
    }
}

/** .gm-card: a cover on a stage, the name, the skill, and the best score with its medal */
@Composable
private fun HubCard(g: String, modifier: Modifier) {
    val c = L3.c; val gc = remember(g) { GC(g) }
    val G = GAMES.getValue(g)
    val sh = RoundedCornerShape(24.dp)
    CompositionLocalProvider(LocalGc provides gc) {
        Column(modifier.press(scale = .97f) { goFor(g) }.elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh).padding(1.dp)) {
            val st = RoundedCornerShape(19.dp)
            CvBox(g, Modifier.padding(start = 5.dp, end = 5.dp, top = 5.dp).fillMaxWidth().height(112.dp).insetCss(st, 0f, 1f, 0f, Color.White.a(.3f)), st) {
                Cover(g, 178.dp, Modifier.coverCell(178.dp, 12.dp))
            }
            Column(Modifier.weight(1f).fillMaxWidth().padding(12.dp)) {
                Tx(G.title, style = L3.t.label.copy(fontFamily = L3.f.display, lineHeight = 1.3.em))
                Tx(G.skillT, Modifier.padding(top = 4.dp), style = L3.t.micro.copy(lineHeight = 1.4.em), color = c.ink2)
                Box(Modifier.weight(1f))
                val bestInk = if (c.dark) mix(gc.gcl, .72f, c.ink) else mix(gc.gcd, .78f, c.ink)
                // .best: `font: 600 12px f-latin`, line-height normal (18 with the Arabic fallback face)
                val bst = L3.t.num(12f, 600, 1.5f)
                // .gm-cf: the flex gap 4 + margin-top auto + padding-top 6
                if (G.go != null) Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Ic("notebook", size = 16.dp, color = bestInk)
                    Tx(EM.t("من دفتر أخطائك", "From your mistakes"), style = bst.copy(fontFamily = L3.f.body), color = bestInk, maxLines = 1, softWrap = false)
                } else Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Ic("star", size = 16.dp, color = bestInk)
                        Tx("${EM.t("أفضل", "Best")} ${best(g)}", style = bst, color = bestInk, maxLines = 1, softWrap = false)
                    }
                    GmPrGc(pct(g), g, mix(gc.gc, .16f, c.surface2), modifier = Modifier.weight(1f).widthIn(min = 24.dp))
                    val md = medalTier(g)
                    if (md > 0) Box(Modifier.requiredHeight(18.dp * 76f / 60f - 8.dp), contentAlignment = Alignment.Center) { Medal(md, g, 18.dp, Modifier.wrapContentHeight(unbounded = true).offset(y = (-2).dp)) }
                }
            }
        }
    }
}

/* ═══════════ intro (SCR-GAM-02) ═══════════ */

internal fun introG(p: P): String {
    var g = p.str("g").takeIf { it in GAMES } ?: featG()
    if (GAMES.getValue(g).stage != EM.st.stage || GAMES.getValue(g).go != null) g = featG()
    return g
}

/** a gm-play screen frame: tinted background, transparent top bar and foot */
@Composable
internal fun PlayFrame(g: String, top: Boolean, foot: (@Composable ColumnScope.() -> Unit)?, body: @Composable ColumnScope.() -> Unit) {
    val gc = remember(g) { GC(g) }; val c = L3.c
    CompositionLocalProvider(LocalGc provides gc) {
        Column(Modifier.fillMaxSize().gmPlayBg(gc, c)) {
            val scr = rememberScrollState()
            if (top) TopBar("", close = true, scrolled = scr.value > 4, bg = Color.Transparent)
            ScrBody(Modifier.weight(1f), scr = scr, top = !top) { body() }
            if (foot != null) Column(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = LocalInsets.current.bottom + 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp), content = foot,
            )
        }
    }
}

@Composable
internal fun Intro(p: P, state: String) {
    val g = introG(p); val G = GAMES.getValue(g)
    val e = if (state == "locked") 0 else energy()
    val c = L3.c
    PlayFrame(g, top = true, foot = {
        if (e == 0) {
            GmPri(EM.t("تابع التعلّم", "Keep learning"), "book") { EM.go("lesson") }
            Btn(EM.t("مراجعة ذكية", "Smart review"), kind = "txt", block = true) { EM.go("smart-review") }
        } else GmPri(EM.t("العب", "Play"), "play") { EM.go("game-$g") }
    }) {
        val gc = Tint.c; val bac = EM.isBac
        val ih = RoundedCornerShape(32.dp)
        var hm = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp).fillMaxWidth()
        hm = if (bac) hm.elev(1, ih, c).hl(ih, c) else hm.shadowCss(ih, 0f, 22f, 40f, -24f, gc.gcx)
        CvBox(g, hm.height(if (bac) 184.dp else 204.dp).then(if (bac) Modifier.border(1.dp, c.line, ih) else Modifier.insetCss(ih, 0f, 1f, 0f, Color.White.a(.3f))), ih) {
            // padding 0 12 2 (+ the 1 px border on BAC)
            val b = if (bac) 1.dp else 0.dp
            Box(Modifier.padding(start = 12.dp + b, end = 12.dp + b, top = b, bottom = 2.dp + b).kf("gm-rise", Mo.xl, Mo.spring2, g)) {
                Cover(g, 330.dp, Modifier.coverCell(330.dp))
            }
        }
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Lockup(g, kick = G.skillT, center = true)
            Row(
                Modifier.height(28.dp).clip(Pill).background(mix(gc.gc, .14f, c.surface)).border(1.dp, mix(gc.gc, .24f, c.line), Pill).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val ink = if (c.dark) gc.gcl else mix(gc.gcx, .80f, c.ink)
                Ic("flag", size = 15.dp, color = ink)
                Tx("${ROUNDS_N[g]} ${EM.t("جولات", "rounds")}", style = L3.t.micro.copy(fontWeight = FontWeight.W600), color = ink)
            }
        }
        Column(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
            Row(Modifier.padding(bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(18.dp, 4.dp).clip(RoundedCornerShape(2.dp)).background(gc.gc))
                Tx(EM.t("طريقة اللعب", "How to play"), style = L3.t.h3.copy(fontFamily = L3.f.display, lineHeight = 1.4.em))
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                (HAND_RULES[g]?.takeIf { EM.progress != null } ?: G.rules).forEachIndexed { k, r ->
                    val sh = RoundedCornerShape(16.dp)
                    Row(
                        Modifier.fillMaxWidth().elev(1, sh, c).hl(sh, c).clip(sh).background(c.surface).border(1.dp, c.line, sh)
                            .padding(start = 9.dp, end = 13.dp, top = 9.dp, bottom = 9.dp),  // padding 8 12 8 8 + the 1 px border
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RuleArt(g, k)
                        Tx(EM.T(r), Modifier.weight(1f), style = L3.t.bodyS.copy(lineHeight = 1.55.em))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp).height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(Modifier.weight(1f).fillMaxHeight()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Tx("${best(g)}", style = L3.t.num(24f, 600, 1.1f).copy(fontFamily = L3.f.display))
                        Tx(EM.t("أفضل نتيجة لك", "Your best"), style = L3.t.labelS, color = c.ink2)
                    }
                    val md = medalTier(g)
                    if (md > 0) Medal(md, g, 30.dp, Modifier.offset(x = 4.dp))
                }
            }
            Card(Modifier.weight(1f).fillMaxHeight(), onClick = { EM.open("energy") }) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row {
                        Tx("$e", Modifier.alignByBaseline(), style = L3.t.num(24f, 600, 1.1f).copy(fontFamily = L3.f.display))
                        Tx("/5", Modifier.alignByBaseline(), style = L3.t.num(12f, 600, 1.1f).copy(fontFamily = L3.f.display), color = c.ink3)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Ic("bolt", size = 16.dp, color = c.acc)
                        Tx(" ${EM.t("طاقة · تُصرف عند الإنهاء", "energy · spent on finish")}", style = L3.t.labelS, color = c.ink2)
                    }
                }
            }
        }
        if (e == 0) Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp)) {
            Banner("energy", EM.t("نفدت طاقة الألعاب، وتعود واحدة بعد ${com.ahmadmol.enmath.l3.core.Energy.next()} دقيقة. التعلم والمراجعة لا يحتاجان طاقة أبدًا.", "Game energy is out; one comes back in ${com.ahmadmol.enmath.l3.core.Energy.next()} minutes. Learning and review never need energy."), cls = "acc")
        }
    }
}

/** .gm-dg: the step's diagram on a tinted tile, with its number badge */
@Composable
private fun RuleArt(g: String, k: Int) {
    val c = L3.c; val gc = Tint.c; val bac = EM.isBac
    Box(Modifier.size(76.dp, 56.dp)) {
        Box(Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)).background(mix(gc.gc, .12f, c.surface)), contentAlignment = Alignment.Center) {
            StepArt(g, k, c.ink2)
        }
        Box(
            Modifier.align(Alignment.TopStart).offset(x = (-6).dp, y = (-6).dp).size(22.dp)
                .then(if (bac) Modifier else Modifier.shadowCss(CircleShape, 0f, 4f, 8f, -4f, gc.gcd))
                .drawBehind { drawCircle(c.surface, size.width / 2 + 2.dp.toPx()) }
                .clip(CircleShape)
                .then(if (bac) Modifier.background(mix(gc.gc, .22f, c.surface)) else Modifier.bgLinear(160f, 0f to gc.gc, 1f to gc.gcd)),
            contentAlignment = Alignment.Center,
        ) {
            Tx("${k + 1}", style = L3.t.num(11f, 700, 1f), color = if (!bac) Color.White else if (c.dark) gc.gcl else mix(gc.gcx, .80f, c.ink), align = TextAlign.Center)
        }
    }
}
