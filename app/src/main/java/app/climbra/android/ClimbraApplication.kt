package app.climbra.android

import android.app.Application
import app.climbra.android.crash.CrashReports
import app.climbra.android.push.PushTokens
import app.climbra.android.share.ShareFiles
import app.climbra.android.widget.TodayWidgetUpdates
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ClimbraApplication : Application() {

    /** Created at start, so the push token follows the session from the first login (spec 020). */
    @Inject
    lateinit var pushTokens: PushTokens

    /** Created at start, so the home screen widget follows the session and the rides (spec 027). */
    @Inject
    lateinit var todayWidgetUpdates: TodayWidgetUpdates

    /** Created at start, after Firebase: turns the crash reports on or off from the rider's switch (spec 029). */
    @Inject
    lateinit var crashReports: CrashReports

    override fun onCreate() {
        // Firebase from the build's settings instead of google-services.json (spec 020); none without them
        if (BuildConfig.PUSH_ENABLED && FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(
                this,
                FirebaseOptions.Builder()
                    .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                    .setApiKey(BuildConfig.FIREBASE_API_KEY)
                    .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                    .setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID)
                    .build(),
            )
        }
        super.onCreate()
        // The share images of the last run went to other apps already (spec 028)
        Thread { ShareFiles.clear(this) }.start()
    }
}
