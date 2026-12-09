package com.ahmadmol.enmath.macrobenchmark

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * E01: Baseline Profile for the current journeys on the `benchmark` build (`.benchmark`, never the student app).
 * Run: gradlew :macrobenchmark:connectedBenchmarkAndroidTest -P android.testInstrumentationRunnerArguments.class=
 * com.ahmadmol.enmath.macrobenchmark.BaselineProfileGenerator, then copy the pulled `*-baseline-prof.txt` to
 * app/src/main/baseline-prof.txt (see evidence/E01/COMMANDS.md). The app keeps its data between iterations, so
 * the first pass walks J01 (first run → Grade 9 → local profile → companion → home) and later passes start at home.
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
    @get:Rule val rule = BaselineProfileRule()

    @Test fun currentJourneys() = rule.collect(packageName = PACKAGE, includeInStartupProfile = true) {
        pressHome()
        startActivityAndWait()
        onboardIfNeeded()
        scrollHomePath()
        openTab("الأدوات")
        openTab("الرئيسية")
    }

    /** Compose recomposes under uiautomator: look the node up fresh on every attempt. */
    private fun MacrobenchmarkScope.tap(text: String, timeout: Long = 3_000, last: Boolean = false): Boolean {
        if (!device.wait(Until.hasObject(By.text(text)), timeout)) return false
        repeat(3) {
            val ok = runCatching {
                val nodes = device.findObjects(By.text(text))
                (if (last) nodes.last() else nodes.first()).click()
            }.isSuccess
            if (ok) {
                device.waitForIdle()
                return true
            }
        }
        return false
    }

    private fun MacrobenchmarkScope.onboardIfNeeded() {
        if (!tap("الصف التاسع")) return
        tap("إنشاء ملف طالب محلي")
        tap("اسم الطالب")
        device.executeShellCommand("input text Profile")
        device.pressEnter()
        tap("إنشاء ملف طالب محلي", last = true)
        tap("لمى")
        tap("احفظ رفيق الرحلة")
        tap("الانتقال إلى الرئيسية", 5_000)
    }

    private fun MacrobenchmarkScope.scrollHomePath() {
        if (!device.wait(Until.hasObject(By.scrollable(true)), 5_000)) return
        val x = device.displayWidth / 2
        val top = device.displayHeight / 4
        val bottom = device.displayHeight * 3 / 4
        repeat(2) {
            device.swipe(x, bottom, x, top, 12)
            device.waitForIdle()
        }
        device.swipe(x, top, x, bottom, 12)
        device.waitForIdle()
    }

    private fun MacrobenchmarkScope.openTab(label: String) {
        tap(label)
    }

    companion object {
        const val PACKAGE = "com.ahmadmol.enmath.benchmark"
    }
}
