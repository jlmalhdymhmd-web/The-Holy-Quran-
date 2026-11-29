package com.example.remote

import android.content.Context
import android.os.Bundle
import androidx.core.content.pm.PackageInfoCompat
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.google.firebase.messaging.messaging
import com.google.firebase.remoteconfig.remoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ForceUpdateState(
    val isUpdateRequired: Boolean = false,
    val minVersionCode: Long = 0L,
    val currentVersionCode: Long = 0L,
    val updateUrl: String = "",
    val message: String = ""
)

data class RemoteNotificationMessage(
    val id: Long,
    val title: String,
    val body: String,
    val surahNumber: Int? = null
)

object FirebaseRemoteControlManager {

    const val KEY_MIN_VERSION_CODE = "min_version_code"
    const val KEY_UPDATE_URL = "update_url"
    const val KEY_UPDATE_MESSAGE = "update_message"
    const val KEY_SHARE_APP_URL = "share_app_url"
    const val DEFAULT_SHARE_APP_URL = "https://play.google.com/store/apps/details?id=com.aistudio.alquran.hdkwrm"
    const val DEFAULT_FCM_TOPIC = "all_users"

    private val _forceUpdateState = MutableStateFlow(ForceUpdateState())
    val forceUpdateState: StateFlow<ForceUpdateState> = _forceUpdateState.asStateFlow()

    private val _shareAppUrl = MutableStateFlow(DEFAULT_SHARE_APP_URL)
    val shareAppUrl: StateFlow<String> = _shareAppUrl.asStateFlow()

    private val _latestPushNotification = MutableStateFlow<RemoteNotificationMessage?>(null)
    val latestPushNotification: StateFlow<RemoteNotificationMessage?> = _latestPushNotification.asStateFlow()

    private val _fcmToken = MutableStateFlow<String?>(null)
    val fcmToken: StateFlow<String?> = _fcmToken.asStateFlow()

    private val _isFirebaseConnected = MutableStateFlow(false)
    val isFirebaseConnected: StateFlow<Boolean> = _isFirebaseConnected.asStateFlow()

