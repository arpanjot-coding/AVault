/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

val isEnvironmentGithubCI = providers.environmentVariable("GITHUB_ACTIONS").isPresent
val shouldSkipSigning = providers.environmentVariable("SKIP_SIGNING").orNull?.toBoolean() ?: false

val pinnedDialerCerts = providers.gradleProperty("AVAULT_PINNED_DIALER_SHA256")
    .orElse(providers.environmentVariable("AVAULT_PINNED_DIALER_SHA256"))
    .orElse("")
    .get()
    .trim()

val strictReleasePins = providers.gradleProperty("strictReleasePins")
    .orElse(providers.environmentVariable("AVAULT_STRICT_RELEASE_PINS"))
    .map { it.toBoolean() }
    .orElse(false)
    .get()

android {
    namespace = "io.avault.helper"
    compileSdk = 37

    defaultConfig {
        applicationId = "io.avault.helper"
        minSdk = 30
        targetSdk = 37
        versionCode = 14
        versionName = "1.0.13"

        buildConfigField(
            "String",
            "PINNED_DIALER_CERT_SHA256",
            "\"${pinnedDialerCerts.replace("\\", "\\\\").replace("\"", "\\\"")}\""
        )
    }

    signingConfigs {
        create("ci-release") {
            if (isEnvironmentGithubCI && !shouldSkipSigning) {
                val keystorePath = System.getenv("HELPER_KEYSTORE_FILE")?.takeIf { it.isNotBlank() }
                    ?: System.getenv("KEYSTORE_FILE")
                    ?: throw GradleException("Keystore file not provided for release signing. env variable: KEYSTORE_FILE")
                val storePass = System.getenv("HELPER_KEYSTORE_PASSWORD")?.takeIf { it.isNotBlank() }
                    ?: System.getenv("KEYSTORE_PASSWORD")
                    ?: throw GradleException("Keystore password not provided for release signing. env variable: KEYSTORE_PASSWORD")
                val alias = System.getenv("HELPER_KEY_ALIAS")?.takeIf { it.isNotBlank() }
                    ?: System.getenv("KEY_ALIAS")
                    ?: throw GradleException("Key alias not provided for release signing. env variable: KEY_ALIAS")
                val keyPass = System.getenv("HELPER_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
                    ?: System.getenv("KEY_PASSWORD")
                    ?: throw GradleException("Key password not provided for release signing. env variable: KEY_PASSWORD")

                storeFile = file(keystorePath)
                storePassword = storePass
                keyAlias = alias
                keyPassword = keyPass
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (isEnvironmentGithubCI) {
                logger.lifecycle("Configuring :helper release build for CI environment. Official release signing keys will be used.")
                if (shouldSkipSigning) {
                    logger.warn("WARNING: SKIP_SIGNING is set. The :helper build will NOT be signed, which may cause installation to fail on Android Devices.")
                } else {
                    signingConfig = signingConfigs.getByName("ci-release")
                }
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        aidl = true
        buildConfig = true
    }

    androidResources {
        generateLocaleConfig = true
        localeFilters += listOf(
            "en",
            "ar",
            "b+fil",
            "bn",
            "de",
            "es",
            "fa",
            "fr",
            "hi",
            "in",
            "it",
            "ja",
            "ko",
            "pt-rBR",
            "ru",
            "th",
            "tr",
            "ur",
            "vi",
            "zh-rCN",
        )
    }

    packaging {
        resources.excludes.addAll(
            listOf(
                "META-INF/versions/**",
                "META-INF/LICENSE*",
                "META-INF/NOTICE*",
                "META-INF/*.SF",
                "META-INF/*.DSA",
                "META-INF/*.RSA"
            )
        )
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":bridge-aidl"))
    implementation(project(":core-common"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.appcompat)

    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.kadb)
    implementation(libs.kadb.mdns)

    testImplementation(libs.junit)
    compileOnly(project(":android-framework-hidden-stubs"))
}

val verifyReleaseCertPins = tasks.register("verifyReleaseCertPins") {
    val isPinMissing = pinnedDialerCerts.isBlank()
    val isStrict = strictReleasePins
    doLast {
        if (isPinMissing) {
            val message = "WARNING: AVAULT_PINNED_DIALER_SHA256 is empty for :helper release build. " +
                "Dialer IPC trust verification will fail closed in release mode. " +
                "Pass -PAVAULT_PINNED_DIALER_SHA256=<sha256> or set AVAULT_PINNED_DIALER_SHA256."
            if (isStrict) {
                throw GradleException(message)
            } else {
                logger.warn(message)
            }
        }
    }
}

tasks.matching {
    it.name == "assembleRelease" ||
        it.name == "bundleRelease" ||
        it.name == "packageRelease" ||
        it.name == "packageReleaseBundle"
}.configureEach {
    dependsOn(verifyReleaseCertPins)
}
