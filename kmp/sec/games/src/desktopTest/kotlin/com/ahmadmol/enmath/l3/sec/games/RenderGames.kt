package com.ahmadmol.enmath.l3.sec.games

import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import kotlin.test.Test

class RenderGames {
    @Test fun render() {
        installMath(); registerGames(); L3Render.renderSections("games")
        // the intro's second demo state (energy out)
        val only = System.getProperty("l3.only")
        if (only == null || "game-intro" in only) L3Render.render("game-intro", "g9", state = "locked")
    }
}
