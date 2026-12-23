package id.xypi.limit

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExemptPackagesTest {
    @Test
    fun ownPackageIsExempt() {
        assertTrue(ExemptPackages.isExempt("id.xypi", "id.xypi", null))
    }

    @Test
    fun settingsAndContactsAreExempt() {
        assertTrue(ExemptPackages.isExempt("com.android.settings", "id.xypi", null))
        assertTrue(ExemptPackages.isExempt("com.android.contacts", "id.xypi", null))
    }

    @Test
    fun defaultDialerIsExempt() {
        assertTrue(
            ExemptPackages.isExempt(
                "com.google.android.dialer",
                "id.xypi",
                "com.google.android.dialer",
            ),
        )
    }

    @Test
    fun ordinaryAppIsNotExempt() {
        assertFalse(ExemptPackages.isExempt("com.instagram.android", "id.xypi", null))
        assertFalse(
            ExemptPackages.isExempt(
                "com.instagram.android",
                "id.xypi",
                "com.google.android.dialer",
            ),
        )
    }
}
