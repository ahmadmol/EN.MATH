package com.ahmadmol.enmath.l3.sec.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3Theme
import com.ahmadmol.enmath.l3.math.installMath
import com.ahmadmol.enmath.l3.ui.L3Render
import com.ahmadmol.enmath.l3.ui.L3Root
import org.jetbrains.skia.EncodedImageFormat
import kotlin.test.Test

class RenderHome {
    @Test fun render() { installMath(); registerHome(); L3Render.renderSections("home", "progress") }

    private fun only() = System.getProperty("l3.only")?.split(',')?.map { it.trim() } ?: emptyList()

    /** the other states (-Pl3only=states): station locked, tasks success, skill map empty, home loading / error, BAC map and plan views */
    @Test fun states() {
        if ("states" !in only()) return
        installMath(); registerHome()
        for (st in listOf("g9", "bac")) {
            L3Render.render("station", st, state = "locked")
            L3Render.render("tasks", st, state = "success")
            L3Render.render("skillmap", st, state = "empty")
        }
        L3Render.render("home", "g9", state = "loading")
        L3Render.render("home", "g9", state = "error")
        for (v in listOf("map", "plan")) {
            EM.st.extra["homeView"] = v
            L3Render.render("home", "bac", file = L3Render.out.resolve("home__bac__$v.png"))
        }
        EM.st.extra.remove("homeView")
    }

    /** the whole journey on a tall device (-Pl3only=journey), and a station popover */
    @Test fun journey() {
        if ("journey" !in only()) return
        installMath(); registerHome()
        tall("g9", 2900, "tall_home__g9.png")
        tall("bac", 2300, "tall_home__bac.png")
        PathMem.openOnLayout = "g7"
        tall("g9", 1400, "tall_home__g9__pop.png")
    }

    private fun tall(stage: String, h: Int, file: String) {
        EM.st.static = true
        EM.st.stage = stage; EM.st.theme = "light"; EM.st.lang = "ar"; EM.st.state = "default"
        EM.boot("home", emptyMap(), "default")
        val scene = ImageComposeScene(786, h * 2, Density(2f)) {
            L3Theme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Box(Modifier.fillMaxSize()) { L3Root("home") } } }
        }
        try {
            var img = scene.render(0)
            for (i in 1..6) img = scene.render(i * 500_000_000L)
            L3Render.out.resolve(file).writeBytes(img.encodeToData(EncodedImageFormat.PNG)!!.bytes)
        } finally { scene.close() }
    }
}
