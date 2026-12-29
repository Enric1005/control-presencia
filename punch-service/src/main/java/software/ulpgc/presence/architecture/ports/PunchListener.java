package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Punch;

public interface PunchListener {
    void onPunch(Punch punch);
}
