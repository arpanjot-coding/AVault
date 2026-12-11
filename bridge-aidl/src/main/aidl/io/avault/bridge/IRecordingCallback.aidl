package io.avault.bridge;

import io.avault.bridge.model.RecordingFailure;

oneway interface IRecordingCallback {
    void onRecordingFailure(in RecordingFailure error);
}
