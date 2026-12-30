package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.IncidentType;

public class AbsenceRule implements IncidentRule {

    @Override
    public IncidentType type() {
        return IncidentType.ABSENCE;
    }

    @Override
    public boolean appliesTo(SlotAttendance attendance) {
        return attendance.hasEnded() && attendance.firstEntry().isEmpty();
    }
}