    fun isFirebaseConfigured(context: Context): Boolean {
        return try {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appCtx) != null
            }
        } catch (_: Exception) {
            false
        }
    }

    fun getCurrentVersionCode(context: Context): Long {
        return try {
            val info = context.packageManager.getPackageInfo(context.packageName, 0)
            PackageInfoCompat.getLongVersionCode(info)
        } catch (_: Exception) {
            BuildConfig.VERSION_CODE.toLong()
        }
    }

    fun evaluateForceUpdate(
        currentVersionCode: Long,
        minVersionCode: Long,
        updateUrl: String,
        customMessage: String = ""
    ): ForceUpdateState {
        val cleanUrl = updateUrl.trim()
        val cleanMessage = customMessage.trim().ifEmpty {
            "يتوفر إصدار جديد ومحدّث من تطبيق القرآن الكريم يتضمن تحسينات مهمة. يرجى التحديث الآن للاستمرار في استخدام التطبيق."
        }
        return ForceUpdateState(
            isUpdateRequired = minVersionCode > currentVersionCode,
            minVersionCode = minVersionCode,
            currentVersionCode = currentVersionCode,
            updateUrl = cleanUrl,
            message = cleanMessage
        )
    }

    fun isValidUpdateUrl(url: String): Boolean {
        val trimmed = url.trim().lowercase()
        return trimmed.startsWith("https://") ||
            trimmed.startsWith("http://") ||
            trimmed.startsWith("market://")
    }

    fun resolveShareAppUrl(remoteShareUrl: String?): String {
        val candidate = remoteShareUrl?.trim().orEmpty()
        return if (isValidUpdateUrl(candidate)) candidate else DEFAULT_SHARE_APP_URL
    }

    fun buildShareAppMessage(shareUrl: String): String {
        val resolvedUrl = resolveShareAppUrl(shareUrl)
        return """
            📖 تطبيق «القرآن الكريم» — مصحفك المتكامل لقراءة القرآن الكريم بالرسم العثماني، والاستماع لأشهر القراء، والأذكار والأدعية والأحاديث الصحيحة ومواقيت الصلاة واتجاه القبلة.

            انشر الخير واجعلها صدقة جارية، وحمّل التطبيق الآن:
            $resolvedUrl
        """.trimIndent()
    }

    fun getShareAppUrl(context: Context): String {
        if (!isFirebaseConfigured(context)) return _shareAppUrl.value
        return try {
            val remoteUrl = Firebase.remoteConfig.getString(KEY_SHARE_APP_URL)
            resolveShareAppUrl(remoteUrl)
        } catch (_: Exception) {
            _shareAppUrl.value
        }
    }

    fun initializeAndFetch(context: Context) {
        val appCtx = context.applicationContext
        if (!isFirebaseConfigured(appCtx)) {
            _isFirebaseConnected.value = false
            return
        }
        _isFirebaseConnected.value = true

        try {
            val analytics = Firebase.analytics
            analytics.logEvent(FirebaseAnalytics.Event.APP_OPEN, null)
            analytics.logEvent(
                FirebaseAnalytics.Event.SCREEN_VIEW,
                Bundle().apply {
                    putString(FirebaseAnalytics.Param.SCREEN_NAME, "home_screen")
                }
            )
        } catch (_: Exception) {
        }

        try {
            val remoteConfig = Firebase.remoteConfig
            val configSettings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0L else 3600L
            }
            remoteConfig.setConfigSettingsAsync(configSettings)
            val currentVersion = getCurrentVersionCode(appCtx)
            remoteConfig.setDefaultsAsync(
                mapOf(
                    KEY_MIN_VERSION_CODE to currentVersion,
                    KEY_UPDATE_URL to "",
                    KEY_UPDATE_MESSAGE to "",
                    KEY_SHARE_APP_URL to DEFAULT_SHARE_APP_URL
                )
            )
            // Apply cached activated values immediately, then fetch latest from Firebase
            applyRemoteConfigValues(appCtx, currentVersion)
            remoteConfig.fetchAndActivate().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    applyRemoteConfigValues(appCtx, currentVersion)
                }
            }
        } catch (_: Exception) {
        }

        try {
            val messaging = Firebase.messaging
            messaging.isAutoInitEnabled = true
            messaging.token.addOnSuccessListener { token ->
                _fcmToken.value = token
            }
            messaging.subscribeToTopic(DEFAULT_FCM_TOPIC)
        } catch (_: Exception) {
        }
    }

    private fun applyRemoteConfigValues(context: Context, currentVersion: Long) {
        try {
            val remoteConfig = Firebase.remoteConfig
            val minVersion = remoteConfig.getLong(KEY_MIN_VERSION_CODE)
            val updateUrl = remoteConfig.getString(KEY_UPDATE_URL)
            val updateMessage = remoteConfig.getString(KEY_UPDATE_MESSAGE)
            val shareUrl = remoteConfig.getString(KEY_SHARE_APP_URL)
            _shareAppUrl.value = resolveShareAppUrl(shareUrl)
            val evaluated = evaluateForceUpdate(
                currentVersionCode = currentVersion,
                minVersionCode = minVersion,
                updateUrl = updateUrl,
                customMessage = updateMessage
            )
            _forceUpdateState.value = evaluated
            if (evaluated.isUpdateRequired) {
                logEvent(
                    context,
                    "force_update_prompt_shown",
                    Bundle().apply {
                        putLong("min_version_code", minVersion)
                        putLong("current_version_code", currentVersion)
                    }
                )
            }
        } catch (_: Exception) {
        }
    }

    fun onNewFcmToken(token: String) {
        _fcmToken.value = token
    }

    fun publishIncomingPush(title: String, body: String, surahNumber: Int? = null) {
        _latestPushNotification.value = RemoteNotificationMessage(
            id = System.currentTimeMillis(),
            title = title,
            body = body,
            surahNumber = surahNumber
        )
    }

    fun dismissIncomingPush() {
        _latestPushNotification.value = null
    }

    fun logEvent(context: Context, eventName: String, params: Bundle? = null) {
        if (!isFirebaseConfigured(context)) return
        try {
            Firebase.analytics.logEvent(eventName, params)
        } catch (_: Exception) {
        }
    }
}
