/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system

import androidx.core.os.LocaleListCompat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class AppLanguageResolverTest {

    @Test
    fun `matches exact and legacy Android locale codes to complete supported languages`() {
        val es = AppLanguageResolver.resolveFromDeviceLocales(LocaleListCompat.forLanguageTags("es-MX"))
        assertEquals("es", es.language.bcp47Tag)
        assertTrue(es.matchedFromDevice)

        val indonesianLegacy = AppLanguageResolver.resolveFromDeviceLocales(
            LocaleListCompat.create(Locale("in", "ID"))
        )
        assertEquals("id", indonesianLegacy.language.bcp47Tag)
        assertTrue(indonesianLegacy.matchedFromDevice)

        val tagalog = AppLanguageResolver.resolveFromDeviceLocales(LocaleListCompat.forLanguageTags("tl-PH"))
        assertEquals("fil", tagalog.language.bcp47Tag)
        assertTrue(tagalog.matchedFromDevice)

        val zhSimplified = AppLanguageResolver.resolveFromDeviceLocales(LocaleListCompat.forLanguageTags("zh-Hans-CN"))
        assertEquals("zh-CN", zhSimplified.language.bcp47Tag)
        assertTrue(zhSimplified.matchedFromDevice)
    }

    @Test
    fun `resolves every supported language tag cleanly`() {
        assertEquals(20, AppLanguageResolver.SUPPORTED_LANGUAGES.size)
        for (supported in AppLanguageResolver.SUPPORTED_LANGUAGES) {
            val matched = AppLanguageResolver.matchTag(supported.bcp47Tag)
            assertEquals(supported.bcp47Tag, matched?.bcp47Tag)
        }
    }

    @Test
    fun `falls back cleanly to default English when device locale is unsupported`() {
        val polish = AppLanguageResolver.resolveFromDeviceLocales(LocaleListCompat.forLanguageTags("pl-PL"))
        assertEquals("en", polish.language.bcp47Tag)
        assertFalse(polish.matchedFromDevice)

        val czech = AppLanguageResolver.resolveFromDeviceLocales(LocaleListCompat.forLanguageTags("cs-CZ"))
        assertEquals("en", czech.language.bcp47Tag)
        assertFalse(czech.matchedFromDevice)

        val zhTraditionalOnly = AppLanguageResolver.resolveFromDeviceLocales(LocaleListCompat.forLanguageTags("zh-TW"))
        assertEquals("en", zhTraditionalOnly.language.bcp47Tag)
        assertFalse(zhTraditionalOnly.matchedFromDevice)
    }

    @Test
    fun `walks secondary device locales when primary locale is unsupported`() {
        val list = LocaleListCompat.forLanguageTags("pl-PL,fr-FR")
        val resolved = AppLanguageResolver.resolveFromDeviceLocales(list)
        assertEquals("fr", resolved.language.bcp47Tag)
        assertTrue(resolved.matchedFromDevice)
    }

    @Test
    fun `matchTag rejects partial removed locales and normalizes valid ones`() {
        assertNull(AppLanguageResolver.matchTag(""))
        assertNull(AppLanguageResolver.matchTag("bg"))
        assertNull(AppLanguageResolver.matchTag("hu"))
        assertNull(AppLanguageResolver.matchTag("sk"))
        assertNull(AppLanguageResolver.matchTag("zh-Hant-TW"))
        assertNotNull(AppLanguageResolver.matchTag("pt_BR"))
        assertEquals("pt-BR", AppLanguageResolver.matchTag("pt_BR")?.bcp47Tag)
        assertEquals("pt-BR", AppLanguageResolver.matchTag("pt-PT")?.bcp47Tag)
        assertEquals("id", AppLanguageResolver.matchTag("in")?.bcp47Tag)
    }
}
