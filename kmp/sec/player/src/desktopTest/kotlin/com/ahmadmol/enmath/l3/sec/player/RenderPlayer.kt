package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.runtime.remember
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import java.io.File
import kotlin.test.Test

class RenderPlayer {
    @Test fun render() {
        installMath(); registerPlayer()
        L3Render.renderSections("player", "ex")
        // the demo states (renderSections draws the default state only); -Pl3only filters ids here too
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        val fails = mutableListOf<String>()
        for (id in EM.order) {
            val d = EM.screens[id]!!
            if (d.sec != "player" && d.sec != "ex") continue
            if (only != null && id !in only) continue
            for (state in d.states) if (state != "default") for (stage in d.stages) {
                try { L3Render.render(id, stage, state = state) } catch (e: Throwable) { fails += "$id/$stage/$state: ${e.message}"; e.printStackTrace() }
            }
        }
        // the later steps of a station (no gallery entry, no reference): rendered for a visual check under build/renders/steps
        if (only == null || "zz" in only) {
            val dir = L3Render.out.resolve("steps").also { it.mkdirs() }
            val steps = mapOf<String, (String) -> Ply>(
                "try-picked" to { st -> Ply(lesson(st)).also { it.tryPick = 0 } },
                "concept" to { st -> Ply(lesson(st)).also { it.advance() } },
                "example" to { st -> Ply(lesson(st)).also { it.advance(); it.advance(); it.shown = 3; it.exMarks[0] = "ok"; it.exDone = true } },
                "example-2" to { st -> Ply(lesson(st)).also { it.advance(); it.advance(); it.shown = 2 } },
            )
            for ((k, mk) in steps) {
                EM.reg(ScreenDef("zz-$k", "zz", k, modal = true, cls = "player") { _, c -> val ply = remember(c.stage) { mk(c.stage) }; PlayerView(ply) {} })
                for (stage in listOf("g9", "bac")) {
                    try { L3Render.render("zz-$k", stage, file = File(dir, "${k}__$stage.png")) } catch (e: Throwable) { fails += "zz-$k/$stage: ${e.message}"; e.printStackTrace() }
                }
            }
            for (stage in listOf("g9", "bac")) {
                try { L3Render.render("fix-round", stage, p = mapOf("go" to 1), file = File(dir, "fix-go__$stage.png")) } catch (e: Throwable) { fails += "fix-go/$stage: ${e.message}" }
            }
        }
        if (fails.isNotEmpty()) error("render failures:\n" + fails.joinToString("\n"))
    }
}
