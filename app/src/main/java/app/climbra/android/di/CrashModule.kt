package app.climbra.android.di

import android.content.Context
import app.climbra.android.AppConfig
import app.climbra.android.crash.CrashReportSettings
import app.climbra.android.crash.CrashReports
import app.climbra.android.crash.DataStoreCrashReportSettings
import app.climbra.android.crash.FirebaseCrashReporter
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import javax.inject.Singleton

/** Crash reports (spec 029). */
@Module
@InstallIn(SingletonComponent::class)
object CrashModule {

    @Provides
    @Singleton
    fun crashReportSettings(@ApplicationContext context: Context): CrashReportSettings = DataStoreCrashReportSettings(context)

    @Provides
    @Singleton
    fun crashReports(config: AppConfig, settings: CrashReportSettings, scope: CoroutineScope): CrashReports =
        CrashReports(config.crashReportsEnabled, settings, { FirebaseCrashReporter() }, scope)
}
