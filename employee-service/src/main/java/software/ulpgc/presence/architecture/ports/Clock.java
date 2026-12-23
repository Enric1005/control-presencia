package software.ulpgc.presence.architecture.ports;

import java.time.Instant;

public interface Clock {
    Instant now();
}
