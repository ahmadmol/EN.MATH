package com.ahmadmol.enmath.l3.ex

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.Btn
import com.ahmadmol.enmath.l3.ui.Card
import com.ahmadmol.enmath.l3.ui.IBtn
import com.ahmadmol.enmath.l3.ui.Ink
import com.ahmadmol.enmath.l3.ui.L3Render
import com.ahmadmol.enmath.l3.ui.LocalInsets
import com.ahmadmol.enmath.l3.ui.MB
import com.ahmadmol.enmath.l3.ui.Pill
import com.ahmadmol.enmath.l3.ui.Tag
import com.ahmadmol.enmath.l3.ui.Tx
import kotlin.test.Test

/**
 * Visual QA of the 18 answer areas: each type on a simple player-like page (top row, question card, the answer area at the
 * bottom of the gutter, «تحقّق» + hint), in the default state and checked (correct / wrong, and wrong on the last attempt =
 * "final"), with the item the site's «ex-<type>» screen shows. Writes build/renders/ex-<type>__<stage>[__<state>].png;
 * compare with `python tools/compare.py ex-` (references: build/ref, checked states captured from the site with &state=…).
 * -Pl3only=choice,tf limits the types.
 */
class RenderEx {
    private val states = listOf("default", "correct", "wrong", "final")

    @Test fun render() {
        installMath()
        registerEx()
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim().removePrefix("ex-") }?.filter { it.isNotEmpty() }?.toSet()
        val types = QT.handlers.keys.filter { only == null || it in only }
        for (t in types) EM.reg(ScreenDef("ex-$t", "ex", t, states = states) { _, c -> QaPage(t, c.stage, c.state) })
        val fails = mutableListOf<String>()
        for (t in types) for (stage in listOf("g9", "bac")) for (st in states) {
            try { L3Render.render("ex-$t", stage, state = st) } catch (e: Throwable) { fails += "$t/$stage/$st: ${e::class.simpleName}: ${e.message}"; e.printStackTrace() }
        }
        println("RenderEx: ${types.size} types rendered to ${L3Render.out}")
        if (fails.isNotEmpty()) error("render failures:\n" + fails.joinToString("\n"))
    }
}

@androidx.compose.runtime.Composable
private fun QaPage(type: String, stage: String, state: String) {
    val c = L3.c
    val q = Items.get(stage, type)
    val h = QT[type]!!
    val s = remember(type, stage, state) {
        QSt(q).also { s ->
            if (state != "default") {
                val ok = state == "correct"
                h.demo(q, s, ok)
                var r = h.check(q, s)
                // the maths engine is still a stub: an input answer cannot be evaluated yet
                if (r.v == "invalid") r = QRes(if (ok) "ok" else "bad", if (ok) null else s.why(q["whyBad"]))
                s.final = state == "final"
                s.res = r
            }
        }
    }
    Ink(c.ink, L3.t.base) {
        Column(Modifier.fillMaxSize().background(c.bg)) {
            // .pl-top: progress + close
            Row(
                Modifier.fillMaxWidth().padding(top = LocalInsets.current.top, start = 8.dp, end = 8.dp).height(64.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IBtn("close") {}
                Box(Modifier.weight(1f).padding(start = 4.dp, end = 60.dp).height(10.dp).clip(Pill).background(c.priCont))
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                val vh = maxHeight
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = vh).padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Card(Modifier.fillMaxWidth(), radius = 24.dp, pad = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
                        Tag(EM.T(q["kind"]), icon = "edit")
                        Tx(EM.T(q["text"]), Modifier.padding(top = 12.dp), style = L3.t.h2.copy(fontFamily = L3.f.body, fontWeight = androidx.compose.ui.text.font.FontWeight.W500))
                        if (q.has("math")) MB(q["math"].str, Modifier.fillMaxWidth().padding(top = 12.dp))
                    }
                    Column(Modifier.fillMaxWidth().padding(top = 20.dp)) { h.Render(q, s) }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = LocalInsets.current.bottom + 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
            ) {
                val r = s.res
                when {
                    r == null -> Box(Modifier.weight(1f)) { Btn(EM.t("تحقّق", "Check"), Modifier.fillMaxWidth(), size = "lg", block = true, disabled = !s.ready) }
                    r.v == "ok" -> Box(Modifier.weight(1f)) { Btn(EM.t("متابعة", "Continue"), Modifier.fillMaxWidth(), kind = "ok", size = "lg", block = true) }
                    s.final -> Box(Modifier.weight(1f)) { Btn(EM.t("متابعة", "Continue"), Modifier.fillMaxWidth(), size = "lg", block = true) }
                    else -> Box(Modifier.weight(1f)) { Btn(EM.t("حاول مجددًا", "Try again"), Modifier.fillMaxWidth(), size = "lg", block = true) }
                }
                IBtn("bulb", cls = "filled", size = 56.dp) {}
            }
        }
    }
}
