package com.ahmadmol.enmath.core.navigation

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable as navComposable
import com.ahmadmol.enmath.core.design.PageSurface

/** Registers an app page with the same opaque backing for forward and predictive navigation. */
internal fun NavGraphBuilder.composable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
) {
    navComposable(route, arguments = arguments, deepLinks = deepLinks) { entry ->
        PageSurface { content(entry) }
    }
}
