package io.avault.bridge;

import android.os.IBinder;
import android.os.ParcelFileDescriptor;
import io.avault.bridge.model.RecordingPlan;

/**
 * Internal UID 2000/0 shell process service contract inside AVault Helper.
 */
interface IShellService {
    void setLogCallback(IBinder appLoggerCallbackBinder, boolean isRedactionEnabled) = 1;
    void startRecording(in ParcelFileDescriptor outputFile, in RecordingPlan plan, IBinder callbackBinder) = 2;
    void stopRecording() = 3;
    void pauseRecording() = 4;
    void resumeRecording() = 5;
    boolean grantPermission(String packageName, String permissionName, int userProfileId) = 9;
    int getShellUid() = 10;
    boolean hasPermission(String permissionName) = 11;
    void destroy() = 16777114;
}
