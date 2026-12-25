package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.ports.ScheduleSerializer;

import java.util.List;

public class FakeScheduleSerializer implements ScheduleSerializer {

    @Override
    public String serialize(SavedSchedule schedule) {
        return schedule.id();
    }

    @Override
    public String serialize(List<SavedSchedule> schedules) {
        return String.join(",", schedules.stream().map(SavedSchedule::id).toList());
    }
}
