package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Punch;

import java.util.List;

public interface PunchSerializer {
    String serialize(Punch punch);
    String serialize(List<Punch> punches);
}
