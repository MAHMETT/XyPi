package id.xypi.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val PRIMARY = "UserHandle{0}"

private fun entry(pkg: String, cls: String = "Main", label: String = pkg, profile: String = PRIMARY) =
    AppEntry(pkg, cls, label, profile)

private fun node(
    text: String,
    clickable: Boolean = true,
    enabled: Boolean = true,
    visible: Boolean = true,
) = NodeText(text, clickable, enabled, visible)

private fun snapshot(vararg nodes: NodeText, windowPackage: String? = "com.android.settings") =
    ScreenSnapshot(windowPackage, nodes.toList())

class CleanerAutomationLogicTest {
    private val target = CleanerRunTarget("com.android.chrome", "Chrome", 100L)

    @Test
    fun buildRunQueueOnlyCleanablePreservesOrderAndCarriesBeforeBytes() {
        val a = entry("com.a", label = "A")
        val b = entry("com.b", label = "B")
        val excluded = entry("com.excluded", label = "Excluded")
        val rows = listOf(
            CleanerRow(b, 20L),
            CleanerRow(a, 100L),
            CleanerRow(excluded, 300L),
            CleanerRow(entry("com.zero"), 0L),
            CleanerRow(entry("com.unknown"), null),
        )
        val queue = CleanerAutomationLogic.buildRunQueue(
            rows,
            excludedKeys = setOf(excluded.identityKey()),
        )
        assertEquals(
            listOf(
                CleanerRunTarget("com.b", "B", 20L),
                CleanerRunTarget("com.a", "A", 100L),
            ),
            queue,
        )
    }

