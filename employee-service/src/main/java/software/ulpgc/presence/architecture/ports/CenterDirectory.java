package software.ulpgc.presence.architecture.ports;

import java.time.ZoneId;

public interface CenterDirectory {
    boolean exists(String centerId);
    ZoneId zoneOf(String centerId);
}
