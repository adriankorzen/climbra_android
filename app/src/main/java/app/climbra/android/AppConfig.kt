package app.climbra.android

/** Build settings the app reads; injected so tests can set them (values come from [BuildConfig]). */
data class AppConfig(
    val apiBaseUrl: String,
    val webBaseUrl: String,
    val googleServerClientId: String,
    val googleLoginEnabled: Boolean,
    /** A Firebase project is set (spec 020): push notifications and the profile's row for them. */
    val pushEnabled: Boolean = false,
    /** A release build with a Firebase project (spec 029): crash reports and the profile's switch for them. */
    val crashReportsEnabled: Boolean = false,
) {
    /** A page of the web app, e.g. `register`. */
    fun webPage(path: String): String = webBaseUrl.trimEnd('/') + "/" + path.trimStart('/')

    companion object {
        fun fromBuildConfig() = AppConfig(
            apiBaseUrl = BuildConfig.API_BASE_URL,
            webBaseUrl = BuildConfig.WEB_BASE_URL,
            googleServerClientId = BuildConfig.GOOGLE_SERVER_CLIENT_ID,
            googleLoginEnabled = BuildConfig.GOOGLE_LOGIN_ENABLED,
            pushEnabled = BuildConfig.PUSH_ENABLED,
            crashReportsEnabled = BuildConfig.CRASH_REPORTS_ENABLED,
        )
    }
}
