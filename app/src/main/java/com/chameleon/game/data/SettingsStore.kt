package com.chameleon.game.data

import android.content.Context

/**
 * Armazenamento simples em SharedPreferences para preferências que devem
 * sobreviver entre sessões: modo claro/escuro, temas desativados e temas
 * personalizados criados pelo usuário.
 */
class SettingsStore(context: Context) {

    private val prefs = context.getSharedPreferences("chameleon_prefs", Context.MODE_PRIVATE)

    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, true)

    fun setDarkMode(value: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()
    }

    fun getDisabledThemeNames(): Set<String> =
        prefs.getStringSet(KEY_DISABLED_THEMES, emptySet()) ?: emptySet()

    fun setDisabledThemeNames(names: Set<String>) {
        prefs.edit().putStringSet(KEY_DISABLED_THEMES, names).apply()
    }

    fun getCustomThemesJson(): String = prefs.getString(KEY_CUSTOM_THEMES, "[]") ?: "[]"

    fun setCustomThemesJson(json: String) {
        prefs.edit().putString(KEY_CUSTOM_THEMES, json).apply()
    }

    companion object {
        private const val KEY_DARK_MODE = "dark_mode"
        private const val KEY_DISABLED_THEMES = "disabled_themes"
        private const val KEY_CUSTOM_THEMES = "custom_themes"
    }
}
