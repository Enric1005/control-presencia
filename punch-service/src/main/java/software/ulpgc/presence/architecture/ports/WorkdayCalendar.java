package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.WorkdaySlot;

import java.time.Instant;
import java.util.List;

public interface WorkdayCalendar {
    List<WorkdaySlot> slotsAround(String employeeId, Instant now);
}
