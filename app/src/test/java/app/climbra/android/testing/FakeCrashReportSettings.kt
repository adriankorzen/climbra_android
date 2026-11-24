package app.climbra.android.testing

import app.climbra.android.crash.CrashReportSettings
import kotlinx.coroutines.flow.MutableStateFlow

class FakeCrashReportSettings(initial: Boolean = true) : CrashReportSettings {
    override val enabled = MutableStateFlow(initial)

    override suspend fun setEnabled(enabled: Boolean) {
        this.enabled.value = enabled
    }
}
