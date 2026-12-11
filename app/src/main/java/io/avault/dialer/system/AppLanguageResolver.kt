/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system

import android.content.res.Resources
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import java.util.Locale

/**
 * Resolves and validates AVault's 20 complete localizations against the device's
 * system language list, cleanly falling back to English (`en`) when the device
 * language is unsupported so partial/incomplete string overlays never mix languages.
 */
data class SupportedAppLanguage(
    val bcp47Tag: String,
    val nativeDisplayName: String,
)

data class ResolvedAppLanguage(
    val language: SupportedAppLanguage,
    val matchedFromDevice: Boolean,
)

object AppLanguageResolver {
    val DEFAULT_LANGUAGE = SupportedAppLanguage("en", "English")

    val SUPPORTED_LANGUAGES: List<SupportedAppLanguage> = listOf(
        DEFAULT_LANGUAGE,
        SupportedAppLanguage("ar", "العربية"),
        SupportedAppLanguage("bn", "বাংলা"),
        SupportedAppLanguage("de", "Deutsch"),
        SupportedAppLanguage("es", "Español"),
        SupportedAppLanguage("fa", "فارسی"),
        SupportedAppLanguage("fil", "Filipino"),
        SupportedAppLanguage("fr", "Français"),
        SupportedAppLanguage("hi", "हिन्दी"),
        SupportedAppLanguage("id", "Bahasa Indonesia"),
        SupportedAppLanguage("it", "Italiano"),
        SupportedAppLanguage("ja", "日本語"),
        SupportedAppLanguage("ko", "한국어"),
        SupportedAppLanguage("pt-BR", "Português (Brasil)"),
        SupportedAppLanguage("ru", "Русский"),
        SupportedAppLanguage("th", "ไทย"),
        SupportedAppLanguage("tr", "Türkçe"),
        SupportedAppLanguage("ur", "اردو"),
        SupportedAppLanguage("vi", "Tiếng Việt"),
        SupportedAppLanguage("zh-CN", "中文 (简体)"),
    )

    private val byTag: Map<String, SupportedAppLanguage> =
        SUPPORTED_LANGUAGES.associateBy { it.bcp47Tag }

    /**
     * Resolves the best matching supported language from [deviceLocales].
     * If none of the device locales are in our complete supported set, returns [DEFAULT_LANGUAGE]
     * with [ResolvedAppLanguage.matchedFromDevice] = false.
     */
    fun resolveFromDeviceLocales(deviceLocales: LocaleListCompat): ResolvedAppLanguage {
        for (index in 0 until deviceLocales.size()) {
            val locale = deviceLocales[index] ?: continue
            matchLocale(locale)?.let { matched ->
                return ResolvedAppLanguage(language = matched, matchedFromDevice = true)
            }
        }
        return ResolvedAppLanguage(language = DEFAULT_LANGUAGE, matchedFromDevice = false)
    }

    /**
     * Reads the phone's true system locales (ignoring any per-app override) and resolves
     * what Auto (Follow Device) selects.
     */
    fun resolveCurrentDeviceLanguage(): ResolvedAppLanguage {
        val systemLocales = try {
            ConfigurationCompat.getLocales(Resources.getSystem().configuration)
        } catch (_: Throwable) {
            LocaleListCompat.create(Locale.getDefault())
        }
        return resolveFromDeviceLocales(systemLocales)
    }

    /**
     * Normalizes an arbitrary BCP-47 / Java Locale tag (such as `"in"`, `"in-ID"`,
     * `"tl-PH"`, `"zh-Hans-CN"`, `"pt_BR"`) to our canonical [SupportedAppLanguage],
     * or returns `null` if the tag is not one of our complete localizations.
     */
    fun matchTag(rawTag: String): SupportedAppLanguage? {
        val trimmed = rawTag.trim()
        if (trimmed.isEmpty()) return null
        val locale = Locale.forLanguageTag(trimmed.replace('_', '-'))
        return matchLocale(locale)
    }

    fun matchLocale(locale: Locale): SupportedAppLanguage? {
        val lang = locale.language.lowercase(Locale.ROOT)
        val country = locale.country.uppercase(Locale.ROOT)
        val script = locale.script
        if (lang.isEmpty()) return null

        return when (lang) {
            "in", "id" -> byTag["id"]
            "fil", "tl" -> byTag["fil"]
            "pt" -> byTag["pt-BR"]
            "zh" -> {
                val isSimplified =
                    script.equals("Hans", ignoreCase = true) ||
                        country == "CN" ||
                        country == "SG" ||
                        (script.isEmpty() && country.isEmpty())
                if (isSimplified) byTag["zh-CN"] else null
            }
            else -> byTag[lang]
        }
    }

    /**
     * Clears any stale per-app locale override left behind by older builds if it points
     * to a removed/incomplete locale (such as `bg`, `cs`, `hu`, `pl`, `sk`, `zh-TW`),
     * restoring clean automatic device language matching.
     */
    fun sanitizeStoredApplicationLocale() {
        val appLocales = AppCompatDelegate.getApplicationLocales()
        if (appLocales.isEmpty) return
        val first = appLocales[0] ?: return
        if (matchLocale(first) == null) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.getEmptyLocaleList())
        }
    }
}
