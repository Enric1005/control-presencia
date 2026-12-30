package software.ulpgc.presence.architecture.domain.rules;

import software.ulpgc.presence.architecture.domain.SlotAttendance;
import software.ulpgc.presence.architecture.model.IncidentType;

public interface IncidentRule {
    IncidentType type();
    boolean appliesTo(SlotAttendance attendance);
}
