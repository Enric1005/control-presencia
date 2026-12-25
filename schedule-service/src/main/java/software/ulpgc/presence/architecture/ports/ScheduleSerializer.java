package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.SavedSchedule;

import java.util.List;

public interface ScheduleSerializer {
    String serialize(SavedSchedule schedule);
    String serialize(List<SavedSchedule> schedules);
}
