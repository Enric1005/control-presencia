package software.ulpgc.presence.architecture.ports;

import software.ulpgc.presence.architecture.model.CenterRequest;

import java.util.Optional;

public interface CenterRequestDeserializer {
    Optional<CenterRequest> deserialize(String body);
}
