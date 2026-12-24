package com.example.core.localization

enum class AppLanguage(val code: String, val isRtl: Boolean, val nativeName: String) {
    PERSIAN("fa", true, "فارسی"),
    ENGLISH("en", false, "English");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code.equals("en", ignoreCase = true)) ENGLISH else PERSIAN
    }
}

enum class AppThemeMode(val code: String) {
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromCode(code: String?): AppThemeMode =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: LIGHT
    }
}
