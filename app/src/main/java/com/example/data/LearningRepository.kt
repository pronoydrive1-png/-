package com.example.data

import android.content.Context
import com.example.model.NormPoint
import com.example.model.StrokeCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.security.MessageDigest

enum class BannerSource(val key: String, val label: String) {
    NONE("none", "কোনোটি নয় (প্লেসহোল্ডার)"),
    ADMOB("admob", "Google AdMob"),
    SPONSOR("sponsor", "কাস্টম স্পনসর টেক্সট")
}

data class AdSettings(
    val activeBannerSource: BannerSource = BannerSource.NONE,
    val admobAppId: String = "",
    val admobBannerId: String = "",
    val admobInterstitialId: String = "",
    val sponsorText: String = "",
    val popupEnabled: Boolean = false,
    val popupLetterInterval: Int = 5,
    val popupTitle: String = "স্পেশাল বিজ্ঞাপন",
    val popupMessage: String = ""
)

class LearningRepository(
    context: Context,
    private val dao: HatekhoriDao
) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val customDirectionsFlow: Flow<Map<String, List<List<NormPoint>>>> =
        dao.observeAllDirections().map { entities ->
            entities.associate { entity ->
                entity.charKey to StrokeCodec.decode(entity.encodedStrokes)
            }.filterValues { it.isNotEmpty() }
        }

    val customVoicesFlow: Flow<Map<String, String>> =
        dao.observeAllVoices().map { entities ->
            entities.associate { it.charKey to it.filePath }
        }

    suspend fun saveCustomDirection(charKey: String, strokes: List<List<NormPoint>>) {
        val encoded = StrokeCodec.encode(strokes)
        if (encoded.isBlank()) {
            dao.deleteDirection(charKey)
        } else {
            dao.upsertDirection(CustomDirectionEntity(charKey = charKey, encodedStrokes = encoded))
        }
    }

    suspend fun deleteCustomDirection(charKey: String) {
        dao.deleteDirection(charKey)
    }

    suspend fun saveCustomVoice(charKey: String, filePath: String) {
        dao.upsertVoice(CustomVoiceEntity(charKey = charKey, filePath = filePath))
    }

    suspend fun deleteCustomVoice(charKey: String) {
        dao.deleteVoice(charKey)
    }

    fun loadAdSettings(): AdSettings {
        val sourceKey = prefs.getString(KEY_BANNER_SOURCE, BannerSource.NONE.key) ?: BannerSource.NONE.key
        val source = BannerSource.entries.firstOrNull { it.key == sourceKey } ?: BannerSource.NONE
        return AdSettings(
            activeBannerSource = source,
            admobAppId = prefs.getString(KEY_ADMOB_APP_ID, "") ?: "",
            admobBannerId = prefs.getString(KEY_ADMOB_BANNER_ID, "") ?: "",
            admobInterstitialId = prefs.getString(KEY_ADMOB_INTERSTITIAL_ID, "") ?: "",
            sponsorText = prefs.getString(KEY_SPONSOR_TEXT, "") ?: "",
            popupEnabled = prefs.getBoolean(KEY_POPUP_ENABLED, false),
            popupLetterInterval = prefs.getInt(KEY_POPUP_INTERVAL, 5),
            popupTitle = prefs.getString(KEY_POPUP_TITLE, "স্পেশাল বিজ্ঞাপন") ?: "স্পেশাল বিজ্ঞাপন",
            popupMessage = prefs.getString(KEY_POPUP_MESSAGE, "") ?: ""
        )
    }

    fun saveAdSettings(settings: AdSettings) {
        prefs.edit()
            .putString(KEY_BANNER_SOURCE, settings.activeBannerSource.key)
            .putString(KEY_ADMOB_APP_ID, settings.admobAppId.trim())
            .putString(KEY_ADMOB_BANNER_ID, settings.admobBannerId.trim())
            .putString(KEY_ADMOB_INTERSTITIAL_ID, settings.admobInterstitialId.trim())
            .putString(KEY_SPONSOR_TEXT, settings.sponsorText.trim())
            .putBoolean(KEY_POPUP_ENABLED, settings.popupEnabled)
            .putInt(KEY_POPUP_INTERVAL, settings.popupLetterInterval.coerceAtLeast(0))
            .putString(KEY_POPUP_TITLE, settings.popupTitle.trim().ifEmpty { "স্পেশাল বিজ্ঞাপন" })
            .putString(KEY_POPUP_MESSAGE, settings.popupMessage.trim())
            .apply()
    }

    fun verifyAdminPassword(input: String): Boolean {
        val storedHash = prefs.getString(KEY_ADMIN_PASS_HASH, DEFAULT_ADMIN_HASH) ?: DEFAULT_ADMIN_HASH
        return sha256Hex(input) == storedHash
    }

    fun updateAdminPassword(newPassword: String) {
        prefs.edit().putString(KEY_ADMIN_PASS_HASH, sha256Hex(newPassword)).apply()
    }

    private fun sha256Hex(text: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val PREFS_NAME = "hatekhori_ad_prefs"
        private const val KEY_BANNER_SOURCE = "banner_source"
        private const val KEY_ADMOB_APP_ID = "admob_app_id"
        private const val KEY_ADMOB_BANNER_ID = "admob_banner_id"
        private const val KEY_ADMOB_INTERSTITIAL_ID = "admob_interstitial_id"
        private const val KEY_SPONSOR_TEXT = "sponsor_text"
        private const val KEY_POPUP_ENABLED = "popup_enabled"
        private const val KEY_POPUP_INTERVAL = "popup_interval"
        private const val KEY_POPUP_TITLE = "popup_title"
        private const val KEY_POPUP_MESSAGE = "popup_message"
        private const val KEY_ADMIN_PASS_HASH = "admin_pass_hash"
        private const val DEFAULT_ADMIN_HASH =
            "126008e5230c06467f047ac33d8951374a33359a1c4be82c977167202e40938a"
    }
}
