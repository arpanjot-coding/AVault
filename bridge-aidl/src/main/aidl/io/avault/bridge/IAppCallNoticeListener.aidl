package io.avault.bridge;

import io.avault.bridge.model.VoipCallEvent;

// The automatic flag is a Helper opt-in plus live communication audio, never a call direction.
oneway interface IAppCallNoticeListener {
    void onAppCallNotice(in VoipCallEvent event, boolean automatic);
}
