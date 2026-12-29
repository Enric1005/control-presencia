package software.ulpgc.presence.architecture.ports;

import java.util.Optional;

public interface JustificationDeserializer {
    Optional<String> deserialize(String body);
}
