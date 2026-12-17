package com.ahmadmol.enmath.android

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.L3Theme
import com.ahmadmol.enmath.l3.registerAll
import com.ahmadmol.enmath.l3.ui.Char
import com.ahmadmol.enmath.l3.ui.ClipDiagnostics
import com.ahmadmol.enmath.l3.ui.L3Root
import kotlinx.coroutines.delay

/**
 * DEBUG BUILD ONLY (src/debug: never in the release APK). The character lab for the phone QA of L3.13-RC3, driven
 * over USB with `adb shell am start -n com.ahmadmol.enmath.l3/com.ahmadmol.enmath.android.CharLabActivity --es mode …`:
 *  - grid:   every character × state (--es kinds, --es moods, --ei size), scrollable, so figures leave the screen;
 *  - cycle:  the four characters, the state changing every --ei cycleMs (fast transitions and replays);
 *  - screen: a real screen (--es id home) with the character chosen by --es kind.
 * --es theme light|dark, --es motion full|reduced. Counters on screen and in logcat (tag CharLab). It does not save
 * anything (the app keeps no data on the device).
 */
class CharLabActivity : ComponentActivity() {
    private var cfg by mutableStateOf(Cfg())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ClipDiagnostics.log = { Log.i("CharLab", it) }
        registerAll()
        cfg = Cfg.of(intent)
        setContent { Lab(cfg) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        cfg = Cfg.of(intent)
    }
}

private val STATES = listOf("idle", "welcome", "study", "focus", "think", "cheer", "correct", "wrong", "retry", "success", "celebrate", "achieve", "rest")
private val KINDS = listOf("g9f", "g9m", "bacm", "bacf")

private data class Cfg(
    val mode: String = "grid", val kinds: List<String> = KINDS, val moods: List<String> = STATES, val size: Int = 150,
    val cycleMs: Int = 1500, val id: String = "home", val kind: String = "g9f", val theme: String = "light", val motion: String = "full", val n: Long = 0,
) {
    companion object {
        fun of(i: Intent) = Cfg(
            mode = i.getStringExtra("mode") ?: "grid",
            kinds = i.getStringExtra("kinds")?.split(',') ?: KINDS,
            moods = i.getStringExtra("moods")?.split(',') ?: STATES,
            size = i.getIntExtra("size", 150), cycleMs = i.getIntExtra("cycleMs", 1500),
            id = i.getStringExtra("id") ?: "home", kind = i.getStringExtra("kind") ?: "g9f",
            theme = i.getStringExtra("theme") ?: "light", motion = i.getStringExtra("motion") ?: "full",
            n = System.nanoTime(),
        )
    }
}

@Composable
private fun Lab(c: Cfg) {
    EM.st.static = false; EM.st.theme = c.theme; EM.st.motion = c.motion; EM.st.lang = "ar"
    key(c.n) {
        if (c.mode == "screen") {
            val stage = if (c.kind.startsWith("g9")) "g9" else "bac"
            remember { EM.st.stage = stage; EM.st.avatar[stage] = c.kind; EM.boot(c.id); 0 }
            Box(Modifier.fillMaxSize()) { L3Root(c.id); Stats(Modifier.align(Alignment.BottomStart)) }
        } else L3Theme {
            Box(Modifier.fillMaxSize().background(L3.c.bg).safeDrawingPadding()) {
                if (c.mode == "cycle") Cycle(c) else Grid(c)
                Stats(Modifier.align(Alignment.BottomStart))
            }
        }
    }
}

@Composable
private fun Grid(c: Cfg) {
    val cells = remember(c) { c.moods.flatMap { m -> c.kinds.map { k -> k to m } } }
    LazyVerticalGrid(GridCells.Adaptive((c.size + 8).dp), Modifier.fillMaxSize()) {
        items(cells, key = { "${it.first}/${it.second}" }) { (k, m) ->
            Column(Modifier.padding(4.dp, 18.dp, 4.dp, 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Char(k, m, c.size.dp)
                BasicText("$k · $m", style = TextStyle(fontSize = 10.sp, color = L3.c.ink3))
            }
        }
    }
}

@Composable
private fun Cycle(c: Cfg) {
    var i by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(c.cycleMs.toLong()); i++ } }
    val mood = c.moods[i % c.moods.size]
    Column(Modifier.fillMaxSize().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        BasicText("${i + 1} · $mood", style = TextStyle(fontSize = 14.sp, color = L3.c.ink))
        for (row in c.kinds.chunked(2)) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (k in row) Box(Modifier.size(c.size.dp + 16.dp).padding(top = 28.dp), contentAlignment = Alignment.Center) { Char(k, mood, c.size.dp) }
        }
    }
}

@Composable
private fun Stats(modifier: Modifier) {
    var t by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        while (true) {
            val d = ClipDiagnostics
            t = "alive ${d.alive} · decoded ${d.decoded} · released ${d.released} · failed ${d.failed} · decode avg ${if (d.decoded > 0) d.decodeMsTotal / d.decoded else 0} max ${d.decodeMsMax} ms"
            Log.i("CharLab", "stats $t")
            delay(2000)
        }
    }
    BasicText(t, modifier.background(Color(0xAA000000)).padding(6.dp, 3.dp), style = TextStyle(fontSize = 10.sp, color = Color.White))
}
