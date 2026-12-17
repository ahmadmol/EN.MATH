package com.ahmadmol.enmath.l3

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
import com.ahmadmol.enmath.l3.ui.L3Root
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test

/**
 * QA (no phone): the real screens with the characters' motion ON (not the static renders), both stages, each of the
 * four characters, light and dark: frames at 0, .5, 1, 1.5, 2.5 and 4 s to build/charscreens/<id>__<kind>__<theme>_<ms>.png.
 * Filter with -Pl3only=companion,home.
 */
class CharScreensPlayback {
    @Test fun play() {
        registerAll()
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        val ids = listOf("home", "profile", "companion", "me", "plan", "focus-break", "focus-done", "station-summary").filter { only == null || it in only }
        val dir = File(System.getProperty("l3.out") ?: "build").resolve("charscreens").also { it.mkdirs() }
        val times = listOf(0, 500, 1000, 1500, 2500, 4000)
        for (kind in listOf("g9f", "g9m", "bacm", "bacf")) for ((n, id) in ids.withIndex()) {
            val stage = if (kind.startsWith("g9")) "g9" else "bac"
            val theme = if (n % 2 == 0) "light" else "dark"
            EM.st.static = false; EM.st.motion = "full"; EM.st.stage = stage; EM.st.theme = theme; EM.st.lang = "ar"; EM.st.state = "default"
            EM.st.avatar[stage] = kind
            EM.boot(id, emptyMap(), "default")
            val scene = ImageComposeScene(393, 852, Density(1f)) {
                L3Theme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Box(Modifier.fillMaxSize()) { L3Root(id) } } }
            }
            try {
                scene.render(0); Thread.sleep(1500)
                for (t in times) {
                    val img = scene.render(1L + t * 1_000_000L)
                    dir.resolve("${id}__${kind}__${theme}_%04d.png".format(t)).writeBytes(img.encodeToData(EncodedImageFormat.PNG)!!.bytes)
                    Thread.sleep(120)
                }
            } finally { scene.close() }
        }
        EM.st.static = true
        println("CHAR SCREENS -> $dir")
    }
}