    @Test
    fun waitAppInfoWithoutIdentityWaitsEvenWhenStorageNodePresent() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_APP_INFO,
            target,
            snapshot(
                node("Storage & cache"),
                node("Chrome"),
            ),
        )
        assertEquals(AutomationAction.Wait, action)
    }

    @Test
    fun waitAppInfoRequiresExactTrimmedIdentity() {
        assertEquals(
            AutomationAction.Wait,
            CleanerAutomationLogic.decide(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("  com.android.chrome.extra  "), node("Storage & cache")),
            ),
        )
        val matched = CleanerAutomationLogic.decide(
            Step.WAIT_APP_INFO,
            target,
            snapshot(node("  com.android.chrome  "), node("Storage & cache")),
        )
        assertEquals(AutomationAction.ClickStorage("Storage & cache"), matched)
    }

    @Test
    fun waitAppInfoIdentityWithClickableStorageClicksStorage() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_APP_INFO,
            target,
            snapshot(
                node("com.android.chrome", clickable = false),
                node("Storage", clickable = true),
            ),
        )
        assertEquals(AutomationAction.ClickStorage("Storage"), action)
    }

    @Test
    fun waitAppInfoStorageLabelsCaseInsensitiveIncludingIndonesian() {
        assertEquals(
            AutomationAction.ClickStorage("PENYIMPANAN"),
            CleanerAutomationLogic.decide(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("com.android.chrome"), node("PENYIMPANAN")),
            ),
        )
    }

    @Test
    fun waitAppInfoPenyimpananAmpersandCacheLabelClicksStorage() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_APP_INFO,
            target,
            snapshot(
                node("com.android.chrome"),
                node("Penyimpanan & cache", clickable = true, enabled = true, visible = true),
            ),
        )
        assertEquals(AutomationAction.ClickStorage("Penyimpanan & cache"), action)
    }

    @Test
    fun waitAppInfoStoragePresentButNotClickableWaits() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_APP_INFO,
            target,
            snapshot(
                node("com.android.chrome"),
                node("Storage & cache", clickable = false),
            ),
        )
        assertEquals(AutomationAction.Wait, action)
    }

    @Test
    fun waitStoragePageClearCacheEnabledClicksClearCache() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_STORAGE_PAGE,
            target,
            snapshot(
                node("Manage space"),
                node("Clear cache"),
                node("Clear storage"),
            ),
        )
        assertEquals(AutomationAction.ClickClearCache("Clear cache"), action)
    }

    @Test
    fun waitStoragePageIndonesianClearCacheClicks() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_STORAGE_PAGE,
            target,
            snapshot(node("Hapus cache")),
        )
        assertEquals(AutomationAction.ClickClearCache("Hapus cache"), action)
    }

    @Test
    fun waitStoragePageClearCacheDisabledAborts() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_STORAGE_PAGE,
            target,
            snapshot(node("Clear cache", enabled = false)),
        )
        assertEquals(AutomationAction.AbortStep("clear-cache-disabled"), action)
    }

    @Test
    fun waitStoragePageClearCacheNotVisibleWaits() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_STORAGE_PAGE,
            target,
            snapshot(node("Clear cache", clickable = true, enabled = true, visible = false)),
        )
        assertEquals(AutomationAction.Wait, action)
    }

    @Test
    fun denylistOnlyScreenNeverClicks() {
        val denylist = listOf(
            "Clear storage",
            "Hapus penyimpanan",
            "Hapus data",
            "Delete data",
        )
        for (text in denylist) {
            val storagePage = CleanerAutomationLogic.decide(
                Step.WAIT_STORAGE_PAGE,
                target,
                snapshot(node(text)),
            )
            assertFalse(storagePage is AutomationAction.ClickClearCache)
            assertFalse(storagePage is AutomationAction.ClickStorage)
            assertEquals(AutomationAction.Wait, storagePage)

            val appInfo = CleanerAutomationLogic.decide(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("com.android.chrome"), node(text)),
            )
            assertFalse(appInfo is AutomationAction.ClickClearCache)
            assertFalse(appInfo is AutomationAction.ClickStorage)
            assertEquals(AutomationAction.Wait, appInfo)
        }
    }

    @Test
    fun denylistIsNotChosenWhenClearCacheAlsoPresent() {
        val action = CleanerAutomationLogic.decide(
            Step.WAIT_STORAGE_PAGE,
            target,
            snapshot(
                node("Clear storage"),
                node("Clear cache"),
            ),
        )
        assertEquals(AutomationAction.ClickClearCache("Clear cache"), action)
    }

    @Test
    fun decideAppInfoUsesRememberedIdentityWhenPackageTextNotVisible() {
        val snapshotWithStorage = snapshot(node("Storage & cache"))
        assertEquals(
            AutomationAction.Wait,
            CleanerAutomationLogic.decide(Step.WAIT_APP_INFO, target, snapshotWithStorage),
        )
        assertEquals(
            AutomationAction.ClickStorage("Storage & cache"),
            CleanerAutomationLogic.decide(
                Step.WAIT_APP_INFO,
                target,
                snapshotWithStorage,
                identityPreviouslyConfirmed = true,
            ),
        )
    }

    @Test
    fun huntDecisionAppInfoRequiresIdentityAndDetectsStorage() {
        assertEquals(
            HuntDecision.None,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("Chrome")),
                identityPreviouslyConfirmed = false,
                storageHuntSawInvisible = false,
            ),
        )
        assertEquals(
            HuntDecision.None,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("Chrome"), node("Storage & cache")),
                identityPreviouslyConfirmed = false,
                storageHuntSawInvisible = false,
            ),
        )
        assertEquals(
            HuntDecision.ScrollHuntForward,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("Something else")),
                identityPreviouslyConfirmed = true,
                storageHuntSawInvisible = false,
            ),
        )
        assertEquals(
            HuntDecision.ScrollHuntForward,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("com.android.chrome")),
                identityPreviouslyConfirmed = false,
                storageHuntSawInvisible = false,
            ),
        )
        assertEquals(
            HuntDecision.BringStorageIntoView,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_APP_INFO,
                target,
                snapshot(node("com.android.chrome"), node("Penyimpanan & cache", visible = false)),
                identityPreviouslyConfirmed = false,
                storageHuntSawInvisible = false,
            ),
        )
    }

    @Test
    fun huntDecisionStoragePageGuardAndRecovery() {
        assertEquals(
            HuntDecision.None,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_STORAGE_PAGE,
                target,
                snapshot(node("Wrong label"), node("Clear cache", visible = false)),
                identityPreviouslyConfirmed = true,
                storageHuntSawInvisible = true,
            ),
        )
        assertEquals(
            HuntDecision.BringClearIntoView,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_STORAGE_PAGE,
                target,
                snapshot(
                    node("Chrome", visible = true, clickable = false),
                    node("Clear cache", visible = false),
                ),
                identityPreviouslyConfirmed = true,
                storageHuntSawInvisible = false,
            ),
        )
        assertEquals(
            HuntDecision.ScrollHuntBackward,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_STORAGE_PAGE,
                target,
                snapshot(node("Storage", visible = true, clickable = false)),
                identityPreviouslyConfirmed = true,
                storageHuntSawInvisible = true,
            ),
        )
        assertEquals(
            HuntDecision.ScrollHuntForward,
            CleanerAutomationLogic.huntDecision(
                Step.WAIT_STORAGE_PAGE,
                target,
                snapshot(node("Chrome", visible = true, clickable = false)),
                identityPreviouslyConfirmed = true,
                storageHuntSawInvisible = false,
            ),
        )
    }

    @Test
    fun timeoutBudgetsAndBoundaries() {
        assertFalse(CleanerAutomationLogic.isTimedOut(0L, 7_999L, Step.WAIT_APP_INFO))
        assertTrue(CleanerAutomationLogic.isTimedOut(0L, 8_000L, Step.WAIT_APP_INFO))
        assertFalse(CleanerAutomationLogic.isTimedOut(0L, 7_999L, Step.WAIT_STORAGE_PAGE))
        assertTrue(CleanerAutomationLogic.isTimedOut(0L, 8_000L, Step.WAIT_STORAGE_PAGE))

        for (step in listOf(Step.BACK_TO_APP_INFO, Step.BACK_TO_LAUNCHER, Step.OPEN_NEXT)) {
            assertFalse(CleanerAutomationLogic.isTimedOut(1_000L, 5_999L, step))
            assertTrue(CleanerAutomationLogic.isTimedOut(1_000L, 6_000L, step))
        }

        assertFalse(CleanerAutomationLogic.isTimedOut(0L, Long.MAX_VALUE, Step.DONE))
    }
}
