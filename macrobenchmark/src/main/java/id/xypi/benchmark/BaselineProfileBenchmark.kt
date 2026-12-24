package id.xypi.benchmark

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Menghasilkan baseline profile dari jalur nyata: cold start drawer, scroll,
// seret rel huruf, lalu halaman Pengaturan > Batas aplikasi.
// Jalankan: ./gradlew :macrobenchmark:generateBaselineProfile
@RunWith(AndroidJUnit4::class)
class BaselineProfileBenchmark {
    @get:Rule
    val baselineProfileRule = BaselineProfileRule()

    @Test
    fun generate() = baselineProfileRule.collect(
        packageName = TARGET_PACKAGE,
        maxIterations = 10,
        stableIterations = 3,
    ) {
        pinTargetLocaleToIndonesian(device)
        startActivityAndWait(launchIntent())
        skipOnboardingIfShown()

        val x = (device.displayWidth * 0.35f).toInt()
        val top = (device.displayHeight * 0.30f).toInt()
        val bottom = (device.displayHeight * 0.70f).toInt()
        onElement(timeoutMs = 15_000) { isScrollable }
        device.swipe(x, bottom, x, top, 20)
        device.swipe(x, top, x, bottom, 20)

        val rail = requireNotNull(
            onElementOrNull(timeoutMs = 15_000) {
                contentDescription?.toString() == RAIL_CONTENT_DESCRIPTION
            },
        ) { "locale pin failed / expected Indonesian UI: letter rail" }
        val bounds = rail.visibleBounds
        val railX = bounds.centerX()
        val upper = bounds.top + (bounds.height() * 0.25f).toInt()
        val lower = bounds.top + (bounds.height() * 0.75f).toInt()
        device.drag(railX, upper, railX, lower, 30)
        device.drag(railX, lower, railX, upper, 30)

        requireNotNull(
            onElementOrNull(timeoutMs = 10_000) {
                contentDescription?.toString() == "Pengaturan"
            },
        ) { "locale pin failed / expected Indonesian UI: Settings button" }.click()
        requireNotNull(
            onElementOrNull(timeoutMs = 10_000) {
                text?.toString() == "Batas aplikasi"
            },
        ) { "locale pin failed / expected Indonesian UI: App limits row" }.click()
        device.swipe(x, bottom, x, top, 20)
        device.swipe(x, top, x, bottom, 20)
    }

    // Di API < 34 Macrobenchmark memasang ulang APK (data ter-reset), sehingga
    // onboarding bisa muncul lagi di tengah koleksi.
    private fun androidx.benchmark.macro.MacrobenchmarkScope.skipOnboardingIfShown() {
        fun findText(text: String) = (1..25).firstNotNullOfOrNull {
            device.findObject(By.text(text)) ?: run {
                Thread.sleep(200)
                null
            }
        }
        if (findText("Lewati") == null) return
        repeat(3) {
            findText("Lewati")?.click()
            device.waitForIdle(2_000)
        }
        findText("Selesai")?.click()
        device.waitForIdle(2_000)
    }
}
