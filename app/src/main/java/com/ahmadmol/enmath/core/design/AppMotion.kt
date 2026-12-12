package com.ahmadmol.enmath.core.design

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

internal class AppMotion private constructor(val reduced: Boolean) {
    val entranceOffset = if (reduced) 0.dp else 12.dp
    val selectedElevation = if (reduced) 0.dp else 2.dp
    val entranceEffects = tween<Float>(if (reduced) REDUCED_MS else ENTRANCE_MS, easing = EnterEasing)
    val microEffects = tween<Float>(if (reduced) REDUCED_MS else MICRO_MS)
    val gestureSpatial = if (reduced) snap<Float>() else spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    companion object {
        const val MICRO_MS = 120
        const val ENTRANCE_MS = 200
        const val PAGE_MS = 280
        const val REDUCED_MS = 120
        const val STAGGER_MS = 32
        const val MAX_STAGGER_ITEMS = 6
        const val PRESS_SCALE = 0.97f
        val EnterEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
        val ExitEasing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
        val Standard = AppMotion(reduced = false)
        val Reduced = AppMotion(reduced = true)
    }
}

internal val LocalAppMotion = staticCompositionLocalOf { AppMotion.Standard }
val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
internal fun systemReducesMotion(): Boolean {
    val resolver = LocalContext.current.applicationContext.contentResolver
    val setting = Settings.Global.ANIMATOR_DURATION_SCALE
    fun readSetting() = Settings.Global.getFloat(resolver, setting, 1f) == 0f
    var reduce by remember(resolver) { mutableStateOf(readSetting()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduce = readSetting()
            }
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(setting), false, observer)
        reduce = readSetting()
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduce
}

internal fun AnimatedContentTransitionScope<*>.pagePopEnter(motion: AppMotion): EnterTransition {
    if (motion.reduced) return fadeIn(tween(AppMotion.REDUCED_MS))
    return slideIntoContainer(
        AnimatedContentTransitionScope.SlideDirection.End,
        tween(AppMotion.PAGE_MS, easing = AppMotion.EnterEasing),
    ) { it / 5 } + fadeIn(tween(AppMotion.PAGE_MS))
}

internal fun AnimatedContentTransitionScope<*>.pagePopExit(motion: AppMotion): ExitTransition {
    if (motion.reduced) return fadeOut(tween(AppMotion.REDUCED_MS))
    return slideOutOfContainer(
        AnimatedContentTransitionScope.SlideDirection.End,
        tween(AppMotion.PAGE_MS, easing = AppMotion.ExitEasing),
    ) { it / 5 } + fadeOut(tween(AppMotion.PAGE_MS))
}

/** Supplies an opaque window for a destination and an optional once-only entrance for its content group. */
@Composable
internal fun PageSurface(
    animateEntrance: Boolean = false,
    content: @Composable (entrance: Modifier) -> Unit,
) {
    val entrance = if (animateEntrance) rememberPageEntrance() else Modifier
    Box(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        propagateMinConstraints = true,
    ) { content(entrance) }
}

@Composable
private fun rememberPageEntrance(): Modifier {
    val motion = LocalAppMotion.current
    var entered by rememberSaveable { mutableStateOf(false) }
    val progress = remember { Animatable(if (entered) 1f else 0f) }
    val animating by remember { derivedStateOf { progress.value < 1f } }
    LaunchedEffect(motion) {
        if (progress.value == 1f) return@LaunchedEffect
        // Consume this entry at the start, even if navigation interrupts the entrance.
        entered = true
        progress.animateTo(1f, motion.entranceEffects)
    }
    return if (animating) Modifier.graphicsLayer {
        alpha = progress.value
        translationY = motion.entranceOffset.toPx() * (1f - progress.value)
    } else Modifier
}
