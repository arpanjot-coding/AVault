/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import io.avault.dialer.AppUrls

private fun Context.openExternalWebUrl(url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri()).apply {
        addCategory(Intent.CATEGORY_BROWSABLE)
    }
    launchSmartIntent(intent)
}

fun Context.openHumnodHome() = openExternalWebUrl(AppUrls.HUMNOD_HOME)

fun Context.openHumnodPrivacy() = openExternalWebUrl(AppUrls.HUMNOD_PRIVACY)

fun Context.openHumnodTerms() = openExternalWebUrl(AppUrls.HUMNOD_TERMS)

fun Context.openHumnodSupport() = openExternalWebUrl(AppUrls.HUMNOD_SUPPORT)
