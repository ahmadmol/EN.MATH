package com.ahmadmol.enmath.l3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.Alignment
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Theme
import com.ahmadmol.enmath.l3.core.P
import org.jetbrains.skia.EncodedImageFormat
import java.io.File

/**
 * Visual QA: renders a registered screen exactly as the app draws it, at the prototype's device size (393 × 852 dp, 2×),
 * with the prototype's drawn status bar, to <kmp>/build/renders/<id>__<stage>[__dark].png. No phone, no emulator.
 */
object L3Render {
    val out: File get() = File(System.getProperty("l3.out") ?: "build").resolve("renders").also { it.mkdirs() }

    fun render(id: String, stage: String, theme: String = "light", state: String = "default", p: P = emptyMap(), lang: String = "ar", file: File? = null, taps: List<Pair<Int, Int>> = emptyList()): File {
        EM.st.static = true
        EM.st.stage = stage; EM.st.theme = theme; EM.st.lang = lang; EM.st.state = state
        EM.boot(id, p, state)
        val f = file ?: out.resolve("${id}__$stage${if (theme == "dark") "__dark" else ""}${if (state != "default") "__$state" else ""}.png")
        val scene = ImageComposeScene(786, 1704, Density(2f)) {
            L3Theme {
                androidx.compose.runtime.CompositionLocalProvider(androidx.compose.ui.platform.LocalLayoutDirection provides if (lang == "ar") androidx.compose.ui.unit.LayoutDirection.Rtl else androidx.compose.ui.unit.LayoutDirection.Ltr) {
                    Box(Modifier.fillMaxSize()) {
                        L3Root(id)
                        StatusBar()
                    }
                }
            }
        }
        try {
            var img = scene.render(0)
            for (i in 1..6) img = scene.render(i * 500_000_000L)
            // [taps]: real taps in the pixels of the render (786 × 1704), for the states a student reaches by typing
            var ns = 3_000_000_000L
            for ((x, y) in taps) {
                val at = androidx.compose.ui.geometry.Offset(x.toFloat(), y.toFloat())
                scene.sendPointerEvent(androidx.compose.ui.input.pointer.PointerEventType.Press, at, timeMillis = ns / 1_000_000)
                ns += 60_000_000; scene.render(ns)
                scene.sendPointerEvent(androidx.compose.ui.input.pointer.PointerEventType.Release, at, timeMillis = ns / 1_000_000)
                repeat(3) { ns += 300_000_000; img = scene.render(ns) }
            }
            val data = img.encodeToData(EncodedImageFormat.PNG) ?: error("encode")
            f.writeBytes(data.bytes)
        } finally { scene.close() }
        return f
    }

    /** renders every registered screen of the given prototype sections, both stages (and dark when -Pl3dark=1); -Pl3only=a,b filters ids */
    fun renderSections(vararg secs: String) {
        val only = System.getProperty("l3.only")?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() }?.toSet()
        val dark = System.getProperty("l3.dark") == "1"
        val ids = EM.order.filter { EM.screens[it]!!.sec in secs && (only == null || it in only) }
        val fails = mutableListOf<String>()
        for (id in ids) for (stage in EM.screens[id]!!.stages) for (theme in if (dark) listOf("light", "dark") else listOf("light")) {
            try { render(id, stage, theme) } catch (e: Throwable) { fails += "$id/$stage: ${e::class.simpleName}: ${e.message}"; e.printStackTrace() }
        }
        println("L3Render: ${ids.size} screens rendered to $out")
        if (fails.isNotEmpty()) error("render failures:\n" + fails.joinToString("\n"))
    }
}

/** the prototype's drawn status bar (9:41 + icons), so renders compare 1:1 with the reference screenshots */
@androidx.compose.runtime.Composable
private fun StatusBar() {
    val ink = if (EM.resolve(EM.cur()).dark()) androidx.compose.ui.graphics.Color.White else L3.c.ink
    Row(Modifier.fillMaxWidth().height(28.dp).padding(horizontal = 22.dp), verticalAlignment = Alignment.CenterVertically) {
        BasicText("9:41", style = TextStyle(fontFamily = L3.f.latin, fontWeight = FontWeight.W600, fontSize = 12.sp, color = ink))
    }
}
