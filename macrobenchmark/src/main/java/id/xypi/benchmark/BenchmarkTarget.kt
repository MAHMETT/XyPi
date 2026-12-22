package id.xypi.benchmark

import android.content.ComponentName
import android.content.Intent

internal const val TARGET_PACKAGE = "id.xypi"
private const val MAIN_ACTIVITY = "id.xypi.MainActivity"

// MainActivity hanya punya intent-filter HOME (bukan LAUNCHER), jadi intent eksplisit diperlukan.
internal fun launchIntent(): Intent =
    Intent(Intent.ACTION_MAIN)
        .setComponent(ComponentName(TARGET_PACKAGE, MAIN_ACTIVITY))
        .addCategory(Intent.CATEGORY_HOME)

// Sama dengan R.string.rail_slider_description di app/src/main/res/values/strings.xml.
internal const val RAIL_CONTENT_DESCRIPTION = "Rel huruf. Geser untuk melompat ke huruf."
