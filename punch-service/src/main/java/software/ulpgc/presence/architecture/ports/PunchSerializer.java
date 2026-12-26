package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Punch;

public interface PunchSerializer {
    String serialize(Punch punch);
}
