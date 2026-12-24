package id.xypi.data

object SessionDurationLogic {
    val PRESETS = listOf(15, 30, 60)

    fun customMinutesOrNull(text: String): Int? =
        text.trim().toIntOrNull()?.takeIf { it in 1..120 }
}
