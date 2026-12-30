package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.model.PunchOrigin;

import java.time.Duration;
import java.time.Instant;

public class LateExitRule implements IncidentRule {
    private final Duration margin;

    public LateExitRule(Duration margin) {
        this.margin = margin;
    }

    @Override
    public IncidentType type() {
        return IncidentType.LATE_EXIT;
    }

    @Override
    public boolean appliesTo(SlotAttendance attendance) {
        Instant latestExit = attendance.slot().endsAt().plus(margin);
        return attendance.lastExit()
                .filter(exit -> exit.origin() != PunchOrigin.AUTOMATIC)
                .filter(exit -> exit.at().isAfter(latestExit))
                .isPresent();
    }
}
