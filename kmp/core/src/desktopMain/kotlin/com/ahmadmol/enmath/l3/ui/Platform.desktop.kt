package com.ahmadmol.enmath.l3.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

@Composable
actual fun PlatformBack(enabled: Boolean, onBack: () -> Unit) {}

@Composable
actual fun platformInsets(): Insets = Insets(28.dp, 18.dp)

@Composable
actual fun SystemBarIcons(lightIcons: Boolean) {}

internal actual val fixedLines: Boolean get() = false
internal actual val reversesInline: Boolean get() = true
