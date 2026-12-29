package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.ManualPunchRequest;

import java.util.Optional;

public interface ManualPunchDeserializer {
    Optional<ManualPunchRequest> deserialize(String body);
}
