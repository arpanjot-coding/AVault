/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.dialer.system

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.telecom.TelecomManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import io.avault.core.AVaultContract
import io.avault.dialer.AppUrls
import io.avault.dialer.R

fun Context.buildDefaultDialerIntent(): Intent {
    val roleManager = getSystemService(RoleManager::class.java)
    if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_DIALER)) {
        return roleManager.createRequestRoleIntent(RoleManager.ROLE_DIALER)
    }
    return Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).apply {
        putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
    }
}

fun Context.launchSmartIntent(intent: Intent) {
    val safeIntent = Intent(intent).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        startActivity(safeIntent)
    }.onFailure {
        val localized = ContextCompat.getContextForLanguage(this)
        Toast.makeText(localized, localized.getString(R.string.dialer_open_failed), Toast.LENGTH_SHORT).show()
    }
}

fun Context.openAppSettings() {
    launchSmartIntent(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
    )
}

fun Context.openBatteryOptimizationSettings() {
    val batteryIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        startActivity(batteryIntent)
    }.onFailure {
        openAppSettings()
    }
}

fun Context.openOverlaySettings() {
    launchSmartIntent(
        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
            data = Uri.fromParts("package", packageName, null)
        }
    )
}

/**
 * Opens AVault Helper strictly if already installed on the device.
 */
fun Context.openAVaultHelperApp(): Boolean {
    val launch = packageManager.getLaunchIntentForPackage(AVaultContract.HELPER_PACKAGE)
        ?: return false
    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    return runCatching {
        startActivity(launch)
        true
    }.getOrDefault(false)
}

fun Context.openHelperDownloadGuide() {
    launchSmartIntent(Intent(Intent.ACTION_VIEW, AppUrls.HELPER_SETUP_GUIDE.toUri()))
}

fun Context.isInstalledFromGooglePlay(): Boolean {
    val source = try {
        packageManager.getInstallSourceInfo(packageName)
    } catch (_: PackageManager.NameNotFoundException) {
        return false
    }
    return source.installingPackageName == "com.android.vending" ||
        source.initiatingPackageName == "com.android.vending"
}

fun Context.openHumnodProduct() {
    launchSmartIntent(Intent(Intent.ACTION_VIEW, AppUrls.HUMNOD_PRODUCT.toUri()))
}

fun Context.openGithubSponsor() {
    launchSmartIntent(Intent(Intent.ACTION_VIEW, AppUrls.GITHUB_SPONSOR.toUri()))
}

fun Context.openGithub() {
    launchSmartIntent(Intent(Intent.ACTION_VIEW, AppUrls.GITHUB_REPO.toUri()))
}

fun Context.openGithubWiki() {
    launchSmartIntent(Intent(Intent.ACTION_VIEW, AppUrls.GITHUB_WIKI.toUri()))
}
