package io.avault.bridge;

import android.os.ParcelFileDescriptor;
import io.avault.bridge.IHelperCallListener;
import io.avault.bridge.IAppCallNoticeListener;
import io.avault.bridge.IHelperStatusListener;
import io.avault.bridge.ILogCallback;
import io.avault.bridge.IRecordingCallback;
import io.avault.bridge.model.HelperStatus;
import io.avault.bridge.model.RecordingPlan;

/**
 * Public cert-pinned AIDL boundary exposed by AVault Helper to AVault Dialer.
 */
interface IHelperBridge {
    HelperStatus getStatus() = 1;
    boolean ensureEngineReady(int timeoutMs) = 2;
    void setLogCallback(in ILogCallback appLoggerCallback, boolean isRedactionEnabled) = 3;
    void startRecording(in ParcelFileDescriptor outputFile, in RecordingPlan plan, in IRecordingCallback callback) = 4;
    void stopRecording() = 5;
    void pauseRecording() = 6;
    void resumeRecording() = 7;
    void registerVoipListener(in IHelperCallListener listener) = 8;
    void unregisterVoipListener(in IHelperCallListener listener) = 9;
    int getProtocolVersion() = 10;
    void registerStatusListener(in IHelperStatusListener listener) = 11;
    // Weaker signal for offering a manual start. Older dialler versions never receive it.
    void registerAppCallNoticeListener(in IHelperCallListener listener) = 12;
    void registerAppCallDetectionListener(in IAppCallNoticeListener listener) = 13;
}
