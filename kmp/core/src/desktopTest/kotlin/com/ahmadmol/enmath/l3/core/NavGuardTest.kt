package com.ahmadmol.enmath.l3.core

import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Navigation bursts (kmp-ai-kit, docs/testing.md): rapid taps must not stack the same screen, sheet or dialog twice. */
class NavGuardTest {
    @BeforeTest fun setUp() {
        EM.reg(ScreenDef("home", "home", "الرئيسية", nav = true, tab = "home") { _, _ -> })
        EM.reg(ScreenDef("ng-a", "home", "أ") { _, _ -> })
        EM.reg(ScreenDef("ng-b", "home", "ب") { _, _ -> })
        EM.reg(ScreenDef("ng-sheet", "home", "ورقة", overlay = true, base = "home") { _, _ -> })
        EM.boot("home")
    }

    @Test fun fiveTapsOnOneCardOpenOneScreen() {
        repeat(5) { EM.go("ng-a", mapOf("id" to "1")) }
        assertEquals(listOf("home", "ng-a"), EM.stack.map { it.id })
    }

    @Test fun sameScreenWithOtherParamsStillOpens() {
        EM.go("ng-a", mapOf("id" to "1"))
        EM.go("ng-a", mapOf("id" to "2"))
        assertEquals(3, EM.stack.size)
    }

    @Test fun replaceIsNotBlocked() {
        EM.go("ng-a")
        EM.go("ng-a", replace = true)
        assertEquals(listOf("home", "ng-a"), EM.stack.map { it.id })
    }

    @Test fun programmaticChainStillRuns() {
        // a flow that moves on at once (go, then go elsewhere) is not a double tap and must not be dropped
        EM.go("ng-a"); EM.go("ng-b")
        assertEquals(listOf("home", "ng-a", "ng-b"), EM.stack.map { it.id })
    }

    @Test fun doubleTapOpensOneSheetAndOneDialog() {
        EM.go("ng-sheet"); EM.go("ng-sheet")
        assertEquals(1, EM.overlays.size)
        EM.dialog("عنوان", "نص"); EM.dialog("عنوان", "نص")
        assertEquals(2, EM.overlays.size)
    }

    @Test fun backAfterBurstReturnsHome() {
        repeat(5) { EM.go("ng-a") }
        EM.back()
        assertEquals(listOf("home"), EM.stack.map { it.id })
    }
}
