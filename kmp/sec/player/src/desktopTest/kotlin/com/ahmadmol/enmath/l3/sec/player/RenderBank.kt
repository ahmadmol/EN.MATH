package com.ahmadmol.enmath.l3.sec.player

import androidx.compose.runtime.remember
import com.ahmadmol.enmath.l3.core.D
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.ScreenDef
import com.ahmadmol.enmath.l3.ex.Bank
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import java.io.File
import kotlin.test.Test

/**
 * The question templates and the station introductions (specs/content-bank.md), for a check by eye and for the teachers' review:
 * build/renders/bank/<template>.png, <template>__sol.png (wrong answer with its solution) and intro__<station>__<step>.png.
 * Only with -Pl3only=bank.
 */
class RenderBank {
    @Test fun render() {
        if (System.getProperty("l3.only") != "bank") return
        installMath(); registerPlayer(); EM.drafts = true; EM.startProgress(emptyList())
        val dir = L3Render.out.resolve("bank").also { it.mkdirs() }; val fails = ArrayList<String>()
        fun shot(name: String, stage: String, mk: () -> Ply) {
            EM.st.stage = stage
            EM.reg(ScreenDef("zz-$name", "zz", name, modal = true, cls = "player") { _, _ -> val ply = remember { mk() }; PlayerView(ply) {} })
            try { L3Render.render("zz-$name", stage, file = File(dir, "$name.png")) } catch (e: Throwable) { fails += "$name: ${e.message}" }
        }
        try {
            for (t in Bank.all) {
                shot(t.id, t.stage) { Ply(listOf(Step(q = "t:${t.id}:3")), PlyOpts(noFix = true)) }
                shot("${t.id}__sol", t.stage) { Ply(listOf(Step(q = "t:${t.id}:3")), PlyOpts(noFix = true)).also { it.auto("wrong") } }
            }
            for (stage in listOf("g9", "bac")) D.root["path"][stage]["sections"].list.flatMap { it["stations"].list }.filter { it["kind"].str == "LEARN" }.forEach { s ->
                val id = s["id"].str
                for (n in 0..2) shot("intro__${id}__$n", stage) { station(stage, id).also { p -> repeat(n) { p.advance() }; if (n == 0) p.tryPick = 0; if (n == 2) p.shown = 3 } }
            }
        } finally { EM.startProgress(null); EM.drafts = false }
        if (fails.isNotEmpty()) error(fails.joinToString("\n"))
    }
}
