package com.ahmadmol.enmath.l3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ahmadmol.enmath.l3.ex.registerEx
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.sec.assess.registerAssess
import com.ahmadmol.enmath.l3.sec.entry.registerEntry
import com.ahmadmol.enmath.l3.sec.games.registerGames
import com.ahmadmol.enmath.l3.sec.home.registerHome
import com.ahmadmol.enmath.l3.sec.learn.registerLearn
import com.ahmadmol.enmath.l3.sec.me.registerMe
import com.ahmadmol.enmath.l3.sec.plan.registerPlan
import com.ahmadmol.enmath.l3.sec.player.registerPlayer
import com.ahmadmol.enmath.l3.sec.progress.registerProgress
import com.ahmadmol.enmath.l3.sec.review.registerReview
import com.ahmadmol.enmath.l3.sec.system.registerSystem
import com.ahmadmol.enmath.l3.sec.tools.registerTools
import com.ahmadmol.enmath.l3.ui.L3Root

private var registered = false

/** registers every screen, in the prototype's order (app.html script order) */
fun registerAll() {
    if (registered) return
    registered = true
    installMath()
    registerEntry(); registerHome(); registerLearn(); registerPlayer(); registerEx(); registerTools(); registerAssess()
    registerReview(); registerPlan(); registerProgress(); registerGames(); registerMe(); registerSystem()
}

/** The EN.MATH Level 03 app: the prototype's screens and simulation, natively. */
@Composable
fun L3App(start: String = "splash") {
    remember { registerAll(); 0 }
    L3Root(start)
}
