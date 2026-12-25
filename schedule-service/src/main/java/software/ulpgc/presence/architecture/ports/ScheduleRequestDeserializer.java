package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.schedule.ScheduleRequest;

import java.util.Optional;

public interface ScheduleRequestDeserializer {
    Optional<ScheduleRequest> deserialize(String body);
}
