package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.DetectedIncidents;

import java.util.Optional;

public interface DetectedIncidentsDeserializer {
    Optional<DetectedIncidents> deserialize(String body);
}
