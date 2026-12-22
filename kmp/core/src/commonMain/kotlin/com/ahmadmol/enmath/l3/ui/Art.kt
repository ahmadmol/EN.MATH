package com.ahmadmol.enmath.l3.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.core.L3
import com.ahmadmol.enmath.l3.core.Mo
import com.ahmadmol.enmath.l3.res.Res
import com.ahmadmol.enmath.l3.res.allDrawableResources
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private fun drawable(name: String): DrawableResource? = Res.allDrawableResources[name]

/** EMA.ill(name, {size}): one of the 80 soft-clay illustrations (rasterised from the prototype's SVG at 480 px). */
@Composable
fun Ill(name: String, size: Dp = 96.dp, modifier: Modifier = Modifier, label: String? = null) {
    val res = drawable("ill_" + name.replace('-', '_').lowercase()) ?: drawable("ill_sparkle") ?: return
    Image(
        painterResource(res), contentDescription = label, contentScale = ContentScale.Fit,
        modifier = modifier.size(size),
    )
}

val MOOD_ALIAS = mapOf("idle" to "idle", "wave" to "welcome", "think" to "think", "hint" to "think", "correct" to "correct", "wrong" to "wrong", "streak" to "cheer", "sleep" to "rest")
val MOODS = listOf("idle", "welcome", "think", "correct", "wrong", "cheer", "celebrate", "study", "focus", "retry", "rest", "success", "achieve")

/** The four characters (EMA.CHARS). */
object Chars {
    class C(val stage: String, val ar: String, val en: String, val dAr: String, val dEn: String, val lively: Boolean, val girl: Boolean)
    val all = linkedMapOf(
        "g9f" to C("g9", "لين", "Leen", "طالبة في التاسع، نشيطة ومتفائلة", "Grade 9, bright and upbeat", true, true),
        "g9m" to C("g9", "يزن", "Yazan", "طالب في التاسع، فضولي ومرح", "Grade 9, curious and playful", true, false),
        "bacm" to C("bac", "كريم", "Karim", "طالب بكالوريا، هادئ ومنظّم", "BAC, calm and organised", false, false),
        "bacf" to C("bac", "سلمى", "Salma", "طالبة بكالوريا، مركّزة وواثقة", "BAC, focused and confident", false, true),
    )
}

/**
 * EMA.char(kind, mood, {size, crop}): the 3D character render with its light effects, as the prototype composes it.
 * crop "bust" = head and shoulders (the image scaled 156 %), otherwise the whole figure. Moves like the CSS keyframes.
 */
@Composable
fun Char(kind: String, mood: String = "idle", size: Dp = 120.dp, crop: String = "half", modifier: Modifier = Modifier, label: String? = null, anim: Boolean = true) {
    val k = if (kind in Chars.all) kind else "g9f"
    val m = if (mood in MOODS) mood else MOOD_ALIAS[mood] ?: "idle"
    val bust = crop == "bust"
    // all four characters: the approved poses with the site's photo-character motion (PhotoChar.kt)
    if (isPhoto(k)) { PhotoChar(k, m, size, modifier, bust, anim, label); return }
    val res = drawable((if (bust) "charb_" else "char_") + k + "_" + m) ?: return
    val still = !anim || Mo.still
    val calm = Chars.all[k]?.lively == false
    val breathe = if (calm || m == "rest") 6000 else 4400
    val inf = rememberInfiniteTransition(label = "ch")
    val br = if (still || m == "celebrate" || m == "think") null else inf.animateFloat(0f, 1f, infiniteRepeatable(tween(breathe, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "br")
    val tilt = if (!still && m == "think") inf.animateFloat(0f, 1f, infiniteRepeatable(tween(2300, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "tl") else null
    val jump = if (!still && m == "celebrate" && !calm) inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1300, easing = LinearEasing)), label = "jp") else null
    val enter = remember(k, m) { Animatable(if (still) 1f else 0f) }
    LaunchedEffect(k, m, still) {
        if (!still) enter.animateTo(1f, tween(if (m == "welcome") 700 else if (m == "wrong") 550 else 620, easing = CubicBezierEasing(.34f, 1.5f, .5f, 1f)))
    }
    Box(modifier.size(size).then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)) {
        Image(
            painterResource(res), null, contentScale = ContentScale.Fit,
            modifier = Modifier.size(size).graphicsLayer {
                transformOrigin = TransformOrigin(.5f, .92f)
                val h = size.toPx()
                var ty = 0f; var sx = 1f; var sy = 1f; var rot = 0f; var tx = 0f; var a = 1f
                br?.value?.let { ty -= .01f * h * it; sx += .012f * it; sy -= .006f * it }
                tilt?.value?.let { rot = -1.6f * it }
                jump?.value?.let { v ->
                    // ch3-jump: 0,100% 0 · 30% −6% (1.02,.98) · 55% 0 (1.03,.97) · 70% −1.5%
                    fun seg(a0: Float, a1: Float, v0: Float, v1: Float) = v0 + (v1 - v0) * ((v - a0) / (a1 - a0))
                    ty = h * when { v < .3f -> seg(0f, .3f, 0f, -.06f); v < .55f -> seg(.3f, .55f, -.06f, 0f); v < .7f -> seg(.55f, .7f, 0f, -.015f); else -> seg(.7f, 1f, -.015f, 0f) }
                }
                val e = enter.value
                if (!still && e < 1f) when (m) {
                    "welcome" -> { ty += h * .1f * (1f - e); a = e.coerceIn(0f, 1f) }
                    "correct", "cheer", "success", "achieve" -> { val s = .86f + .14f * e; sx *= s; sy *= s; ty += h * .04f * (1f - e) }
                    "celebrate" -> if (calm) { val s = .86f + .14f * e; sx *= s; sy *= s }
                    "wrong" -> { val w = 1f - e; tx = h * .03f * kotlin.math.sin(e * 3.1416f * 3f) * w; rot = 2f * kotlin.math.sin(e * 3.1416f * 3f) * w }
                }
                translationY = ty; translationX = tx; scaleX = sx; scaleY = sy; rotationZ = rot; alpha = a
            },
        )
    }
}

