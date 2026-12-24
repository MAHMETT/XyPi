package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyLimitLogicTest {
    @Test
    fun decodeUsedMapParsesValidLines() {
        assertEquals(
            mapOf("com.a" to 60L, "com.b" to 1234L),
            DailyLimitLogic.decodeUsedMap("com.a\t60\ncom.b\t1234"),
        )
        assertEquals(emptyMap<String, Long>(), DailyLimitLogic.decodeUsedMap(""))
    }

    @Test
    fun decodeUsedMapIgnoresBrokenLines() {
        val encoded = "rusak\ntanpa-tab\ncom.a\t60\ncom.b\tbukan-angka\ncom.c\t-5\ncom.d\t0\n\t10\ncom.e\t90"
        assertEquals(
            mapOf("com.a" to 60L, "com.e" to 90L),
            DailyLimitLogic.decodeUsedMap(encoded),
        )
    }
}
