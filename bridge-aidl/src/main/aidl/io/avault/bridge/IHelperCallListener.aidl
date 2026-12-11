package io.avault.bridge;

import io.avault.bridge.model.VoipCallEvent;

oneway interface IHelperCallListener {
    void onVoipCallStateChanged(in VoipCallEvent event);
}
