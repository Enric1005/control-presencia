package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.ports.CenterDirectory;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public record FakeCenterDirectory(Map<String, ZoneId> zones, Set<LocalDate> holidays) implements CenterDirectory {

    @Override
    public ZoneId zoneOf(String centerId) {
        return zones.get(centerId);
    }

    @Override
    public Optional<LocalTime> closingTimeOf(String centerId) {
        return Optional.empty();
    }

    @Override
    public Set<LocalDate> holidaysOf(String centerId, LocalDate from, LocalDate to) {
        return holidays;
    }
}
