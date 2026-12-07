package com.ahmadmol.enmath.core.design

import android.content.pm.ApplicationInfo

/**
 * The jank probe registers an exported broadcast receiver so that `adb shell am broadcast` can drive it.
 * Its implementation lives only in the `qaProbe` source set (debug, w1Qa, benchmark); the release
 * build compiles a no-op stub. This runtime gate is a second line of defence for those QA builds.
 */
fun jankProbeEnabledFor(packageName: String, applicationFlags: Int): Boolean =
    (applicationFlags and ApplicationInfo.FLAG_DEBUGGABLE) != 0 || packageName.endsWith(".benchmark")
