package software.ulpgc.presence.infrastructure.adapters;

import software.ulpgc.presence.architecture.ports.Clock;

import java.time.Instant;

public class SystemClock implements Clock {

    @Override
    public Instant now() {
        return Instant.now();
    }
}
