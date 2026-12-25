package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.ports.CenterDirectory;

import java.time.ZoneId;

public record FakeCenterDirectory(String knownCenterId) implements CenterDirectory {

    @Override
    public boolean exists(String centerId) {
        return knownCenterId.equals(centerId);
    }

    @Override
    public ZoneId zoneOf(String centerId) {
        return ZoneId.of("Atlantic/Canary");
    }
}
