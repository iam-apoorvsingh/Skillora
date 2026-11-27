package `in`.edu.iiitnr.skillora.data

import android.content.Context
import com.google.gson.Gson

enum class ServerPreset(val label: String, val baseUrl: String, val subtitle: String) {
    LOCAL_EMULATOR("Local (Emulator)", "http://10.0.2.2:5000", "PC localhost via Android Emulator"),
    LOCAL_USB("Local (USB / ADB)", "http://localhost:5000", "Real phone via `adb reverse tcp:5000 tcp:5000`"),
    RENDER_CLOUD("Render Cloud", "https://skillora-backend-gtoy.onrender.com", "Live production server")
}

class TokenStore(context: Context) {
    private val prefs = context.getSharedPreferences("skillora_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun saveUser(user: User) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply()
    }

    fun getUser(): User? {
        val raw = prefs.getString(KEY_USER, null) ?: return null
        return runCatching { gson.fromJson(raw, User::class.java) }.getOrNull()
    }

    fun clearAuth() {
        prefs.edit().remove(KEY_TOKEN).remove(KEY_USER).apply()
    }

    fun saveServerUrl(url: String) {
        val cleaned = url.trim().trimEnd('/')
        prefs.edit().putString(KEY_SERVER_URL, cleaned).apply()
    }

    fun getServerUrl(): String {
        return prefs.getString(KEY_SERVER_URL, ServerPreset.LOCAL_EMULATOR.baseUrl)
            ?: ServerPreset.LOCAL_EMULATOR.baseUrl
    }

    fun saveDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_IS_DARK, isDark).apply()
    }

    fun isDarkTheme(): Boolean = prefs.getBoolean(KEY_IS_DARK, true)

    companion object {
        private const val KEY_TOKEN = "skillora_access_token"
        private const val KEY_USER = "skillora_user_json"
        private const val KEY_SERVER_URL = "skillora_server_url"
        private const val KEY_IS_DARK = "skillora_is_dark_theme"
    }
}
