package app.climbra.android.crash

import app.climbra.android.testing.FakeCrashReportSettings
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

/** Spec 029: the rider's switch decides whether Crashlytics collects. */
@OptIn(ExperimentalCoroutinesApi::class)
class CrashReportsTest {

    private class RecordingReporter : CrashReporter {
        val calls = mutableListOf<String>()
        override fun setCollectionEnabled(enabled: Boolean) { calls += "collect:$enabled" }
        override fun deleteUnsentReports() { calls += "deleteUnsent" }
    }

    private val reporter = RecordingReporter()

    private fun TestScope.start(buildEnabled: Boolean, settings: FakeCrashReportSettings): TestScope {
        val scope = TestScope(UnconfinedTestDispatcher(testScheduler))
        CrashReports(buildEnabled, settings, { reporter }, scope)
        return scope
    }

    // AC1
    @Test
    fun collectionIsTurnedOnAtStartByDefault() = runTest {
        val scope = start(buildEnabled = true, FakeCrashReportSettings())

        assertEquals(listOf("collect:true"), reporter.calls)
        scope.cancel()
    }

    // AC2
    @Test
    fun turnedOffTheUnsentReportsAreDeleted() = runTest {
        val scope = start(buildEnabled = true, FakeCrashReportSettings(initial = false))

        assertEquals(listOf("collect:false", "deleteUnsent"), reporter.calls)
        scope.cancel()
    }

    // AC3
    @Test
    fun aChangeWhileRunningAppliesAtOnce() = runTest {
        val settings = FakeCrashReportSettings()
        val scope = start(buildEnabled = true, settings)

        settings.setEnabled(false)
        settings.setEnabled(true)

        assertEquals(listOf("collect:true", "collect:false", "deleteUnsent", "collect:true"), reporter.calls)
        scope.cancel()
    }

    // AC4
    @Test
    fun aBuildWithoutCrashReportsNeverTouchesCrashlytics() = runTest {
        val settings = FakeCrashReportSettings()
        val scope = start(buildEnabled = false, settings)
        settings.setEnabled(false)

        assertEquals(emptyList<String>(), reporter.calls)
        scope.cancel()
    }
}
