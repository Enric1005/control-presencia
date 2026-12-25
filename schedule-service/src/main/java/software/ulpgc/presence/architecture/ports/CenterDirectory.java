package software.ulpgc.presence.architecture.ports;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;
import java.util.Set;

public interface CenterDirectory {
    ZoneId zoneOf(String centerId);
    Optional<LocalTime> closingTimeOf(String centerId);
    Set<LocalDate> holidaysOf(String centerId, LocalDate from, LocalDate to);
}
