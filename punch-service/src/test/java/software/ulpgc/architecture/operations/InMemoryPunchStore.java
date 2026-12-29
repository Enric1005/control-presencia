package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.ports.PunchStore;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryPunchStore implements PunchStore {
    private final List<Punch> punches = new ArrayList<>();
    private final Map<String, OpenEntry> openEntries = new HashMap<>();

    @Override
    public Optional<OpenEntry> findOpenEntry(String employeeId) {
        return Optional.ofNullable(openEntries.get(employeeId));
    }

    @Override
    public boolean recordEntry(OpenEntry entry) {
        if (openEntries.putIfAbsent(entry.punch().employeeId(), entry) != null) return false;
        return punches.add(entry.punch());
    }

    @Override
    public boolean recordExit(Punch exit) {
        if (openEntries.remove(exit.employeeId()) == null) return false;
        return punches.add(exit);
    }

    @Override
    public Optional<Punch> find(String id) {
        return punches.stream().filter(punch -> punch.id().equals(id)).findFirst();
    }

    @Override
    public List<Punch> findBetween(String employeeId, LocalDate from, LocalDate to) {
        return punches.stream().filter(punch -> punch.employeeId().equals(employeeId))
                .filter(punch -> !punch.workdayDate().isBefore(from) && !punch.workdayDate().isAfter(to)).toList();
    }

    @Override
    public boolean recordCorrection(Punch correction) {
        if (punches.stream().anyMatch(punch -> punch.replacesId().equals(correction.replacesId()))) return false;
        return punches.add(correction);
    }

    @Override
    public List<OpenEntry> findEntriesToClose(Instant now) {
        return openEntries.values().stream().filter(entry -> !entry.closeAt().isAfter(now)).toList();
    }

    public List<Punch> punches() {
        return List.copyOf(punches);
    }
}
