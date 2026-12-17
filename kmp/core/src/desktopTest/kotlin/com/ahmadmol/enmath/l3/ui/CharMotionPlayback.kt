package com.ahmadmol.enmath.l3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3Theme
import org.jetbrains.skia.EncodedImageFormat
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * QA (no phone): plays the four characters' real motion on the desktop renderer, frame by frame at 24 fps, and
 * writes the frames to build/charmotion/<theme>/ (assembled into a video outside the test). Rows: states whose motion
 * is a filmed clip (wave, jump: tall), a motion plan (Leen's / Salma's idle and thumbs-up), and the return to idle.
 */
class CharMotionPlayback {
    private val kinds = listOf("g9f", "g9m", "bacm", "bacf")
    private val moods = listOf("welcome", "celebrate", "cheer", "idle")

    @Test fun decisions() {
        // the site's decision for these figures (EMA.char at 160 px, motion on)
        val ways = kinds.associateWith { k -> moods.associateWith { m -> decide(k, m, true, false, 160.dp).let { w -> when (w) { is Way.Clip -> "clip:" + w.motion; is Way.Track -> "plan:" + w.motion; else -> "pose" } } } }
        println("CHAR WAYS $ways")
        assertEquals("clip:wave", ways["bacf"]!!["welcome"]); assertEquals("plan:idle", ways["bacf"]!!["idle"]); assertEquals("clip:idle", ways["bacm"]!!["idle"])
        assertEquals("plan:thumbs", ways["g9f"]!!["cheer"]); assertEquals("clip:jump", ways["g9m"]!!["celebrate"])
        assertEquals("pose", decide("bacf", "welcome", false, false, 160.dp).let { if (it is Way.Pose) "pose" else "x" })   // Reduced Motion
        assertEquals("pose", decide("bacf", "welcome", true, true, 160.dp).let { if (it is Way.Pose) "pose" else "x" })    // bust
        assertEquals("pose", decide("bacf", "welcome", true, false, 64.dp).let { if (it is Way.Pose) "pose" else "x" })    // small
    }

    @Test fun play() {
        for (theme in listOf("light", "dark")) {
            EM.st.static = false; EM.st.motion = "full"; EM.st.theme = theme; EM.st.lang = "ar"
            val dir = File(System.getProperty("l3.out") ?: "build").resolve("charmotion/$theme").also { it.deleteRecursively(); it.mkdirs() }
            val bg = if (theme == "dark") Color(0xFF12141C) else Color(0xFFF6F7FA)
            val scene = ImageComposeScene(4 * 170, 4 * 190, Density(1f)) {
                L3Theme {
                    Column(Modifier.fillMaxSize().background(bg)) {
                        for (m in moods) Row { for (k in kinds) Box(Modifier.size(170.dp, 190.dp).padding(5.dp, 25.dp, 5.dp, 5.dp)) { Char(k, m, 160.dp) } }
                    }
                }
            }
            try {
                scene.render(0)
                Thread.sleep(2500)   // the clips are read and decoded off the frame clock (real time)
                var t = 1L
                val step = 1_000_000_000L / 24
                for (i in 0 until 24 * 12) {   // 12 s: gestures, returns to idle, idle replays
                    val img = scene.render(t + i * step)
                    if (i == 0) Thread.sleep(300)
                    dir.resolve("f%04d.png".format(i)).writeBytes(img.encodeToData(EncodedImageFormat.PNG)!!.bytes)
                    if (i % 24 == 0) Thread.sleep(150)   // lets idle clips decode when a gesture ends
                }
            } finally { scene.close() }
            println("CHAR PLAYBACK $theme -> $dir")
        }
        EM.st.static = true
    }
}
