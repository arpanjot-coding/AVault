package io.avault.dialer.data.recording

import androidx.annotation.StringRes
import io.avault.dialer.R

enum class RecordingAudioCheck(@StringRes val warning: Int? = null) {
    UNCHECKED,
    EMPTY(R.string.audio_check_empty),
    SIGNAL,
    SILENT(R.string.audio_check_silent),
    QUIET_SAMPLE(R.string.audio_check_sample),
    UNVERIFIED(R.string.audio_check_unverified);

    companion object {
        fun fromStored(value: String) = entries.firstOrNull { it.name == value } ?: UNCHECKED
    }
}
