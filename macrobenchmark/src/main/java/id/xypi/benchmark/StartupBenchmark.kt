package id.xypi.benchmark

import androidx.benchmark.macro.ExperimentalMetricApi
import androidx.benchmark.macro.MemoryUsageMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule
    val benchmarkRule = MacrobenchmarkRule()

    @OptIn(ExperimentalMetricApi::class)
    @Test
    fun coldStart() = benchmarkRule.measureRepeated(
        packageName = TARGET_PACKAGE,
        metrics = listOf(
            StartupTimingMetric(),
            // API 1.5.0 belum punya PSS total; MemoryUsageMetric.Mode.Last melaporkan komponen RSS/heap/GPU (KB).
            MemoryUsageMetric(MemoryUsageMetric.Mode.Last),
        ),
        startupMode = StartupMode.COLD,
        iterations = 10,
        // killProcess (bukan pressHome): syarat COLD adalah proses target mati total sebelum iterasi.
        setupBlock = { killProcess() },
    ) {
        startActivityAndWait(launchIntent())
    }
}
