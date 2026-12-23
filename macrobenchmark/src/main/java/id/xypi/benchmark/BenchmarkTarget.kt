package id.xypi.benchmark

import android.content.ComponentName
import android.content.Intent
import androidx.test.uiautomator.UiDevice

internal const val TARGET_PACKAGE = "id.xypi"
private const val TARGET_LOCALE_TAG = "id"
private const val MAIN_ACTIVITY = "id.xypi.MainActivity"

// MainActivity hanya punya intent-filter HOME (bukan LAUNCHER), jadi intent eksplisit diperlukan.
internal fun launchIntent(): Intent =
    Intent(Intent.ACTION_MAIN)
        .setComponent(ComponentName(TARGET_PACKAGE, MAIN_ACTIVITY))
        .addCategory(Intent.CATEGORY_HOME)

// Sama dengan R.string.rail_slider_description di app/src/main/res/values/strings.xml.
internal const val RAIL_CONTENT_DESCRIPTION = "Rel huruf. Geser untuk melompat ke huruf."

// Pin locale target ke Indonesia agar selector teks benchmark tidak bergantung locale device.
internal fun pinTargetLocaleToIndonesian(device: UiDevice) {
    val getCommand = "cmd locale get-app-locales $TARGET_PACKAGE"
    val setOutput = if (device.executeShellCommand(getCommand).contains("[$TARGET_LOCALE_TAG]")) {
        ""
    } else {
        device.executeShellCommand(
            "cmd locale set-app-locales $TARGET_PACKAGE --locales $TARGET_LOCALE_TAG",
        ).trim()
    }
    val locales = device.executeShellCommand(getCommand).trim()
    require(locales.contains("[$TARGET_LOCALE_TAG]")) {
        "locale pin failed: expected $TARGET_PACKAGE [$TARGET_LOCALE_TAG], " +
            "got: $locales" +
            if (setOutput.isEmpty()) "" else " (set output: $setOutput)"
    }
}
