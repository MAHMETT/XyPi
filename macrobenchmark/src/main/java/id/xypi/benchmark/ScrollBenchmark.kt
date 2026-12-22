package id.xypi.benchmark

import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScrollBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @Test
    fun scrollDrawer() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(FrameTimingMetric()),
        startupMode = StartupMode.WARM,
        iterations = 10,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait(launchIntent())
        // Menunggu daftar aplikasi selesai dimuat dan dapat di-scroll.
        onElement(timeoutMs = 15_000) { isScrollable }

        val x = (device.displayWidth * 0.35f).toInt()
        val top = (device.displayHeight * 0.30f).toInt()
        val bottom = (device.displayHeight * 0.70f).toInt()
        repeat(3) {
            device.swipe(x, bottom, x, top, 20)
            device.swipe(x, top, x, bottom, 20)
        }
    }
}
