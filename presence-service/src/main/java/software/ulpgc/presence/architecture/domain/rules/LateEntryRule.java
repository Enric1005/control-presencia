package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.IncidentType;

import java.time.Duration;
import java.time.Instant;

public class LateEntryRule implements IncidentRule {
    private final Duration margin;

    public LateEntryRule(Duration margin) {
        this.margin = margin;
    }

    @Override
    public IncidentType type() {
        return IncidentType.LATE_ENTRY;
    }

    @Override
    public boolean appliesTo(SlotAttendance attendance) {
        Instant latestEntry = attendance.slot().startsAt().plus(margin);
        return attendance.firstEntry().filter(entry -> entry.at().isAfter(latestEntry)).isPresent();
    }
}
