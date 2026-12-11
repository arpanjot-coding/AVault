/*
 * AVault: Secure Hardware-Encrypted Call Management
 * Copyright (C) 2026 AVault Project
 * Licensed under GNU General Public License v3 or later.
 */

package io.avault.helper.shell.recording.capture

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import androidx.annotation.RequiresPermission
import io.avault.bridge.model.CapturePlan
import io.avault.core.audio.AudioConfig
import io.avault.core.logging.BridgeLogger
import io.avault.helper.shell.utils.FakeContext
import java.nio.ByteBuffer

class AudioPlaybackCapture(override val plan: CapturePlan.AudioPlayback) : IAudioCapture<CapturePlan.AudioPlayback> {
    companion object {
        private const val TAG = "AudioPlaybackCapture"
    }

    private var recorder: AudioRecord? = null
    private var activeAudioPolicy: Any? = null

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    override fun start() {
        recorder = createAudioRecordSink()
        recorder?.startRecording()
    }

    override fun read(buffer: ByteBuffer, size: Int): Int {
        val currentRecorder = recorder ?: return -1
        return currentRecorder.read(buffer, size, AudioRecord.READ_BLOCKING)
    }

    override fun stop() {
        val rec = recorder
        recorder = null
        try {
            rec?.let {
                if (it.state == AudioRecord.STATE_INITIALIZED && it.recordingState == AudioRecord.RECORDSTATE_RECORDING) {
                    it.stop()
                }
            }
        } catch (e: Exception) {
            BridgeLogger.e(TAG, "Error stopping AudioPlaybackCapture", e)
            throw e
        } finally {
            rec?.release()
            unregisterAudioPolicy()
        }
    }

    override fun isCaptureSilenced(): Boolean =
        recorder?.activeRecordingConfiguration?.isClientSilenced == true

    @RequiresPermission(Manifest.permission.RECORD_AUDIO)
    @SuppressLint("PrivateApi")
    private fun createAudioRecordSink(): AudioRecord {
        try {
            val audioMixingRuleClass = Class.forName("android.media.audiopolicy.AudioMixingRule")
            val audioMixingRuleBuilderClass = Class.forName("android.media.audiopolicy.AudioMixingRule\$Builder")
            val audioMixingRuleBuilder = audioMixingRuleBuilderClass.getConstructor().newInstance()

            val mixRolePlayers = audioMixingRuleClass.getField("MIX_ROLE_PLAYERS").getInt(null)
            audioMixingRuleBuilderClass.getMethod("setTargetMixRole", Int::class.javaPrimitiveType)
                .invoke(audioMixingRuleBuilder, mixRolePlayers)

            val voiceAttrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION).build()
            val mediaAttrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build()

            val ruleMatchUsage = audioMixingRuleClass.getField("RULE_MATCH_ATTRIBUTE_USAGE").getInt(null)
            val addMixRuleMethod = audioMixingRuleBuilderClass.getMethod("addMixRule", Int::class.javaPrimitiveType, Any::class.java)
            addMixRuleMethod.invoke(audioMixingRuleBuilder, ruleMatchUsage, voiceAttrs)
            addMixRuleMethod.invoke(audioMixingRuleBuilder, ruleMatchUsage, mediaAttrs)

            audioMixingRuleBuilderClass.getMethod("voiceCommunicationCaptureAllowed", Boolean::class.javaPrimitiveType)
                .invoke(audioMixingRuleBuilder, true)
            audioMixingRuleBuilderClass.getMethod("allowPrivilegedPlaybackCapture", Boolean::class.javaPrimitiveType)
                .invoke(audioMixingRuleBuilder, true)

            val audioMixingRule = audioMixingRuleBuilderClass.getMethod("build").invoke(audioMixingRuleBuilder)

            val audioMixClass = Class.forName("android.media.audiopolicy.AudioMix")
            val audioMixBuilderClass = Class.forName("android.media.audiopolicy.AudioMix\$Builder")
            val audioMixBuilder = audioMixBuilderClass.getConstructor(audioMixingRuleClass).newInstance(audioMixingRule)

            require(AudioConfig.PCM_ENCODING == AudioFormat.ENCODING_PCM_16BIT) {
                "Unsupported PCM encoding: ${AudioConfig.PCM_ENCODING}"
            }
            audioMixBuilder.javaClass.getMethod("setFormat", AudioFormat::class.java).invoke(
                audioMixBuilder,
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(AudioConfig.SAMPLE_RATE)
                    .setChannelMask(AudioConfig.CAPTURE_CHANNEL_CONFIG)
                    .build()
            )
            val routeFlags = audioMixClass.getField("ROUTE_FLAG_LOOP_BACK_RENDER").getInt(null)
            audioMixBuilder.javaClass.getMethod("setRouteFlags", Int::class.javaPrimitiveType)
                .invoke(audioMixBuilder, routeFlags)
            val audioMix = audioMixBuilder.javaClass.getMethod("build").invoke(audioMixBuilder)

            val audioPolicyClass = Class.forName("android.media.audiopolicy.AudioPolicy")
            val audioPolicyBuilderClass = Class.forName("android.media.audiopolicy.AudioPolicy\$Builder")
            val audioPolicyBuilder = audioPolicyBuilderClass.getConstructor(Context::class.java).newInstance(FakeContext.get())
            audioPolicyBuilderClass.getMethod("addMix", audioMixClass).invoke(audioPolicyBuilder, audioMix)
            val audioPolicy = audioPolicyBuilderClass.getMethod("build").invoke(audioPolicyBuilder)
            activeAudioPolicy = audioPolicy

            val registerStatic = AudioManager::class.java.getDeclaredMethod("registerAudioPolicyStatic", audioPolicyClass)
                .apply { isAccessible = true }
            val result = registerStatic.invoke(null, audioPolicy) as Int
            if (result != 0) {
                throw IllegalStateException("registerAudioPolicyStatic failed with code=$result")
            }

            return audioPolicyClass.getMethod("createAudioRecordSink", audioMixClass)
                .invoke(audioPolicy, audioMix) as AudioRecord?
                ?: throw IllegalStateException("createAudioRecordSink returned null")
        } catch (t: Throwable) {
            unregisterAudioPolicy()
            throw t
        }
    }

    @SuppressLint("PrivateApi")
    private fun unregisterAudioPolicy() {
        val policy = activeAudioPolicy ?: return
        try {
            val audioPolicyClass = Class.forName("android.media.audiopolicy.AudioPolicy")
            val unregister = AudioManager::class.java.getDeclaredMethod("unregisterAudioPolicyAsyncStatic", audioPolicyClass)
                .apply { isAccessible = true }
            unregister.invoke(null, policy)
        } catch (e: Exception) {
            BridgeLogger.e(TAG, "Error unregistering audio policy", e)
        } finally {
            activeAudioPolicy = null
        }
    }
}
