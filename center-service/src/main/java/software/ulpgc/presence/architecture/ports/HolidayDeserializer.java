package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.Holiday;

import java.util.Optional;

public interface HolidayDeserializer {
    Optional<Holiday> deserialize(String body);
}
