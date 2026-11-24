package app.climbra.android.crash

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.crashlytics.FirebaseCrashlytics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * The rider's "Send crash reports" switch (spec 029): a setting of the device, not of the account, so it stays after a
 * logout like the theme. On by default (legitimate interest; the switch is the objection).
 */
interface CrashReportSettings {
    val enabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)
}

private val Context.crashStore: DataStore<Preferences> by preferencesDataStore(name = "crash_reports")

class DataStoreCrashReportSettings(context: Context) : CrashReportSettings {

    private val store = context.applicationContext.crashStore

    override val enabled: Flow<Boolean> = store.data.map { it[KEY] ?: true }

    override suspend fun setEnabled(enabled: Boolean) {
        store.edit { it[KEY] = enabled }
    }

    private companion object {
        val KEY = booleanPreferencesKey("enabled")
    }
}

/** What [CrashReports] asks of Crashlytics; a fake in tests. */
interface CrashReporter {
    fun setCollectionEnabled(enabled: Boolean)

    fun deleteUnsentReports()
}

class FirebaseCrashReporter : CrashReporter {
    override fun setCollectionEnabled(enabled: Boolean) = FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(enabled)

    override fun deleteUnsentReports() = FirebaseCrashlytics.getInstance().deleteUnsentReports()
}

/**
 * Applies the switch to Crashlytics (spec 029), app-scoped, from the start: the manifest keeps collection off, so
 * nothing is sent before the setting was read. Turned off, the reports still waiting are deleted too. A build without
 * crash reports (debug, no Firebase) never touches Crashlytics.
 */
class CrashReports(
    buildEnabled: Boolean,
    settings: CrashReportSettings,
    reporter: () -> CrashReporter,
    scope: CoroutineScope,
) {
    init {
        if (buildEnabled) {
            scope.launch {
                settings.enabled.distinctUntilChanged().collect { enabled ->
                    val crashlytics = reporter()
                    crashlytics.setCollectionEnabled(enabled)
                    if (!enabled) crashlytics.deleteUnsentReports()
                }
            }
        }
    }
}
