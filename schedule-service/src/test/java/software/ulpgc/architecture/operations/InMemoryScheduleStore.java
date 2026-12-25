package software.ulpgc.architecture.operations;

import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;
import software.ulpgc.presence.architecture.ports.ScheduleStore;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class InMemoryScheduleStore implements ScheduleStore {
    private final List<SavedSchedule> schedules = new ArrayList<>();

    @Override
    public void add(SavedSchedule schedule) {
        schedules.add(schedule);
    }

    @Override
    public Optional<SavedSchedule> find(String id) {
        return schedules.stream().filter(schedule -> schedule.id().equals(id)).findFirst();
    }

    @Override
    public List<SavedSchedule> findAll() {
        return List.copyOf(schedules);
    }
}
