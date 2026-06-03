package ua.edu.its.security.util

import android.content.Context
import android.content.SharedPreferences
import android.os.Environment
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

class SettingsManager(private val context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

    var theme: Int
        get() = prefs.getInt("theme", AppCompatDelegate.MODE_NIGHT_YES)
        set(value) {
            prefs.edit().putInt("theme", value).apply()
            AppCompatDelegate.setDefaultNightMode(value)
        }

    var language: String
        get() = prefs.getString("language", "uk") ?: "uk"
        set(value) {
            prefs.edit().putString("language", value).apply()
            applyLanguage()
        }

    fun applyLanguage() {
        val lang = language
        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(lang)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }

    var reportPath: String
        get() = prefs.getString("report_path", Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath) ?: ""
        set(value) = prefs.edit().putString("report_path", value).apply()
}