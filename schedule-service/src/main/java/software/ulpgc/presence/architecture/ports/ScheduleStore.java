package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.schedule.SavedSchedule;

import java.util.List;
import java.util.Optional;

public interface ScheduleStore {
    void add(SavedSchedule schedule);
    Optional<SavedSchedule> find(String id);
    List<SavedSchedule> findAll();
}
