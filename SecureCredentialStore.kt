package com.ryb.keyboard.security

import android.content.Context
import android.view.inputmethod.EditorInfo
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

object PasswordFieldGuard {
    fun isPasswordOrSensitive(info: EditorInfo?): Boolean {
        val type = info?.inputType ?: return false
        val v = type and EditorInfo.TYPE_MASK_VARIATION
        return v == EditorInfo.TYPE_TEXT_VARIATION_PASSWORD ||
            v == EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            v == EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            v == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD
    }
}

class SecureCredentialStore(context: Context) {
    private val masterKey = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
    private val prefs = EncryptedSharedPreferences.create(
        context, "ryb_secure_ai_prefs", masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    fun saveApiKey(value: String) = prefs.edit().putString("ai_api_key", value).apply()
    fun getApiKey(): String = prefs.getString("ai_api_key", "").orEmpty()
    fun clearApiKey() = prefs.edit().remove("ai_api_key").apply()
}
