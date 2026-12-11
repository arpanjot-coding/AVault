/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.utils

import android.annotation.SuppressLint
import android.app.Application
import android.app.Instrumentation
import android.content.AttributionSource
import android.content.Context
import android.content.pm.ApplicationInfo
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Looper
import android.os.Parcel
import io.avault.core.logging.BridgeLogger
import java.lang.ref.WeakReference

@SuppressLint("PrivateApi", "DiscouragedPrivateApi", "SoonBlockedPrivateApi")
object ShellWorkarounds {
    private const val TAG = "ShellWorkarounds"

    private val activityThreadClass: Class<*> by lazy { Class.forName("android.app.ActivityThread") }

    private val activityThreadInstance: Any by lazy {
        try {
            val currentMethod = activityThreadClass.getDeclaredMethod("currentActivityThread")
            currentMethod.isAccessible = true
            currentMethod.invoke(null) ?: createActivityThread()
        } catch (e: Throwable) {
            BridgeLogger.e(TAG, "Failed to resolve ActivityThread", e)
            throw RuntimeException(e)
        }
    }

    private fun createActivityThread(): Any {
        val constructor = activityThreadClass.getDeclaredConstructor().apply { isAccessible = true }
        val instance = constructor.newInstance()
        activityThreadClass.getDeclaredField("sCurrentActivityThread").apply {
            isAccessible = true
            set(null, instance)
        }
        activityThreadClass.getDeclaredField("mSystemThread").apply {
            isAccessible = true
            setBoolean(instance, true)
        }
        return instance
    }

