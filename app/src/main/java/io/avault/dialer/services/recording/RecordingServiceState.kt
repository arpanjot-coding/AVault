/*
 * AVault: Secure Hardware-Encrypted Call Management
 *  Copyright (C) 2026 AVault Project
 *  This software is licensed under the GNU General Public License v3 or later, 
 *  The full license text is available in the LICENSE file at the root of this project.
 *  This software is distributed WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 */

package io.avault.dialer.services.recording

import io.avault.dialer.data.call.EnrichedCallData
import java.util.UUID

internal enum class RecordingStopTarget { CURRENT, QUEUED, IGNORE }

/** User controls are scoped to the displayed capture. Only a call-end event can cancel a queued start. */
internal fun recordingStopTarget(
    owner: String?,
    currentOwner: String?,
    queuedOwner: String?,
    activeAction: String?,
    requestedAction: String?,
    userInitiated: Boolean,
): RecordingStopTarget = when {
    owner == null -> RecordingStopTarget.IGNORE
    userInitiated && (activeAction == null || activeAction != requestedAction) -> RecordingStopTarget.IGNORE
    !userInitiated && owner == queuedOwner -> RecordingStopTarget.QUEUED
    owner == currentOwner -> RecordingStopTarget.CURRENT
    else -> RecordingStopTarget.IGNORE
}

/**
 * Represents the state of the recording service, including the current recording metadata and session state.
 */
sealed class RecordingServiceState {

    /** The metadata associated with the current recording session, or null if in standby/stopped. */
    abstract val metadata: EnrichedCallData?

    val actionId: String?
        get() = when (this) {
            is Active -> sessionActionId
            is Standby -> startActionId
            else -> null
        }

    /** True if the recording service is in the process of starting a recording session. */
    val isStarting: Boolean
        get() = this is Starting

    /** True if the recording service is currently managing an active, ongoing recording session (even if paused). */
    val isRecordingActive: Boolean
        get() = this is Active

    /** True if the recording service is currently managing an ongoing session and **the recording is currently paused**. */
    val isRecordingPaused: Boolean
        get() = (this as? Active)?.isPaused == true

    /**
     * Represents the initial state when the recording service is in standby mode, waiting for instructions to start a recording.
     * @param metadata The metadata associated with the previous or upcoming recording session, or null if none exists.
     */
    data class Standby(
        override val metadata: EnrichedCallData? = null,
        val startActionId: String? = metadata?.let { UUID.randomUUID().toString() }
    ) : RecordingServiceState()

    /**
     * Initial transient state when the service has received a start command and is setting things up.
     * @param metadata The metadata associated with the recording session currently being initialized.
     */
    // Each start is a distinct attempt. StateFlow must not conflate two
    // consecutive calls from the same number with equal metadata.
    class Starting(
        override val metadata: EnrichedCallData
    ) : RecordingServiceState()

    /** Encoder flush, encryption and index persistence after the call has ended. */
    data class Finalizing(
        override val metadata: EnrichedCallData
    ) : RecordingServiceState()

    /**
     * Represents the state when the recording service is actively recording a call.
     * @param session The application-side recording session owner ([RecordingSession]) currently in progress.
     * @param isPaused Indicates whether the recording is currently paused.
     * @param metadata The metadata associated with the active recording session.
     */
    data class Active(
        val session: RecordingSession,
        val isPaused: Boolean = false,
        override val metadata: EnrichedCallData,
        val sessionActionId: String = UUID.randomUUID().toString(),
    ) : RecordingServiceState()
}
