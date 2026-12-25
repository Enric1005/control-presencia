package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.schedule.Schedule;

import java.util.Optional;

public interface ScheduleDeserializer {
    Optional<Schedule> deserialize(String data);
}
