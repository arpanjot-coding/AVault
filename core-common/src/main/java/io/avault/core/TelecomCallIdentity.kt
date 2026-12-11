package io.avault.core

import android.os.Build
import android.telecom.Call
import java.util.UUID

/** A call may be delivered to both AVault's and Helper's Telecom listeners. */
fun Call.Details.recordingEventId(): String =
    if (Build.VERSION.SDK_INT >= 37) "telecom:${id}"
    else if (creationTimeMillis > 0) "created:${creationTimeMillis}:${UUID.randomUUID()}"
    else UUID.randomUUID().toString()
