package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.IncidentType;
import software.ulpgc.presence.architecture.model.PunchOrigin;

public class MissingExitRule implements IncidentRule {

    @Override
    public IncidentType type() {
        return IncidentType.MISSING_EXIT;
    }

    @Override
    public boolean appliesTo(SlotAttendance attendance) {
        return attendance.lastExit().filter(exit -> exit.origin() == PunchOrigin.AUTOMATIC).isPresent();
    }
}
