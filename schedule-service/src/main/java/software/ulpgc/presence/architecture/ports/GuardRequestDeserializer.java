package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.guard.GuardRequest;

import java.util.Optional;

public interface GuardRequestDeserializer {
    Optional<GuardRequest> deserialize(String body);
}
