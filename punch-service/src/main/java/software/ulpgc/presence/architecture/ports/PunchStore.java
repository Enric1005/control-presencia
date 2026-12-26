package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PunchStore {
    Optional<OpenEntry> findOpenEntry(String employeeId);
    boolean recordEntry(OpenEntry entry);
    boolean recordExit(Punch exit);
    List<OpenEntry> findEntriesToClose(Instant now);
}
