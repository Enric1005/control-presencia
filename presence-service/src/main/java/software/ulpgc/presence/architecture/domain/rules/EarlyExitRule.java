package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.IncidentType;

import java.time.Duration;
import java.time.Instant;

public class EarlyExitRule implements IncidentRule {
    private final Duration margin;

    public EarlyExitRule(Duration margin) {
        this.margin = margin;
    }

    @Override
    public IncidentType type() {
        return IncidentType.EARLY_EXIT;
    }

    @Override
    public boolean appliesTo(SlotAttendance attendance) {
        Instant earliestExit = attendance.slot().endsAt().minus(margin);
        return attendance.hasEnded() && attendance.lastExit().filter(exit -> exit.at().isBefore(earliestExit)).isPresent();
    }
}
