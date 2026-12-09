package com.ahmadmol.enmath.macrobenchmark

import android.os.Build
import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule val benchmark = MacrobenchmarkRule()

    /** With the app's Baseline Profile (fails if the APK has none). */
    @Test fun coldStartup() = cold(CompilationMode.Partial(baselineProfileMode = BaselineProfileMode.Require))

    /** E01 "before": the same start with no ahead-of-time compilation at all. */
    @Test fun coldStartupNoProfile() = cold(CompilationMode.None())

    private fun cold(mode: CompilationMode) {
        check(Build.VERSION.SDK_INT >= 31) { "Frame overrun requires Android 12 or later" }
        benchmark.measureRepeated(
            packageName = "com.ahmadmol.enmath.benchmark",
            metrics = listOf(StartupTimingMetric(), FrameTimingMetric()),
            compilationMode = mode,
            iterations = 10,
            startupMode = StartupMode.COLD,
            setupBlock = { pressHome() },
        ) {
            startActivityAndWait()
        }
    }
}
