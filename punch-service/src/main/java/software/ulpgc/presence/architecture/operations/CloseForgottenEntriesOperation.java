package software.ulpgc.presence.architecture.operations;

import software.ulpgc.presence.architecture.model.OpenEntry;
import software.ulpgc.presence.architecture.model.Punch;
import software.ulpgc.presence.architecture.model.PunchOrigin;
import software.ulpgc.presence.architecture.model.PunchType;
import software.ulpgc.presence.architecture.ports.Clock;
import software.ulpgc.presence.architecture.ports.IdGenerator;
import software.ulpgc.presence.architecture.ports.Operation;
import software.ulpgc.presence.architecture.ports.PunchStore;

import java.time.Instant;
import java.util.Optional;

public class CloseForgottenEntriesOperation {
    private final PunchStore store;
    private final Clock clock;
    private final IdGenerator generator;


    public CloseForgottenEntriesOperation(PunchStore store, Clock clock, IdGenerator generator) {
        this.store = store;
        this.clock = clock;
        this.generator = generator;
    }

    public void execute() {
        Instant now = clock.now();
        for (OpenEntry entry : store.findEntriesToClose(now)) close(entry, now);
    }

    private void close(OpenEntry entry, Instant now){
        store.recordExit(exitOf(entry, now));
    }

    private Punch exitOf(OpenEntry entry, Instant now) {
        return new Punch(generator.generate(), entry.punch().employeeId(), entry.punch().workdayDate(),
                entry.punch().slotStart(), PunchType.OUT, entry.exitAt(), now, PunchOrigin.AUTOMATIC,
                Optional.empty(), Optional.empty(), Optional.empty());
    }
}
