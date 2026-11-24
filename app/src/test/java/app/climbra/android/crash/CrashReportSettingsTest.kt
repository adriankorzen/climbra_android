package app.climbra.android.crash

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.climbra.android.AppConfig
import app.climbra.android.BuildConfig
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith

/** Spec 029: the switch is kept on the device, on by default; nothing is collected before it is read. */
@RunWith(AndroidJUnit4::class)
class CrashReportSettingsTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    // AC2, AC3: what a later start reads
    @Test
    fun theSwitchIsOnByDefaultAndStored() = runBlocking {
        val settings = DataStoreCrashReportSettings(context)
        assertEquals(true, settings.enabled.first())

        settings.setEnabled(false)

        assertEquals(false, DataStoreCrashReportSettings(context).enabled.first())
        settings.setEnabled(true)
    }

    // AC6
    @Test
    fun theManifestKeepsCollectionOffAndDebugBuildsSendNothing() {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getApplicationInfo(context.packageName, PackageManager.GET_META_DATA)
        assertEquals(false, info.metaData.getBoolean("firebase_crashlytics_collection_enabled", true))
        assertFalse(BuildConfig.CRASH_REPORTS_ENABLED)
        assertFalse(AppConfig.fromBuildConfig().crashReportsEnabled)
    }
}
