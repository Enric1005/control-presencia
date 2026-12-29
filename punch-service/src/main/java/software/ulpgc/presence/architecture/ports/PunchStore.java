package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PunchStore {
    Optional<Punch> find(String id);
    List<Punch> findBetween(String employeeId, LocalDate from, LocalDate to);
    Optional<OpenEntry> findOpenEntry(String employeeId);
    boolean recordEntry(OpenEntry entry);
    boolean recordExit(Punch exit);
    boolean recordCorrection(Punch correction);
    List<OpenEntry> findEntriesToClose(Instant now);
}