    fun apply() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            fillConfigurationController()
        }
        if (!Build.BRAND.equals("ONYX", ignoreCase = true)) {
            fillAppInfo()
        }
        fillAppContext()
    }

    fun getSystemContext(): Context? {
        return try {
            val method = activityThreadClass.getDeclaredMethod("getSystemContext")
            method.isAccessible = true
            method.invoke(activityThreadInstance) as? Context
        } catch (e: Throwable) {
            BridgeLogger.d(TAG, "Could not retrieve system context: ${e.message}")
            null
        }
    }

    private fun fillAppInfo() {
        try {
            val appBindDataClass = Class.forName("android.app.ActivityThread\$AppBindData")
            val appBindData = appBindDataClass.getDeclaredConstructor().apply { isAccessible = true }.newInstance()
            val appInfo = ApplicationInfo().apply { packageName = FakeContext.PACKAGE_NAME }
            appBindDataClass.getDeclaredField("appInfo").apply { isAccessible = true }.set(appBindData, appInfo)
            activityThreadClass.getDeclaredField("mBoundApplication").apply { isAccessible = true }.set(activityThreadInstance, appBindData)
        } catch (t: Throwable) {
            BridgeLogger.d(TAG, "Could not fill app info: ${t.message}")
        }
    }

    private fun fillAppContext() {
        try {
            val app = Instrumentation.newApplication(Application::class.java, FakeContext.get())
            activityThreadClass.getDeclaredField("mInitialApplication").apply { isAccessible = true }.set(activityThreadInstance, app)
        } catch (t: Throwable) {
            BridgeLogger.d(TAG, "Could not fill app context: ${t.message}")
        }
    }

    private fun fillConfigurationController() {
        try {
            val configControllerClass = Class.forName("android.app.ConfigurationController")
            val internalClass = Class.forName("android.app.ActivityThreadInternal")
            val controller = configControllerClass.getDeclaredConstructor(internalClass).apply { isAccessible = true }.newInstance(activityThreadInstance)
            activityThreadClass.getDeclaredField("mConfigurationController").apply { isAccessible = true }.set(activityThreadInstance, controller)
        } catch (t: Throwable) {
            BridgeLogger.d(TAG, "Could not fill configuration controller: ${t.message}")
        }
    }

    @SuppressLint("PrivateApi", "SoonBlockedPrivateApi", "DiscouragedPrivateApi", "BlockedPrivateApi")
    fun createAudioRecordViaReflection(
        source: Int,
        sampleRate: Int,
        channelConfig: Int,
        channels: Int,
        channelMask: Int,
        encoding: Int
    ): AudioRecord {
        try {
            val audioRecordClass = AudioRecord::class.java
            val audioRecordConstructor = audioRecordClass.getDeclaredConstructor(Long::class.javaPrimitiveType).apply { isAccessible = true }
            val audioRecord = audioRecordConstructor.newInstance(0L)

            audioRecordClass.getDeclaredField("mRecordingState").apply { isAccessible = true }
                .set(audioRecord, AudioRecord.RECORDSTATE_STOPPED)

            val looper = Looper.myLooper() ?: Looper.getMainLooper()
            audioRecordClass.getDeclaredField("mInitializationLooper").apply { isAccessible = true }
                .set(audioRecord, looper)

            val audioAttributesBuilder = AudioAttributes.Builder()
            AudioAttributes.Builder::class.java.getMethod("setInternalCapturePreset", Int::class.javaPrimitiveType)
                .invoke(audioAttributesBuilder, source)

            when (source) {
                MediaRecorder.AudioSource.MIC,
                MediaRecorder.AudioSource.CAMCORDER,
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                MediaRecorder.AudioSource.UNPROCESSED,
                MediaRecorder.AudioSource.VOICE_PERFORMANCE -> {
                    AudioAttributes.Builder::class.java.getMethod("setPrivacySensitive", Boolean::class.javaPrimitiveType)
                        .invoke(audioAttributesBuilder, false)
                }
            }

            val attributes = audioAttributesBuilder.build()
            audioRecordClass.getDeclaredField("mAudioAttributes").apply { isAccessible = true }
                .set(audioRecord, attributes)

            audioRecordClass.getDeclaredMethod(
                "audioParamCheck",
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType,
                Int::class.javaPrimitiveType
            ).apply { isAccessible = true }.invoke(audioRecord, source, sampleRate, encoding)

            val channelMasksInstance = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.BAKLAVA) {
                audioRecordClass.getDeclaredField("mChannelCount").apply { isAccessible = true }.set(audioRecord, channels)
                audioRecordClass.getDeclaredField("mChannelMask").apply { isAccessible = true }.set(audioRecord, channelMask)
                null
            } else {
                val channelMasksClass = Class.forName("android.media.AudioFormat\$ChannelMasks")
                val channelMasksConstructor = channelMasksClass.getDeclaredConstructor(
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType
                ).apply { isAccessible = true }
                val instance = channelMasksConstructor.newInstance(channelMask, AudioFormat.CHANNEL_INVALID, AudioFormat.CHANNEL_INVALID)
                audioRecordClass.getDeclaredField("mChannelMask").apply { isAccessible = true }.set(audioRecord, instance)
                instance
            }

            val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, encoding)
            val bufferSizeInBytes = minBufferSize * 8
            audioRecordClass.getDeclaredMethod("audioBuffSizeCheck", Int::class.javaPrimitiveType)
                .apply { isAccessible = true }.invoke(audioRecord, bufferSizeInBytes)

            val sampleRateArray = intArrayOf(sampleRate)
            val session = intArrayOf(AudioManager.AUDIO_SESSION_ID_GENERATE)
            val initResult: Int

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                val nativeSetupMethod = audioRecordClass.getDeclaredMethod(
                    "native_setup", Any::class.java, Any::class.java, IntArray::class.java,
                    Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
                    Int::class.javaPrimitiveType, IntArray::class.java, String::class.java, Long::class.javaPrimitiveType
                ).apply { isAccessible = true }
                initResult = nativeSetupMethod.invoke(
                    audioRecord, WeakReference(audioRecord), attributes, sampleRateArray,
                    channelMask, 0, audioRecord.audioFormat, bufferSizeInBytes, session,
                    FakeContext.PACKAGE_NAME, 0L
                ) as Int
            } else {
                val attributionSource = FakeContext.get().attributionSource
                val asScopedParcelStateMethod = AttributionSource::class.java.getDeclaredMethod("asScopedParcelState").apply { isAccessible = true }
                (asScopedParcelStateMethod.invoke(attributionSource) as AutoCloseable).use { attributionSourceState ->
                    val attributionSourceParcel = attributionSourceState.javaClass.getDeclaredMethod("getParcel")
                        .invoke(attributionSourceState) as Parcel

                    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.TIRAMISU) {
                        val nativeSetupMethod = audioRecordClass.getDeclaredMethod(
                            "native_setup", Any::class.java, Any::class.java, IntArray::class.java,
                            Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
                            Int::class.javaPrimitiveType, IntArray::class.java, Parcel::class.java,
                            Long::class.javaPrimitiveType, Int::class.javaPrimitiveType
                        ).apply { isAccessible = true }
                        initResult = nativeSetupMethod.invoke(
                            audioRecord, WeakReference(audioRecord), attributes, sampleRateArray,
                            channelMask, 0, audioRecord.audioFormat, bufferSizeInBytes, session,
                            attributionSourceParcel, 0L, 0
                        ) as Int
                    } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.BAKLAVA) {
                        val nativeSetupMethod = audioRecordClass.getDeclaredMethod(
                            "native_setup", Any::class.java, Any::class.java, IntArray::class.java,
                            Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType,
                            Int::class.javaPrimitiveType, IntArray::class.java, Parcel::class.java,
                            Long::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType
                        ).apply { isAccessible = true }
                        initResult = nativeSetupMethod.invoke(
                            audioRecord, WeakReference(audioRecord), attributes, sampleRateArray,
                            channelMask, 0, audioRecord.audioFormat, bufferSizeInBytes, session,
                            attributionSourceParcel, 0L, 0, 0
                        ) as Int
                    } else {
                        val nativeSetupMethod = audioRecordClass.getDeclaredMethod(
                            "native_setup",
                            *nativeSetupParamTypesPostBaklava(channelMasksInstance!!.javaClass)
                        ).apply { isAccessible = true }
                        initResult = nativeSetupMethod.invoke(
                            audioRecord, WeakReference(audioRecord), attributes, sampleRateArray,
                            channelMasksInstance, 0, audioRecord.audioFormat, bufferSizeInBytes, session,
                            attributionSourceParcel, 0L, 0, 0
                        ) as Int
                    }
                }
            }

            if (initResult != AudioRecord.SUCCESS) {
                throw RuntimeException("native_setup returned error code $initResult")
            }

            audioRecordClass.getDeclaredField("mSampleRate").apply { isAccessible = true }.set(audioRecord, sampleRateArray[0])
            audioRecordClass.getDeclaredField("mSessionId").apply { isAccessible = true }.set(audioRecord, session[0])
            audioRecordClass.getDeclaredField("mState").apply { isAccessible = true }.set(audioRecord, AudioRecord.STATE_INITIALIZED)
            return audioRecord
        } catch (e: Exception) {
            BridgeLogger.e(TAG, "Failed to create AudioRecord manually via reflection", e)
            throw IllegalStateException("AudioRecord could not be initialized via reflection", e)
        }
    }

    internal fun nativeSetupParamTypesPostBaklava(channelMasksClass: Class<*>): Array<Class<*>> = arrayOf(
        Any::class.java,
        Any::class.java,
        IntArray::class.java,
        channelMasksClass,
        Int::class.javaPrimitiveType!!,
        Int::class.javaPrimitiveType!!,
        Int::class.javaPrimitiveType!!,
        IntArray::class.java,
        Parcel::class.java,
        Long::class.javaPrimitiveType!!,
        Int::class.javaPrimitiveType!!,
        Int::class.javaPrimitiveType!!,
    )
}