/** ui.cmp: the student's companion, honouring presence (full / quiet / hidden). */
@Composable
fun Cmp(mood: String = "idle", size: Dp = 96.dp, crop: String? = null, force: Boolean = false, char: String? = null, modifier: Modifier = Modifier, label: String? = null) {
    val pres = EM.st.presence[EM.st.stage]
    if (pres == "hidden" && !force) return
    val cr = crop ?: if (size < 72.dp) "bust" else "half"
    val s = if (cr == "bust") size else (size.value * 1.1f).let { kotlin.math.round(it) }.dp
    Char(char ?: EM.st.avatar[EM.st.stage] ?: "g9f", mood, s, cr, modifier, label)
}

/** ui.mark: the brand mark (two rounded squares → eight-point star, with a dot). */
@Composable
fun Mark(size: Dp = 40.dp, modifier: Modifier = Modifier, fill: Color = LocalInk.current, dot: Color = L3.c.bg) {
    Canvas(modifier.size(size)) {
        val k = this.size.width / 100f
        val r = CornerRadius(10 * k)
        for (a in listOf(0f, 45f)) rotate(a, Offset(50 * k, 50 * k)) { drawRoundRect(fill, Offset(18 * k, 18 * k), Size(64 * k, 64 * k), r) }
        drawCircle(dot, 12 * k, Offset(50 * k, 50 * k))
    }
}

/** the stars of a station: [n] of 3, the missing ones grey. [pop] = they land one after another (a result screen) */
@Composable
fun Stars(n: Int, size: Dp, modifier: Modifier = Modifier, gap: Dp = 2.dp, pop: Boolean = false) {
    val label = com.ahmadmol.enmath.l3.core.EM.t("$n من 3 نجوم", "$n of 3 stars")
    androidx.compose.foundation.layout.Row(
        modifier.semantics(mergeDescendants = true) { contentDescription = label },
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(gap), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        repeat(3) { i ->
            val on = i < n
            val still = !pop || !on || com.ahmadmol.enmath.l3.core.Mo.still
            val a = remember { androidx.compose.animation.core.Animatable(if (still) 1f else 0f) }
            androidx.compose.runtime.LaunchedEffect(Unit) {
                if (!still) { kotlinx.coroutines.delay(350L + i * 180L); a.animateTo(1f, androidx.compose.animation.core.tween(com.ahmadmol.enmath.l3.core.Mo.lg, easing = com.ahmadmol.enmath.l3.core.Mo.spring2)) }
            }
            // the middle one stands a little higher and larger on a result screen
            val big = pop && i == 1
            Ill("star", if (big) size * 1.25f else size, Modifier.graphicsLayer {
                scaleX = a.value; scaleY = a.value; alpha = if (on) a.value.coerceIn(0f, 1f) else .38f
                if (!on) colorFilter = androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) })
            })
        }
    }
}
