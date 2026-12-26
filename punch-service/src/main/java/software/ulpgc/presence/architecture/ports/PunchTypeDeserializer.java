package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.PunchType;

import java.util.Optional;

public interface PunchTypeDeserializer {
    Optional<PunchType> deserialize(String body);
}
