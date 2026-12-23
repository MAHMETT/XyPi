package id.xypi.benchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RailDragBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun dragAlphabetRail() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        startupMode = StartupMode.WARM,
        iterations = 10,
        setupBlock = {
            pinTargetLocaleToIndonesian(device)
            pressHome()
        },
    ) {
        startActivityAndWait(launchIntent())
        // Cari rel lewat contentDescription agar posisi kiri/kanan mengikuti pengaturan; fallback: x = displayWidth - 24dp.
        val rail = requireNotNull(
            onElementOrNull(timeoutMs = 15_000) {
                contentDescription?.toString() == RAIL_CONTENT_DESCRIPTION
            },
        ) { "locale pin failed / expected Indonesian UI: letter rail" }
        val bounds = rail.visibleBounds
        val x = bounds.centerX()
        val upper = bounds.top + (bounds.height() * 0.25f).toInt()
        val lower = bounds.top + (bounds.height() * 0.75f).toInt()
        repeat(2) {
            device.drag(x, upper, x, lower, 30)
            device.drag(x, lower, x, upper, 30)
        }
    }
}
