package software.ulpgc.presence.architecture.ports;

import java.time.ZoneId;

public interface CenterDirectory {
    ZoneId zoneOf(String centerId);
}
